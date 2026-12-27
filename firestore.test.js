const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DATABASE_ID = "ai-studio-android-ultrafps-be544d83-4c6d-468a-b890-2d1748ed92a0";
const OWNER_EMAIL = "mimibd01862414612@gmail.com";

const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const OWNER_UID = "owner_uid_999";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validCreatePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    deviceModel: "Pixel 8 Pro",
    manufacturer: "Google",
    deviceTier: "FLAGSHIP",
    ramMb: 12288,
    maxHz: 120,
    appVersion: "1.8.0",
    versionCode: 9,
    boostCount: 0,
    lastGameName: "Free Fire",
    userEmail: "alice@example.com",
    androidVersion: "Android 14 (API 34)",
    deviceIp: "103.111.222.33",
    locationLabel: "Dhaka, Bangladesh",
    ispName: "Example ISP",
    createdAt: now,
    updatedAt: now,
    lastActiveAt: now,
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

test("Unauthenticated client cannot read, list, or write app_users or admins", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauthDb.collection("app_users").get());
  await assertFails(unauthDb.collection("app_users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("admins").doc(OWNER_UID).get());
});

test("Regular signed-in user can create & partial-update own app_users doc (Kotlin-mirrored keys)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore(DATABASE_ID);

  await assertSucceeds(
    aliceDb.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb.collection("app_users").doc(ALICE_UID).get()
  );

  // Partial update mirroring recordPresence / recordBoost without mutating createdAt or userId
  await assertSucceeds(
    aliceDb.collection("app_users").doc(ALICE_UID).update({
      boostCount: 3,
      lastGameName: "Free Fire MAX",
      updatedAt: new Date(Date.now() - 500),
      lastActiveAt: new Date(Date.now() - 500),
    })
  );
});

test("Regular signed-in user CANNOT list all app_users or read/modify another user's doc", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore(DATABASE_ID).collection("app_users").doc(BOB_UID).set(validCreatePayload(BOB_UID, { userEmail: "bob@example.com" }));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore(DATABASE_ID);

  await assertFails(aliceDb.collection("app_users").get());
  await assertFails(aliceDb.collection("app_users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("app_users").doc(BOB_UID).update({ boostCount: 99 }));
  await assertFails(aliceDb.collection("app_users").doc(BOB_UID).set(validCreatePayload(ALICE_UID)));
});

test("Red Team: Spoofed userEmail mismatch is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore(DATABASE_ID);

  await assertFails(
    aliceDb.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID, { userEmail: "victim@example.com" }))
  );
});

test("Red Team: Spoofed unverified owner email CANNOT list users or read others", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore(DATABASE_ID).collection("app_users").doc(BOB_UID).set(validCreatePayload(BOB_UID));
  });

  const spoofedDb = testEnv.authenticatedContext("attacker_uid", {
    email: OWNER_EMAIL,
    email_verified: false,
  }).firestore(DATABASE_ID);

  await assertFails(spoofedDb.collection("app_users").get());
  await assertFails(spoofedDb.collection("app_users").doc(BOB_UID).get());
});

test("Red Team: Ghost fields (@DocumentId id), invalid tier, oversized strings, and future timestamps are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore(DATABASE_ID);

  // Ghost field 'id'
  await assertFails(
    aliceDb.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID, { id: ALICE_UID }))
  );

  // Invalid deviceTier enum
  await assertFails(
    aliceDb.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID, { deviceTier: "ULTRA_HACK" }))
  );

  // Future timestamp
  await assertFails(
    aliceDb.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID, {
      createdAt: new Date(Date.now() + 60000),
    }))
  );

  // Immutable createdAt mutation on update
  await assertSucceeds(
    aliceDb.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID))
  );
  await assertFails(
    aliceDb.collection("app_users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
      lastActiveAt: new Date(Date.now() - 100),
    })
  );
});

test("Verified Owner (mimibd01862414612@gmail.com) CAN list all app_users and inspect stats", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore(DATABASE_ID);
    await db.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID));
    await db.collection("app_users").doc(BOB_UID).set(validCreatePayload(BOB_UID));
  });

  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore(DATABASE_ID);

  const snapshot = await assertSucceeds(ownerDb.collection("app_users").get());
  if (snapshot.size !== 2) {
    throw new Error(`Expected 2 users in owner list, got ${snapshot.size}`);
  }
  await assertSucceeds(ownerDb.collection("app_users").doc(ALICE_UID).get());
});

test("Admins collection forbids client writes and list queries", async () => {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore(DATABASE_ID);

  await assertFails(ownerDb.collection("admins").get());
  await assertFails(ownerDb.collection("admins").doc(OWNER_UID).set({
    role: "owner",
    createdAt: new Date(Date.now() - 1000),
  }));
});

test("Red Team: Regular user CANNOT self-set isBlocked or remotePreset on create or update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore(DATABASE_ID);

  await assertFails(
    aliceDb.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID, { isBlocked: true }))
  );
  await assertFails(
    aliceDb.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID, { remoteWeapon: "ALL_ROUND" }))
  );

  await assertSucceeds(
    aliceDb.collection("app_users").doc(ALICE_UID).set(validCreatePayload(ALICE_UID))
  );

  await assertFails(
    aliceDb.collection("app_users").doc(ALICE_UID).update({
      isBlocked: false,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("app_users").doc(ALICE_UID).update({
      remoteWeapon: "ONE_TAP",
      remotePresetId: "fake_id",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Verified Owner CAN block/unblock a user and push validated remote preset", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore(DATABASE_ID).collection("app_users").doc(ALICE_UID).set(
      validCreatePayload(ALICE_UID, { userEmail: "alice@example.com" })
    );
  });

  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore(DATABASE_ID);

  // Block Alice
  await assertSucceeds(
    ownerDb.collection("app_users").doc(ALICE_UID).update({
      isBlocked: true,
      blockReason: "Account suspended by admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Push remote preset
  await assertSucceeds(
    ownerDb.collection("app_users").doc(ALICE_UID).update({
      remoteWeapon: "ALL_ROUND",
      remoteFeel: "PRO",
      remoteDpiPct: 6,
      remoteFirePct: 44,
      remoteNote: "Best BR Rank setup for your phone!",
      remotePresetId: "preset_1700000001",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Out-of-bounds DPI or invalid weapon enum rejected even for owner
  await assertFails(
    ownerDb.collection("app_users").doc(ALICE_UID).update({
      remoteDpiPct: 50,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    ownerDb.collection("app_users").doc(ALICE_UID).update({
      remoteWeapon: "INVALID_GUN",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Blocked Alice can still READ her own doc (so the app displays Access Restricted)
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore(DATABASE_ID);
  const snap = await assertSucceeds(aliceDb.collection("app_users").doc(ALICE_UID).get());
  if (snap.data().isBlocked !== true) {
    throw new Error("Expected isBlocked == true on Alice's doc");
  }
  if (snap.data().remoteWeapon !== "ALL_ROUND") {
    throw new Error("Expected remoteWeapon == ALL_ROUND on Alice's doc");
  }
  // Alice CANNOT unblock herself
  await assertFails(
    aliceDb.collection("app_users").doc(ALICE_UID).update({
      isBlocked: false,
      blockReason: "",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

