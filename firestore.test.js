const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_axen_01";
const BOB_UID = "bob_axen_02";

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

test("Unauthenticated users cannot read or write any AXEN collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("templates").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sessions").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anon",
      experienceLevel: "BEGINNER",
      trainingGoal: "STRENGTH",
      preferredUnit: "KG",
      weeklyTargetDays: 3,
      darkThemeEnabled: true,
      onboardingDone: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("User profile: valid create/update succeeds; ghost fields, future timestamps, and cross-user access fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Budi Santoso",
      experienceLevel: "INTERMEDIATE",
      trainingGoal: "STRENGTH",
      preferredUnit: "KG",
      weeklyTargetDays: 4,
      bodyWeightKg: 74.5,
      heightCm: 175.0,
      darkThemeEnabled: true,
      onboardingDone: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserving createdAt succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredUnit: "LB",
      weeklyTargetDays: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field / privilege escalation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future User",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Immutable createdAt change fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Workout templates: owner CRUD & list succeed; cross-user and extra @DocumentId field fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("templates")
      .doc("tpl_upper_a")
      .set({
        userId: ALICE_UID,
        name: "Upper Body A",
        description: "Fokus dorong dan tarik horizontal",
        scheduledDays: ["SEN", "KAM"],
        exercises: [
          {
            exerciseId: "barbell_bench_press",
            exerciseName: "Barbell Bench Press",
            muscleGroup: "CHEST",
            equipment: "BARBELL",
            targetSets: 4,
            targetRepMin: 6,
            targetRepMax: 8,
            restSeconds: 120,
            notes: "",
          },
        ],
        createdAt: created,
        updatedAt: created,
      })
  );

  // Owner list succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("templates").get()
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("templates")
      .doc("tpl_upper_a")
      .update({
        name: "Upper Body Kekuatan",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Extra 'id' field (forbidden by @DocumentId convention) fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("templates")
      .doc("tpl_bad")
      .set({
        id: "tpl_bad",
        userId: ALICE_UID,
        name: "Bad Template",
        description: "",
        scheduledDays: [],
        exercises: [],
        createdAt: created,
        updatedAt: created,
      })
  );

  // Cross-user list & get fail
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("templates").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("templates")
      .doc("tpl_upper_a")
      .get()
  );
});

test("Workout sessions: active updates succeed, completion transitions cleanly, and COMPLETED sessions are locked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const sessionRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("sessions")
    .doc("sess_001");

  await assertSucceeds(
    sessionRef.set({
      userId: ALICE_UID,
      title: "Upper Body A",
      sourceTemplateId: "tpl_upper_a",
      status: "ACTIVE",
      durationSeconds: 0,
      totalVolumeKg: 0.0,
      completedSetsCount: 0,
      notes: "",
      exercises: [
        {
          exerciseId: "barbell_bench_press",
          exerciseName: "Barbell Bench Press",
          muscleGroup: "CHEST",
          equipment: "BARBELL",
          notes: "",
          sets: [
            { setNumber: 1, weightKg: 60.0, reps: 8, completed: false, note: "" },
          ],
        },
      ],
      startedAt: created,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Pause & log set update succeeds
  await assertSucceeds(
    sessionRef.update({
      status: "PAUSED",
      durationSeconds: 900,
      totalVolumeKg: 480.0,
      completedSetsCount: 1,
      updatedAt: new Date(Date.now() - 5000),
    })
  );

  // Complete session succeeds with finishedAt
  await assertSucceeds(
    sessionRef.update({
      status: "COMPLETED",
      durationSeconds: 2400,
      totalVolumeKg: 2400.0,
      completedSetsCount: 12,
      finishedAt: new Date(Date.now() - 2000),
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Terminal state lock: mutating COMPLETED session must fail
  await assertFails(
    sessionRef.update({
      totalVolumeKg: 9999.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner can still list and delete their own session
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").get()
  );
  await assertSucceeds(sessionRef.delete());
});

test("Personal records & custom exercises: owner write succeeds; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("personalRecords")
      .doc("barbell_bench_press")
      .set({
        userId: ALICE_UID,
        exerciseId: "barbell_bench_press",
        exerciseName: "Barbell Bench Press",
        heaviestWeightKg: 80.0,
        heaviestReps: 5,
        mostRepsWeightKg: 60.0,
        mostRepsCount: 12,
        estimatedOneRmKg: 93.3,
        sessionId: "sess_001",
        achievedAt: ts,
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customExercises")
      .doc("custom_landmine_press")
      .set({
        userId: ALICE_UID,
        name: "Landmine Press",
        aliases: ["Angled Press"],
        primaryMuscle: "SHOULDERS",
        equipment: "BARBELL",
        movementPattern: "PUSH",
        description: "Dorong barbel satu tangan ke atas secara diagonal.",
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("personalRecords")
      .doc("barbell_bench_press")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customExercises")
      .get()
  );
});
