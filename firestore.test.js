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

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Aria Chen",
    xp: 120,
    level: 2,
    streakDays: 3,
    weeklyXpGoal: 500,
    weeklyXpEarned: 120,
    focusTrack: "Full-Stack AI",
    skyMood: "CURIOUS",
    preferredLanguage: "en",
    unlockedAchievements: ["first_spark"],
    dailyActivityXp: [20, 40, 60, 0, 0, 0, 0],
    completedNodeIds: ["py_basics"],
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("goals").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("missions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("challenges").get());
});

test("Owner can create and partially update StudentProfile; rejects ghost fields & future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Partial progression update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 220,
      level: 3,
      weeklyXpEarned: 220,
      skyMood: "CELEBRATING",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field (Shadow Update Test)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 300,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 300,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice's profile or subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_1").set({
      userId: ALICE_UID,
      title: "Master Kotlin Coroutines",
      track: "Android Systems",
      targetDays: 14,
      completedSteps: 1,
      totalSteps: 5,
      status: "ACTIVE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ xp: 9999, updatedAt: ts }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("goals").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_1").update({
      completedSteps: 5,
      updatedAt: ts,
    })
  );
});

test("Goals, Missions, Projects, and ChallengeAttempts enforce schema and terminal state locking", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);
  const later = new Date(Date.now() - 1000);

  // Goal lifecycle & terminal lock
  const goalRef = aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_ai");
  await assertSucceeds(
    goalRef.set({
      userId: ALICE_UID,
      title: "Build Gemini Agent",
      track: "AI Engineering",
      targetDays: 21,
      completedSteps: 2,
      totalSteps: 3,
      aiRoadmapSummary: "Focus on structured outputs and streaming.",
      status: "ACTIVE",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    goalRef.update({ completedSteps: 3, status: "COMPLETED", updatedAt: later })
  );
  // Once COMPLETED, further updates are blocked
  await assertFails(
    goalRef.update({ completedSteps: 2, status: "ACTIVE", updatedAt: new Date(Date.now() - 500) })
  );

  // Mission lifecycle & terminal lock
  const missionRef = aliceDb.collection("users").doc(ALICE_UID).collection("missions").doc("m_1");
  await assertSucceeds(
    missionRef.set({
      userId: ALICE_UID,
      title: "Solve Graph BFS Challenge",
      description: "Implement breadth-first traversal in Kotlin.",
      category: "CODING",
      xpReward: 150,
      progress: 0,
      target: 1,
      missionCompleted: false,
      dateKey: "2026-12-16",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    missionRef.update({ progress: 1, missionCompleted: true, updatedAt: later })
  );
  await assertFails(
    missionRef.update({ progress: 0, missionCompleted: false, updatedAt: new Date(Date.now() - 500) })
  );

  // Project Showcase
  const projRef = aliceDb.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1");
  await assertSucceeds(
    projRef.set({
      userId: ALICE_UID,
      title: "Neural Study Planner",
      summary: "Adaptive study cadence engine built with Kotlin and Compose.",
      techStack: ["Kotlin", "Compose", "Firebase"],
      worldId: "world_ai",
      featured: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("projects").get());

  // Challenge Attempt (reject @DocumentId 'id' leakage)
  const chalRef = aliceDb.collection("users").doc(ALICE_UID).collection("challenges").doc("c_1");
  await assertFails(
    chalRef.set({
      id: "c_1",
      userId: ALICE_UID,
      challengeId: "algo_two_sum",
      worldId: "world_algo",
      submittedCode: "fun solve() = true",
      passed: true,
      score: 95,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    chalRef.set({
      userId: ALICE_UID,
      challengeId: "algo_two_sum",
      worldId: "world_algo",
      submittedCode: "fun solve() = true",
      passed: true,
      score: 95,
      aiReview: "Clean O(n) hash map lookup!",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
