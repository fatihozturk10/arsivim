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

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    displayName: "Ege Kaya",
    username: "egekaya",
    bio: "Soulsborne ve IMAX tutkunu",
    avatarIndex: 1,
    favoriteItemIds: ["elden_ring", "interstellar"],
    interests: ["GAME", "MOVIE", "SERIES"],
    onboardingCompleted: false,
    profileVisibility: "PUBLIC",
    themePreference: "DARK",
    notificationsEnabled: true,
    proSubscriber: false,
    steamConnected: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLibraryPayload(uid, ts) {
  return {
    userId: uid,
    mediaId: "elden_ring",
    mediaTitle: "Elden Ring",
    mediaType: "GAME",
    status: "COMPLETED",
    rating: 9.5,
    minutesSpent: 5400,
    currentSeason: 1,
    currentEpisode: 1,
    review: "Efsane başyapıt.",
    posterKey: "dark_fantasy",
    year: 2022,
    genres: ["Aksiyon RPG", "Fantastik"],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTierListPayload(uid, ts) {
  return {
    userId: uid,
    title: "Tüm Zamanların En İyileri",
    category: "ALL",
    rows: [
      { id: "S", label: "S", colorHex: "#FF4D5E", itemIds: ["elden_ring"] },
      { id: "A", label: "A", colorHex: "#FF914D", itemIds: ["interstellar"] },
    ],
    createdAt: ts,
    updatedAt: ts,
  };
}

// --- 1. UNAUTHENTICATED DENIAL TESTS ---

test("Unauthenticated user cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, ts)));
  await assertFails(db.collection("users").doc(ALICE_UID).collection("library").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("tier_lists").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("friendships").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("activities").get());
});

// --- 2. USER PROFILE CRUD, SHADOW UPDATE & CROSS-USER ISOLATION ---

test("Owner can create and partially update profile; ghost keys and cross-user reads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Partial update: onboarding & profile details
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      interests: ["GAME", "MOVIE"],
      favoriteItemIds: ["elden_ring", "interstellar", "the_last_of_us", "breaking_bad"],
      onboardingCompleted: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update: settings branch
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      themePreference: "LIGHT",
      profileVisibility: "FRIENDS",
      notificationsEnabled: false,
      proSubscriber: true,
      steamConnected: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field ("Shadow Update Test")
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Future tamper",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user read/write & blanket user list
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ bio: "Hijack", updatedAt: new Date(Date.now() - 200) }));
});

// --- 3. LIBRARY SUBCOLLECTION TESTS ---

test("Owner can CRUD library entries; invalid rating, @DocumentId id field, and cross-user access fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 8000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("library").doc("elden_ring").set(
      validLibraryPayload(ALICE_UID, created)
    )
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("library").get()
  );

  // Partial update mirroring ArsivimRepository.upsertLibraryEntry
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("library").doc("elden_ring").update({
      mediaTitle: "Elden Ring",
      mediaType: "GAME",
      status: "COMPLETED",
      rating: 10.0,
      minutesSpent: 6000,
      currentSeason: 1,
      currentEpisode: 1,
      review: "DLC dahil bitti!",
      posterKey: "dark_fantasy",
      year: 2022,
      genres: ["Aksiyon RPG"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject out-of-range rating (> 10)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("library").doc("elden_ring").update({
      rating: 11.5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject extra `id` field on create (@DocumentId invariant)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("library").doc("interstellar").set({
      ...validLibraryPayload(ALICE_UID, created),
      id: "interstellar",
      mediaId: "interstellar",
    })
  );

  // Cross-user list & get rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("library").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("library").doc("elden_ring").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("library").doc("elden_ring").delete()
  );
});

// --- 4. TIER LIST, FRIENDSHIPS & ACTIVITIES SUBCOLLECTIONS ---

test("Owner can CRUD tier_lists, friendships, and activities; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Tier List create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tier_lists").doc("starter_all_time").set(
      validTierListPayload(ALICE_UID, ts)
    )
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tier_lists").doc("starter_all_time").update({
      title: "2026 Favorilerim",
      category: "GAME",
      rows: [{ id: "S", label: "GOAT", colorHex: "#FF4D5E", itemIds: ["elden_ring"] }],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tier_lists").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tier_lists").get());

  // Friendships create & accept update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friendships").doc("friend_defne").set({
      userId: ALICE_UID,
      friendUsername: "defnesahin",
      friendDisplayName: "Defne Şahin",
      friendAvatarIndex: 4,
      friendBio: "Sinematografi tutkunu",
      status: "PENDING_INCOMING",
      compatibilityScore: 86,
      sharedMediaIds: ["interstellar"],
      recentActivityText: "Dune izledi",
      totalHours: 320,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friendships").doc("friend_defne").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("friendships").get());

  // Activities create & immutable update denial
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("activities").doc("act_1").set({
      userId: ALICE_UID,
      actorName: "Ege Kaya",
      actorAvatarIndex: 1,
      mediaId: "elden_ring",
      mediaTitle: "Elden Ring",
      mediaType: "GAME",
      actionType: "COMPLETED",
      rating: 10.0,
      comment: "Harika bitti",
      createdAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("activities").doc("act_1").update({
      comment: "Tampered",
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("activities").get());
});

// --- 5. SHARED CATALOG STAR ATLAS COORDINATES (/items/{itemId}) ---

test("Catalog /items/{itemId} enforces auth, [0..1] coordinate bounds, and denies delete", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  const validCoord = {
    itemId: "elden_ring",
    mediaType: "GAME",
    x: 0.24,
    y: 0.71,
    clusterId: "cluster_0",
    clusterNameTr: "Karanlık Fantezi Kuşağı",
    clusterNameEn: "Dark Fantasy Belt",
    clusterNameDe: "Dunkle-Fantasie-Gürtel",
    uncertainPosition: false,
    pipelineVersion: 1,
    updatedAt: ts,
  };

  // Unauthenticated cannot read or write
  await assertFails(unauthDb.collection("items").doc("elden_ring").get());
  await assertFails(unauthDb.collection("items").doc("elden_ring").set(validCoord));

  // Signed-in user can create and read shared catalog coordinates
  await assertSucceeds(aliceDb.collection("items").doc("elden_ring").set(validCoord));
  await assertSucceeds(bobDb.collection("items").doc("elden_ring").get());
  await assertSucceeds(bobDb.collection("items").get());

  // Out-of-bounds coordinate or extra ghost key must fail
  await assertFails(
    aliceDb.collection("items").doc("bad_item").set({
      ...validCoord,
      itemId: "bad_item",
      x: 1.45,
    })
  );
  await assertFails(
    aliceDb.collection("items").doc("ghost_item").set({
      ...validCoord,
      itemId: "ghost_item",
      injectedField: true,
    })
  );

  // Delete is strictly denied
  await assertFails(aliceDb.collection("items").doc("elden_ring").delete());
});

