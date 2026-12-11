package com.example.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CustomerNotificationPreferencesState
import com.example.data.model.NotificationTopicCategory
import com.example.data.model.PushNotificationCampaign
import com.example.push.NotificationChannelHelper
import com.google.firebase.Timestamp
import com.google.firebase.messaging.FirebaseMessaging
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

private val Context.notificationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aditya_notification_preferences"
)

/**
 * Manages local notification preferences, installation ID, read/unread notification IDs,
 * cached FCM notifications, and FCM Topic subscriptions (`subscribeToTopic` / `unsubscribeFromTopic`).
 */
class NotificationPreferencesRepository(private val context: Context) {

    private object Keys {
        val INSTALLATION_ID = stringPreferencesKey("installation_id")
        val FCM_TOKEN = stringPreferencesKey("fcm_token")
        val HAS_SEEN_FIRST_LAUNCH_PROMPT = booleanPreferencesKey("has_seen_first_launch_prompt")
        val MASTER_NOTIFICATIONS_ENABLED = booleanPreferencesKey("master_notifications_enabled")
        val PROMOTIONAL_OPT_IN = booleanPreferencesKey("promotional_opt_in")
        val SUBSCRIBED_TOPICS = stringSetPreferencesKey("subscribed_topics")
        val IS_REGISTERED_TEST_DEVICE = booleanPreferencesKey("is_registered_test_device")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at")
        val READ_NOTIFICATION_IDS = stringSetPreferencesKey("read_notification_ids")
        val CACHED_FCM_NOTIFICATIONS_JSON = stringPreferencesKey("cached_fcm_notifications_json")
    }

    val preferencesFlow: Flow<CustomerNotificationPreferencesState> =
        context.notificationDataStore.data.map { prefs ->
            val installationId = prefs[Keys.INSTALLATION_ID] ?: ""
            val subscribed = prefs[Keys.SUBSCRIBED_TOPICS] ?: NotificationTopicCategory.allDefaultKeys
            CustomerNotificationPreferencesState(
                installationId = installationId,
                fcmToken = prefs[Keys.FCM_TOKEN] ?: "",
                hasSeenFirstLaunchPrompt = prefs[Keys.HAS_SEEN_FIRST_LAUNCH_PROMPT] ?: false,
                masterNotificationsEnabled = prefs[Keys.MASTER_NOTIFICATIONS_ENABLED] ?: true,
                systemPermissionGranted = NotificationChannelHelper.isSystemNotificationPermissionGranted(context),
                promotionalOptIn = prefs[Keys.PROMOTIONAL_OPT_IN] ?: true,
                subscribedTopics = subscribed,
                isRegisteredTestDevice = prefs[Keys.IS_REGISTERED_TEST_DEVICE] ?: false,
                lastSyncedAtMillis = prefs[Keys.LAST_SYNCED_AT] ?: 0L
            )
        }

    val localReadNotificationIdsFlow: Flow<Set<String>> =
        context.notificationDataStore.data.map { prefs ->
            prefs[Keys.READ_NOTIFICATION_IDS] ?: emptySet()
        }

    val cachedNotificationsFlow: Flow<List<PushNotificationCampaign>> =
        context.notificationDataStore.data.map { prefs ->
            parseCachedNotifications(prefs[Keys.CACHED_FCM_NOTIFICATIONS_JSON].orEmpty())
        }

    /**
     * Ensures a stable, unique installation ID exists for this Android app install.
     */
    suspend fun ensureInstallationId(): String {
        val current = context.notificationDataStore.data.first()[Keys.INSTALLATION_ID]
        if (!current.isNullOrBlank()) return current

        val generated = "inst_" + UUID.randomUUID().toString().replace("-", "").take(16)
        context.notificationDataStore.edit { prefs ->
            if (prefs[Keys.INSTALLATION_ID].isNullOrBlank()) {
                prefs[Keys.INSTALLATION_ID] = generated
            }
            if (prefs[Keys.SUBSCRIBED_TOPICS] == null) {
                prefs[Keys.SUBSCRIBED_TOPICS] = NotificationTopicCategory.allDefaultKeys
            }
        }
        return context.notificationDataStore.data.first()[Keys.INSTALLATION_ID] ?: generated
    }

    /**
     * Builds a sanitized, deterministic document ID for `/fcm_devices/{deviceId}`
     * scoped to both the device installation and user UID so multiple devices per user
     * and multi-user logins on the same phone never collide.
     */
    fun buildUserScopedDeviceId(installationId: String, userId: String): String {
        val safeInst = installationId.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(28).ifBlank { "android" }
        val safeUid = userId.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(28).ifBlank { "user" }
        return "${safeInst}_${safeUid}"
    }

    suspend fun markFirstLaunchPromptSeen() {
        context.notificationDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_FIRST_LAUNCH_PROMPT] = true
        }
    }

    suspend fun saveFcmToken(token: String) {
        if (token.isBlank()) return
        ensureInstallationId()
        context.notificationDataStore.edit { prefs ->
            prefs[Keys.FCM_TOKEN] = token
            prefs[Keys.LAST_SYNCED_AT] = System.currentTimeMillis()
        }
    }

    /**
     * Fetches the current FCM registration token from FirebaseMessaging SDK (or returns
     * the cached token if running in a local JVM test environment without Google Play Services).
     */
    suspend fun fetchOrGetFcmToken(): String {
        ensureInstallationId()
        val fetched = runCatching {
            FirebaseMessaging.getInstance().token.await()
        }.getOrNull()

        if (!fetched.isNullOrBlank()) {
            saveFcmToken(fetched)
            return fetched
        }
        val existing = context.notificationDataStore.data.first()[Keys.FCM_TOKEN]
        if (!existing.isNullOrBlank()) return existing

        // Fallback deterministic token identifier when Play Services is unavailable (e.g., local JVM test)
        val fallback = "fcm_device_token_" + ensureInstallationId()
        saveFcmToken(fallback)
        return fallback
    }

    suspend fun setMasterNotificationsEnabled(enabled: Boolean) {
        context.notificationDataStore.edit { prefs ->
            prefs[Keys.MASTER_NOTIFICATIONS_ENABLED] = enabled
            prefs[Keys.LAST_SYNCED_AT] = System.currentTimeMillis()
        }
        syncFcmTopicSubscriptions()
    }

    suspend fun setPromotionalOptIn(enabled: Boolean) {
        context.notificationDataStore.edit { prefs ->
            prefs[Keys.PROMOTIONAL_OPT_IN] = enabled
            val currentTopics = (prefs[Keys.SUBSCRIBED_TOPICS] ?: NotificationTopicCategory.allDefaultKeys).toMutableSet()
            if (enabled) {
                currentTopics.add(NotificationTopicCategory.OFFERS_UPDATES.key)
            } else {
                currentTopics.remove(NotificationTopicCategory.OFFERS_UPDATES.key)
            }
            prefs[Keys.SUBSCRIBED_TOPICS] = currentTopics
            prefs[Keys.LAST_SYNCED_AT] = System.currentTimeMillis()
        }
        syncFcmTopicSubscriptions()
    }

    suspend fun toggleTopicSubscription(topicKey: String, subscribed: Boolean) {
        context.notificationDataStore.edit { prefs ->
            val currentTopics = (prefs[Keys.SUBSCRIBED_TOPICS] ?: NotificationTopicCategory.allDefaultKeys).toMutableSet()
            if (subscribed) {
                currentTopics.add(topicKey)
            } else {
                currentTopics.remove(topicKey)
            }
            prefs[Keys.SUBSCRIBED_TOPICS] = currentTopics
            if (topicKey == NotificationTopicCategory.OFFERS_UPDATES.key) {
                prefs[Keys.PROMOTIONAL_OPT_IN] = subscribed
            }
            prefs[Keys.LAST_SYNCED_AT] = System.currentTimeMillis()
        }
        syncFcmTopicSubscriptions()
    }

    suspend fun setRegisteredTestDevice(isTestDevice: Boolean) {
        context.notificationDataStore.edit { prefs ->
            prefs[Keys.IS_REGISTERED_TEST_DEVICE] = isTestDevice
            prefs[Keys.LAST_SYNCED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun markNotificationReadLocally(notificationId: String) {
        if (notificationId.isBlank()) return
        context.notificationDataStore.edit { prefs ->
            val current = (prefs[Keys.READ_NOTIFICATION_IDS] ?: emptySet()).toMutableSet()
            current.add(notificationId)
            prefs[Keys.READ_NOTIFICATION_IDS] = current
        }
    }

    suspend fun markAllNotificationsReadLocally(notificationIds: Collection<String>) {
        if (notificationIds.isEmpty()) return
        context.notificationDataStore.edit { prefs ->
            val current = (prefs[Keys.READ_NOTIFICATION_IDS] ?: emptySet()).toMutableSet()
            current.addAll(notificationIds.filter { it.isNotBlank() })
            prefs[Keys.READ_NOTIFICATION_IDS] = current
        }
    }

    /**
     * Synchronizes Firebase Cloud Messaging topic subscriptions with the user's current
     * preference state and OS permission status.
     */
    suspend fun syncFcmTopicSubscriptions() {
        val state = preferencesFlow.first()
        val messaging = runCatching { FirebaseMessaging.getInstance() }.getOrNull() ?: return

        for (category in NotificationTopicCategory.entries) {
            val shouldSubscribe = state.masterNotificationsEnabled &&
                state.subscribedTopics.contains(category.key) &&
                (!category.isPromotional || state.promotionalOptIn)

            runCatching {
                if (shouldSubscribe) {
                    messaging.subscribeToTopic(category.key).await()
                } else {
                    messaging.unsubscribeFromTopic(category.key).await()
                }
            }.onFailure { e ->
                Log.d(TAG, "Topic sync (${category.key} -> $shouldSubscribe) deferred: ${e.message}")
            }
        }
    }

    /**
     * Caches an incoming foreground/background FCM notification in local DataStore so
     * the in-app Notification Inbox always shows it immediately, even if the user is logged out.
     */
    suspend fun cacheIncomingNotification(campaign: PushNotificationCampaign) {
        context.notificationDataStore.edit { prefs ->
            val existing = parseCachedNotifications(prefs[Keys.CACHED_FCM_NOTIFICATIONS_JSON].orEmpty())
                .filterNot { it.id == campaign.id }
            val updated = (listOf(campaign) + existing).take(40)
            prefs[Keys.CACHED_FCM_NOTIFICATIONS_JSON] = serializeCachedNotifications(updated)
        }
    }

    private fun serializeCachedNotifications(items: List<PushNotificationCampaign>): String {
        val array = JSONArray()
        for (item in items) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("message", item.message)
                put("imageUrl", item.imageUrl)
                put("category", item.category)
                put("audienceType", item.audienceType)
                put("deepLinkRoute", item.deepLinkRoute)
                put("targetServiceId", item.targetServiceId)
                put("actionLabel", item.actionLabel)
                put("expiresAtSeconds", item.expiresAt?.seconds)
                put("targetUserId", item.targetUserId)
                put("createdAtSeconds", item.createdAt?.seconds ?: (System.currentTimeMillis() / 1000))
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun parseCachedNotifications(json: String): List<PushNotificationCampaign> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val seconds = obj.optLong("createdAtSeconds", System.currentTimeMillis() / 1000)
                    add(
                        PushNotificationCampaign(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            message = obj.optString("message"),
                            imageUrl = obj.optString("imageUrl"),
                            category = obj.optString("category", "general_announcements"),
                            audienceType = obj.optString("audienceType", "all"),
                            targetTopic = obj.optString("category", "general_announcements"),
                            deepLinkRoute = obj.optString("deepLinkRoute", "home"),
                            targetServiceId = obj.optString("targetServiceId", ""),
                            actionLabel = obj.optString("actionLabel", "Open"),
                            sendStatus = "SENT",
                            targetUserId = obj.optString("targetUserId", ""),
                            expiresAt = obj.optLong("expiresAtSeconds").takeIf { it > 0 }?.let { Timestamp(it, 0) },
                            createdAt = Timestamp(seconds, 0),
                            updatedAt = Timestamp(seconds, 0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val TAG = "NotifPrefsRepo"
    }
}
