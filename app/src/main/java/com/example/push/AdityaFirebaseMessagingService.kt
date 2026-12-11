package com.example.push

import android.util.Log
import com.example.data.model.PushNotificationCampaign
import com.example.data.repository.NotificationPreferencesRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.example.R

/**
 * Production Firebase Cloud Messaging service for Aditya Online Center.
 *
 * Handles:
 * - FCM token generation and rotation (`onNewToken`), persisting locally in DataStore and
 *   updating `/fcm_devices/{deviceId}` in Firestore when a customer or admin is signed in.
 * - Foreground and data-message push notifications (`onMessageReceived`), respecting the
 *   customer's local topic preferences and posting system notifications + live in-app events.
 */
class AdityaFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM registration token refreshed (length=${token.length})")

        serviceScope.launch {
            runCatching {
                val prefsRepo = NotificationPreferencesRepository(applicationContext)
                prefsRepo.saveFcmToken(token)
                val prefs = prefsRepo.preferencesFlow.first()

                val currentUser = FirebaseAuth.getInstance().currentUser
                if (currentUser != null) {
                    val dbId = applicationContext.getString(R.string.firestore_database_id)
                    val firestore = FirebaseFirestore.getInstance(dbId)
                    val deviceDocId = prefsRepo.buildUserScopedDeviceId(
                        installationId = prefs.installationId,
                        userId = currentUser.uid
                    )
                    val now = FieldValue.serverTimestamp()
                    val payload = mapOf(
                        "deviceId" to deviceDocId,
                        "userId" to currentUser.uid,
                        "userEmail" to (currentUser.email ?: ""),
                        "userName" to (currentUser.displayName ?: "Customer"),
                        "fcmToken" to token,
                        "platform" to "android",
                        "appVersion" to "1.0.0",
                        "notificationsEnabled" to prefs.masterNotificationsEnabled,
                        "systemPermissionGranted" to NotificationChannelHelper.isSystemNotificationPermissionGranted(applicationContext),
                        "promotionalOptIn" to prefs.promotionalOptIn,
                        "subscribedTopics" to prefs.subscribedTopics.toList(),
                        "isTestDevice" to prefs.isRegisteredTestDevice,
                        "lastTokenRefreshAt" to now,
                        "createdAt" to now,
                        "updatedAt" to now
                    )
                    firestore.collection("fcm_devices")
                        .document(deviceDocId)
                        .set(payload, SetOptions.merge())
                }
            }.onFailure { e ->
                Log.w(TAG, "Deferred FCM token Firestore sync until user signs in: ${e.message}")
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val data = remoteMessage.data
        val notificationId = data["notificationId"]
            ?: remoteMessage.messageId
            ?: "fcm_${System.currentTimeMillis()}"
        val title = data["title"]
            ?.takeIf { it.isNotBlank() }
            ?: remoteMessage.notification?.title
            ?: "Aditya Online Center"
        val message = data["message"]
            ?.takeIf { it.isNotBlank() }
            ?: remoteMessage.notification?.body
            ?: ""
        val imageUrl = data["imageUrl"]
            ?.takeIf { it.isNotBlank() }
            ?: remoteMessage.notification?.imageUrl?.toString()
            ?: ""
        val category = data["category"] ?: "general_announcements"
        val audienceType = data["audienceType"] ?: "all"
        val deepLinkRoute = data["deepLinkRoute"] ?: "home"
        val targetServiceId = data["targetServiceId"] ?: ""
        val actionLabel = data["actionLabel"] ?: "Open"

        val expires = data["expiresAtSeconds"]?.toLongOrNull()?.takeIf { it > 0 }
        if (message.isBlank() || (expires != null && expires <= Timestamp.now().seconds)) return

        serviceScope.launch {
            val recipient = if (audienceType == "user") {
                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
                // Older FCM payloads identify the campaign but omit its recipient.
                val targetUid = data["targetUserId"].orEmpty().ifBlank {
                    val db = FirebaseFirestore.getInstance(getString(R.string.firestore_database_id))
                    runCatching {
                        db.collection("notifications").document(notificationId)
                            .get(com.google.firebase.firestore.Source.SERVER).await().getString("targetUserId")
                    }.getOrNull().orEmpty()
                }
                if (targetUid != uid || FirebaseAuth.getInstance().currentUser?.uid != uid) return@launch
                uid
            } else ""
            val prefsRepo = NotificationPreferencesRepository(applicationContext)
            val prefs = prefsRepo.preferencesFlow.first()

            // Cache in local inbox so even logged-out users see received FCM announcements
            val campaign = PushNotificationCampaign(
                id = notificationId,
                title = title,
                message = message,
                imageUrl = imageUrl,
                category = category,
                audienceType = audienceType,
                targetTopic = category,
                deepLinkRoute = deepLinkRoute,
                targetServiceId = targetServiceId,
                actionLabel = actionLabel,
                sendStatus = "SENT",
                deliverySummary = "Received via Firebase Cloud Messaging",
                expiresAt = expires?.let { Timestamp(it, 0) },
                targetUserId = recipient,
                createdAt = data["publishedAtSeconds"]?.toLongOrNull()?.let { Timestamp(it, 0) } ?: Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            prefsRepo.cacheIncomingNotification(campaign)
            _incomingNotifications.tryEmit(campaign)

            // Check user preference before posting an OS notification banner
            val topicAllowed = prefs.subscribedTopics.contains(category) || audienceType == "user" || audienceType == "test_device"
            val promoAllowed = category != "offers_updates" || prefs.promotionalOptIn

            if (prefs.masterNotificationsEnabled && topicAllowed && promoAllowed) {
                val isOrderUpdate = deepLinkRoute.startsWith("order:", ignoreCase = true) ||
                    data["targetTopic"] == "order_updates"
                NotificationChannelHelper.showSystemNotification(
                    context = applicationContext,
                    notificationId = notificationId,
                    title = title,
                    message = message,
                    category = category,
                    deepLinkRoute = deepLinkRoute,
                    targetServiceId = targetServiceId,
                    channelId = if (isOrderUpdate) {
                        NotificationChannelHelper.CHANNEL_ORDERS_ID
                    } else {
                        NotificationChannelHelper.CHANNEL_ANNOUNCEMENTS_ID
                    }
                )
            }
        }
    }

    companion object {
        private const val TAG = "AdityaFCMService"

        private val _incomingNotifications = MutableSharedFlow<PushNotificationCampaign>(extraBufferCapacity = 16)
        val incomingNotifications: SharedFlow<PushNotificationCampaign> = _incomingNotifications.asSharedFlow()
    }
}
