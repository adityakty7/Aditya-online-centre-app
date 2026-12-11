const assert = require("node:assert/strict");
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_aditya";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8180"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function makeValidService(overrides = {}) {
  return {
    tenantId: "aditya_online_center",
    title: "Professional Resume Design",
    titleHi: "प्रोफेशनल रिज्यूमे डिज़ाइन",
    category: "resume",
    shortDescription: "Recruiter-ready modern ATS resume.",
    shortDescriptionHi: "आकर्षक आधुनिक रिज्यूमे डिज़ाइन।",
    description: "ATS-friendly modern resume prepared at Aditya Online Center.",
    descriptionHi: "आदित्य ऑनलाइन सेंटर में तैयार आधुनिक रिज्यूमे।",
    price: 100,
    turnaroundTime: "2 Hours",
    iconKey: "description",
    requirements: [
      "Aadhaar Card [Required] - Front & Back",
      "Passport-size Photo [Optional] - Clear background",
    ],
    imageUrl: "https://images.unsplash.com/photo-1586281380349-632531db7ed4",
    active: true,
    isFeatured: true,
    featuredOrder: 1,
    sortOrder: 1,
    isArchived: false,
    createdAt: new Date("2026-01-01T00:00:00Z"),
    updatedAt: new Date("2026-01-01T00:00:00Z"),
    ...overrides,
  };
}

function makeValidCategory(overrides = {}) {
  return {
    tenantId: "aditya_online_center",
    key: "csc_banking",
    labelEn: "CSC & Banking",
    labelHi: "सीएससी और बैंकिंग",
    iconKey: "account_balance",
    sortOrder: 6,
    active: true,
    createdAt: new Date("2026-01-01T00:00:00Z"),
    updatedAt: new Date("2026-01-01T00:00:00Z"),
    ...overrides,
  };
}

function makeValidBusinessSettings(overrides = {}) {
  return {
    tenantId: "aditya_online_center",
    centerName: "Aditya Online Center",
    ownerName: "Aditya Kumar",
    whatsappNumber: "9876543210",
    phoneNumber: "9876543210",
    email: "adityakty77@gmail.com",
    location: "Main Market, Kateya, Gopalganj, Bihar - 841437",
    workingHours: "Mon - Sat: 8:00 AM - 8:00 PM | Sun: 9:00 AM - 2:00 PM",
    contactInstructions: "Send documents on WhatsApp with your Order ID.",
    instagramUrl: "https://www.instagram.com/adityakty77",
    facebookUrl: "https://www.facebook.com/adityakty77",
    youtubeUrl: "https://www.youtube.com/@adityakty77",
    telegramUrl: "https://t.me/adityakty77",
    githubUrl: "https://github.com/adityakty7",
    websiteUrl: "https://ais-pre-cmbpndycglfr6alxk6xzvv-470845985162.asia-east1.run.app",
    socialLinksSpec: [
      "instagram|Instagram|https://www.instagram.com/adityakty77|camera|true|1",
      "whatsapp|WhatsApp|https://wa.me/919876543210|chat|true|2",
    ],
    updatedAt: new Date("2026-01-01T00:00:00Z"),
    ...overrides,
  };
}

function makeValidOrder(uid = ALICE_UID, overrides = {}) {
  return {
    orderNumber: "AOC-20261026-1001",
    userId: uid,
    customerUid: uid,
    customerName: "Rohan Kumar",
    customerPhone: "9876543210",
    customerEmail: "rohan@example.com",
    sourceChannel: "android",
    serviceId: "svc_resume",
    serviceTitleSnapshot: "Professional Resume Design",
    priceSnapshot: 100,
    applicantDetailsSummary: "B.Sc Graduate, Kateya Gopalganj Bihar",
    documentLinks: ["marksheet_12th.pdf"],
    upiReference: "",
    paymentStatus: "unpaid",
    status: "pending",
    adminNotes: "",
    deliveryFileUrl: "",
    createdAt: new Date("2026-01-01T00:00:00Z"),
    updatedAt: new Date("2026-01-01T00:00:00Z"),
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
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await db.collection("admins").doc(ADMIN_UID).set({
        adminId: ADMIN_UID,
        createdAt: new Date("2026-01-01T00:00:00Z"),
      });
      await db.collection("services").doc("svc_resume").set(makeValidService());
      await db
        .collection("services")
        .doc("svc_inactive")
        .set(makeValidService({ active: false, price: 150 }));
      await db
        .collection("services")
        .doc("svc_archived")
        .set(makeValidService({ active: true, isArchived: true, price: 200 }));
    });
  }
});

test("1. Unauthenticated user cannot read services, categories, settings, or orders", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb
      .collection("services")
      .where("tenantId", "==", "aditya_online_center")
      .get()
  );
  await assertFails(unauthDb.collection("orders").get());
  await assertFails(unauthDb.collection("categories").get());
  await assertFails(unauthDb.collection("settings").doc("business_profile").get());
});

test("2. Authenticated customer can query services with tenantId filter", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb
      .collection("services")
      .where("tenantId", "==", "aditya_online_center")
      .get()
  );
});

test("3. Regular customer cannot create, update, or delete services, categories, or business settings", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("services").doc("svc_hack").set(makeValidService())
  );
  await assertFails(
    aliceDb.collection("services").doc("svc_resume").update({ price: 1 })
  );
  await assertFails(aliceDb.collection("services").doc("svc_resume").delete());
  await assertFails(
    aliceDb.collection("categories").doc("cat_hack").set(makeValidCategory())
  );
  await assertFails(
    aliceDb
      .collection("settings")
      .doc("business_profile")
      .set(makeValidBusinessSettings())
  );
});

test("4. Authorized admin can create services with custom category, featured priority, sortOrder, and document checklist", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  await assertSucceeds(
    adminDb.collection("services").doc("svc_csc_pan").set(
      makeValidService({
        title: "PAN & CSC Digital Service",
        category: "csc_banking",
        price: 120,
        isFeatured: true,
        featuredOrder: 2,
        sortOrder: 4,
      })
    )
  );
});

test("5. Authorized admin can create and update custom categories and shared business contact settings", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  await assertSucceeds(
    adminDb.collection("categories").doc("csc_banking").set(makeValidCategory())
  );
  await assertSucceeds(
    adminDb
      .collection("settings")
      .doc("business_profile")
      .set(makeValidBusinessSettings())
  );

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("settings").doc("business_profile").get()
  );
  await assertSucceeds(
    aliceDb
      .collection("categories")
      .where("tenantId", "==", "aditya_online_center")
      .get()
  );
});

test("6. Customer can create valid order for active non-archived service with matching priceSnapshot", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_101").set(makeValidOrder(ALICE_UID))
  );
});

test("7. Customer cannot tamper with priceSnapshot or order an inactive or archived service", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb
      .collection("orders")
      .doc("ord_tamper")
      .set(makeValidOrder(ALICE_UID, { priceSnapshot: 10 }))
  );
  await assertFails(
    aliceDb
      .collection("orders")
      .doc("ord_inactive")
      .set(
        makeValidOrder(ALICE_UID, {
          serviceId: "svc_inactive",
          priceSnapshot: 150,
        })
      )
  );
  await assertFails(
    aliceDb
      .collection("orders")
      .doc("ord_archived")
      .set(
        makeValidOrder(ALICE_UID, {
          serviceId: "svc_archived",
          priceSnapshot: 200,
        })
      )
  );
});

test("8. Customer cannot self-verify payment or spoof another user's UID", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb
      .collection("orders")
      .doc("ord_spoof_paid")
      .set(makeValidOrder(ALICE_UID, { paymentStatus: "verified" }))
  );
  await assertFails(
    aliceDb
      .collection("orders")
      .doc("ord_spoof_uid")
      .set(makeValidOrder(BOB_UID))
  );
});

test("9. Cross-user order isolation and query alignment enforced", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("orders")
      .doc("bob_ord")
      .set(makeValidOrder(BOB_UID));
    await context
      .firestore()
      .collection("orders")
      .doc("alice_ord")
      .set(makeValidOrder(ALICE_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("orders").doc("bob_ord").get());
  await assertFails(aliceDb.collection("orders").get());
  await assertSucceeds(
    aliceDb.collection("orders").where("userId", "==", ALICE_UID).get()
  );
});

test("10. Admin can update order status and verify payment; customer cannot mark order completed", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("orders")
      .doc("alice_ord")
      .set(makeValidOrder(ALICE_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("orders").doc("alice_ord").update({
      status: "completed",
      updatedAt: new Date("2026-01-01T00:05:00Z"),
    })
  );

  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  await assertSucceeds(
    adminDb.collection("orders").doc("alice_ord").update({
      status: "completed",
      paymentStatus: "verified",
      adminNotes: "Verified UPI payment and uploaded final PDF.",
      deliveryFileUrl: "https://aditya-online-centre-jk87.vercel.app/deliveries/AOC-1001.pdf",
      updatedAt: new Date("2026-01-01T00:05:00Z"),
    })
  );
});

test("11. Email spoofing with unverified admin email is rejected", async () => {
  const spoofedAdminDb = testEnv
    .authenticatedContext("attacker_999", {
      email: "adityakty77@gmail.com",
      email_verified: false,
    })
    .firestore();
  await assertFails(
    spoofedAdminDb
      .collection("services")
      .doc("svc_resume")
      .update({ price: 0, updatedAt: new Date("2026-01-01T00:05:00Z") })
  );
});

function makeValidFcmDevice(deviceId = "dev_alice_1", uid = ALICE_UID, overrides = {}) {
  return {
    deviceId,
    userId: uid,
    userEmail: "alice@example.com",
    userName: "Alice Sharma",
    fcmToken: "fcm_token_example_1234567890_abcdef",
    platform: "android",
    appVersion: "1.0.0",
    notificationsEnabled: true,
    systemPermissionGranted: true,
    promotionalOptIn: true,
    subscribedTopics: ["general_announcements", "gov_jobs", "scholarships"],
    isTestDevice: false,
    lastTokenRefreshAt: new Date("2026-01-01T00:00:00Z"),
    createdAt: new Date("2026-01-01T00:00:00Z"),
    updatedAt: new Date("2026-01-01T00:00:00Z"),
    ...overrides,
  };
}

function makeValidNotificationCampaign(overrides = {}) {
  return {
    tenantId: "aditya_online_center",
    title: "Bihar Scholarship 2026 Portal Open",
    message: "Apply for Bihar Post-Matric Scholarship at Aditya Online Center with all required documents.",
    imageUrl: "https://images.unsplash.com/photo-1523240795612-9a054b0db644",
    category: "scholarships",
    audienceType: "topic",
    targetTopic: "scholarships",
    targetUserId: "",
    targetUserEmail: "",
    targetDeviceId: "",
    deepLinkRoute: "service:svc_scholarship",
    targetServiceId: "svc_scholarship",
    actionLabel: "Apply Now",
    createdByUid: ADMIN_UID,
    createdByEmail: "adityakty77@gmail.com",
    sendStatus: "QUEUED",
    attemptedCount: 1,
    acceptedFcmCount: 0,
    failedTokenCount: 0,
    deliverySummary: "Queued for FCM HTTP v1 topic dispatch + live in-app feed.",
    idempotencyKey: "idem_scholarship_2026_01",
    createdAt: new Date("2026-01-01T00:00:00Z"),
    updatedAt: new Date("2026-01-01T00:00:00Z"),
    ...overrides,
  };
}

test("12. Device token privacy: customer can register/update own FCM device, cannot read another user's token or mark self as admin test device", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("fcm_devices")
      .doc("dev_alice_1")
      .set(makeValidFcmDevice("dev_alice_1", ALICE_UID))
  );

  // Customer cannot escalate isTestDevice = true
  await assertFails(
    aliceDb
      .collection("fcm_devices")
      .doc("dev_alice_test")
      .set(makeValidFcmDevice("dev_alice_test", ALICE_UID, { isTestDevice: true }))
  );

  // Bob cannot read or overwrite Alice's FCM device token
  await assertFails(bobDb.collection("fcm_devices").doc("dev_alice_1").get());
  await assertFails(
    bobDb
      .collection("fcm_devices")
      .doc("dev_alice_1")
      .set(makeValidFcmDevice("dev_alice_1", BOB_UID))
  );

  // Admin can inspect FCM devices and register an admin test device
  await assertSucceeds(adminDb.collection("fcm_devices").doc("dev_alice_1").get());
  await assertSucceeds(
    adminDb
      .collection("fcm_devices")
      .doc("dev_admin_test")
      .set(makeValidFcmDevice("dev_admin_test", ADMIN_UID, { isTestDevice: true }))
  );
});

test("13. Push notification authorization: only admin can create/update notifications; customers can read broadcast/topic or own targeted notifications", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();

  // Regular customer cannot send/create a notification
  await assertFails(
    aliceDb
      .collection("notifications")
      .doc("notif_spoof")
      .set(makeValidNotificationCampaign({ createdByUid: ALICE_UID }))
  );

  // Admin can create topic/broadcast notification and user-targeted notification
  await assertSucceeds(
    adminDb
      .collection("notifications")
      .doc("notif_topic_1")
      .set(makeValidNotificationCampaign())
  );
  await assertSucceeds(
    adminDb
      .collection("notifications")
      .doc("notif_alice_only")
      .set(
        makeValidNotificationCampaign({
          audienceType: "user",
          targetUserId: ALICE_UID,
          targetUserEmail: "alice@example.com",
          idempotencyKey: "idem_user_alice_01",
        })
      )
  );

  const expiring = adminDb.collection("notifications").doc("notif_expiring");
  await assertSucceeds(expiring.set(makeValidNotificationCampaign({ expiresAt: new Date(Date.now() + 86400000) })));
  await assertFails(expiring.update({ expiresAt: "tomorrow" }));

  // Both Alice and Bob can read broadcast/topic notifications
  await assertSucceeds(aliceDb.collection("notifications").doc("notif_topic_1").get());
  await assertSucceeds(bobDb.collection("notifications").doc("notif_topic_1").get());

  // Only Alice (and Admin) can read Alice's targeted notification; Bob is rejected
  await assertSucceeds(aliceDb.collection("notifications").doc("notif_alice_only").get());
  await assertFails(bobDb.collection("notifications").doc("notif_alice_only").get());
});

test("14. Per-user notification read receipts are isolated to the owning user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notification_reads")
      .doc("notif_topic_1")
      .set({
        userId: ALICE_UID,
        notificationId: "notif_topic_1",
        read: true,
        readAt: new Date("2026-01-01T00:10:00Z"),
      })
  );

  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notification_reads")
      .doc("notif_topic_1")
      .get()
  );
});

test("15. All 8 order statuses, statusHistorySpec, rejectionOrCancelReason, and notification tracking fields are enforced by rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("orders").doc("order_status_flow_1").set(makeValidOrder(ALICE_UID))
  );

  const allStatuses = [
    "order_received",
    "accepted",
    "processing",
    "document_required",
    "on_hold",
    "completed",
    "rejected",
    "cancelled",
  ];

  for (const st of allStatuses) {
    await assertSucceeds(
      adminDb.collection("orders").doc("order_status_flow_1").update({
        status: st,
        adminNotes: `Updated to ${st}`,
        rejectionOrCancelReason: st === "rejected" || st === "cancelled" ? "Clear Aadhaar PDF needed" : "",
        statusHistorySpec: [`${st}|1700000000000|Updated to ${st}||ord_notif_1|IN_APP_DELIVERED`],
        lastNotifiedStatus: st,
        lastNotificationEventId: `ord_notif_order_status_flow_1_${st}_1`,
        lastNotificationSendStatus: "IN_APP_DELIVERED",
        lastNotificationSummary: `Sent notification for ${st}`,
        lastNotificationAt: new Date("2026-01-01T00:15:00Z"),
        updatedAt: new Date("2026-01-01T00:15:00Z"),
      })
    );
  }

  // Customer (Alice) can read her updated order with history & notification status, but Bob cannot
  await assertSucceeds(aliceDb.collection("orders").doc("order_status_flow_1").get());
  await assertFails(bobDb.collection("orders").doc("order_status_flow_1").get());

  // Customer cannot spoof admin order status update or notification fields
  await assertFails(
    aliceDb.collection("orders").doc("order_status_flow_1").update({
      status: "completed",
      lastNotificationSendStatus: "SENT",
      updatedAt: new Date("2026-01-01T00:20:00Z"),
    })
  );
});

function makeValidCustomerDocument(docId = "doc_alice_aadhaar", uid = ALICE_UID, overrides = {}) {
  return {
    documentId: docId,
    tenantId: "aditya_online_center",
    userId: uid,
    customerName: "Alice Sharma",
    documentTypeKey: "aadhaar_card",
    documentName: "Aadhaar Card",
    categoryKey: "identity",
    categoryLabel: "Identity Proof",
    fileName: "aadhaar.jpg",
    mimeType: "image/jpeg",
    fileSizeBytes: 482 * 1024,
    storagePath: `customer_documents/${uid}/${docId}/aadhaar.jpg`,
    localFilePath: "",
    expiryDate: "",
    saveForFutureOrders: true,
    verificationStatus: "pending",
    adminRemarks: "",
    attachedOrderIds: [],
    attachedOrderNumbers: [],
    version: 1,
    createdAt: new Date("2026-01-01T00:00:00Z"),
    updatedAt: new Date("2026-01-01T00:00:00Z"),
    ...overrides,
  };
}

test("16. Customer Document Vault: customer can create, read, replace, and delete own document; cannot self-verify or exceed 5 MB", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Alice can create a valid pending document
  await assertSucceeds(
    aliceDb
      .collection("documents")
      .doc("doc_alice_aadhaar")
      .set(makeValidCustomerDocument("doc_alice_aadhaar", ALICE_UID))
  );

  // Alice cannot self-verify her document on create
  await assertFails(
    aliceDb
      .collection("documents")
      .doc("doc_alice_spoof_verified")
      .set(makeValidCustomerDocument("doc_alice_spoof_verified", ALICE_UID, { verificationStatus: "verified" }))
  );

  // Alice cannot upload a document larger than 5 MB or with unsupported format
  await assertFails(
    aliceDb
      .collection("documents")
      .doc("doc_alice_oversize")
      .set(makeValidCustomerDocument("doc_alice_oversize", ALICE_UID, { fileSizeBytes: 6 * 1024 * 1024 }))
  );
  await assertFails(
    aliceDb
      .collection("documents")
      .doc("doc_alice_bad_format")
      .set(makeValidCustomerDocument("doc_alice_bad_format", ALICE_UID, { mimeType: "application/octet-stream" }))
  );

  // Bob cannot read, update, or delete Alice's document
  await assertFails(bobDb.collection("documents").doc("doc_alice_aadhaar").get());
  await assertFails(
    bobDb.collection("documents").doc("doc_alice_aadhaar").update({
      documentName: "Hacked",
      updatedAt: new Date("2026-01-01T00:10:00Z"),
    })
  );
  await assertFails(bobDb.collection("documents").doc("doc_alice_aadhaar").delete());

  // Alice can query her own documents
  await assertSucceeds(
    aliceDb.collection("documents").where("userId", "==", ALICE_UID).get()
  );

  // Alice can delete her own document
  await assertSucceeds(
    aliceDb.collection("documents").doc("doc_alice_aadhaar").delete()
  );
});

test("17. Admin can verify or reject customer documents; replacing file resets verificationStatus to pending", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "adityakty77@gmail.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb
      .collection("documents")
      .doc("doc_alice_pan")
      .set(makeValidCustomerDocument("doc_alice_pan", ALICE_UID, {
        documentName: "PAN Card",
        documentTypeKey: "pan_card",
        fileName: "pan_card.jpg",
      }))
  );

  // Admin can verify Alice's PAN Card
  await assertSucceeds(
    adminDb.collection("documents").doc("doc_alice_pan").update({
      verificationStatus: "verified",
      adminRemarks: "Verified by Aditya Online Center Admin",
      updatedAt: new Date("2026-01-01T00:05:00Z"),
    })
  );

  // If Alice replaces the file (fileName/storagePath changes), she cannot keep verificationStatus == 'verified'
  await assertFails(
    aliceDb.collection("documents").doc("doc_alice_pan").update({
      fileName: "pan_new.jpg",
      storagePath: `customer_documents/${ALICE_UID}/doc_alice_pan/pan_new.jpg`,
      verificationStatus: "verified",
      updatedAt: new Date("2026-01-01T00:10:00Z"),
    })
  );

  // When Alice replaces the file and resets verificationStatus to 'pending', it succeeds
  await assertSucceeds(
    aliceDb.collection("documents").doc("doc_alice_pan").update({
      fileName: "pan_new.jpg",
      storagePath: `customer_documents/${ALICE_UID}/doc_alice_pan/pan_new.jpg`,
      verificationStatus: "pending",
      updatedAt: new Date("2026-01-01T00:10:00Z"),
    })
  );
});

test("18. Customer can attach new or replaced document references to their own non-terminal order", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "adityakty77@gmail.com",
    email_verified: true,
  }).firestore();

  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("services").doc("svc_pan").set(makeValidService());
  });

  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_doc_attach").set(
      makeValidOrder(ALICE_UID, { status: "order_received" })
    )
  );

  // Admin sets status to document_required
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_doc_attach").update({
      status: "document_required",
      updatedAt: new Date("2026-01-01T00:10:00Z"),
    })
  );

  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_doc_attach").update({
      documentLinks: [
        "marksheet_12th.pdf",
        "[DOC:doc_alice_aadhaar] Aadhaar Card (aadhaar.jpg • 482 KB)",
      ],
      updatedAt: new Date("2026-01-01T00:15:00Z"),
    })
  );
});

function makeValidPaymentRecord(payId = "pay_alice_101", uid = ALICE_UID, overrides = {}) {
  return {
    paymentId: payId,
    tenantId: "aditya_online_center",
    orderId: "alice_101",
    orderNumber: "AOC-20261026-1001",
    receiptNumber: "AOC-R-20261031-001",
    userId: uid,
    customerName: "Alice Sharma",
    customerPhone: "9876543210",
    customerEmail: "alice@example.com",
    serviceId: "svc_bihar_scholarship",
    serviceTitle: "Bihar Scholarship Form",
    serviceCategory: "education_services",
    serviceCharge: 100,
    governmentFee: 0,
    governmentFeeNote: "₹0 - ₹100",
    additionalCharges: 0,
    taxAmount: 0,
    discountAmount: 0,
    couponCode: "",
    finalPayableAmount: 100,
    paymentMethod: "upi_qr",
    upiIdUsed: "adityaonlinecenter@okaxis",
    transactionReference: "",
    paymentTimestampText: "31 Oct 2026, 09:41 AM",
    screenshotPath: "",
    paymentStatus: "initiated",
    orderStatusSnapshot: "order_received",
    verificationNote: "",
    verifiedByUid: "",
    verifiedByEmail: "",
    refundAmount: 0,
    refundReason: "",
    idempotencyKey: `idem_${payId}`,
    createdAt: new Date("2026-01-01T00:00:00Z"),
    updatedAt: new Date("2026-01-01T00:00:00Z"),
    ...overrides,
  };
}

test("19. Online Payment & Digital Receipt System: customer can initiate & submit pending_verification UTR, cannot self-mark Paid, and Bob cannot read Alice's payment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "adityakty77@gmail.com",
    email_verified: true,
  }).firestore();

  await assertFails(aliceDb.collection("payments").doc("pay_alice_101")
    .set(makeValidPaymentRecord()));
  await assertSucceeds(aliceDb.collection("orders").doc("alice_101").set(makeValidOrder()));
  await assertFails(bobDb.collection("payments").doc("pay_alice_101")
    .set(makeValidPaymentRecord("pay_alice_101", BOB_UID)));
  // 1. Alice can create an initiated payment record
  await assertSucceeds(
    aliceDb
      .collection("payments")
      .doc("pay_alice_101")
      .set(makeValidPaymentRecord("pay_alice_101", ALICE_UID, { paymentStatus: "initiated" }))
  );

  // 2. Alice CANNOT create a payment record already marked 'paid'
  await assertFails(
    aliceDb
      .collection("payments")
      .doc("pay_alice_spoof_paid")
      .set(makeValidPaymentRecord("pay_alice_spoof_paid", ALICE_UID, { paymentStatus: "paid" }))
  );

  const paymentRef = aliceDb.collection("payments").doc("pay_alice_101");
  const orderRef = aliceDb.collection("orders").doc("alice_101");
  const updatedAt = new Date("2026-01-01T00:05:00Z");
  const claim = { transactionReference: "T261031094125", paymentStatus: "pending_verification", updatedAt };
  await assertFails(paymentRef.update(claim));
  const batch = aliceDb.batch();
  batch.update(paymentRef, claim);
  batch.update(orderRef, { upiReference: claim.transactionReference, paymentStatus: claim.paymentStatus, updatedAt });
  await assertSucceeds(batch.commit());

  // 4. Alice CANNOT mark her own payment as 'paid' or alter finalPayableAmount
  await assertFails(
    aliceDb.collection("payments").doc("pay_alice_101").update({
      paymentStatus: "paid",
      updatedAt: new Date("2026-01-01T00:06:00Z"),
    })
  );
  await assertFails(
    aliceDb.collection("payments").doc("pay_alice_101").update({
      finalPayableAmount: 10,
      updatedAt: new Date("2026-01-01T00:06:00Z"),
    })
  );

  // 5. Bob cannot read or update Alice's payment
  await assertFails(bobDb.collection("payments").doc("pay_alice_101").get());
  await assertFails(
    bobDb.collection("payments").doc("pay_alice_101").update({
      transactionReference: "HACKED999999",
      updatedAt: new Date("2026-01-01T00:07:00Z"),
    })
  );

  // 6. Admin can verify Alice's payment and mark it 'paid', and later 'partially_refunded'
  await assertSucceeds(
    adminDb.collection("payments").doc("pay_alice_101").update({
      paymentStatus: "paid",
      verificationNote: "UTR T261031094125 verified against Axis Bank UPI statement",
      verifiedByUid: ADMIN_UID,
      verifiedByEmail: "adityakty77@gmail.com",
      verifiedAt: new Date("2026-01-01T00:10:00Z"),
      updatedAt: new Date("2026-01-01T00:10:00Z"),
    })
  );

  // 7. Alice can read her verified payment & receipt
  await assertSucceeds(aliceDb.collection("payments").doc("pay_alice_101").get());
});

test("20. Payment Settings (/settings/payment_config): any signed-in user can read UPI config, only Admin can update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "adityakty77@gmail.com",
    email_verified: true,
  }).firestore();

  const validPaymentConfig = {
    tenantId: "aditya_online_center",
    upiId: "adityaonlinecenter@okaxis",
    payeeDisplayName: "Aditya Online Center",
    merchantCode: "0000",
    qrEnabled: true,
    upiIntentEnabled: true,
    manualUpiEnabled: true,
    defaultGovernmentFeeNoteEn: "Final amount may vary as per government portal charges.",
    defaultGovernmentFeeNoteHi: "सरकारी पोर्टल शुल्क के अनुसार अंतिम राशि भिन्न हो सकती है।",
    paymentInstructionsEn: "Submit your 12-digit UTR after payment.",
    paymentInstructionsHi: "भुगतान के बाद अपना 12-अंकीय UTR दर्ज करें।",
    receiptPrefix: "AOC-R",
    receiptFooterEn: "Thank you for choosing Aditya Online Center.",
    receiptFooterHi: "आदित्य ऑनलाइन सेंटर को चुनने के लिए धन्यवाद।",
    updatedAt: new Date("2026-01-01T00:00:00Z"),
  };

  // Customer cannot write payment_config
  await assertFails(
    aliceDb.collection("settings").doc("payment_config").set(validPaymentConfig)
  );

  // Admin can write payment_config
  await assertSucceeds(
    adminDb.collection("settings").doc("payment_config").set(validPaymentConfig)
  );

  // Customer can read payment_config
  await assertSucceeds(
    aliceDb.collection("settings").doc("payment_config").get()
  );
});





test("A retried order transaction resolves to one server order ID", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const reference = db.collection("orders").doc("ord_dummy_draft");
  const submit = () => db.runTransaction(async (transaction) => {
    if (!(await transaction.get(reference)).exists) {
      transaction.set(reference, makeValidOrder());
    }
    return reference.id;
  });
  const firebase = require("firebase/compat/app");
  require("firebase/compat/firestore");
  const disconnected = firebase.initializeApp({ projectId: PROJECT_ID }, "disconnected-order-test");
  const unreachable = disconnected.firestore();
  unreachable.useEmulator("127.0.0.1", 1);
  try {
    await assert.rejects(unreachable.runTransaction(async (transaction) => {
      const unreachableOrder = unreachable.collection("orders").doc(reference.id);
      await transaction.get(unreachableOrder);
      transaction.set(unreachableOrder, makeValidOrder());
    }), { code: "unavailable" });
  } finally {
    await disconnected.delete();
  }
  const unsubmitted = await db.collection("orders").where("userId", "==", ALICE_UID).get();
  assert.equal(unsubmitted.size, 0);
  const ids = await assertSucceeds(Promise.all([submit(), submit()]));
  assert.deepEqual(ids, [reference.id, reference.id]);
  const orders = await db.collection("orders").where("userId", "==", ALICE_UID).get();
  assert.equal(orders.size, 1);
});

test("Application tracking, delivery, and document requests keep admin and customer actions scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const orderId = "ord_application";
  const docId = "doc_requested";
  const tracking = { acknowledgementNumber: "ACK-TEST", submittedDate: "2026-01-02", expectedUpdateDate: "2026-01-12" };
  const request = { id: "request_test", instructions: "Upload a clear PDF", responseDocumentId: "", reviewed: false };
  const pdfId = "01234567-0123-0123-0123-0123456789ab";
  await assertFails(aliceDb.collection("orders").doc(orderId).set(makeValidOrder(ALICE_UID, { applicationTracking: tracking })));
  await assertSucceeds(aliceDb.collection("orders").doc(orderId).set(makeValidOrder(ALICE_UID)));
  const aliceOrder = aliceDb.collection("orders").doc(orderId);
  const adminOrder = adminDb.collection("orders").doc(orderId);
  await assertFails(aliceOrder.update({ applicationTracking: tracking }));
  await assertFails(aliceOrder.update({ documentRequest: request }));
  await assertFails(adminOrder.update({ privateDeliveryId: pdfId }));
  await assertSucceeds(adminOrder.update({ applicationTracking: tracking, documentRequest: request }));
  await assertFails(bobDb.collection("orders").doc(orderId).get());
  const savedOrder = (await assertSucceeds(aliceOrder.get())).data();
  assert.deepEqual(savedOrder.documentRequest, request);
  assert.deepEqual(savedOrder.applicationTracking, tracking);
  const doc = aliceDb.collection("documents").doc(docId);
  await assertSucceeds(doc.set(makeValidCustomerDocument(docId, ALICE_UID, {
    storagePath: `private_customer_documents/${ALICE_UID}/${docId}/aadhaar.jpg`,
  })));
  await assertFails(aliceOrder.update({ "documentRequest.responseDocumentId": docId }));
  const response = aliceDb.batch();
  response.update(doc, { attachedOrderIds: [orderId], attachedOrderNumbers: [savedOrder.orderNumber] });
  response.update(aliceOrder, { "documentRequest.responseDocumentId": docId });
  await assertSucceeds(response.commit());
  await assertFails(aliceOrder.update({ "documentRequest.reviewed": true }));
  await assertSucceeds(adminOrder.update({ "documentRequest.reviewed": true }));
  await assertSucceeds(adminOrder.update({ status: "completed", privateDeliveryId: pdfId }));
  assert.equal((await assertSucceeds(aliceOrder.get())).data().privateDeliveryId, pdfId);
});
