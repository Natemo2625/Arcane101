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

  // Update pin, castle, and placed furniture
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wizards").doc("slot_1").update({
      equippedPinId: "pin_mastery_storm",
      equippedCastleId: "castle_wyrmspire_citadel",
      ownedCastleIds: ["castle_dorm", "castle_wyrmspire_citadel"],
      ownedFurnitureIds: ["furn_rug", "furn_orrery"],
      placedFurnitureIds: ["furn_rug", "furn_orrery"],
      updatedAt: new Date(Date.now() - 400),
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
