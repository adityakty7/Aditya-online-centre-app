package com.example.push

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlin.random.Random

/**
 * Central helper for creating Android Notification Channels, checking authoritative OS
 * notification permission status, and posting foreground/background notifications with
 * safe deep-link intents.
 */
object NotificationChannelHelper {
    const val CHANNEL_ANNOUNCEMENTS_ID = "aditya_announcements"
    const val CHANNEL_ORDERS_ID = "aditya_order_updates"

    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_DEEP_LINK_ROUTE = "extra_deep_link_route"
    const val EXTRA_TARGET_SERVICE_ID = "extra_target_service_id"
    const val EXTRA_NOTIFICATION_CATEGORY = "extra_notification_category"
    const val EXTRA_NOTIFICATION_TITLE = "extra_notification_title"
    const val EXTRA_NOTIFICATION_MESSAGE = "extra_notification_message"

    /**
     * Creates notification channels on Android 8.0 (API 26) and higher.
     * Safe to invoke multiple times on app launch and from [AdityaFirebaseMessagingService].
     */
    fun ensureChannelsCreated(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val announcementsChannel = NotificationChannel(
            CHANNEL_ANNOUNCEMENTS_ID,
            "Announcements, Jobs & Scholarships",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Updates on government forms, scholarships, new services, and offers from Aditya Online Center."
            enableVibration(true)
        }

        val ordersChannel = NotificationChannel(
            CHANNEL_ORDERS_ID,
            "Order & Document Delivery Updates",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Critical status updates and completed PDF delivery alerts for your orders."
            enableVibration(true)
        }

        manager.createNotificationChannel(announcementsChannel)
        manager.createNotificationChannel(ordersChannel)
    }

    /**
     * Authoritative check for whether the Android OS currently permits showing notifications.
     * Combines `NotificationManagerCompat.areNotificationsEnabled()` with Android 13+
     * `POST_NOTIFICATIONS` runtime permission check.
     */
    fun isSystemNotificationPermissionGranted(context: Context): Boolean {
        val areEnabledInManager = runCatching {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }.getOrDefault(false)

        if (!areEnabledInManager) return false

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Builds a deep-link [PendingIntent] that launches [MainActivity] and routes to the
     * target screen or service when the user taps the notification.
     */
    fun buildDeepLinkPendingIntent(
        context: Context,
        notificationId: String,
        deepLinkRoute: String,
        targetServiceId: String,
        category: String,
        title: String,
        message: String
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(EXTRA_DEEP_LINK_ROUTE, deepLinkRoute)
            putExtra(EXTRA_TARGET_SERVICE_ID, targetServiceId)
            putExtra(EXTRA_NOTIFICATION_CATEGORY, category)
            putExtra(EXTRA_NOTIFICATION_TITLE, title)
            putExtra(EXTRA_NOTIFICATION_MESSAGE, message)
        }
        val requestCode = (notificationId.hashCode() and 0x7FFFFFFF).takeIf { it != 0 }
            ?: Random.nextInt(1000, 999999)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getActivity(context, requestCode, intent, flags)
    }

    /**
     * Posts a system notification if and only if system notification permission is granted.
     */
    fun showSystemNotification(
        context: Context,
        notificationId: String,
        title: String,
        message: String,
        category: String = "general_announcements",
        deepLinkRoute: String = "home",
        targetServiceId: String = "",
        channelId: String = CHANNEL_ANNOUNCEMENTS_ID
    ): Boolean {
        ensureChannelsCreated(context)
        if (!isSystemNotificationPermissionGranted(context)) {
            return false
        }

        val pendingIntent = buildDeepLinkPendingIntent(
            context = context,
            notificationId = notificationId,
            deepLinkRoute = deepLinkRoute,
            targetServiceId = targetServiceId,
            category = category,
            title = title,
            message = message
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val numericId = (notificationId.hashCode() and 0x7FFFFFFF).takeIf { it != 0 }
            ?: Random.nextInt(1000, 999999)

        return runCatching {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(context).notify(numericId, builder.build())
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }
}
