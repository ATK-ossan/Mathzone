const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(userId, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId,
    displayName: "Minh Quân",
    gradeLevel: 12,
    avatarKey: "sigma",
    lp: 0,
    peakLp: 0,
    tier: "BRONZE",
    wins: 0,
    losses: 0,
    totalAnswered: 0,
    totalCorrect: 0,
    currentStreak: 0,
    bestStreak: 0,
    showOnBoard: true,
    lastTopic: "ALL",
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validLeaderboardPayload(userId, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId,
    displayName: "Minh Quân",
    gradeLevel: 12,
    avatarKey: "sigma",
    lp: 320,
    tier: "SILVER",
    wins: 4,
    bestStreak: 3,
    showOnBoard: true,
    updatedAt: past,
    ...overrides,
  };
}

function validMatchPayload(overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    mode: "RANKED",
    topic: "HAM_SO",
    gradeFilter: 12,
    totalQuestions: 8,
    correctCount: 7,
    bestCombo: 5,
    lpDelta: 38,
    lpAfter: 358,
    durationSeconds: 145,
    victory: true,
    createdAt: past,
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

test("Unauthenticated users cannot read or write profiles, leaderboard, or matches", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("profiles").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("leaderboard").where("showOnBoard", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("matches").get());
});

test("Owner can create and partially update own profile while blocking invalid values", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("profiles").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));

  // Partial update mirroring MathRepository.recordMatchResult
  await assertSucceeds(
    profileRef.update({
      lp: 38,
      peakLp: 38,
      tier: "BRONZE",
      wins: 1,
      losses: 0,
      totalAnswered: 8,
      totalCorrect: 7,
      currentStreak: 1,
      bestStreak: 1,
      lastTopic: "HAM_SO",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject peakLp < lp
  await assertFails(
    profileRef.update({
      lp: 500,
      peakLp: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    profileRef.update({
      displayName: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject listing profiles collection
  await assertFails(aliceDb.collection("profiles").get());

  // Cross-user isolation
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("profiles").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("profiles").doc(ALICE_UID).update({ lp: 9999 }));
});

test("Leaderboard enforces opted-in list filter and owner-only writes", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("leaderboard").doc(ALICE_UID).set(validLeaderboardPayload(ALICE_UID, { showOnBoard: true }));
    await db.collection("leaderboard").doc(BOB_UID).set(validLeaderboardPayload(BOB_UID, { showOnBoard: false }));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Filtered query succeeds (matches Kotlin query)
  await assertSucceeds(
    aliceDb.collection("leaderboard").where("showOnBoard", "==", true).limit(100).get()
  );

  // Unfiltered list fails
  await assertFails(aliceDb.collection("leaderboard").get());

  // Alice cannot get Bob's hidden entry, but Bob can get his own
  await assertFails(aliceDb.collection("leaderboard").doc(BOB_UID).get());
  await assertSucceeds(bobDb.collection("leaderboard").doc(BOB_UID).get());

  // Alice cannot overwrite Bob's entry
  await assertFails(
    aliceDb.collection("leaderboard").doc(BOB_UID).update({
      lp: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can update her own entry
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      lp: 410,
      tier: "SILVER",
      wins: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Match history subcollection is owner-only and immutable", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const matchRef = aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_001");

  await assertSucceeds(matchRef.set(validMatchPayload()));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("matches").get());

  // Immutable: cannot update match record
  await assertFails(matchRef.update({ correctCount: 8 }));

  // Cross-user cannot read or create under Alice
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("matches").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_002").set(validMatchPayload())
  );

  // Invalid bounds rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("match_bad").set(
      validMatchPayload({ correctCount: 10, totalQuestions: 8 })
    )
  );
});
