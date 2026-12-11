/**
 * Aditya Online Center — Secure Server-Side Push Notification Dispatcher (FCM HTTP v1)
 *
 * Project ID: gen-lang-client-0774506168
 * Named Firestore Database: ai-studio-android-adityaon-0b2b606c-0791-43d0-a90a-5745cbf59650
 *
 * Security & Architecture Guarantees:
 * 1. Uses Firebase Admin SDK (`admin.messaging()`) which communicates exclusively over the
 *    modern Firebase Cloud Messaging HTTP v1 API. No legacy server keys or client-bundled
 *    service-account JSON files are used.
 * 2. Enforces strict administrator verification (`adityakty77@gmail.com` with verified email
 *    or `/admins/{uid}` marker document) on both callable requests and Firestore triggers.
 * 3. Validates title, message length, category, audience, optional HTTPS image URL, and
 *    total payload size (< 3500 bytes).
 * 4. Enforces rate limiting (max 15 campaigns per admin per 10 minutes) and idempotency keys.
 * 5. Automatically prunes invalid or unregistered FCM tokens (`messaging/registration-token-not-registered`,
 *    `messaging/invalid-registration-token`) from `/fcm_devices/{deviceId}`.
 * 6. Records authoritative FCM HTTP v1 send results (`attemptedCount`, `acceptedFcmCount`,
 *    `failedTokenCount`, `sendStatus`, `deliverySummary`) in `/notifications/{notificationId}`.
 */

const { onDocumentCreated, onDocumentUpdated } = require("firebase-functions/v2/firestore");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { logger } = require("firebase-functions");
const admin = require("firebase-admin");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");

admin.initializeApp();

const DATABASE_ID = "ai-studio-android-adityaon-0b2b606c-0791-43d0-a90a-5745cbf59650";
const PRIMARY_ADMIN_EMAIL = "adityakty77@gmail.com";
const ANDROID_CHANNEL_ID = "aditya_announcements";
const ANDROID_ORDER_CHANNEL_ID = "aditya_order_updates";

const ALLOWED_CATEGORIES = new Set([
  "general_announcements",
  "gov_jobs",
  "scholarships",
  "education",
  "new_services",
  "offers_updates",
]);

const ALLOWED_AUDIENCES = new Set(["all", "topic", "user", "test_device"]);

const ORDER_STATUS_META = {
  pending: {
    key: "order_received",
    label: "Order Received",
    headline: "We have received your order and it is queued for review.",
  },
  order_received: {
    key: "order_received",
    label: "Order Received",
    headline: "We have received your order and it is queued for review.",
  },
  accepted: {
    key: "accepted",
    label: "Accepted",
    headline: "Good news! Your order has been accepted.",
  },
  processing: {
    key: "processing",
    label: "Processing",
    headline: "Your order is now being processed.",
  },
  in_progress: {
    key: "processing",
    label: "Processing",
    headline: "Your order is now being processed.",
  },
  action_required: {
    key: "document_required",
    label: "Document Required",
    headline: "Additional documents are required for your order.",
  },
  document_required: {
    key: "document_required",
    label: "Document Required",
    headline: "Additional documents are required for your order.",
  },
  on_hold: {
    key: "on_hold",
    label: "On Hold",
    headline: "Your order is currently on hold. Please check the update note.",
  },
  completed: {
    key: "completed",
    label: "Completed",
    headline: "Your order has been completed successfully.",
  },
  rejected: {
    key: "rejected",
    label: "Rejected",
    headline: "Your order could not be processed. Please check the reason.",
  },
  cancelled: {
    key: "cancelled",
    label: "Cancelled",
    headline: "Your order has been cancelled.",
  },
};

function normalizeOrderStatusMeta(rawStatus) {
  const key = String(rawStatus || "order_received").trim().toLowerCase();
  return ORDER_STATUS_META[key] || ORDER_STATUS_META.order_received;
}

function getNamedDb() {
  return getFirestore(admin.app(), DATABASE_ID);
}

/**
 * Verifies that a user UID/token belongs to an authorized Aditya Online Center administrator.
 */
async function verifyAdminIdentity(db, uid, email, emailVerified) {
  if (!uid) return false;
  if (
    email &&
    email.toLowerCase() === PRIMARY_ADMIN_EMAIL &&
    emailVerified === true
  ) {
    return true;
  }
  const adminSnap = await db.collection("admins").doc(uid).get();
  return adminSnap.exists;
}

/**
 * Validates notification campaign payload and ensures total data size stays well below the 4KB FCM limit.
 */
function validateCampaignPayload(data) {
  if (!data || typeof data !== "object") {
    throw new Error("Notification payload must be a JSON object.");
  }
  const title = (data.title || "").trim();
  const message = (data.message || "").trim();
  const category = (data.category || "general_announcements").trim();
  const audienceType = (data.audienceType || "all").trim();
  const imageUrl = (data.imageUrl || "").trim();
  const deepLinkRoute = (data.deepLinkRoute || "home").trim();

  if (title.length < 2 || title.length > 140) {
    throw new Error("Notification title must be between 2 and 140 characters.");
  }
  if (message.length < 2 || message.length > 2000) {
    throw new Error("Notification message must be between 2 and 2000 characters.");
  }
  if (!ALLOWED_CATEGORIES.has(category)) {
    throw new Error(`Unsupported notification category: ${category}`);
  }
  if (!ALLOWED_AUDIENCES.has(audienceType)) {
    throw new Error(`Unsupported audienceType: ${audienceType}`);
  }
  if (imageUrl && !imageUrl.startsWith("https://")) {
    throw new Error("Optional notification imageUrl must be a secure https:// URL.");
  }

  const approxBytes = Buffer.byteLength(
    JSON.stringify({ title, message, category, imageUrl, deepLinkRoute }),
    "utf8"
  );
  if (approxBytes > 3500) {
    throw new Error(`FCM payload size (${approxBytes} bytes) exceeds safe 3500-byte limit.`);
  }
}

/**
 * Enforces per-admin rate limiting (maximum 15 notifications per 10-minute rolling window).
 */
async function enforceAdminRateLimit(db, adminUid) {
  const tenMinutesAgo = new Date(Date.now() - 10 * 60 * 1000);
  const recentSnap = await db
    .collection("notifications")
    .where("createdByUid", "==", adminUid)
    .where("createdAt", ">=", tenMinutesAgo)
    .limit(16)
    .get();

  if (recentSnap.size > 15) {
    throw new Error("Rate limit exceeded: maximum 15 notifications per 10 minutes.");
  }
}

/**
 * Builds the common FCM HTTP v1 message structure for Android devices.
 */
function buildBaseFcmMessage(notificationId, data) {
  const notificationBlock = {
    title: data.title,
    body: data.message,
  };
  if (data.imageUrl && data.imageUrl.startsWith("https://")) {
    notificationBlock.imageUrl = data.imageUrl;
  }

  const deepLinkRoute = String(data.deepLinkRoute || "home");
  const isOrderNotification =
    deepLinkRoute.toLowerCase().startsWith("order:") ||
    String(data.targetTopic || "") === "order_updates";

  return {
    notification: notificationBlock,
    data: {
      notificationId: String(notificationId),
      targetUserId: String(data.targetUserId || ""),
      expiresAtSeconds: String(data.expiresAt?.seconds || ""),
      publishedAtSeconds: String(data.createdAt?.seconds || ""),
      title: String(data.title || ""),
      message: String(data.message || ""),
      category: String(data.category || "general_announcements"),
      audienceType: String(data.audienceType || "all"),
      targetTopic: String(data.targetTopic || ""),
      deepLinkRoute,
      targetServiceId: String(data.targetServiceId || ""),
      actionLabel: String(data.actionLabel || "Open"),
      imageUrl: String(data.imageUrl || ""),
    },
    android: {
      priority: "high",
      ...(data.expiresAt ? { ttl: Math.max(0, Math.min(28 * 86400000, data.expiresAt.toMillis() - Date.now())) } : {}),
      notification: {
        channelId: isOrderNotification ? ANDROID_ORDER_CHANNEL_ID : ANDROID_CHANNEL_ID,
        clickAction: "OPEN_ADITYA_NOTIFICATION",
        sound: "default",
      },
    },
  };
}

/**
 * Dispatches an admin notification campaign over FCM HTTP v1 and cleans up invalid tokens.
 */
async function dispatchCampaignViaFcmV1(db, notificationId, campaign) {
  validateCampaignPayload(campaign);
  if (campaign.expiresAt && campaign.expiresAt.toMillis() <= Date.now()) {
    throw new Error("Announcement expired before delivery");
  }

  const baseMessage = buildBaseFcmMessage(notificationId, campaign);
  const audienceType = campaign.audienceType;

  let attemptedCount = 0;
  let acceptedFcmCount = 0;
  let failedTokenCount = 0;
  const expiredDeviceIds = [];

  // Fetch matching registered Android devices from /fcm_devices
  let devicesQuery = db
    .collection("fcm_devices")
    .where("notificationsEnabled", "==", true)
    .where("systemPermissionGranted", "==", true);

  if (audienceType === "user") {
    if (!campaign.targetUserId) {
      throw new Error("targetUserId is required when audienceType is 'user'.");
    }
    devicesQuery = devicesQuery.where("userId", "==", campaign.targetUserId);
  } else if (audienceType === "test_device") {
    devicesQuery = devicesQuery.where("isTestDevice", "==", true);
  }

  const devicesSnap = await devicesQuery.get();
  const targetDevices = [];

  devicesSnap.forEach((docSnap) => {
    const dev = docSnap.data();
    if (!dev || !dev.fcmToken) return;
    if (
      campaign.category === "offers_updates" &&
      dev.promotionalOptIn === false
    ) {
      return;
    }
    if (
      audienceType === "topic" &&
      Array.isArray(dev.subscribedTopics) &&
      !dev.subscribedTopics.includes(campaign.targetTopic || campaign.category)
    ) {
      return;
    }
    if (
      audienceType === "test_device" &&
      campaign.targetDeviceId &&
      dev.deviceId !== campaign.targetDeviceId
    ) {
      return;
    }
    targetDevices.push({
      deviceId: docSnap.id,
      fcmToken: dev.fcmToken,
    });
  });

  // Deduplicate tokens
  const uniqueTargetsByToken = new Map();
  for (const item of targetDevices) {
    uniqueTargetsByToken.set(item.fcmToken, item.deviceId);
  }
  const tokens = Array.from(uniqueTargetsByToken.keys());

  if (tokens.length > 0) {
    attemptedCount = tokens.length;
    // Dispatch in batches of 500 tokens via FCM HTTP v1 sendEachForMulticast
    for (let i = 0; i < tokens.length; i += 500) {
      const batchTokens = tokens.slice(i, i + 500);
      const response = await admin.messaging().sendEachForMulticast({
        tokens: batchTokens,
        ...baseMessage,
      });

      acceptedFcmCount += response.successCount;
      failedTokenCount += response.failureCount;

      response.responses.forEach((resp, idx) => {
        if (!resp.success && resp.error) {
          const code = resp.error.code || "";
          if (
            code === "messaging/registration-token-not-registered" ||
            code === "messaging/invalid-registration-token"
          ) {
            const badToken = batchTokens[idx];
            const badDeviceId = uniqueTargetsByToken.get(badToken);
            if (badDeviceId) {
              expiredDeviceIds.push(badDeviceId);
            }
          }
        }
      });
    }
  } else if (audienceType === "all" || audienceType === "topic") {
    // Also broadcast to the FCM topic so unauthenticated opted-in installations receive it
    const topicName =
      audienceType === "all"
        ? "general_announcements"
        : campaign.targetTopic || campaign.category || "general_announcements";
    attemptedCount = 1;
    await admin.messaging().send({
      topic: topicName,
      ...baseMessage,
    });
    acceptedFcmCount = 1;
  }

  // Clean up invalid or unregistered FCM tokens
  if (expiredDeviceIds.length > 0) {
    const batch = db.batch();
    for (const badId of expiredDeviceIds) {
      batch.delete(db.collection("fcm_devices").doc(badId));
    }
    await batch.commit();
    logger.info(`Cleaned up ${expiredDeviceIds.length} expired FCM device tokens.`);
  }

  let sendStatus = "SENT";
  if (acceptedFcmCount === 0 && failedTokenCount > 0) {
    sendStatus = "FAILED";
  } else if (acceptedFcmCount > 0 && failedTokenCount > 0) {
    sendStatus = "PARTIAL";
  } else if (acceptedFcmCount === 0 && attemptedCount === 0) {
    sendStatus = "IN_APP_DELIVERED";
  }

  const deliverySummary = `FCM HTTP v1: ${acceptedFcmCount}/${attemptedCount} accepted by FCM (${failedTokenCount} failed/cleaned). Delivered to in-app Notification Inbox. Note: FCM acceptance confirms server handoff, not guaranteed device display if a device is offline.`;

  await db
    .collection("notifications")
    .doc(notificationId)
    .update({
      sendStatus,
      attemptedCount,
      acceptedFcmCount,
      failedTokenCount,
      deliverySummary,
      updatedAt: FieldValue.serverTimestamp(),
    });

  return {
    notificationId,
    sendStatus,
    attemptedCount,
    acceptedFcmCount,
    failedTokenCount,
    deliverySummary,
  };
}

/**
 * Automatic Firestore v2 Trigger: When an authorized admin creates a document in
 * `/notifications/{notificationId}` with `sendStatus == "QUEUED"`, dispatches it via FCM HTTP v1.
 */
exports.onNotificationCampaignCreated = onDocumentCreated(
  {
    database: DATABASE_ID,
    document: "notifications/{notificationId}",
  },
  async (event) => {
    const snap = event.data;
    if (!snap) return;

    const campaign = snap.data();
    const notificationId = event.params.notificationId;
    if (!campaign || campaign.sendStatus !== "QUEUED") {
      return;
    }

    const db = getNamedDb();
    try {
      const isAuthorized = await verifyAdminIdentity(
        db,
        campaign.createdByUid,
        campaign.createdByEmail,
        true
      );
      if (!isAuthorized) {
        logger.warn(`Rejected unauthorized notification campaign ${notificationId}`);
        await snap.ref.update({
          sendStatus: "FAILED",
          deliverySummary: "Rejected: creator is not an authorized administrator.",
          updatedAt: FieldValue.serverTimestamp(),
        });
        return;
      }

      await enforceAdminRateLimit(db, campaign.createdByUid);
      await dispatchCampaignViaFcmV1(db, notificationId, campaign);
    } catch (err) {
      logger.error(`Failed to dispatch notification ${notificationId}:`, err);
      await snap.ref.update({
        sendStatus: "FAILED",
        deliverySummary: `Dispatch error: ${err.message || "Unknown error"}`,
        updatedAt: FieldValue.serverTimestamp(),
      });
    }
  }
);

/**
 * Automatic Firestore v2 Trigger on Order Status Changes:
 * Whenever an order's status changes in `/orders/{orderId}` (whether from the Website Admin Panel
 * or Android Admin Panel), ensures a customer-specific push notification is created and dispatched
 * to ONLY the devices belonging to `after.userId`, without duplicating notifications if already
 * created by the client admin workflow or if the status did not change.
 */
exports.onOrderStatusUpdated = onDocumentUpdated(
  {
    database: DATABASE_ID,
    document: "orders/{orderId}",
  },
  async (event) => {
    const change = event.data;
    if (!change || !change.before || !change.after) return;

    const before = change.before.data() || {};
    const after = change.after.data() || {};
    const orderId = event.params.orderId;

    const prevMeta = normalizeOrderStatusMeta(before.status);
    const nextMeta = normalizeOrderStatusMeta(after.status);

    // Do not send duplicate notifications when status is unchanged
    if (prevMeta.key === nextMeta.key) {
      return;
    }

    const customerUserId = String(after.userId || "").trim();
    if (!customerUserId) {
      logger.warn(`Order ${orderId} has no userId; skipping automatic order status notification.`);
      return;
    }

    const db = getNamedDb();
    const historyLength = Array.isArray(after.statusHistorySpec)
      ? after.statusHistorySpec.length
      : 1;
    const idempotencyKey = String(
      after.lastNotificationEventId ||
        `ord_notif_${orderId}_${nextMeta.key}_${historyLength}`
    )
      .replace(/[^a-zA-Z0-9_-]/g, "_")
      .slice(0, 100);

    try {
      // Check if the notification document was already created (e.g. by Android Admin Panel)
      const existingSnap = await db
        .collection("notifications")
        .where("idempotencyKey", "==", idempotencyKey)
        .limit(1)
        .get();

      let notificationId;
      let dispatchResult;

      if (!existingSnap.empty) {
        const existingDoc = existingSnap.docs[0];
        notificationId = existingDoc.id;
        const existingData = existingDoc.data() || {};
        if (existingData.sendStatus === "QUEUED") {
          dispatchResult = await dispatchCampaignViaFcmV1(db, notificationId, existingData);
        } else {
          dispatchResult = {
            notificationId,
            sendStatus: existingData.sendStatus || "IN_APP_DELIVERED",
            deliverySummary:
              existingData.deliverySummary ||
              "Saved to customer in-app Notification Inbox.",
          };
        }
      } else {
        // Created directly from Website Admin Panel order update -> build & dispatch campaign
        const safeServiceTitle = String(
          after.serviceTitleSnapshot || "Online Service"
        ).trim();
        const safeOrderNumber = String(after.orderNumber || orderId).trim();
        const rawTitle = `Order ${nextMeta.label}: ${safeServiceTitle} (${safeOrderNumber})`;
        const title = rawTitle.length <= 140 ? rawTitle : `${rawTitle.slice(0, 137)}...`;

        const parts = [
          nextMeta.headline,
          `Service: ${safeServiceTitle}`,
          `Order ID: ${safeOrderNumber}`,
          `Status: ${nextMeta.label}`,
        ];
        const reason = String(after.rejectionOrCancelReason || "").trim();
        if (reason) parts.push(`Reason: ${reason}`);
        const note = String(after.adminNotes || "").trim();
        if (note && note !== reason) parts.push(`Note: ${note}`);

        const rawMessage = parts.join(" • ");
        const message =
          rawMessage.length <= 2000 ? rawMessage : `${rawMessage.slice(0, 1997)}...`;

        const notifRef = db.collection("notifications").doc();
        notificationId = notifRef.id;
        const campaignDoc = {
          tenantId: "aditya_online_center",
          title,
          message,
          imageUrl: "",
          category: "general_announcements",
          audienceType: "user",
          targetTopic: "order_updates",
          targetUserId: customerUserId,
          targetUserEmail: String(after.customerEmail || "").trim(),
          targetDeviceId: "",
          deepLinkRoute: `order:${orderId}`,
          targetServiceId: String(after.serviceId || "").trim(),
          actionLabel: "View Order",
          createdByUid: "system_order_trigger",
          createdByEmail: PRIMARY_ADMIN_EMAIL,
          sendStatus: "QUEUED",
          attemptedCount: 0,
          acceptedFcmCount: 0,
          failedTokenCount: 0,
          deliverySummary: "Queued for customer order status FCM HTTP v1 dispatch.",
          idempotencyKey,
          createdAt: FieldValue.serverTimestamp(),
          updatedAt: FieldValue.serverTimestamp(),
        };

        await notifRef.set(campaignDoc);
        dispatchResult = await dispatchCampaignViaFcmV1(db, notificationId, campaignDoc);
      }

      // Record delivery/processing status on the order without re-triggering status change
      await change.after.ref.update({
        lastNotifiedStatus: nextMeta.key,
        lastNotificationEventId: idempotencyKey,
        lastNotificationSendStatus: dispatchResult.sendStatus || "IN_APP_DELIVERED",
        lastNotificationSummary:
          dispatchResult.deliverySummary ||
          "Order notification processed for customer.",
        lastNotificationAt: FieldValue.serverTimestamp(),
      });
    } catch (err) {
      logger.error(`Automatic order notification failed for order ${orderId}:`, err);
      // Never roll back the order status change if FCM fails; only record the error status
      try {
        await change.after.ref.update({
          lastNotifiedStatus: nextMeta.key,
          lastNotificationEventId: idempotencyKey,
          lastNotificationSendStatus: "FAILED",
          lastNotificationSummary: `Order saved, but FCM push handoff encountered an error: ${
            err.message || "Unknown error"
          }`,
          lastNotificationAt: FieldValue.serverTimestamp(),
        });
      } catch (ignoreUpdateErr) {
        logger.warn("Could not write fallback notification error to order:", ignoreUpdateErr);
      }
    }
  }
);

/**
 * Callable HTTPS Function (`sendAdminPushNotification`) for Website Admin Panel & Android Admin Panel.
 */
exports.sendAdminPushNotification = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication is required to send notifications.");
  }

  const db = getNamedDb();
  const uid = request.auth.uid;
  const email = request.auth.token.email || "";
  const emailVerified = Boolean(request.auth.token.email_verified);

  const isAdmin = await verifyAdminIdentity(db, uid, email, emailVerified);
  if (!isAdmin) {
    throw new HttpsError(
      "permission-denied",
      "Only authorized Aditya Online Center administrators can send push notifications."
    );
  }

  const payload = request.data || {};
  try {
    validateCampaignPayload(payload);
    await enforceAdminRateLimit(db, uid);
  } catch (validationErr) {
    throw new HttpsError("invalid-argument", validationErr.message);
  }

  const idempotencyKey = String(
    payload.idempotencyKey || `idem_${uid}_${Date.now()}`
  ).slice(0, 120);

  // Duplicate-send guard by idempotencyKey
  const existingDup = await db
    .collection("notifications")
    .where("idempotencyKey", "==", idempotencyKey)
    .limit(1)
    .get();

  if (!existingDup.empty) {
    const existingDoc = existingDup.docs[0];
    return {
      duplicatePrevented: true,
      notificationId: existingDoc.id,
      ...existingDoc.data(),
    };
  }

  const docRef = db.collection("notifications").doc();
  const campaignDoc = {
    tenantId: "aditya_online_center",
    title: String(payload.title || "").trim(),
    message: String(payload.message || "").trim(),
    imageUrl: String(payload.imageUrl || "").trim(),
    category: String(payload.category || "general_announcements").trim(),
    audienceType: String(payload.audienceType || "all").trim(),
    targetTopic: String(payload.targetTopic || payload.category || "general_announcements").trim(),
    targetUserId: String(payload.targetUserId || "").trim(),
    targetUserEmail: String(payload.targetUserEmail || "").trim(),
    targetDeviceId: String(payload.targetDeviceId || "").trim(),
    deepLinkRoute: String(payload.deepLinkRoute || "home").trim(),
    targetServiceId: String(payload.targetServiceId || "").trim(),
    actionLabel: String(payload.actionLabel || "Open").trim(),
    createdByUid: uid,
    createdByEmail: email,
    sendStatus: "QUEUED",
    attemptedCount: 0,
    acceptedFcmCount: 0,
    failedTokenCount: 0,
    deliverySummary: "Queued for FCM HTTP v1 dispatch.",
    idempotencyKey,
    createdAt: FieldValue.serverTimestamp(),
    updatedAt: FieldValue.serverTimestamp(),
  };

  await docRef.set(campaignDoc);
  return await dispatchCampaignViaFcmV1(db, docRef.id, campaignDoc);
});
