const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_hunter_01";
const BOB_UID = "bob_hunter_02";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write profiles or workouts", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).collection("workoutLogs").get()
  );
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Rogue",
      xp: 0,
      level: 1,
      rank: "E",
      onboardingDone: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and update UserProfile; cross-user access denied", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Arise",
      xp: 0,
      level: 1,
      rank: "E",
      onboardingDone: false,
      dailyCaloriesTarget: 2200,
      dailyProteinG: 140,
      dailyCarbsG: 250,
      dailyFatG: 70,
      dailyWaterMl: 3000,
      restTimerSeconds: 60,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      xp: 250,
      level: 2,
      onboardingDone: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user read and write
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).update({
      xp: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Subcollections allow owner CRUD and reject cross-user and tampered payloads", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("workoutLogs").doc("w_001").set({
      userId: ALICE_UID,
      dateKey: "2026-12-23",
      programDayTitle: "Day 1: Chest + Shoulders",
      categorySummary: "Chest, Shoulders",
      durationSeconds: 1800,
      totalSets: 15,
      totalReps: 180,
      caloriesBurned: 240,
      xpEarned: 320,
      chestReps: 100,
      shouldersReps: 80,
      backReps: 0,
      armsReps: 0,
      absReps: 0,
      legsReps: 0,
      exerciseSummary: "Push-Ups 3x15",
      createdAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("xpLedger").doc("x_bad").set({
      userId: ALICE_UID,
      dateKey: "2026-12-23",
      source: "Hack",
      amount: 100,
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Reject cross-user list
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("workoutLogs").get()
  );

  // Owner list succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("workoutLogs").get()
  );

  // Water log upsert and update
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("waterLogs").doc("2026-12-23").set({
      userId: ALICE_UID,
      dateKey: "2026-12-23",
      totalMl: 500,
      glasses: 2,
      targetMl: 3000,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("waterLogs").doc("2026-12-23").update({
      totalMl: 1000,
      glasses: 4,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
