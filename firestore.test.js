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
    aliceDb.collection("public_wizards").doc(ALICE_UID).set(validPublicWizard(ALICE_UID))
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

test("TradeSession (/trades): two-player offer, mutual lock/completion succeed; premature completion & non-participant fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("trades").doc("trade_1").set({
      initiatorId: ALICE_UID,
      initiatorName: "Vespera",
      initiatorSchool: "FIRE",
      partnerId: BOB_UID,
      partnerName: "Frostweaver",
      partnerSchool: "ICE",
      participantIds: [ALICE_UID, BOB_UID],
      initiatorCards: ["tc_meteor"],
      partnerCards: [],
      initiatorGold: 100,
      partnerGold: 0,
      initiatorAccepted: false,
      partnerAccepted: false,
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
      updatedAt: new Date(Date.now() - 400),
    })
  );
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
      partnerId: BOB_UID,
      partnerName: "Frostweaver",
      partnerSchool: "ICE",
      participantIds: [ALICE_UID, BOB_UID],
      initiatorCards: ["tc_meteor"],
      partnerCards: [],
      initiatorGold: 50,
      partnerGold: 0,
      initiatorAccepted: false,
      partnerAccepted: false,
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

  // Legitimate battle win & level-up succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1")
      .update({ level: 4, xp: 500, gold: 1200, wins: 5, updatedAt: now })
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



