const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_kokborok_1";
const BOB_UID = "bob_kokborok_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Alice Debbarma",
    xp: 0,
    hearts: 5,
    streakDays: 1,
    lastActiveDate: "2026-12-13",
    scriptMode: "ROMAN",
    baseLanguage: "EN",
    completedLessonIds: [],
    unlockedLessonIds: ["u1_l1"],
    wrongExerciseIds: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCustomUnit(uid, ts) {
  return {
    userId: uid,
    unitId: "unit_custom_1",
    unitTitle: "Nok (Home & Family)",
    lessonId: "uc1_l1",
    exercises: [
      {
        id: "ex_c1",
        type: "multiple_choice",
        kokborok_roman: "Nok",
        kokborok_bengali: "নক",
      },
    ],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validContribution(uid, ts) {
  return {
    authorUid: uid,
    authorName: "Alice Debbarma",
    visibility: "PUBLIC",
    kokborokRoman: "Khulumkha",
    kokborokBengali: "খুলুমখা",
    translationEn: "Hello / Respectful greeting",
    translationBn: "নমস্কার",
    translationHi: "नमस्ते",
    dialect: "Standard",
    toneNote: "Level conversational tone.",
    culturalNote: "Used when greeting elders and friends.",
    needsNativeReview: false,
    flagCount: 0,
    flaggedReason: "",
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb.collection("contributions").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(
    unauthDb.collection("contributions").doc("c_1").set(validContribution(ALICE_UID, ts))
  );
});

test("UserProfile: owner create, partial update, cross-user denial, and shadow-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, created))
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Valid partial progress update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 25,
      hearts: 4,
      scriptMode: "BENGALI",
      baseLanguage: "BN",
      completedLessonIds: ["u1_l1"],
      unlockedLessonIds: ["u1_l1", "u1_l2"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid hearts (> 5)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      hearts: 9,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 30,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("CustomUnits subcollection: owner create/list/delete and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customUnits")
      .doc("unit_custom_1")
      .set(validCustomUnit(ALICE_UID, ts))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customUnits").get()
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("customUnits").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customUnits")
      .doc("unit_custom_1")
      .delete()
  );
});

test("Contributions: PUBLIC list filter alignment, author edit, and community tone/spelling flag", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 8000);

  await assertSucceeds(
    aliceDb.collection("contributions").doc("contrib_1").set(validContribution(ALICE_UID, ts))
  );

  // Filtered query succeeds for any signed-in learner
  await assertSucceeds(
    bobDb.collection("contributions").where("visibility", "==", "PUBLIC").get()
  );

  // Unfiltered query fails
  await assertFails(bobDb.collection("contributions").get());

  // Non-author can flag spelling/tone correction via Action 2
  await assertSucceeds(
    bobDb.collection("contributions").doc("contrib_1").update({
      needsNativeReview: true,
      flagCount: 1,
      flaggedReason: "Check Debbarma high-tone spelling",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-author CANNOT overwrite phrase text or spoof authorUid
  await assertFails(
    bobDb.collection("contributions").doc("contrib_1").update({
      kokborokRoman: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Non-author cannot delete Alice's contribution
  await assertFails(bobDb.collection("contributions").doc("contrib_1").delete());

  // Author can edit and delete own contribution
  await assertSucceeds(
    aliceDb.collection("contributions").doc("contrib_1").update({
      toneNote: "Verified with native speaker.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(aliceDb.collection("contributions").doc("contrib_1").delete());
});
