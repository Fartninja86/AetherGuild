const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_hero_123";
const BOB_UID = "bob_rival_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validHeroPayload(uid, now) {
  return {
    userId: uid,
    heroName: "Aldric",
    heroClass: "AETHERBLADE",
    level: 1,
    xp: 0,
    ap: 15,
    sphereLevels: 2,
    gold: 120,
    powerSpheres: 3,
    manaSpheres: 2,
    abilitySpheres: 1,
    keySpheres: 1,
    activeNodeId: "ab_start",
    unlockedNodeIds: ["ab_start"],
    townTier: 1,
    townDayPhase: "MORNING",
    dungeonsCleared: 0,
    arenaRating: 1000,
    arenaWins: 0,
    activeCreatureId: "",
    blacksmithXp: 0,
    alchemyXp: 0,
    runeXp: 0,
    tamingXp: 0,
    potionsCount: 2,
    weaponTier: 1,
    charmTier: 1,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user: cannot read or write hero profile or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validHeroPayload(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("villagers").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("creatures").get());
});

test("Authenticated hero: create, partial update, and reject ghost/immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validHeroPayload(ALICE_UID, created))
  );

  // Partial update of sphere grid & progression
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      sphereLevels: 1,
      powerSpheres: 2,
      activeNodeId: "ab_str_1",
      unlockedNodeIds: ["ab_start", "ab_str_1"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid heroClass enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      heroClass: "GOD_MODE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      gold: 500,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Alice cannot read or modify Bob's hero, villagers, or creatures", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(validHeroPayload(BOB_UID, now));
    await db.collection("users").doc(BOB_UID).collection("villagers").doc("bram").set({
      userId: BOB_UID,
      villagerName: "Master Bram",
      role: "Master Blacksmith",
      affinity: 30,
      lastChoiceSummary: "Helped stoke the forge.",
      memoryNotes: ["Helped stoke the forge."],
      lastDialogue: "Good iron takes patience.",
      createdAt: now,
      updatedAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ gold: 99999, updatedAt: now }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("villagers").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("creatures").get());
});

test("Authenticated owner: villagers, creatures, and journal subcollections CRUD & queries succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("villagers").doc("bram").set({
      userId: ALICE_UID,
      villagerName: "Master Bram",
      role: "Master Blacksmith",
      affinity: 20,
      lastChoiceSummary: "Met at the Iron Hearth.",
      memoryNotes: ["Met at the Iron Hearth."],
      lastDialogue: "Welcome to Oakhaven!",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("villagers").doc("bram").update({
      affinity: 35,
      lastChoiceSummary: "Watched his tempering technique.",
      memoryNotes: ["Met at the Iron Hearth.", "Watched his tempering technique."],
      lastDialogue: "Sharp eye! That fold makes all the difference.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("creatures").doc("creature_1").set({
      userId: ALICE_UID,
      speciesId: "ember_lynx",
      customName: "Pyra",
      epithet: "Sparksong Stalker",
      element: "EMBER",
      lore: "Born from lantern embers beneath Oakhaven's smithy.",
      personality: "Playful yet fierce",
      level: 1,
      bond: 25,
      baseAtk: 18,
      baseDef: 12,
      baseSpd: 20,
      abilityName: "Cinder Pounce",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("journal").doc("log_1").set({
      userId: ALICE_UID,
      category: "DUNGEON",
      title: "Entered Shifting Sanctum Floor 1",
      narration: "Cyan runes hummed beneath your boots as the stone arch sealed.",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Subcollection list queries
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("villagers").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("creatures").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("journal").get());
});

test("Uncapped levels (> 99) and 70-tier equipment quality bounds validate cleanly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validHeroPayload(ALICE_UID, created))
  );

  // Hero level beyond 99 and equipment tiers across qualities (up to 70) succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      level: 175,
      xp: 2500000,
      sphereLevels: 1200,
      weaponTier: 70,
      charmTier: 41,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Out-of-bounds level (< 1) and equipment tiers (< 1 or > 70) fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      level: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      weaponTier: 71,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      charmTier: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Uncapped creature level and scaled stats succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("creatures").doc("creature_uncapped").set({
      userId: ALICE_UID,
      speciesId: "ember_lynx",
      customName: "Solaris",
      epithet: "Celestial Flame",
      element: "EMBER",
      lore: "Ascended beyond mortal bounds.",
      personality: "Radiant and fearless",
      level: 240,
      bond: 100,
      baseAtk: 1450,
      baseDef: 1120,
      baseSpd: 1080,
      abilityName: "Supernova Fang",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("All 17 HeroClass values (including SPELLGUNNER) and up to 600 unlockedNodeIds succeed", async () => {
  const allClasses = [
    "AETHERBLADE", "SHADOW_ASSASSIN", "BERSERKER", "DRAGOON",
    "VERDANT_WARDEN", "SPELLGUNNER", "STARFALL_ARCHER", "AEGIS_PALADIN",
    "RUNESMITH", "IRON_BASTION", "CHRONOMANCER", "PYROMANCER",
    "FROSTWEAVER", "SPELLBLADE", "SOUL_REAVER", "BEAST_CALLER",
    "ALCHEMIST_TACTICIAN",
  ];
  const now = new Date(Date.now() - 5000);

  for (let i = 0; i < allClasses.length; i++) {
    const uid = `hero_class_${i}`;
    const db = testEnv.authenticatedContext(uid).firestore();
    const payload = validHeroPayload(uid, now);
    payload.heroClass = allClasses[i];
    payload.unlockedNodeIds = ["ab_start", "race_drakkin", "gender_male", "init_stage_r_1"];
    await assertSucceeds(db.collection("users").doc(uid).set(payload));
  }

  // Boundary: 600 tokens succeeds, 601 fails
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const boundaryPayload = validHeroPayload(ALICE_UID, now);
  boundaryPayload.heroClass = "SPELLGUNNER";
  boundaryPayload.unlockedNodeIds = Array.from({ length: 600 }, (_, i) => `tok_${i}`);
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(boundaryPayload));

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      unlockedNodeIds: Array.from({ length: 601 }, (_, i) => `tok_${i}`),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Legacy hero migration: owner can delete outdated doc with extra keys and recreate clean 29-key doc", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      ...validHeroPayload(ALICE_UID, now),
      level: 12,
      gold: 880,
      legacyGhostField: "outdated_v1",
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb.collection("users").doc(ALICE_UID);

  // Direct attempt to mutate or strip legacy extra key inside update() fails strict rules
  await assertFails(docRef.update({ legacyGhostField: "changed", updatedAt: now }));

  // Owner non-destructive migration (delete + create clean 29-key payload preserving progress) succeeds
  await assertSucceeds(docRef.delete());
  await assertSucceeds(docRef.set({
    ...validHeroPayload(ALICE_UID, now),
    level: 12,
    gold: 900,
  }));
});

test("HD textures: unauthenticated read/write denied; signed-in push, shared download, and tamper protection enforced", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const sha = "a".repeat(64);
  const textureId = "img_title_hero_vista_1798523166764";

  const manifestPayload = {
    textureId,
    displayName: "Title Hero Vista HD",
    category: "TITLE",
    mimeType: "image/jpeg",
    totalBytes: 245760,
    chunkCount: 2,
    chunkSizeBytes: 184320,
    sha256: sha,
    version: 1,
    uploadedByUid: ALICE_UID,
    createdAt: now,
    updatedAt: now,
  };

  const chunk0Payload = {
    textureId,
    index: 0,
    byteCount: 184320,
    base64Data: "AQIDBAUGBwg=",
    sha256: sha,
    uploadedByUid: ALICE_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Unauthenticated access denied on manifest list, get, create, and chunk reads/writes
  await assertFails(unauthDb.collection("hd_textures").get());
  await assertFails(unauthDb.collection("hd_textures").doc(textureId).get());
  await assertFails(unauthDb.collection("hd_textures").doc(textureId).set(manifestPayload));
  await assertFails(unauthDb.collection("hd_textures").doc(textureId).collection("chunks").get());
  await assertFails(unauthDb.collection("hd_textures").doc(textureId).collection("chunks").doc("chunk_000").set(chunk0Payload));

  // Alice can push manifest + chunks cleanly
  await assertSucceeds(aliceDb.collection("hd_textures").doc(textureId).set(manifestPayload));
  await assertSucceeds(aliceDb.collection("hd_textures").doc(textureId).collection("chunks").doc("chunk_000").set(chunk0Payload));

  // Bob (any signed-in user on capable hardware) can list & read manifest + ordered chunks to download
  await assertSucceeds(bobDb.collection("hd_textures").get());
  await assertSucceeds(bobDb.collection("hd_textures").doc(textureId).get());
  await assertSucceeds(
    bobDb.collection("hd_textures").doc(textureId).collection("chunks").orderBy("index").get()
  );

  // Bob cannot overwrite, corrupt, or delete Alice's uploaded texture manifest or chunks
  await assertFails(
    bobDb.collection("hd_textures").doc(textureId).update({
      version: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("hd_textures").doc(textureId).collection("chunks").doc("chunk_000").update({
      base64Data: "CORRUPT",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("hd_textures").doc(textureId).delete());

  // Schema bounds: oversized chunkSizeBytes, mismatched textureId, or future timestamp fail
  await assertFails(
    aliceDb.collection("hd_textures").doc("bad_tex").set({
      ...manifestPayload,
      textureId: "bad_tex",
      chunkSizeBytes: 512000,
    })
  );
  await assertFails(
    aliceDb.collection("hd_textures").doc(textureId).collection("chunks").doc("chunk_001").set({
      ...chunk0Payload,
      index: 1,
      textureId: "other_id",
    })
  );
  await assertFails(
    aliceDb.collection("hd_textures").doc(textureId).update({
      version: 2,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Audit logs: owner can write, list, and update AI diagnosis while unauthenticated & cross-user access are denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 3000);

  const validAudit = {
    userId: ALICE_UID,
    deviceLabel: "Pixel 9 Pro",
    graphicsApi: "Vulkan (Primary)",
    hdPackSyncedCount: 18,
    cacheUsedMb: 14.6,
    repairedCount: 1,
    warningCount: 0,
    summary: "All subsystems healthy; trimmed 1 orphaned temp file.",
    aiDiagnosis: "Storage and Vulkan pipeline operating nominally.",
    issuesSummary: "[REPAIRED] HD_TEXTURES: Removed stale .tmp artifact",
    createdAt: created,
    updatedAt: created,
  };

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("audit_logs").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("audit_1").set(validAudit));

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("audit_1").set(validAudit));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").orderBy("createdAt", "desc").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("audit_1").update({
      aiDiagnosis: "Updated Gemini triage: Verified SD cache + Vulkan.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("audit_logs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("audit_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("audit_2").set(validAudit));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("audit_1").delete());

  // Schema bounds check
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("audit_bad").set({
      ...validAudit,
      repairedCount: -1,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("audit_logs").doc("audit_1").update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
});


