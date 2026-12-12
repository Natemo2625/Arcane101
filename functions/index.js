const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");

const app = initializeApp();
const DATABASE_ID = "ai-studio-android-arcane10-f803ac89-c545-4fa4-aa1d-9e7dd3445b32";
const db = getFirestore(app, DATABASE_ID);

const STARTER_GEAR_IDS = new Set([
  "hat_apprentice",
  "robe_apprentice",
  "wand_ember",
  "pet_imp",
  "pin_none",
]);

// Authoritative enemy reward caps indexed by enemyId
const ENEMY_REWARDS = {
  dark_fairy: { xp: 75, gold: 55 },
  alley_trickster: { xp: 85, gold: 65 },
  rotting_fodder: { xp: 95, gold: 70 },
  meadow_spriggan: { xp: 105, gold: 75 },
  storm_sprite: { xp: 120, gold: 90 },
  skeletal_pirate: { xp: 135, gold: 105 },
  kraken_cultist: { xp: 240, gold: 190 },
  cinder_hound: { xp: 210, gold: 160 },
  ember_elemental: { xp: 240, gold: 185 },
  obsidian_knight: { xp: 360, gold: 280 },
  glacier_yeti: { xp: 280, gold: 220 },
  ice_wisp: { xp: 310, gold: 240 },
  frost_monarch: { xp: 480, gold: 380 },
  void_acolyte: { xp: 390, gold: 310 },
  astral_construct: { xp: 430, gold: 340 },
  void_dragon: { xp: 680, gold: 550 },
  thorny_dryad: { xp: 450, gold: 350 },
  jungle_stalker: { xp: 490, gold: 385 },
  mossback_golem: { xp: 640, gold: 520 },
  dune_sphinx: { xp: 560, gold: 430 },
  sand_golem: { xp: 610, gold: 470 },
  sunscarab_lord: { xp: 760, gold: 610 },
  brass_automaton: { xp: 670, gold: 520 },
  steam_sentinel: { xp: 720, gold: 560 },
  clockwork_overlord: { xp: 920, gold: 740 },
  marsh_banshee: { xp: 780, gold: 610 },
  bog_reaper: { xp: 840, gold: 660 },
  dread_lich: { xp: 1060, gold: 860 },
  tempest_serpent: { xp: 940, gold: 730 },
  reef_krakeling: { xp: 1020, gold: 800 },
  storm_leviathan: { xp: 1260, gold: 1020 },
  eclipse_weaver: { xp: 1120, gold: 880 },
  comet_colossus: { xp: 1240, gold: 980 },
  astral_archon: { xp: 1420, gold: 1150 },
  celestial_titan: { xp: 1850, gold: 1550 },
};

const GEAR_PRICES = {
  hat_bazaar_mage: 240,
  hat_bazaar_frost: 340,
  hat_frostguard: 350,
  hat_archmage: 450,
  hat_emberforge: 780,
  hat_boreal: 980,
  hat_celestial: 1450,
  robe_bazaar_ember: 380,
  robe_bazaar_verdant: 410,
  robe_sunfire: 420,
  robe_duelist: 600,
  robe_emberforge: 880,
  robe_glacier: 1100,
  robe_celestial: 1650,
  wand_bazaar_storm: 360,
  wand_jade: 400,
  wand_skyiron: 520,
  wand_obsidian: 820,
  wand_frost: 1050,
  wand_eclipse: 1580,
  pet_bazaar_shade: 420,
  pet_fennec: 460,
  pet_enchanted: 480,
  pet_phoenix: 850,
  pet_yeti: 1020,
  pet_wyrm: 1500,
  pin_mastery_fire: 650,
  pin_mastery_ice: 650,
  pin_mastery_storm: 680,
  pin_mastery_myth: 650,
  pin_mastery_life: 650,
  pin_mastery_death: 680,
  pin_mastery_balance: 650,
};

const CASTLE_PRICES = {
  castle_dorm: 0,
  castle_glade_cottage: 1200,
  castle_pyre_keep: 2400,
  castle_frost_manor: 3200,
  castle_solar_pyramid: 4200,
};

const FURNITURE_PRICES = {
  furn_bookshelf: 180,
  furn_rug: 150,
  furn_crystal_globe: 260,
  furn_alchemy_table: 320,
  furn_fire_brazier: 280,
  furn_frost_statue: 340,
  furn_life_fountain: 380,
  furn_throne: 460,
  furn_banner_reach: 210,
  furn_training_dummy: 120,
};

function requireAuth(request) {
  if (!request.auth || !request.auth.uid) {
    throw new HttpsError("unauthenticated", "Google Sign-In required.");
  }
  return request.auth.uid;
}

function wizardRef(uid, wizardId) {
  return db.collection("users").doc(uid).collection("wizards").doc(wizardId);
}

async function resolveActiveWizardSlot(uid, wizardId) {
  if (wizardId && typeof wizardId === "string") {
    return wizardRef(uid, wizardId);
  }
  const settingsSnap = await db.collection("users").doc(uid).collection("account").doc("settings").get();
  const slotId = settingsSnap.exists && settingsSnap.get("activeWizardId")
    ? settingsSnap.get("activeWizardId")
    : "slot_1";
  return wizardRef(uid, slotId);
}

/**
 * Server-authoritative duel reward settlement with App Check enforcement.
 */
exports.claimDuelRewards = onCall({ enforceAppCheck: true }, async (request) => {
  const uid = requireAuth(request);
  const { wizardId, battleId, enemyId, partySize = 1, claimedXp, claimedGold, tcDropId, gearDropId, furnitureDropId, castleDropId } = request.data || {};
  if (!wizardId || !enemyId) {
    throw new HttpsError("invalid-argument", "wizardId and enemyId are required.");
  }

  const template = ENEMY_REWARDS[enemyId];
  if (!template) {
    throw new HttpsError("invalid-argument", `Unknown enemyId: ${enemyId}`);
  }

  const safePartySize = Math.min(4, Math.max(1, Number(partySize) || 1));
  const scaleMult = 1 + (safePartySize - 1) * 0.35;
  const maxAllowedXp = Math.round(template.xp * scaleMult);
  const maxAllowedGold = Math.round(template.gold * scaleMult);

  const awardXp = Math.min(maxAllowedXp, Math.max(0, Number(claimedXp) || maxAllowedXp));
  const awardGold = Math.min(maxAllowedGold, Math.max(0, Number(claimedGold) || maxAllowedGold));

  const wRef = wizardRef(uid, wizardId);
  const battleRef = battleId ? db.collection("duel_battles").doc(battleId) : null;

  const result = await db.runTransaction(async (tx) => {
    const wizSnap = await tx.get(wRef);
    if (!wizSnap.exists) {
      throw new HttpsError("not-found", "Wizard profile not found.");
    }
    if (battleRef) {
      const bSnap = await tx.get(battleRef);
      if (bSnap.exists) {
        const bData = bSnap.data();
        if (bData.status === "victory") {
          const claimed = Array.isArray(bData.claimedByIds) ? bData.claimedByIds : [];
          if (claimed.includes(uid)) {
            throw new HttpsError("already-exists", "Battle rewards already claimed.");
          }
          tx.update(battleRef, {
            claimedByIds: FieldValue.arrayUnion(uid),
            updatedAt: FieldValue.serverTimestamp(),
          });
        }
      }
    }

    const w = wizSnap.data();
    let newXp = (Number(w.xp) || 0) + awardXp;
    let newLevel = Number(w.level) || 1;
    let newMaxHp = Number(w.maxHp) || 440;
    let newMaxMana = Number(w.maxMana) || 55;
    let newPp = Number(w.powerPipChance) || 10;

    while (newXp >= newLevel * 180 && newLevel < 100) {
      newXp -= newLevel * 180;
      newLevel += 1;
      newMaxHp = Math.min(25000, newMaxHp + 65);
      newMaxMana = Math.min(2000, newMaxMana + 10);
      if (newPp < 75) newPp += 4;
    }

    const nextGold = Math.min(10000000, (Number(w.gold) || 0) + awardGold);
    const nextTcs = Array.isArray(w.treasureCards) ? [...w.treasureCards] : [];
    if (tcDropId && typeof tcDropId === "string" && nextTcs.length < 50) {
      nextTcs.push(tcDropId);
    }

    const nextGear = Array.isArray(w.ownedGearIds) ? [...w.ownedGearIds] : [];
    if (gearDropId && typeof gearDropId === "string" && !nextGear.includes(gearDropId) && nextGear.length < 150) {
      nextGear.unshift(gearDropId);
    }

    const nextDiscovered = Array.from(new Set([
      ...(Array.isArray(w.discoveredGearIds) ? w.discoveredGearIds : []),
      ...(Array.isArray(w.ownedGearIds) ? w.ownedGearIds : []),
      w.equippedHatId,
      w.equippedRobeId,
      w.equippedWandId,
      w.equippedPetId,
      ...(gearDropId && typeof gearDropId === "string" ? [gearDropId] : []),
    ].filter((id) => typeof id === "string" && id.length > 0 && id !== "pin_none"))).slice(0, 200);

    const nextFurn = Array.isArray(w.ownedFurnitureIds) ? [...w.ownedFurnitureIds] : [];
    if (furnitureDropId && typeof furnitureDropId === "string" && nextFurn.length < 60) {
      nextFurn.push(furnitureDropId);
    }

    const nextCastles = Array.isArray(w.ownedCastleIds) ? [...w.ownedCastleIds] : ["castle_dorm"];
    if (castleDropId && typeof castleDropId === "string" && !nextCastles.includes(castleDropId) && nextCastles.length < 20) {
      nextCastles.push(castleDropId);
    }

    tx.update(wRef, {
      level: newLevel,
      xp: newXp,
      gold: nextGold,
      maxHp: newMaxHp,
      maxMana: newMaxMana,
      powerPipChance: Math.min(100, newPp),
      wins: (Number(w.wins) || 0) + 1,
      treasureCards: nextTcs,
      ownedGearIds: nextGear,
      discoveredGearIds: nextDiscovered,
      ownedFurnitureIds: nextFurn,
      ownedCastleIds: nextCastles,
      updatedAt: FieldValue.serverTimestamp(),
    });

    return { newLevel, newXp, nextGold };
  });

  return { ok: true, ...result };
});

/**
 * Server-authoritative catalog purchase for Gear, Castles, and Furniture.
 */
exports.purchaseCatalogItem = onCall({ enforceAppCheck: true }, async (request) => {
  const uid = requireAuth(request);
  const { wizardId, category, itemId } = request.data || {};
  if (!wizardId || !category || !itemId) {
    throw new HttpsError("invalid-argument", "wizardId, category, and itemId are required.");
  }

  let priceMap;
  let fieldName;
  let limit;
  if (category === "gear") {
    priceMap = GEAR_PRICES;
    fieldName = "ownedGearIds";
    limit = 150;
  } else if (category === "castle") {
    priceMap = CASTLE_PRICES;
    fieldName = "ownedCastleIds";
    limit = 20;
  } else if (category === "furniture") {
    priceMap = FURNITURE_PRICES;
    fieldName = "ownedFurnitureIds";
    limit = 60;
  } else {
    throw new HttpsError("invalid-argument", `Unsupported category: ${category}`);
  }

  if (!(itemId in priceMap)) {
    throw new HttpsError("failed-precondition", `${itemId} is drop-only or unavailable in shop.`);
  }
  const price = priceMap[itemId];
  const wRef = wizardRef(uid, wizardId);

  const out = await db.runTransaction(async (tx) => {
    const snap = await tx.get(wRef);
    if (!snap.exists) {
      throw new HttpsError("not-found", "Wizard not found.");
    }
    const w = snap.data();
    const list = Array.isArray(w[fieldName]) ? [...w[fieldName]] : [];
    const alreadyOwned = category !== "furniture" && list.includes(itemId);
    const effectiveCost = alreadyOwned ? 0 : price;
    const curGold = Number(w.gold) || 0;
    if (curGold < effectiveCost) {
      throw new HttpsError("failed-precondition", `Insufficient Gold (${curGold} < ${effectiveCost}).`);
    }
    if (!alreadyOwned && list.length >= limit) {
      throw new HttpsError("resource-exhausted", "Inventory capacity reached.");
    }
    if (!alreadyOwned) {
      list.unshift(itemId);
    }
    const extraFields = {};
    if (category === "gear") {
      extraFields.discoveredGearIds = Array.from(new Set([
        ...(Array.isArray(w.discoveredGearIds) ? w.discoveredGearIds : []),
        ...(Array.isArray(w.ownedGearIds) ? w.ownedGearIds : []),
        w.equippedHatId,
        w.equippedRobeId,
        w.equippedWandId,
        w.equippedPetId,
        itemId,
      ].filter((id) => typeof id === "string" && id.length > 0 && id !== "pin_none"))).slice(0, 200);
    }
    tx.update(wRef, {
      gold: curGold - effectiveCost,
      [fieldName]: list,
      ...extraFields,
      updatedAt: FieldValue.serverTimestamp(),
    });
    return { gold: curGold - effectiveCost, costPaid: effectiveCost };
  });

  return { ok: true, ...out };
});

/**
 * Atomic two-player level-gated (+-5 levels) Trade settlement across Treasure Cards, Gear, and Gold.
 */
exports.completeGearTrade = onCall({ enforceAppCheck: true }, async (request) => {
  const uid = requireAuth(request);
  const { tradeId, initiatorWizardId, partnerWizardId } = request.data || {};
  if (!tradeId) {
    throw new HttpsError("invalid-argument", "tradeId is required.");
  }

  const tradeRef = db.collection("trades").doc(tradeId);

  const outcome = await db.runTransaction(async (tx) => {
    const tSnap = await tx.get(tradeRef);
    if (!tSnap.exists) {
      throw new HttpsError("not-found", "Trade session not found.");
    }
    const t = tSnap.data();
    if (!Array.isArray(t.participantIds) || !t.participantIds.includes(uid)) {
      throw new HttpsError("permission-denied", "Not a trade participant.");
    }
    if (t.status !== "open") {
      throw new HttpsError("failed-precondition", "Trade is no longer open.");
    }

    const iRef = await resolveActiveWizardSlot(t.initiatorId, initiatorWizardId);
    const pRef = await resolveActiveWizardSlot(t.partnerId, partnerWizardId);
    const [iSnap, pSnap] = await Promise.all([tx.get(iRef), tx.get(pRef)]);
    if (!iSnap.exists || !pSnap.exists) {
      throw new HttpsError("not-found", "Wizard slot missing for trade.");
    }

    const iw = iSnap.data();
    const pw = pSnap.data();
    const iLevel = Number(iw.level) || 1;
    const pLevel = Number(pw.level) || 1;
    if (Math.abs(iLevel - pLevel) > 5) {
      throw new HttpsError(
        "failed-precondition",
        `Level difference (${Math.abs(iLevel - pLevel)}) exceeds +/-5 anti-boosting limit.`
      );
    }

    const iCardsOffered = Array.isArray(t.initiatorCards) ? t.initiatorCards : [];
    const pCardsOffered = Array.isArray(t.partnerCards) ? t.partnerCards : [];
    const iGearOffered = Array.isArray(t.initiatorGearIds) ? t.initiatorGearIds : [];
    const pGearOffered = Array.isArray(t.partnerGearIds) ? t.partnerGearIds : [];
    const iGold = Number(t.initiatorGold) || 0;
    const pGold = Number(t.partnerGold) || 0;

    if (iGearOffered.some((id) => STARTER_GEAR_IDS.has(id)) || pGearOffered.some((id) => STARTER_GEAR_IDS.has(id))) {
      throw new HttpsError("failed-precondition", "Starter gear cannot be traded.");
    }
    if ((Number(iw.gold) || 0) < iGold || (Number(pw.gold) || 0) < pGold) {
      throw new HttpsError("failed-precondition", "Insufficient gold for trade.");
    }

    const iNextTcs = [...(iw.treasureCards || [])];
    const pNextTcs = [...(pw.treasureCards || [])];
    for (const c of iCardsOffered) {
      const idx = iNextTcs.indexOf(c);
      if (idx === -1) throw new HttpsError("failed-precondition", `Missing offered card ${c}`);
      iNextTcs.splice(idx, 1);
    }
    for (const c of pCardsOffered) {
      const idx = pNextTcs.indexOf(c);
      if (idx === -1) throw new HttpsError("failed-precondition", `Partner missing card ${c}`);
      pNextTcs.splice(idx, 1);
    }

    const iNextGear = [...(iw.ownedGearIds || [])];
    const pNextGear = [...(pw.ownedGearIds || [])];
    for (const g of iGearOffered) {
      if ([iw.equippedHatId, iw.equippedRobeId, iw.equippedWandId, iw.equippedPetId, iw.equippedPinId].includes(g)) {
        throw new HttpsError("failed-precondition", "Unequip offered gear before trading.");
      }
      const idx = iNextGear.indexOf(g);
      if (idx === -1) throw new HttpsError("failed-precondition", `Missing offered gear ${g}`);
      iNextGear.splice(idx, 1);
    }
    for (const g of pGearOffered) {
      if ([pw.equippedHatId, pw.equippedRobeId, pw.equippedWandId, pw.equippedPetId, pw.equippedPinId].includes(g)) {
        throw new HttpsError("failed-precondition", "Partner must unequip offered gear first.");
      }
      const idx = pNextGear.indexOf(g);
      if (idx === -1) throw new HttpsError("failed-precondition", `Partner missing gear ${g}`);
      pNextGear.splice(idx, 1);
    }

    const finalITcs = [...iNextTcs, ...pCardsOffered].slice(0, 50);
    const finalPTcs = [...pNextTcs, ...iCardsOffered].slice(0, 50);
    const finalIGear = [...iNextGear, ...pGearOffered].slice(0, 150);
    const finalPGear = [...pNextGear, ...iGearOffered].slice(0, 150);
    const finalIDiscovered = Array.from(new Set([
      ...(Array.isArray(iw.discoveredGearIds) ? iw.discoveredGearIds : []),
      ...(Array.isArray(iw.ownedGearIds) ? iw.ownedGearIds : []),
      iw.equippedHatId,
      iw.equippedRobeId,
      iw.equippedWandId,
      iw.equippedPetId,
      ...pGearOffered,
    ].filter((id) => typeof id === "string" && id.length > 0 && id !== "pin_none"))).slice(0, 200);
    const finalPDiscovered = Array.from(new Set([
      ...(Array.isArray(pw.discoveredGearIds) ? pw.discoveredGearIds : []),
      ...(Array.isArray(pw.ownedGearIds) ? pw.ownedGearIds : []),
      pw.equippedHatId,
      pw.equippedRobeId,
      pw.equippedWandId,
      pw.equippedPetId,
      ...iGearOffered,
    ].filter((id) => typeof id === "string" && id.length > 0 && id !== "pin_none"))).slice(0, 200);

    tx.update(iRef, {
      gold: Math.min(10000000, (Number(iw.gold) || 0) - iGold + pGold),
      treasureCards: finalITcs,
      ownedGearIds: finalIGear,
      discoveredGearIds: finalIDiscovered,
      updatedAt: FieldValue.serverTimestamp(),
    });
    tx.update(pRef, {
      gold: Math.min(10000000, (Number(pw.gold) || 0) - pGold + iGold),
      treasureCards: finalPTcs,
      ownedGearIds: finalPGear,
      discoveredGearIds: finalPDiscovered,
      updatedAt: FieldValue.serverTimestamp(),
    });
    tx.update(tradeRef, {
      initiatorAccepted: true,
      partnerAccepted: true,
      status: "completed",
      appliedByIds: [t.initiatorId, t.partnerId],
      updatedAt: FieldValue.serverTimestamp(),
    });
    return { status: "completed" };
  });

  return { ok: true, ...outcome };
});
