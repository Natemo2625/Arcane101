const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_wizard_01";
const BOB_UID = "bob_wizard_02";
const CHARLIE_UID = "charlie_wizard_03";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validWizardSave(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    wizardName: "Vespera",
    school: "FIRE",
    level: 3,
    xp: 240,
    gold: 500,
    maxHp: 520,
    currentHp: 520,
    maxMana: 60,
    currentMana: 60,
    powerPipChance: 15,
    accuracyBonus: 5,
    wins: 4,
    equippedHatId: "hat_apprentice",
    equippedRobeId: "robe_apprentice",
    equippedWandId: "wand_ember",
    equippedPetId: "pet_imp",
    equippedPinId: "pin_none",
    equippedCastleId: "castle_dorm",
    learnedSpellIds: ["fire_cat", "fire_blade", "sunbird"],
    deckSpellIds: ["fire_cat", "fire_blade", "sunbird"],
    treasureCards: ["tc_feint", "tc_meteor"],
    completedQuestIds: ["quest_commons_welcome"],
    ownedGearIds: ["hat_apprentice", "robe_apprentice", "wand_ember", "pet_imp", "pin_none"],
    ownedCastleIds: ["castle_dorm"],
    ownedFurnitureIds: ["furn_rug"],
    placedFurnitureIds: ["furn_rug"],
    skinToneIndex: 1,
    hairStyleIndex: 2,
    hairColorIndex: 4,
    hatStyleIndex: 0,
    robeTrimColorIndex: 1,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validAccountSettings(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    requiresDeletionCode: true,
    deletionCodeHash: "e3b0c44298fc1c149afbf4c8996fb924",
    activeWizardId: "slot_1",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validPublicWizard(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    wizardName: "Vespera",
    school: "FIRE",
    level: 3,
    wins: 4,
    statusText: "Questing in Silverhorn Glade!",
    currentZone: "Silverhorn Glade",
    lookingForSocial: true,
    featuredTcCount: 2,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("wizards").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("account").doc("settings").get()
  );
  await assertFails(
    unauthDb.collection("public_wizards").where("lookingForSocial", "==", true).get()
  );
  await assertFails(
    unauthDb.collection("commons_messages").where("channel", "==", "commons").get()
  );
  await assertFails(
    unauthDb.collection("bazaar_offers").where("status", "==", "active").get()
  );
  await assertFails(
    unauthDb.collection("trades").where("participantIds", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    unauthDb.collection("duel_battles").where("joinable", "==", true).get()
  );
});

test("Multi-wizard slots (/users/{uid}/wizards/{wid}) & AccountSettings (/users/{uid}/account/settings): owner CRUD succeeds; cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Create settings doc & 2 wizard slots
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("account").doc("settings")
      .set(validAccountSettings(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1")
      .set(validWizardSave(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_2")
      .set(validWizardSave(ALICE_UID, { wizardName: "Boreal", school: "ICE" }))
  );

  // List owned wizard slots
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").get()
  );

  // Update pin, castle, placed furniture, >50 quests, and drop gear with high accuracyBonus (e.g. 76%)
  const manyQuests = Array.from({ length: 65 }, (_, i) => `quest_${i + 1}`);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1").update({
      equippedHatId: "hat_wyrmcrest",
      equippedRobeId: "robe_eclipse_shroud",
      equippedWandId: "wand_astral_eclipse",
      equippedPetId: "pet_star_dragon",
      equippedPinId: "pin_mastery_storm",
      equippedCastleId: "castle_wyrmspire_citadel",
      completedQuestIds: manyQuests,
      ownedGearIds: ["hat_apprentice", "hat_wyrmcrest", "robe_eclipse_shroud", "wand_astral_eclipse", "pet_star_dragon"],
      ownedCastleIds: ["castle_dorm", "castle_wyrmspire_citadel"],
      ownedFurnitureIds: ["furn_rug", "furn_orrery"],
      placedFurnitureIds: ["furn_rug", "furn_orrery"],
      accuracyBonus: 76,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Reject accuracyBonus > 100
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1").update({
      accuracyBonus: 105,
      updatedAt: new Date(Date.now() - 350),
    })
  );

  // Schedule 24h account deletion & cancel
  const reqMs = Date.now();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("account").doc("settings").update({
      deletionRequestedAtMs: reqMs,
      deletionScheduledForMs: reqMs + 86400000,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("account").doc("settings").update({
      deletionRequestedAtMs: null,
      deletionScheduledForMs: null,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Delete single wizard slot
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_2").delete()
  );

  // Cross-user access fails
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("account").doc("settings").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("account").doc("other_doc").set(validAccountSettings(BOB_UID))
  );
});

test("Legacy WizardSave (/users/{uid}): owner CRUD & delete succeed; cross-user, ghost keys, @DocumentId id, and future timestamp fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validWizardSave(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      gold: 750,
      wins: 5,
      hairStyleIndex: 3,
      hatStyleIndex: 1,
      isFemale: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isFemale: "yes",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      hairStyleIndex: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ gold: 999999, updatedAt: new Date(Date.now() - 500) })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set(validWizardSave(BOB_UID))
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validWizardSave(BOB_UID, { id: BOB_UID }))
  );

  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(
      validWizardSave(BOB_UID, { updatedAt: new Date(Date.now() + 60000) })
    )
  );

  // Migration cleanup delete
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("PublicWizard (/public_wizards/{uid}): filtered list succeeds; unfiltered list fails; cross-user update fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("public_wizards").doc(ALICE_UID).set(validPublicWizard(ALICE_UID, { isFemale: true }))
  );
  await assertFails(
    aliceDb.collection("public_wizards").doc(ALICE_UID).update({
      isFemale: 123,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    bobDb.collection("public_wizards").where("lookingForSocial", "==", true).get()
  );
  await assertFails(bobDb.collection("public_wizards").get());
  await assertFails(
    bobDb.collection("public_wizards").doc(ALICE_UID).update({
      statusText: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("CommonsMessage (/commons_messages): valid post & filtered list succeed; unfiltered list, spoofed authorId, and update fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("commons_messages").doc("msg_1").set({
      authorId: ALICE_UID,
      wizardName: "Vespera",
      school: "FIRE",
      level: 3,
      channel: "commons",
      text: "Anyone want to trade a Hex Gambit TC?",
      emoteTag: "trade",
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("commons_messages").where("channel", "==", "commons").get()
  );
  await assertFails(bobDb.collection("commons_messages").get());
  await assertFails(
    bobDb.collection("commons_messages").doc("msg_2").set({
      authorId: ALICE_UID,
      wizardName: "Vespera",
      school: "FIRE",
      level: 3,
      channel: "commons",
      text: "Spoofed message",
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("commons_messages").doc("msg_1").update({ text: "Edited" })
  );
});

test("Friendship (/friendships): create, recipient accept, participant list succeed; third-party read & post-terminal mutation fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Checking a deterministic friendship doc ID before creation must succeed (resource == null guard)
  await assertSucceeds(aliceDb.collection("friendships").doc("nonexistent_pair").get());

  await assertSucceeds(
    aliceDb.collection("friendships").doc("fr_1").set({
      requesterId: ALICE_UID,
      requesterName: "Vespera",
      requesterSchool: "FIRE",
      recipientId: BOB_UID,
      recipientName: "Frostweaver",
      recipientSchool: "ICE",
      participantIds: [ALICE_UID, BOB_UID],
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("friendships").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertFails(charlieDb.collection("friendships").doc("fr_1").get());
  await assertSucceeds(
    bobDb.collection("friendships").doc("fr_1").update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("friendships").doc("fr_1").update({
      status: "declined",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(aliceDb.collection("friendships").doc("fr_1").delete());
});

test("BazaarOffer (/bazaar_offers): create, active query, non-seller claim succeed; self-claim and post-claim hijack fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("bazaar_offers").doc("offer_1").set({
      sellerId: ALICE_UID,
      sellerName: "Vespera",
      sellerSchool: "FIRE",
      offeredCardId: "tc_meteor",
      offeredCardName: "Starfall Barrage TC",
      offeredCardSchool: "FIRE",
      requestedCardId: "tc_feint",
      goldPrice: 150,
      status: "active",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("bazaar_offers").where("status", "==", "active").get()
  );
  await assertFails(
    aliceDb.collection("bazaar_offers").doc("offer_1").update({
      status: "claimed",
      buyerId: ALICE_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bobDb.collection("bazaar_offers").doc("offer_1").update({
      status: "claimed",
      buyerId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    charlieDb.collection("bazaar_offers").doc("offer_1").update({
      status: "claimed",
      buyerId: CHARLIE_UID,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("TradeSession (/trades): level-gated (+-5) gear & TC trade, lock/completion & appliedByIds succeed; boosting diff >5 & premature completion fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Boosting guard: level diff = 6 (12 vs 6) MUST FAIL
  await assertFails(
    aliceDb.collection("trades").doc("trade_boost_blocked").set({
      initiatorId: ALICE_UID,
      initiatorName: "Vespera",
      initiatorSchool: "FIRE",
      initiatorLevel: 12,
      partnerId: BOB_UID,
      partnerName: "Frostweaver",
      partnerSchool: "ICE",
      partnerLevel: 6,
      participantIds: [ALICE_UID, BOB_UID],
      initiatorCards: ["tc_meteor"],
      partnerCards: [],
      initiatorGearIds: ["hat_bazaar_frost"],
      partnerGearIds: [],
      initiatorGold: 100,
      partnerGold: 0,
      initiatorAccepted: false,
      partnerAccepted: false,
      appliedByIds: [],
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Level diff = 5 (10 vs 5) with 1 spare gear piece succeeds
  await assertSucceeds(
    aliceDb.collection("trades").doc("trade_1").set({
      initiatorId: ALICE_UID,
      initiatorName: "Vespera",
      initiatorSchool: "FIRE",
      initiatorLevel: 10,
      partnerId: BOB_UID,
      partnerName: "Frostweaver",
      partnerSchool: "ICE",
      partnerLevel: 5,
      participantIds: [ALICE_UID, BOB_UID],
      initiatorCards: ["tc_meteor"],
      partnerCards: [],
      initiatorGearIds: ["hat_bazaar_frost"],
      partnerGearIds: [],
      initiatorGold: 100,
      partnerGold: 0,
      initiatorAccepted: false,
      partnerAccepted: false,
      appliedByIds: [],
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(charlieDb.collection("trades").doc("trade_1").get());
  await assertFails(
    aliceDb.collection("trades").doc("trade_1").update({
      initiatorAccepted: true,
      status: "completed",
      updatedAt: new Date(Date.now() - 800),
    })
  );
  await assertSucceeds(
    bobDb.collection("trades").doc("trade_1").update({
      partnerCards: ["tc_tower_shield"],
      partnerGearIds: ["wand_bazaar_storm"],
      partnerGold: 50,
      partnerAccepted: true,
      initiatorAccepted: false,
      updatedAt: new Date(Date.now() - 600),
    })
  );
  await assertSucceeds(
    aliceDb.collection("trades").doc("trade_1").update({
      initiatorAccepted: true,
      status: "completed",
      appliedByIds: [ALICE_UID],
      updatedAt: new Date(Date.now() - 400),
    })
  );
  // Bob claims his side of completed trade idempotently
  await assertSucceeds(
    bobDb.collection("trades").doc("trade_1").update({
      appliedByIds: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 300),
    })
  );
  // Mutating gold/cards after completion MUST FAIL
  await assertFails(
    bobDb.collection("trades").doc("trade_1").update({
      partnerGold: 0,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("DuelBattle (/duel_battles): create, up to 3 joiners (4 max), rejecting 5th, action isolation, host resolution & reward claim", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const danaUid = "dana_wizard_04";
  const eveUid = "eve_wizard_05";
  const danaDb = testEnv.authenticatedContext(danaUid).firestore();
  const eveDb = testEnv.authenticatedContext(eveUid).firestore();
  const now = new Date(Date.now() - 2000);

  function playerSlot(uid, name, school, slotIndex) {
    return {
      userId: uid,
      wizardName: name,
      school,
      level: 5,
      hp: 600,
      maxHp: 600,
      regularPips: 1,
      powerPips: 1,
      accuracyBonus: 5,
      damageBonusPercent: 10,
      slotIndex,
      equippedHatId: "hat_spec_fire",
      equippedRobeId: "robe_spec_fire",
      equippedWandId: "wand_spec_fire",
      equippedPetId: "pet_phoenix",
      skinToneIndex: 1,
      hairStyleIndex: 0,
      hairColorIndex: 1,
      hatStyleIndex: 0,
      robeTrimColorIndex: 0,
    };
  }

  await assertSucceeds(
    aliceDb.collection("duel_battles").doc("battle_1").set({
      hostId: ALICE_UID,
      zoneName: "Nightshade Hollow",
      enemyId: "lost_soul",
      enemyName: "Gloom Wraith",
      enemySchool: "DEATH",
      enemyIsBoss: false,
      enemyHp: 350,
      enemyMaxHp: 350,
      enemyRegularPips: 1,
      enemyPowerPips: 0,
      enemyEffects: { blades: [], traps: [], shields: [], weaknesses: [], overTimes: [] },
      enemies: [{
        slotIndex: 0,
        enemyId: "lost_soul",
        name: "Gloom Wraith",
        school: "DEATH",
        isBoss: false,
        hp: 350,
        maxHp: 350,
        regularPips: 1,
        powerPips: 0,
        effects: { blades: [], traps: [], shields: [], weaknesses: [], overTimes: [] },
      }],
      round: 1,
      status: "active",
      joinable: true,
      maxPlayers: 4,
      participantIds: [ALICE_UID],
      players: { [ALICE_UID]: playerSlot(ALICE_UID, "Vespera", "FIRE", 0) },
      pendingActions: {},
      combatLog: ["Vespera entered the Duel Circle!"],
      lastRoundSeq: 0,
      lastRoundEvents: [],
      claimedByIds: [],
      xpReward: 0,
      goldReward: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered list query succeeds; unfiltered list fails
  await assertSucceeds(
    bobDb.collection("duel_battles").where("joinable", "==", true).get()
  );
  await assertFails(bobDb.collection("duel_battles").get());

  // Join #1 (Bob -> 2/4 adds reinforcement enemy), Join #2 (Charlie -> 3/4), Join #3 (Dana -> 4/4, joinable=false)
  await assertSucceeds(
    bobDb.collection("duel_battles").doc("battle_1").update({
      participantIds: [ALICE_UID, BOB_UID],
      [`players.${BOB_UID}`]: playerSlot(BOB_UID, "Frostweaver", "ICE", 1),
      enemies: [
        {
          slotIndex: 0,
          enemyId: "lost_soul",
          name: "Gloom Wraith",
          school: "DEATH",
          isBoss: false,
          hp: 350,
          maxHp: 350,
          regularPips: 1,
          powerPips: 0,
          effects: { blades: [], traps: [], shields: [], weaknesses: [], overTimes: [] },
        },
        {
          slotIndex: 1,
          enemyId: "lost_soul",
          name: "Gloom Wraith",
          school: "DEATH",
          isBoss: false,
          hp: 350,
          maxHp: 350,
          regularPips: 1,
          powerPips: 0,
          effects: { blades: [], traps: [], shields: [], weaknesses: [], overTimes: [] },
        },
      ],
      joinable: true,
      combatLog: ["Frostweaver joined!", "Vespera entered the Duel Circle!"],
      updatedAt: new Date(Date.now() - 1500),
    })
  );
  await assertSucceeds(
    charlieDb.collection("duel_battles").doc("battle_1").update({
      participantIds: [ALICE_UID, BOB_UID, CHARLIE_UID],
      [`players.${CHARLIE_UID}`]: playerSlot(CHARLIE_UID, "Stormlord", "STORM", 2),
      joinable: true,
      updatedAt: new Date(Date.now() - 1400),
    })
  );
  await assertSucceeds(
    danaDb.collection("duel_battles").doc("battle_1").update({
      participantIds: [ALICE_UID, BOB_UID, CHARLIE_UID, danaUid],
      [`players.${danaUid}`]: playerSlot(danaUid, "Verdant", "LIFE", 3),
      joinable: false,
      updatedAt: new Date(Date.now() - 1300),
    })
  );

  // 5th player (Eve) cannot join a 4-player battle
  await assertFails(
    eveDb.collection("duel_battles").doc("battle_1").update({
      participantIds: [ALICE_UID, BOB_UID, CHARLIE_UID, danaUid, eveUid],
      [`players.${eveUid}`]: playerSlot(eveUid, "Extra", "MYTH", 3),
      updatedAt: new Date(Date.now() - 1200),
    })
  );

  // Bob submits only his own pendingAction; cannot overwrite Alice's pendingAction
  await assertSucceeds(
    bobDb.collection("duel_battles").doc("battle_1").update({
      [`pendingActions.${BOB_UID}`]: { round: 1, type: "cast", spellId: "frost_beetle", targetEnemyIndex: 0 },
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("duel_battles").doc("battle_1").update({
      [`pendingActions.${ALICE_UID}`]: { round: 1, type: "pass", spellId: "", targetEnemyIndex: 0 },
      updatedAt: new Date(Date.now() - 950),
    })
  );

  // Non-host Bob cannot resolve the round; Host Alice resolves round -> victory
  await assertFails(
    bobDb.collection("duel_battles").doc("battle_1").update({
      enemyHp: 0,
      status: "victory",
      lastRoundSeq: 1,
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertSucceeds(
    aliceDb.collection("duel_battles").doc("battle_1").update({
      enemyHp: 0,
      enemies: [
        {
          slotIndex: 0,
          enemyId: "lost_soul",
          name: "Gloom Wraith",
          school: "DEATH",
          isBoss: false,
          hp: 0,
          maxHp: 350,
          regularPips: 1,
          powerPips: 0,
          effects: { blades: [], traps: [], shields: [], weaknesses: [], overTimes: [] },
        },
        {
          slotIndex: 1,
          enemyId: "lost_soul",
          name: "Gloom Wraith",
          school: "DEATH",
          isBoss: false,
          hp: 0,
          maxHp: 350,
          regularPips: 1,
          powerPips: 0,
          effects: { blades: [], traps: [], shields: [], weaknesses: [], overTimes: [] },
        },
      ],
      status: "victory",
      joinable: false,
      round: 2,
      pendingActions: {},
      lastRoundSeq: 1,
      lastRoundEvents: [{ fromPlayer: true, casterName: "Vespera", spellName: "Sunbird", amount: 350 }],
      xpReward: 120,
      goldReward: 85,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Participants can mark claimedByIds after victory
  await assertSucceeds(
    bobDb.collection("duel_battles").doc("battle_1").update({
      claimedByIds: [BOB_UID],
      updatedAt: new Date(Date.now() - 600),
    })
  );
  await assertFails(
    eveDb.collection("duel_battles").doc("battle_1").update({
      claimedByIds: [BOB_UID, eveUid],
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("DuelBattle (/duel_battles): non-host fails before 28s timeout but succeeds after 28s; outsider always fails", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  function slot(uid, name, school, slotIndex) {
    return {
      userId: uid,
      wizardName: name,
      school,
      level: 5,
      hp: 600,
      maxHp: 600,
      regularPips: 1,
      powerPips: 1,
      accuracyBonus: 5,
      damageBonusPercent: 10,
      slotIndex,
    };
  }

  // Seed 2-player battle started only 5s ago -> Bob (non-host) must NOT be allowed to force-resolve yet
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("duel_battles").doc("battle_timeout_test").set({
      hostId: ALICE_UID,
      zoneName: "Nightshade Hollow",
      enemyId: "lost_soul",
      enemyName: "Gloom Wraith",
      enemySchool: "DEATH",
      enemyIsBoss: false,
      enemyHp: 350,
      enemyMaxHp: 350,
      enemyRegularPips: 1,
      enemyPowerPips: 0,
      enemyEffects: { blades: [], traps: [], shields: [], weaknesses: [], overTimes: [] },
      round: 1,
      roundStartedAt: now,
      status: "active",
      joinable: true,
      maxPlayers: 4,
      participantIds: [ALICE_UID, BOB_UID],
      players: {
        [ALICE_UID]: slot(ALICE_UID, "Vespera", "FIRE", 0),
        [BOB_UID]: slot(BOB_UID, "Frostweaver", "ICE", 1),
      },
      pendingActions: {},
      combatLog: ["Vespera entered the Duel Circle!"],
      lastRoundSeq: 0,
      lastRoundEvents: [],
      claimedByIds: [],
      xpReward: 0,
      goldReward: 0,
      createdAt: now,
      updatedAt: now,
    });
  });

  await assertFails(
    bobDb.collection("duel_battles").doc("battle_timeout_test").update({
      round: 2,
      roundStartedAt: new Date(Date.now() - 200),
      pendingActions: {},
      lastRoundSeq: 1,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Move roundStartedAt back 35s (> 28s guard) as if host Alice went AFK
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    const expired = new Date(Date.now() - 35000);
    await adminDb.collection("duel_battles").doc("battle_timeout_test").update({
      roundStartedAt: expired,
      updatedAt: expired,
    });
  });

  // Outsider Charlie still denied
  await assertFails(
    charlieDb.collection("duel_battles").doc("battle_timeout_test").update({
      round: 2,
      roundStartedAt: new Date(Date.now() - 200),
      pendingActions: {},
      lastRoundSeq: 1,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Active participant Bob can now advance the timed-out round
  await assertSucceeds(
    bobDb.collection("duel_battles").doc("battle_timeout_test").update({
      round: 2,
      roundStartedAt: new Date(Date.now() - 200),
      pendingActions: {},
      lastRoundSeq: 1,
      combatLog: ["Vespera timed out — forced Pass!"],
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Full Account Deletion cleanup: owner queries & batch deletes across all collections succeed (even with missing public/legacy docs); cross-user authorId list fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Seed Alice's full footprint: wizard slot, account settings, commons message, friendship, bazaar offer, trade, hosted duel
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("account").doc("settings")
      .set(validAccountSettings(ALICE_UID, { deletionRequestedAtMs: Date.now() - 90000000, deletionScheduledForMs: Date.now() - 1000 }))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1")
      .set(validWizardSave(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("commons_messages").doc("msg_del_1").set({
      authorId: ALICE_UID,
      wizardName: "Vespera",
      school: "FIRE",
      level: 3,
      channel: "commons",
      text: "Farewell Spiral!",
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("friendships").doc("fr_del_1").set({
      requesterId: ALICE_UID,
      requesterName: "Vespera",
      requesterSchool: "FIRE",
      recipientId: BOB_UID,
      recipientName: "Frostweaver",
      recipientSchool: "ICE",
      participantIds: [ALICE_UID, BOB_UID],
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("bazaar_offers").doc("offer_del_1").set({
      sellerId: ALICE_UID,
      sellerName: "Vespera",
      sellerSchool: "FIRE",
      offeredCardId: "tc_meteor",
      offeredCardName: "Starfall Barrage TC",
      offeredCardSchool: "FIRE",
      requestedCardId: "tc_feint",
      goldPrice: 150,
      status: "active",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("trades").doc("trade_del_1").set({
      initiatorId: ALICE_UID,
      initiatorName: "Vespera",
      initiatorSchool: "FIRE",
      initiatorLevel: 3,
      partnerId: BOB_UID,
      partnerName: "Frostweaver",
      partnerSchool: "ICE",
      partnerLevel: 4,
      participantIds: [ALICE_UID, BOB_UID],
      initiatorCards: ["tc_meteor"],
      partnerCards: [],
      initiatorGearIds: [],
      partnerGearIds: [],
      initiatorGold: 50,
      partnerGold: 0,
      initiatorAccepted: false,
      partnerAccepted: false,
      appliedByIds: [],
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("pet_hatch_sessions").doc("hatch_del_1").set({
      initiatorId: ALICE_UID,
      initiatorName: "Vespera",
      initiatorSchool: "FIRE",
      initiatorLevel: 3,
      initiatorPetId: "pet_imp",
      initiatorAffinity: 100,
      partnerId: BOB_UID,
      partnerName: "Frostweaver",
      partnerSchool: "ICE",
      partnerLevel: 4,
      partnerPetId: "pet_phoenix",
      partnerAffinity: 100,
      participantIds: [ALICE_UID, BOB_UID],
      chosenMayCastSpellId: "pet_phoenix",
      chosenWillCastSpellId: "pet_imp",
      chosenStatModType: "DAMAGE",
      initiatorAccepted: false,
      partnerAccepted: false,
      claimedByIds: [],
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user unfiltered-by-channel authorId query must fail
  await assertFails(
    bobDb.collection("commons_messages").where("authorId", "==", ALICE_UID).get()
  );

  // Mirror WizardRepository.executeExpiredAccountDeletion exact reads (notice legacy users/{uid} and public_wizards/{uid} do NOT exist here)
  const wizSnap = await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("wizards").get());
  const accSnap = await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("account").get());
  const legacySnap = await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  const pubSnap = await assertSucceeds(aliceDb.collection("public_wizards").doc(ALICE_UID).get());
  const msgSnap = await assertSucceeds(aliceDb.collection("commons_messages").where("authorId", "==", ALICE_UID).get());
  const frSnap = await assertSucceeds(aliceDb.collection("friendships").where("participantIds", "array-contains", ALICE_UID).get());
  const bazSnap = await assertSucceeds(aliceDb.collection("bazaar_offers").where("sellerId", "==", ALICE_UID).get());
  const trSnap = await assertSucceeds(aliceDb.collection("trades").where("participantIds", "array-contains", ALICE_UID).get());
  const hatchSnap = await assertSucceeds(aliceDb.collection("pet_hatch_sessions").where("participantIds", "array-contains", ALICE_UID).get());
  const duelSnap = await assertSucceeds(aliceDb.collection("duel_battles").where("participantIds", "array-contains", ALICE_UID).get());

  const refsToDelete = [
    ...wizSnap.docs.map((d) => d.ref),
    ...accSnap.docs.map((d) => d.ref),
    ...(legacySnap.exists ? [legacySnap.ref] : []),
    ...(pubSnap.exists ? [pubSnap.ref] : []),
    ...msgSnap.docs.map((d) => d.ref),
    ...frSnap.docs.map((d) => d.ref),
    ...bazSnap.docs.map((d) => d.ref),
    ...trSnap.docs.map((d) => d.ref),
    ...hatchSnap.docs.map((d) => d.ref),
    ...duelSnap.docs.filter((d) => d.data().hostId === ALICE_UID).map((d) => d.ref),
  ];

  const batch = aliceDb.batch();
  refsToDelete.forEach((ref) => batch.delete(ref));
  await assertSucceeds(batch.commit());
});

test("Anti-cheat progression bounds & tutorialCompleted field enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Account settings tutorialCompleted flag create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("account").doc("settings")
      .set(validAccountSettings(ALICE_UID, { tutorialCompleted: false }))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("account").doc("settings")
      .update({ tutorialCompleted: true, updatedAt: now })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("account").doc("settings")
      .update({ tutorialCompleted: "yes", updatedAt: now })
  );

  // Wizard progression update bounds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1")
      .set(validWizardSave(ALICE_UID))
  );

  // Legitimate battle win, level-up & extended affinity/hatched/reagent/badge/bounty fields succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1")
      .update({
        level: 4,
        xp: 500,
        gold: 1200,
        wins: 5,
        petAffinities: { pet_imp: 100 },
        hatchedPetTraits: {
          pet_imp: {
            mayCastSpellId: "pet_phoenix",
            mayCastLabel: "May-Cast Phoenix",
            mayCastChance: 22,
            willCastSpellId: "pet_star_dragon",
            willCastLabel: "Will-Cast Starfall",
            willCastCooldown: 3,
            statBonusType: "DAMAGE",
            statBonusValue: 8,
            hatchedFromPetName: "Solar Phoenix",
          },
        },
        reagents: { reagent_astral_ember: 3, reagent_chronos_cog: 2 },
        unlockedBadgeIds: ["badge_bounty_hunter"],
        equippedBadgeId: "badge_bounty_hunter",
        dailyBountyDate: "2026-12-09",
        claimedBountyIds: ["bounty_tidecaller"],
        updatedAt: now,
      })
  );

  // Tampered instant gold hack (+9,000,000) fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1")
      .update({ gold: 9000000, updatedAt: now })
  );

  // Tampered instant max level jump (+50 levels) fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1")
      .update({ level: 54, updatedAt: now })
  );

  // Tampered mass gear unlock fails
  const hackedGear = Array.from({ length: 20 }, (_, i) => `hat_hacked_${i}`);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1")
      .update({ ownedGearIds: hackedGear, updatedAt: now })
  );
});

test("PetHatchSession (/pet_hatch_sessions): requires 100 affinity, allows any wizard level gap (Lv.50 vs Lv.1), dual acceptance & claim", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Fails if initiatorAffinity < 100
  await assertFails(
    aliceDb.collection("pet_hatch_sessions").doc("hatch_low_aff").set({
      initiatorId: ALICE_UID,
      initiatorName: "Vespera",
      initiatorSchool: "FIRE",
      initiatorLevel: 50,
      initiatorPetId: "pet_phoenix",
      initiatorAffinity: 90,
      partnerId: BOB_UID,
      partnerName: "NoviceBob",
      partnerSchool: "ICE",
      partnerLevel: 1,
      partnerPetId: "pet_imp",
      partnerAffinity: 100,
      participantIds: [ALICE_UID, BOB_UID],
      chosenMayCastSpellId: "pet_phoenix",
      chosenWillCastSpellId: "pet_imp",
      chosenStatModType: "DAMAGE",
      initiatorAccepted: false,
      partnerAccepted: false,
      claimedByIds: [],
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Succeeds at ANY wizard level gap (Lv.50 vs Lv.1) when both have 100 affinity
  await assertSucceeds(
    aliceDb.collection("pet_hatch_sessions").doc("hatch_1").set({
      initiatorId: ALICE_UID,
      initiatorName: "Vespera",
      initiatorSchool: "FIRE",
      initiatorLevel: 50,
      initiatorPetId: "pet_phoenix",
      initiatorAffinity: 100,
      partnerId: BOB_UID,
      partnerName: "NoviceBob",
      partnerSchool: "ICE",
      partnerLevel: 1,
      partnerPetId: "pet_imp",
      partnerAffinity: 100,
      participantIds: [ALICE_UID, BOB_UID],
      chosenMayCastSpellId: "pet_phoenix",
      chosenWillCastSpellId: "pet_imp",
      chosenStatModType: "DAMAGE",
      initiatorAccepted: false,
      partnerAccepted: false,
      claimedByIds: [],
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Outsider Charlie cannot read
  await assertFails(charlieDb.collection("pet_hatch_sessions").doc("hatch_1").get());

  // Premature completion before both accept MUST FAIL
  await assertFails(
    aliceDb.collection("pet_hatch_sessions").doc("hatch_1").update({
      initiatorAccepted: true,
      status: "completed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partner Bob updates partner pet & chosen traits and accepts
  await assertSucceeds(
    bobDb.collection("pet_hatch_sessions").doc("hatch_1").update({
      partnerPetId: "pet_star_dragon",
      chosenWillCastSpellId: "pet_star_dragon",
      chosenStatModType: "POWER_PIP",
      partnerAccepted: true,
      initiatorAccepted: false,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Initiator Alice accepts -> completed & claims her hatch
  await assertSucceeds(
    aliceDb.collection("pet_hatch_sessions").doc("hatch_1").update({
      initiatorAccepted: true,
      status: "completed",
      claimedByIds: [ALICE_UID],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Partner Bob claims his hatch idempotently
  await assertSucceeds(
    bobDb.collection("pet_hatch_sessions").doc("hatch_1").update({
      claimedByIds: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Tampering traits after completion MUST FAIL
  await assertFails(
    bobDb.collection("pet_hatch_sessions").doc("hatch_1").update({
      chosenStatModType: "MAX_HP",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Castle 4v4 PvP (/duel_battles): mode='pvp', maxPlayers=8 alternating Team 0/1 fill, rejecting 9th, resolving PvP victory", async () => {
  const uids = Array.from({ length: 9 }, (_, i) => `pvp_wiz_${i + 1}`);
  const dbs = uids.map((uid) => testEnv.authenticatedContext(uid).firestore());
  const now = new Date(Date.now() - 2000);

  function pvpSlot(uid, idx, teamIndex) {
    return {
      userId: uid,
      wizardName: `Duelist${idx + 1}`,
      school: idx % 2 === 0 ? "FIRE" : "ICE",
      level: 10,
      hp: 800,
      maxHp: 800,
      regularPips: 1,
      powerPips: 1,
      accuracyBonus: 6,
      damageBonusPercent: 12,
      slotIndex: idx,
      teamIndex,
      equippedHatId: "hat_apprentice",
      equippedRobeId: "robe_apprentice",
      equippedWandId: "wand_ember",
      equippedPetId: "pet_imp",
      skinToneIndex: 1,
      hairStyleIndex: 0,
      hairColorIndex: 1,
      hatStyleIndex: 0,
      robeTrimColorIndex: 0,
    };
  }

  // Host (uid 0) creates Castle 4v4 PvP battle (Team 0 = 1/4, Team 1 = 0/4)
  await assertSucceeds(
    dbs[0].collection("duel_battles").doc("pvp_battle_1").set({
      hostId: uids[0],
      mode: "pvp",
      zoneName: "Grand Estate Arena",
      enemyId: "lost_soul",
      enemyName: "Castle 4v4 Arena",
      enemySchool: "BALANCE",
      enemyIsBoss: false,
      enemyHp: 100,
      enemyMaxHp: 100,
      enemyRegularPips: 0,
      enemyPowerPips: 0,
      enemyEffects: { blades: [], traps: [], shields: [], weaknesses: [], overTimes: [] },
      enemies: [],
      round: 1,
      status: "active",
      joinable: true,
      maxPlayers: 8,
      winningTeam: -1,
      participantIds: [uids[0]],
      players: { [uids[0]]: pvpSlot(uids[0], 0, 0) },
      pendingActions: {},
      combatLog: ["Duelist1 opened the Castle 4v4 PvP Circle!"],
      lastRoundSeq: 0,
      lastRoundEvents: [],
      claimedByIds: [],
      xpReward: 0,
      goldReward: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Joiners 1..7 alternate sides (1->Team1, 2->Team0, 3->Team1, ..., 7->Team1; 8th closes joinable) and each resets roundStartedAt
  const currentIds = [uids[0]];
  for (let i = 1; i < 8; i++) {
    currentIds.push(uids[i]);
    const teamIdx = i % 2; // 0, 1, 0, 1, 0, 1, 0, 1 (4 per side)
    const joinTs = new Date(Date.now() - (1500 - i * 100));
    await assertSucceeds(
      dbs[i].collection("duel_battles").doc("pvp_battle_1").update({
        participantIds: [...currentIds],
        [`players.${uids[i]}`]: pvpSlot(uids[i], i, teamIdx),
        joinable: currentIds.length < 8,
        combatLog: [`Duelist${i + 1} joined Team ${teamIdx === 0 ? "Alpha" : "Omega"}!`],
        roundStartedAt: joinTs,
        updatedAt: joinTs,
      })
    );
  }

  // 9th player MUST FAIL to join an 8-player 4v4 PvP duel
  await assertFails(
    dbs[8].collection("duel_battles").doc("pvp_battle_1").update({
      participantIds: [...currentIds, uids[8]],
      [`players.${uids[8]}`]: pvpSlot(uids[8], 7, 0),
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Host resolves PvP victory for Team 0 (Team Alpha) with per-player playerRewards
  await assertSucceeds(
    dbs[0].collection("duel_battles").doc("pvp_battle_1").update({
      status: "victory",
      winningTeam: 0,
      joinable: false,
      round: 2,
      pendingActions: {},
      lastRoundSeq: 1,
      lastRoundEvents: [{ fromPlayer: true, casterUid: uids[0], casterSlot: 0, targetSlot: 1, casterName: "Duelist1", spellName: "Fire Cat", amount: 800 }],
      xpReward: 140,
      goldReward: 120,
      playerRewards: {
        [uids[0]]: { xpReward: 140, goldReward: 120, gearDropId: "hat_archmage" },
        [uids[2]]: { xpReward: 140, goldReward: 120, furnitureDropId: "furn_crystal_orb" },
      },
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Participant from Team 1 can mark claimedByIds cleanly too
  await assertSucceeds(
    dbs[1].collection("duel_battles").doc("pvp_battle_1").update({
      claimedByIds: [uids[1]],
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("PublicWizard (/public_wizards): 3D world presence coordinates, gear visuals & out-of-bounds guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("public_wizards").doc(ALICE_UID).set({
      userId: ALICE_UID,
      wizardName: "Vespera",
      school: "FIRE",
      level: 5,
      wins: 3,
      statusText: "Exploring Starfall Plaza",
      currentZone: "Starfall Plaza",
      lookingForSocial: true,
      featuredTcCount: 2,
      posX: 4.5,
      posZ: -2.25,
      posYaw: 90.0,
      walkSpeed: 1.0,
      equippedHatId: "hat_emberforge",
      equippedRobeId: "robe_sunfire",
      equippedWandId: "wand_skyiron",
      equippedPetId: "pet_phoenix",
      skinToneIndex: 2,
      hairStyleIndex: 1,
      hairColorIndex: 3,
      hatStyleIndex: 1,
      robeTrimColorIndex: 2,
      estateOwnerId: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Live movement presence update succeeds
  await assertSucceeds(
    aliceDb.collection("public_wizards").doc(ALICE_UID).update({
      posX: -6.2,
      posZ: 8.4,
      posYaw: -145.0,
      walkSpeed: 0.0,
      currentZone: "Emberforge Bastion",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Out-of-bounds coordinates fail validation
  await assertFails(
    aliceDb.collection("public_wizards").doc(ALICE_UID).update({
      posX: 999.0,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Wizard customization, monotonic discoveredGearIds, transmog, dyes, petNames & public sync", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_custom").set({
      userId: ALICE_UID,
      wizardName: "Aldric",
      school: "STORM",
      level: 4,
      xp: 120,
      gold: 800,
      maxHp: 560,
      currentHp: 560,
      maxMana: 70,
      currentMana: 70,
      powerPipChance: 18,
      accuracyBonus: 6,
      wins: 3,
      equippedHatId: "hat_apprentice",
      equippedRobeId: "robe_apprentice",
      equippedWandId: "wand_ember",
      equippedPetId: "pet_imp",
      learnedSpellIds: ["thunder_snake"],
      deckSpellIds: ["thunder_snake"],
      treasureCards: [],
      completedQuestIds: [],
      ownedGearIds: ["hat_apprentice", "hat_archmage"],
      discoveredGearIds: ["hat_apprentice", "hat_archmage"],
      skinToneIndex: 1,
      hairStyleIndex: 0,
      hairColorIndex: 1,
      hatStyleIndex: 0,
      robeTrimColorIndex: 0,
      hatColorIndex: -1,
      robeColorIndex: -1,
      wandColorIndex: -1,
      petColorIndex: -1,
      isFemale: false,
      petNames: {},
      createdAt: now,
      updatedAt: now,
    })
  );

  // Anytime rename, transmog stitch (to sold hat_archmage), gear/pet dye, and pet naming succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_custom").update({
      wizardName: "Seraphina",
      isFemale: true,
      ownedGearIds: ["hat_apprentice"],
      discoveredGearIds: ["hat_apprentice", "hat_archmage", "robe_sunfire"],
      cosmeticHatId: "hat_archmage",
      cosmeticRobeId: "robe_sunfire",
      hatColorIndex: 3,
      robeColorIndex: 4,
      wandColorIndex: 1,
      petColorIndex: 9,
      petNames: { pet_imp: "Cinderpaw" },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shrinking/removing from discoveredGearIds MUST FAIL
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_custom").update({
      discoveredGearIds: ["hat_apprentice"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-range dye index MUST FAIL
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_custom").update({
      petColorIndex: 99,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Public presence accepts transmog, dye indices, and equippedPetName
  await assertSucceeds(
    aliceDb.collection("public_wizards").doc(ALICE_UID).set({
      userId: ALICE_UID,
      wizardName: "Seraphina",
      school: "STORM",
      level: 4,
      wins: 3,
      statusText: "Exploring Starfall Plaza",
      currentZone: "Starfall Plaza",
      lookingForSocial: true,
      featuredTcCount: 0,
      cosmeticHatId: "hat_archmage",
      hatColorIndex: 3,
      petColorIndex: 9,
      equippedPetName: "Cinderpaw",
      isFemale: true,
      createdAt: now,
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Multiplayer duel (/duel_battles): participant can submit and cancel own pendingAction, cannot delete others", async () => {
  const path = require("node:path");
  const firebaseCompat = require(
    require.resolve("firebase/compat/app", {
      paths: [path.dirname(require.resolve("@firebase/rules-unit-testing"))],
    })
  ).default;
  require(
    require.resolve("firebase/compat/firestore", {
      paths: [path.dirname(require.resolve("@firebase/rules-unit-testing"))],
    })
  );
  const FieldValue = firebaseCompat.firestore.FieldValue;
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("duel_battles").doc("cancel_test_battle").set({
      hostId: ALICE_UID,
      mode: "coop_pve",
      zoneName: "Starfall Plaza",
      enemyId: "lost_soul",
      enemyName: "Lost Soul",
      enemySchool: "DEATH",
      enemyIsBoss: false,
      enemyHp: 220,
      enemyMaxHp: 220,
      enemyRegularPips: 1,
      enemyPowerPips: 0,
      enemyEffects: { blades: [], traps: [], shields: [], weaknesses: [], overTimes: [] },
      enemies: [{ slotIndex: 0, enemyId: "lost_soul", name: "Lost Soul", school: "DEATH", isBoss: false, hp: 220, maxHp: 220, regularPips: 1, powerPips: 0 }],
      round: 1,
      status: "active",
      joinable: true,
      maxPlayers: 4,
      participantIds: [ALICE_UID],
      players: {
        [ALICE_UID]: { userId: ALICE_UID, wizardName: "Vespera", school: "FIRE", level: 2, hp: 440, maxHp: 440, regularPips: 1, powerPips: 0, slotIndex: 0, teamIndex: 0 },
      },
      pendingActions: {},
      combatLog: ["Battle opened."],
      lastRoundSeq: 0,
      lastRoundEvents: [],
      claimedByIds: [],
      xpReward: 0,
      goldReward: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob joins
  await assertSucceeds(
    bobDb.collection("duel_battles").doc("cancel_test_battle").update({
      participantIds: [ALICE_UID, BOB_UID],
      [`players.${BOB_UID}`]: { userId: BOB_UID, wizardName: "FrostBob", school: "ICE", level: 2, hp: 500, maxHp: 500, regularPips: 1, powerPips: 0, slotIndex: 1, teamIndex: 0 },
      joinable: true,
      combatLog: ["FrostBob joined."],
      roundStartedAt: new Date(Date.now() - 1500),
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Alice submits pending action
  await assertSucceeds(
    aliceDb.collection("duel_battles").doc("cancel_test_battle").update({
      [`pendingActions.${ALICE_UID}`]: { round: 1, type: "cast", spellId: "fire_cat", targetEnemyIndex: 0 },
      updatedAt: new Date(Date.now() - 1200),
    })
  );

  // Bob CANNOT cancel Alice's pending action
  await assertFails(
    bobDb.collection("duel_battles").doc("cancel_test_battle").update({
      [`pendingActions.${ALICE_UID}`]: FieldValue.delete(),
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Alice CAN cancel her own pending action while waiting for Bob
  await assertSucceeds(
    aliceDb.collection("duel_battles").doc("cancel_test_battle").update({
      [`pendingActions.${ALICE_UID}`]: FieldValue.delete(),
      updatedAt: new Date(Date.now() - 600),
    })
  );
});

test("WizardRepository mirrored writes: selectActiveWizard batch, updatePublicPresence, and markTutorialCompleted succeed", async () => {
  const path = require("node:path");
  const firebaseCompat = require(
    require.resolve("firebase/compat/app", {
      paths: [path.dirname(require.resolve("@firebase/rules-unit-testing"))],
    })
  ).default;
  require(
    require.resolve("firebase/compat/firestore", {
      paths: [path.dirname(require.resolve("@firebase/rules-unit-testing"))],
    })
  );
  const FieldValue = firebaseCompat.firestore.FieldValue;
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const settingsRef = aliceDb.collection("users").doc(ALICE_UID).collection("account").doc("settings");
  const pubRef = aliceDb.collection("public_wizards").doc(ALICE_UID);

  // 1. Seed initial account/settings and public_wizards via create
  await assertSucceeds(
    settingsRef.set({
      userId: ALICE_UID,
      requiresDeletionCode: false,
      deletionCodeHash: "",
      activeWizardId: "slot_1",
      tutorialCompleted: false,
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    })
  );

  await assertSucceeds(
    pubRef.set({
      userId: ALICE_UID,
      wizardName: "Seraphina",
      school: "STORM",
      level: 4,
      wins: 3,
      statusText: "Exploring Starfall Plaza",
      currentZone: "Starfall Plaza",
      lookingForSocial: true,
      featuredTcCount: 2,
      posX: 0.0,
      posZ: 3.8,
      posYaw: 180.0,
      walkSpeed: 0.0,
      equippedHatId: "hat_apprentice",
      equippedRobeId: "robe_apprentice",
      equippedWandId: "wand_ember",
      equippedPetId: "pet_imp",
      cosmeticHatId: "",
      cosmeticRobeId: "",
      cosmeticWandId: "",
      skinToneIndex: 0,
      hairStyleIndex: 1,
      hairColorIndex: 2,
      hatStyleIndex: 0,
      robeTrimColorIndex: 1,
      hatColorIndex: -1,
      robeColorIndex: -1,
      wandColorIndex: -1,
      petColorIndex: -1,
      equippedPetName: "Fire Imp",
      isFemale: true,
      estateOwnerId: "",
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    })
  );

  // 2. Mirror WizardRepository.selectActiveWizard batch (settings update + public_wizards visual update)
  const batch = aliceDb.batch();
  batch.update(settingsRef, {
    activeWizardId: "slot_2",
    updatedAt: FieldValue.serverTimestamp(),
  });
  batch.update(pubRef, {
    wizardName: "Vespera",
    school: "FIRE",
    level: 6,
    wins: 5,
    statusText: "Exploring Starfall Plaza",
    featuredTcCount: 3,
    lookingForSocial: true,
    equippedHatId: "hat_archmage",
    equippedRobeId: "robe_phoenix",
    equippedWandId: "wand_ember",
    equippedPetId: "pet_dragon",
    cosmeticHatId: "hat_apprentice",
    cosmeticRobeId: "",
    cosmeticWandId: "wand_star",
    skinToneIndex: 1,
    hairStyleIndex: 2,
    hairColorIndex: 3,
    hatStyleIndex: 1,
    robeTrimColorIndex: 2,
    hatColorIndex: 4,
    robeColorIndex: 5,
    wandColorIndex: -1,
    petColorIndex: 7,
    equippedPetName: "Emberwing",
    isFemale: true,
    updatedAt: FieldValue.serverTimestamp(),
  });
  await assertSucceeds(batch.commit());

  // 3. Mirror WizardRepository.updatePublicPresence full 31-key payload
  await assertSucceeds(
    pubRef.update({
      wizardName: "Vespera",
      school: "FIRE",
      level: 6,
      wins: 5,
      statusText: "Exploring Wizard Commons",
      currentZone: "Wizard Commons",
      lookingForSocial: true,
      featuredTcCount: 3,
      estateOwnerId: "",
      posX: 4.5,
      posZ: -2.25,
      posYaw: 90.0,
      walkSpeed: 1.0,
      equippedHatId: "hat_archmage",
      equippedRobeId: "robe_phoenix",
      equippedWandId: "wand_ember",
      equippedPetId: "pet_dragon",
      cosmeticHatId: "hat_apprentice",
      cosmeticRobeId: "",
      cosmeticWandId: "wand_star",
      skinToneIndex: 1,
      hairStyleIndex: 2,
      hairColorIndex: 3,
      hatStyleIndex: 1,
      robeTrimColorIndex: 2,
      hatColorIndex: 4,
      robeColorIndex: 5,
      wandColorIndex: -1,
      petColorIndex: 7,
      equippedPetName: "Emberwing",
      isFemale: true,
      updatedAt: FieldValue.serverTimestamp(),
    })
  );

  // 4. Mirror WizardRepository.markTutorialCompleted
  await assertSucceeds(
    settingsRef.update({
      tutorialCompleted: true,
      updatedAt: FieldValue.serverTimestamp(),
    })
  );
});
