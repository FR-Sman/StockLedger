const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_buyer_101";
const BOB_UID = "bob_buyer_202";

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

test("Unauthenticated user cannot read or write any KroyKhata collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("suppliers").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("suppliers")
      .doc("sup_1")
      .set({
        userId: ALICE_UID,
        name: "Unauth Vendor",
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("payments").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("backups").get()
  );
});

test("Owner can create, update, list, and delete suppliers with strict schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const supRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("suppliers")
    .doc("sup_square");

  await assertSucceeds(
    supRef.set({
      userId: ALICE_UID,
      name: "Square Foods Ltd",
      phone: "01711000111",
      address: "Moulvibazar, Dhaka",
      category: "Grocery",
      notes: "Net 15 credit",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List matches repository query
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("suppliers").get()
  );

  // Partial update preserving immutable createdAt/userId
  await assertSucceeds(
    supRef.update({
      phone: "01711999888",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    supRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / @DocumentId id field on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("suppliers")
      .doc("sup_bad")
      .set({
        id: "sup_bad",
        userId: ALICE_UID,
        name: "Bad Supplier",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject cross-user access
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("suppliers")
      .doc("sup_square")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("suppliers")
      .doc("sup_square")
      .update({ name: "Hijacked", updatedAt: new Date(Date.now() - 1000) })
  );

  await assertSucceeds(supRef.delete());
});

test("Owner can manage purchase orders with amount and status validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const orderRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("orders")
    .doc("ord_1001");

  await assertSucceeds(
    orderRef.set({
      userId: ALICE_UID,
      supplierId: "sup_square",
      supplierName: "Square Foods Ltd",
      invoiceNo: "INV-1001",
      itemSummary: "Miniket Rice 50kg x 10",
      quantity: 10,
      totalAmount: 35000,
      paidAmount: 20000,
      status: "PARTIAL",
      orderDateMillis: Date.now() - 86400000,
      notes: "Delivered to main shop",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial payment update
  await assertSucceeds(
    orderRef.update({
      paidAmount: 35000,
      status: "PAID",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject paidAmount > totalAmount
  await assertFails(
    orderRef.update({
      paidAmount: 40000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid status enum
  await assertFails(
    orderRef.update({
      status: "UNKNOWN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .doc("ord_future")
      .set({
        userId: ALICE_UID,
        supplierId: "sup_square",
        supplierName: "Square Foods Ltd",
        invoiceNo: "INV-1002",
        itemSummary: "Oil 5L",
        quantity: 2,
        totalAmount: 1800,
        paidAmount: 0,
        status: "DUE",
        orderDateMillis: Date.now(),
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );
});

test("Owner can record payments and immutable backup logs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  const payRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("payments")
    .doc("pay_1");

  await assertSucceeds(
    payRef.set({
      userId: ALICE_UID,
      supplierId: "sup_square",
      supplierName: "Square Foods Ltd",
      orderId: "ord_1001",
      amount: 15000,
      method: "BKASH",
      reference: "TXN998877",
      paymentDateMillis: Date.now() - 10000,
      notes: "Final settlement",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject zero or negative payment amount
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("payments")
      .doc("pay_zero")
      .set({
        userId: ALICE_UID,
        supplierId: "sup_square",
        supplierName: "Square Foods Ltd",
        amount: 0,
        method: "CASH",
        paymentDateMillis: Date.now() - 10000,
        createdAt: now,
        updatedAt: now,
      })
  );

  const backupRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("backups")
    .doc("bkp_1");

  await assertSucceeds(
    backupRef.set({
      userId: ALICE_UID,
      deviceLabel: "Pixel 8",
      supplierCount: 3,
      orderCount: 8,
      paymentCount: 5,
      totalVolume: 245800,
      backupType: "AUTO_CLOUD",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Backup meta logs are immutable (no update)
  await assertFails(
    backupRef.update({
      supplierCount: 99,
    })
  );
});
