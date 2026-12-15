const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function makeProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Amina",
    preferredLanguage: "en",
    calculationMethod: "MWL",
    asrJuristic: "SHAFI",
    arabicFontSizeSp: 26,
    lastSurahNumber: 1,
    lastAyahNumber: 1,
    tasbeehTotalCount: 33,
    analyticsOptOut: false,
    prayerNotificationsEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeBookmark(uid, ts) {
  return {
    userId: uid,
    type: "QURAN",
    title: "Al-Fatihah 1:1",
    subtitle: "The Opening",
    arabicText: "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
    translationText: "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
    reference: "Quran 1:1",
    surahNumber: 1,
    ayahNumber: 1,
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

test("Unauthenticated users are denied all profile and bookmark access", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(makeProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("quran_1_1").set(makeBookmark(ALICE_UID, ts))
  );
});

test("Owner can create, partial-update, read, and delete own UserProfile; rejects ghost fields & immutable tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(makeProfile(ALICE_UID, created)));
  await assertSucceeds(profileRef.get());

  // Partial update: reading progress
  await assertSucceeds(
    profileRef.update({
      lastSurahNumber: 2,
      lastAyahNumber: 255,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update: language & font size
  await assertSucceeds(
    profileRef.update({
      preferredLanguage: "ar",
      arabicFontSizeSp: 30,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field (Shadow Update test)
  await assertFails(
    profileRef.update({
      preferredLanguage: "ur",
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject invalid Surah bounds
  await assertFails(
    profileRef.update({
      lastSurahNumber: 999,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject future timestamp
  await assertFails(
    profileRef.update({
      lastSurahNumber: 3,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(profileRef.delete());
});

test("Owner can manage bookmarks; rejects @DocumentId id field and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  const aliceBookmarks = aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks");

  // Empty list query succeeds without undefined existing() property errors
  await assertSucceeds(aliceBookmarks.get());

  // Create bookmark without `id` key
  await assertSucceeds(aliceBookmarks.doc("quran_1_1").set(makeBookmark(ALICE_UID, ts)));

  // Reject bookmark containing `@DocumentId` `id` field
  await assertFails(
    aliceBookmarks.doc("quran_1_2").set({
      ...makeBookmark(ALICE_UID, ts),
      id: "quran_1_2",
    })
  );

  // Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's data
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("quran_1_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("quran_1_1").update({
      title: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("quran_1_1").delete());

  // Owner delete succeeds
  await assertSucceeds(aliceBookmarks.doc("quran_1_1").delete());
});
