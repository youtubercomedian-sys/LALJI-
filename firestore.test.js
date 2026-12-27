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
const ADMIN_EMAIL = "youtubercomedian@gmail.com";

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

test("Unauthenticated user cannot read or write profiles or wallets", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("wallets").doc("primary").get());
  await assertFails(db.collection("supportTickets").get());
});

test("User can create profile and all-zero wallet, but cannot inflate coin balance or edit wallet", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      userCode: "ME123456",
      displayName: "Alice",
      email: "alice@example.com",
      referralCode: "MAGIC123",
      language: "hi",
      ageConfirmed18Plus: true,
      accountStatus: "active",
      dailyStreak: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject ghost admin/role field
  await assertFails(
    db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      userCode: "ME654321",
      displayName: "Bob",
      referralCode: "MAGIC999",
      language: "en",
      ageConfirmed18Plus: true,
      accountStatus: "active",
      dailyStreak: 0,
      role: "admin",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject non-zero initial wallet balance
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("wallets").doc("primary").set({
      userId: ALICE_UID,
      availableCoins: 5000,
      pendingCoins: 0,
      lockedForWithdrawalCoins: 0,
      totalEarnedCoins: 5000,
      totalRedeemedCoins: 0,
      totalWithdrawnCoins: 0,
      frozen: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid zero wallet succeeds
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("wallets").doc("primary").set({
      userId: ALICE_UID,
      availableCoins: 0,
      pendingCoins: 0,
      lockedForWithdrawalCoins: 0,
      totalEarnedCoins: 0,
      totalRedeemedCoins: 0,
      totalWithdrawnCoins: 0,
      frozen: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Direct balance update by owner MUST fail
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("wallets").doc("primary").update({
      availableCoins: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Transactions allow pending credit submission only; block verified credits and cross-user reads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      transactionCode: "TXN001ABC",
      type: "credit",
      category: "daily_login",
      coins: 15,
      status: "pending",
      titleEn: "Daily Check-in",
      titleHi: "दैनिक चेक-इन",
      referenceKey: "daily_2026-12-26",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot self-verify transaction
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_2").set({
      userId: ALICE_UID,
      transactionCode: "TXN002ABC",
      type: "credit",
      category: "daily_login",
      coins: 15,
      status: "verified",
      titleEn: "Fake",
      titleHi: "नकली",
      referenceKey: "fake_ref",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").get());

  // Owner list succeeds on user-scoped subcollection
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get());
});

test("Future timestamp and spoofed admin email are rejected", async () => {
  const spoofAdminDb = testEnv.authenticatedContext(BOB_UID, {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const realAdminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("wallets").doc("primary").set({
      userId: ALICE_UID,
      availableCoins: 0,
      pendingCoins: 0,
      lockedForWithdrawalCoins: 0,
      totalEarnedCoins: 0,
      totalRedeemedCoins: 0,
      totalWithdrawnCoins: 0,
      frozen: false,
      createdAt: now,
      updatedAt: now,
    });
  });

  // Spoofed unverified email cannot modify wallet
  await assertFails(
    spoofAdminDb.collection("users").doc(ALICE_UID).collection("wallets").doc("primary").update({
      pendingCoins: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Verified admin email can update wallet
  await assertSucceeds(
    realAdminDb.collection("users").doc(ALICE_UID).collection("wallets").doc("primary").update({
      pendingCoins: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("taskCompletions").doc("tc_future").set({
      userId: ALICE_UID,
      taskKey: "daily_checkin",
      dateKey: "2026-12-26",
      titleEn: "Check-in",
      titleHi: "चेक-इन",
      rewardCoins: 10,
      status: "pending_verification",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Support ticket list requires userId filter matching owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("supportTickets").doc("tkt_1").set({
      userId: ALICE_UID,
      subject: "Coin inquiry",
      message: "Checking status of my pending daily check-in.",
      category: "wallet",
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("supportTickets").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("supportTickets").get());
});
