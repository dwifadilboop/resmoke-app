const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DATABASE_ID = "ai-studio-android-hirupnap-d25bbfd1-76c7-4e39-853a-d0dd2bba3262";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user cannot read or write profiles, logs, posts, or reviews", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("community_posts").get());
  await assertFails(unauthDb.collection("app_reviews").get());
  await assertFails(
    unauthDb.collection("community_posts").doc("post_1").set({
      authorUid: ALICE_UID,
      authorAlias: "Anon",
      authorAvatarId: "leaf",
      authorAvatarColorId: "mint",
      daysSmokeFree: 1,
      moneySavedIdr: 25000,
      missionsCount: 1,
      badgeLabel: "Awal Baru",
      progressMessage: "Hari pertama!",
      supportCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile isolation and auto-save custom alias/avatar work for owner only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DATABASE_ID);
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      anonymousAlias: "EmbunPagi",
      avatarIconId: "leaf",
      avatarColorId: "mint",
      dailyCigaretteBaseline: 12,
      dailySpendBaselineIdr: 30000,
      quitStartEpochMs: Date.now() - 86400000,
      totalMissionsCompleted: 0,
      currentStreakDays: 1,
      earnedBadgeIds: [],
      onboardingCompleted: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner updates alias, avatar, and mascot customization
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      anonymousAlias: "LangitBiru99",
      avatarIconId: "wave",
      avatarColorId: "sky",
      mascotColorId: "sky",
      mascotAccessoryId: "cap",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / PII field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      email: "alice@example.com",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      anonymousAlias: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Craving logs and mission progress are strictly user-scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DATABASE_ID);
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("craving_logs").doc("log_1").set({
      userId: ALICE_UID,
      urgeFrequency: 4,
      intensity: "SEDANG",
      resistedCount: 4,
      estimatedSpendIdr: 0,
      estimatedSavedIdr: 30000,
      triggerNote: "Setelah makan siang",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("craving_logs").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mission_progress").doc("light_stretch").set({
      userId: ALICE_UID,
      missionId: "light_stretch",
      difficultyTier: "LIGHT",
      completedCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("craving_logs").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("mission_progress").get()
  );
});

test("Community posts, typed supportive comments, anti-SARA guard, and app reviews", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DATABASE_ID);
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("community_posts").doc("post_1").set({
      authorUid: ALICE_UID,
      authorAlias: "EmbunPagi",
      authorAvatarId: "leaf",
      authorAvatarColorId: "mint",
      daysSmokeFree: 7,
      moneySavedIdr: 210000,
      missionsCount: 5,
      badgeLabel: "Pejuang 7 Hari",
      progressMessage: "Akhirnya tembus seminggu tanpa vape dan rutin joging!",
      supportCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can read and increment supportCount by 1
  await assertSucceeds(bobDb.collection("community_posts").get());
  await assertSucceeds(
    bobDb.collection("community_posts").doc("post_1").update({
      supportCount: 1,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Bob cannot arbitrarily set supportCount to 999 or edit Alice's message
  await assertFails(
    bobDb.collection("community_posts").doc("post_1").update({
      supportCount: 999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("community_posts").doc("post_1").update({
      progressMessage: "Edited by Bob",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can write a supportive typed comment
  await assertSucceeds(
    bobDb.collection("community_posts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorUid: BOB_UID,
      authorAlias: "OmbakTenang",
      authorAvatarId: "wave",
      authorAvatarColorId: "sky",
      commentText: "Keren banget! Terus lanjutkan progresnya ya!",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Insulting/SARA and 'bohong' comments are rejected
  await assertFails(
    bobDb.collection("community_posts").doc("post_1").collection("comments").doc("c_bad").set({
      postId: "post_1",
      authorUid: BOB_UID,
      authorAlias: "OmbakTenang",
      authorAvatarId: "wave",
      authorAvatarColorId: "sky",
      commentText: "Dasar bodoh pecundang kamu",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("community_posts").doc("post_1").collection("comments").doc("c_bohong").set({
      postId: "post_1",
      authorUid: BOB_UID,
      authorAlias: "OmbakTenang",
      authorAvatarId: "wave",
      authorAvatarColorId: "sky",
      commentText: "Ah bohong banget progresnya",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // App review creation & reading
  await assertSucceeds(
    bobDb.collection("app_reviews").doc("rev_1").set({
      authorUid: BOB_UID,
      authorAlias: "OmbakTenang",
      authorAvatarId: "wave",
      authorAvatarColorId: "sky",
      rating: 5,
      suggestionText: "Latihan napas daruratnya sangat membantu saat ingin ngevape!",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("app_reviews").get());
});
