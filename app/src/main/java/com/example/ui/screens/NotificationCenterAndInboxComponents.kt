package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.CustomerNotificationPreferencesState
import com.example.data.model.FcmDeviceRegistration
import com.example.data.model.NotificationAudienceType
import com.example.data.model.NotificationTopicCategory
import com.example.data.model.PushNotificationCampaign
import com.example.data.model.ServiceItem
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

private val NotifNavyBg = Color(0xFF060B1E)
private val NotifCardBg = Color(0xFF0B1536)
private val NotifCardElevated = Color(0xFF101F4C)
private val NotifElectricBlue = Color(0xFF2563EB)
private val NotifCyan = Color(0xFF22D3EE)
private val NotifViolet = Color(0xFFA855F7)
private val NotifEmerald = Color(0xFF10B981)
private val NotifAmber = Color(0xFFF59E0B)
private val NotifRose = Color(0xFFF43F5E)
private val NotifTextWhite = Color(0xFFF8FAFC)
private val NotifTextMuted = Color(0xFF94A3B8)

private fun formatCampaignTimestamp(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    return runCatching {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(ts.toDate())
    }.getOrDefault("Recently")
}

/**
 * Polite first-launch rationale dialog explaining the benefits of push notifications
 * before requesting Android 13+ `POST_NOTIFICATIONS` permission.
 * Never blocks app usage if dismissed or denied.
 */
@Composable
fun FirstLaunchNotificationRationaleDialog(
    isHindi: Boolean,
    onAllowClicked: () -> Unit,
    onDismissClicked: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissClicked,
        containerColor = NotifCardBg,
        titleContentColor = NotifTextWhite,
        textContentColor = NotifTextMuted,
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(NotifElectricBlue, NotifViolet))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Notifications",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = if (isHindi) "महत्वपूर्ण अलर्ट और अपडेट प्राप्त करें" else "Stay Updated with Aditya Online Center",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isHindi) {
                        "नोटिफिकेशन ऑन करने से आपको समय पर ये महत्वपूर्ण जानकारियां मिलेंगी:"
                    } else {
                        "Enable notifications to receive timely alerts directly on your phone:"
                    },
                    color = NotifTextWhite.copy(alpha = 0.9f),
                    fontSize = 13.sp
                )
                Text(
                    text = if (isHindi) {
                        "• बिहार पोस्ट-मैट्रिक व NSP छात्रवृत्ति की अंतिम तिथियां\n" +
                            "• BSSC, BPSC, रेलवे एवं पुलिस भर्ती फॉर्म अलर्ट\n" +
                            "• आपके ऑर्डर और तैयार पीडीएफ डॉक्यूमेंट की तुरंत सूचना"
                    } else {
                        "• Bihar Scholarship & NSP portal deadlines\n" +
                            "• BSSC, BPSC, Railway & Government Job form alerts\n" +
                            "• Instant updates when your ordered PDF document is ready"
                    },
                    color = NotifTextMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Text(
                    text = if (isHindi) {
                        "आप प्रोफाइल सेटिंग्स से कभी भी अपनी पसंद की श्रेणियां बंद या चालू कर सकते हैं।"
                    } else {
                        "You can customize or turn off specific notification topics anytime in Profile & Help."
                    },
                    color = NotifCyan,
                    fontSize = 11.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAllowClicked,
                colors = ButtonDefaults.buttonColors(containerColor = NotifElectricBlue),
                modifier = Modifier.testTag("first_launch_enable_notifications_button")
            ) {
                Text(
                    text = if (isHindi) "नोटिफिकेशन चालू करें" else "Enable Notifications",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissClicked,
                modifier = Modifier.testTag("first_launch_skip_notifications_button")
            ) {
                Text(
                    text = if (isHindi) "अभी नहीं" else "Not Now",
                    color = NotifTextMuted
                )
            }
        }
    )
}

/**
 * Customer Notification Inbox modal displaying announcements, category filter chips,
 * read/unread state, "Mark all as read", and deep-link navigation buttons.
 */
@Composable
fun CustomerNotificationInboxDialog(
    isHindi: Boolean,
    notifications: List<PushNotificationCampaign>,
    readNotificationIds: Set<String>,
    onMarkAsRead: (String) -> Unit,
    onMarkAllAsRead: () -> Unit,
    onOpenDeepLink: (PushNotificationCampaign) -> Unit,
    onOpenPreferences: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCategoryFilter by rememberSaveable { mutableStateOf("all") }

    val filteredNotifications = remember(notifications, selectedCategoryFilter) {
        if (selectedCategoryFilter == "all") {
            notifications
        } else {
            notifications.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
        }
    }

    val unreadCount = remember(notifications, readNotificationIds) {
        notifications.count { it.id.isNotBlank() && it.id !in readNotificationIds }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(NotifCyan.copy(alpha = 0.6f), NotifViolet.copy(alpha = 0.6f))),
                    shape = RoundedCornerShape(24.dp)
                )
                .testTag("customer_notification_inbox_dialog"),
            color = NotifNavyBg
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0E1B4D), Color(0xFF1E1B4B))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(NotifElectricBlue.copy(alpha = 0.25f))
                                .border(1.dp, NotifCyan.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = NotifCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "नोटिफिकेशन इनबॉक्स" else "Notification Inbox",
                                    color = NotifTextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                if (unreadCount > 0) {
                                    Surface(
                                        color = NotifRose,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.testTag("inbox_unread_count_badge")
                                    ) {
                                        Text(
                                            text = "$unreadCount new",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (isHindi) {
                                    "सरकारी फॉर्म, छात्रवृत्ति और नई सेवाओं की आधिकारिक सूचनाएं"
                                } else {
                                    "Official updates, scholarships, gov jobs & service alerts"
                                },
                                color = NotifTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("inbox_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Inbox",
                            tint = NotifTextWhite
                        )
                    }
                }

                // Action Row: Category filter + Mark all read + Settings
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NotifCardBg)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onOpenPreferences,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("inbox_open_preferences_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Notification Preferences",
                                tint = NotifCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHindi) "नोटिफिकेशन सेटिंग्स" else "Topic Preferences",
                                color = NotifCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (unreadCount > 0) {
                            OutlinedButton(
                                onClick = onMarkAllAsRead,
                                border = BorderStroke(1.dp, NotifCyan.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("inbox_mark_all_read_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DoneAll,
                                    contentDescription = "Mark all as read",
                                    tint = NotifCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isHindi) "सभी पढ़े गए चिह्नित करें" else "Mark all as read",
                                    color = NotifTextWhite,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategoryFilter == "all",
                            onClick = { selectedCategoryFilter = "all" },
                            label = {
                                Text(
                                    text = if (isHindi) "सभी (${notifications.size})" else "All (${notifications.size})",
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NotifElectricBlue,
                                selectedLabelColor = Color.White,
                                containerColor = NotifCardElevated,
                                labelColor = NotifTextMuted
                            )
                        )
                        NotificationTopicCategory.entries.forEach { topic ->
                            FilterChip(
                                selected = selectedCategoryFilter == topic.key,
                                onClick = { selectedCategoryFilter = topic.key },
                                label = {
                                    Text(
                                        text = if (isHindi) topic.labelHi else topic.labelEn,
                                        fontSize = 12.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NotifElectricBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = NotifCardElevated,
                                    labelColor = NotifTextMuted
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                if (filteredNotifications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsOff,
                                contentDescription = "No notifications",
                                tint = NotifTextMuted,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = if (isHindi) "कोई नोटिफिकेशन उपलब्ध नहीं है" else "No notifications in this category yet",
                                color = NotifTextWhite,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (isHindi) {
                                    "जब भी आदित्य ऑनलाइन सेंटर से कोई नई सरकारी योजना, फॉर्म या छात्रवृत्ति अपडेट आएगी, वह यहाँ दिखाई देगी।"
                                } else {
                                    "New announcements about government forms, Bihar scholarships, and center updates will appear here."
                                },
                                color = NotifTextMuted,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredNotifications, key = { it.id.ifBlank { it.title } }) { item ->
                            val isRead = item.id in readNotificationIds
                            val topicMeta = NotificationTopicCategory.fromKey(item.category)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = if (isRead) 1.dp else 1.5.dp,
                                        color = if (isRead) {
                                            Color.White.copy(alpha = 0.1f)
                                        } else {
                                            NotifCyan.copy(alpha = 0.75f)
                                        },
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .testTag("inbox_notification_card_${item.id}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isRead) NotifCardBg else NotifCardElevated
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (!isRead) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(9.dp)
                                                        .clip(CircleShape)
                                                        .background(NotifCyan)
                                                        .testTag("inbox_unread_indicator_${item.id}")
                                                )
                                            }
                                            Surface(
                                                color = NotifElectricBlue.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, NotifCyan.copy(alpha = 0.4f))
                                            ) {
                                                Text(
                                                    text = if (isHindi) topicMeta.labelHi else topicMeta.labelEn,
                                                    color = NotifCyan,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = formatCampaignTimestamp(item.createdAt),
                                            color = NotifTextMuted,
                                            fontSize = 11.sp
                                        )
                                    }

                                    Text(
                                        text = item.title,
                                        color = NotifTextWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )

                                    Text(
                                        text = item.message,
                                        color = NotifTextWhite.copy(alpha = 0.85f),
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )

                                    if (item.imageUrl.startsWith("https://")) {
                                        AsyncImage(
                                            model = item.imageUrl,
                                            contentDescription = item.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(140.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (!isRead) {
                                            TextButton(
                                                onClick = { onMarkAsRead(item.id) },
                                                modifier = Modifier.testTag("inbox_mark_read_${item.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Mark as read",
                                                    tint = NotifEmerald,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isHindi) "पढ़ा गया चिह्नित करें" else "Mark as read",
                                                    color = NotifEmerald,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = if (isHindi) "✓ पढ़ा जा चुका है" else "✓ Read",
                                                color = NotifTextMuted,
                                                fontSize = 12.sp
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                onMarkAsRead(item.id)
                                                onOpenDeepLink(item)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = NotifElectricBlue),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("inbox_open_deeplink_${item.id}")
                                        ) {
                                            Text(
                                                text = item.actionLabel.ifBlank {
                                                    if (isHindi) "सेवा देखें" else "Open"
                                                },
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Customer Notification Settings & Topic Preferences Card embedded inside `ProfileAndHelpScreen`.
 *
 * Strictly verifies Android system notification permission before reporting notifications as active.
 */
@Composable
fun CustomerNotificationPreferencesCard(
    isHindi: Boolean,
    preferencesState: CustomerNotificationPreferencesState,
    onRequestOrOpenSystemPermission: () -> Unit,
    onMasterToggleChanged: (Boolean) -> Unit,
    onPromotionalToggleChanged: (Boolean) -> Unit,
    onTopicToggleChanged: (String, Boolean) -> Unit
) {
    val systemGranted = preferencesState.systemPermissionGranted
    val effectivelyActive = preferencesState.isEffectivelyEnabled

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(NotifCyan.copy(alpha = 0.55f), NotifViolet.copy(alpha = 0.55f))
                ),
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("profile_notification_preferences_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NotifCardBg)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(NotifElectricBlue, NotifViolet))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (effectivelyActive) {
                                Icons.Default.NotificationsActive
                            } else {
                                Icons.Default.NotificationsOff
                            },
                            contentDescription = "Push Notification Settings",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isHindi) "पुश नोटिफिकेशन एवं अलर्ट सेटिंग्स" else "Push Notifications & Topic Alerts",
                            color = NotifTextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (isHindi) {
                                "सरकारी नौकरी, छात्रवृत्ति और ऑर्डर अपडेट नियंत्रित करें"
                            } else {
                                "Manage system permission, job/scholarship topics & offers"
                            },
                            color = NotifTextMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                // Authoritative System Status Badge
                Surface(
                    color = if (effectivelyActive) {
                        NotifEmerald.copy(alpha = 0.2f)
                    } else {
                        NotifAmber.copy(alpha = 0.2f)
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        if (effectivelyActive) NotifEmerald else NotifAmber
                    ),
                    modifier = Modifier.testTag("profile_notification_status_badge")
                ) {
                    Text(
                        text = when {
                            !systemGranted -> if (isHindi) "सिस्टम अनुमति बंद" else "OS Permission Off"
                            !preferencesState.masterNotificationsEnabled -> if (isHindi) "बंद है" else "Paused"
                            else -> if (isHindi) "सक्रिय" else "Enabled"
                        },
                        color = if (effectivelyActive) NotifEmerald else NotifAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // System Permission Banner (never claims enabled if Android OS permission is denied)
            Surface(
                color = NotifCardElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (systemGranted) NotifEmerald.copy(alpha = 0.4f) else NotifAmber.copy(alpha = 0.6f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (systemGranted) {
                                if (isHindi) "एंड्रॉइड सिस्टम नोटिफिकेशन अनुमति: चालू" else "Android System Notification Permission: Granted"
                            } else {
                                if (isHindi) "एंड्रॉइड सिस्टम नोटिफिकेशन अनुमति: बंद है" else "Android System Notification Permission: Denied / Not Granted"
                            },
                            color = if (systemGranted) NotifEmerald else NotifAmber,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (systemGranted) {
                                if (isHindi) {
                                    "आपका फ़ोन आदित्य ऑनलाइन सेंटर से पुश नोटिफिकेशन प्राप्त करने के लिए तैयार है।"
                                } else {
                                    "Your phone is authorized to display push notifications from Aditya Online Center."
                                }
                            } else {
                                if (isHindi) {
                                    "सिस्टम अनुमति बंद होने पर फोन की स्क्रीन पर पॉप-अप अलर्ट नहीं दिखेंगे। कृपया अनुमति दें।"
                                } else {
                                    "Push notifications cannot appear on your lock screen until Android system permission is granted."
                                }
                            },
                            color = NotifTextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = onRequestOrOpenSystemPermission,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (systemGranted) NotifCardBg else NotifElectricBlue
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("profile_notification_permission_button")
                    ) {
                        Text(
                            text = if (systemGranted) {
                                if (isHindi) "सिस्टम सेटिंग्स" else "OS Settings"
                            } else {
                                if (isHindi) "अनुमति दें" else "Allow Now"
                            },
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Master App Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NotifCardElevated.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "पुश नोटिफिकेशन प्राप्त करें" else "Receive Push Notifications",
                        color = NotifTextWhite,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (isHindi) {
                            "सभी चुनी गई श्रेणियों के लिए मुख्य स्विच"
                        } else {
                            "Master switch for subscribed announcement topics"
                        },
                        color = NotifTextMuted,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = preferencesState.masterNotificationsEnabled,
                    onCheckedChange = onMasterToggleChanged,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NotifElectricBlue
                    ),
                    modifier = Modifier.testTag("profile_master_notifications_switch")
                )
            }

            // Promotional Opt-In Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NotifCardElevated.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "प्रमोशनल ऑफ़र एवं छूट अलर्ट" else "Promotional Offers & Discounts",
                        color = NotifTextWhite,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (isHindi) {
                            "वैकल्पिक ऑफ़र (आपके ऑर्डर व पीडीएफ डिलीवरी अपडेट हमेशा चालू रहेंगे)"
                        } else {
                            "Optional offers (Order status & PDF delivery updates remain active)"
                        },
                        color = NotifTextMuted,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = preferencesState.promotionalOptIn,
                    onCheckedChange = onPromotionalToggleChanged,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NotifViolet
                    ),
                    modifier = Modifier.testTag("profile_promotional_notifications_switch")
                )
            }

            Text(
                text = if (isHindi) "श्रेणी अनुसार अलर्ट चुनें (FCM Topics):" else "Notification Topic Subscriptions:",
                color = NotifCyan,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )

            // Individual Category Topic Toggles
            NotificationTopicCategory.entries.forEach { category ->
                val isSubscribed = preferencesState.subscribedTopics.contains(category.key)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.03f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) category.labelHi else category.labelEn,
                            color = NotifTextWhite,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (isHindi) category.descriptionHi else category.descriptionEn,
                            color = NotifTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = isSubscribed,
                        onCheckedChange = { checked -> onTopicToggleChanged(category.key, checked) },
                        enabled = preferencesState.masterNotificationsEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NotifElectricBlue
                        ),
                        modifier = Modifier.testTag("profile_topic_toggle_${category.key}")
                    )
                }
            }
        }
    }
}

/**
 * Complete Admin Notification Center Tab inside `AdminDashboardScreen`.
 *
 * Includes:
 * 1. Authorized Admin Test Device registration & registered device count summary.
 * 2. Compose Notification Form with Category, Audience (`all`, `topic`, `user`, `test_device`),
 *    Deep-Link screen/service picker, optional HTTPS image URL, and live preview card.
 * 3. Explicit Confirmation Dialog before sending + duplicate-send guard.
 * 4. Notification History & Audit Table distinguishing FCM server acceptance from device display,
 *    with full details view and confirmed Resend action.
 */
@Composable
fun AdminNotificationCenterTab(
    isHindi: Boolean,
    services: List<ServiceItem>,
    notificationHistory: List<PushNotificationCampaign>,
    registeredDevices: List<FcmDeviceRegistration>,
    isSending: Boolean,
    isCurrentDeviceTestDevice: Boolean,
    onRegisterCurrentDeviceAsTestDevice: () -> Unit,
    onSendNotification: (
        title: String,
        message: String,
        imageUrl: String,
        category: String,
        audienceType: String,
        targetTopic: String,
        targetUserId: String,
        targetUserEmail: String,
        targetDeviceId: String,
        deepLinkRoute: String,
        targetServiceId: String,
        actionLabel: String,
        idempotencyKey: String
    ) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var imageUrl by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(NotificationTopicCategory.GENERAL_ANNOUNCEMENTS.key) }
    var selectedAudience by rememberSaveable { mutableStateOf(NotificationAudienceType.ALL_USERS.key) }
    var targetUserId by rememberSaveable { mutableStateOf("") }
    var targetUserEmail by rememberSaveable { mutableStateOf("") }
    var targetDeviceId by rememberSaveable { mutableStateOf("") }
    var selectedDeepLinkType by rememberSaveable { mutableStateOf("home") }
    var selectedServiceId by rememberSaveable { mutableStateOf("") }
    var actionLabel by rememberSaveable { mutableStateOf("Open Service") }
    var draftIdempotencyKey by rememberSaveable {
        mutableStateOf("idem_${UUID.randomUUID().toString().replace("-", "").take(12)}")
    }

    var showSendConfirmDialog by remember { mutableStateOf(false) }
    var inspectingNotification by remember { mutableStateOf<PushNotificationCampaign?>(null) }
    var confirmingResendItem by remember { mutableStateOf<PushNotificationCampaign?>(null) }

    val activeServices = remember(services) {
        services.filter { it.active && !it.isArchived }
    }

    val effectiveDeepLinkRoute = remember(selectedDeepLinkType, selectedServiceId) {
        if (selectedDeepLinkType == "service" && selectedServiceId.isNotBlank()) {
            "service:$selectedServiceId"
        } else {
            selectedDeepLinkType
        }
    }

    val audienceSummaryText = remember(
        selectedAudience,
        selectedCategory,
        targetUserId,
        targetUserEmail,
        targetDeviceId,
        registeredDevices
    ) {
        val catLabel = NotificationTopicCategory.fromKey(selectedCategory).labelEn
        when (selectedAudience) {
            "all" -> "All opted-in Android installations + FCM Topic 'general_announcements' (${maxOf(1, registeredDevices.count { it.notificationsEnabled })} registered device(s))"
            "topic" -> "Subscribers of topic '$catLabel' (${selectedCategory})"
            "user" -> "Specific customer: ${targetUserEmail.ifBlank { targetUserId.ifBlank { "(enter UID or email)" } }}"
            "test_device" -> "Authorized Admin Test Device(s) (${registeredDevices.count { it.isTestDevice }} registered)"
            else -> "All opted-in users"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_notification_center_tab"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Admin Test Device & Architecture Status Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NotifCyan.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NotifCardBg)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "FCM HTTP v1 Security",
                            tint = NotifCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "Firebase Cloud Messaging (FCM HTTP v1) • Admin Dispatcher",
                                color = NotifTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Project: gen-lang-client-0774506168 • Registered Devices: ${registeredDevices.size} • Test Devices: ${registeredDevices.count { it.isTestDevice }}",
                                color = NotifTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onRegisterCurrentDeviceAsTestDevice,
                        border = BorderStroke(1.dp, if (isCurrentDeviceTestDevice) NotifEmerald else NotifCyan),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("admin_register_test_device_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = if (isCurrentDeviceTestDevice) NotifEmerald else NotifCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCurrentDeviceTestDevice) "Test Device Active" else "Register Test Phone",
                            color = if (isCurrentDeviceTestDevice) NotifEmerald else NotifCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 2. Compose Push Notification Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(NotifElectricBlue, NotifViolet)),
                    shape = RoundedCornerShape(20.dp)
                ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NotifCardBg)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = NotifCyan
                    )
                    Text(
                        text = if (isHindi) "नया पुश नोटिफिकेशन भेजें" else "Compose Push Notification",
                        color = NotifTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }

                // Quick Templates Bar for common Aditya Online Center announcements
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            title = "Bihar Post-Matric Scholarship 2026 Last Date Alert"
                            message = "Apply for Bihar PMS & NSP Scholarship at Aditya Online Center, Kateya. Bring Income, Caste, Residence & Bonafide certificates."
                            selectedCategory = NotificationTopicCategory.SCHOLARSHIPS.key
                            selectedAudience = NotificationAudienceType.TOPIC_SUBSCRIBERS.key
                            selectedDeepLinkType = "service"
                            selectedServiceId = "svc_bihar_scholarship"
                            actionLabel = "Apply Scholarship"
                            draftIdempotencyKey = "idem_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                        },
                        border = BorderStroke(1.dp, NotifCyan.copy(alpha = 0.4f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("admin_notif_template_scholarship")
                    ) {
                        Text("Template: Scholarship Alert", color = NotifCyan, fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            title = "New BSSC / Railway Online Form Filling Started"
                            message = "Online applications are now open! Visit Aditya Online Center or apply via the app for instant photo/sign resizing and error-free form submission."
                            selectedCategory = NotificationTopicCategory.GOV_JOBS.key
                            selectedAudience = NotificationAudienceType.ALL_USERS.key
                            selectedDeepLinkType = "service"
                            selectedServiceId = "svc_gov_exam_form"
                            actionLabel = "Fill Exam Form"
                            draftIdempotencyKey = "idem_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                        },
                        border = BorderStroke(1.dp, NotifViolet.copy(alpha = 0.4f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("admin_notif_template_gov_job")
                    ) {
                        Text("Template: Gov Job Alert", color = NotifViolet, fontSize = 11.sp)
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it.take(140)
                        draftIdempotencyKey = "idem_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                    },
                    label = { Text("Notification Title (2–140 chars) *") },
                    placeholder = { Text("e.g., Bihar Scholarship 2026 Portal Open") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NotifTextWhite,
                        unfocusedTextColor = NotifTextWhite,
                        focusedBorderColor = NotifCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        focusedLabelColor = NotifCyan,
                        unfocusedLabelColor = NotifTextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notif_title_input")
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = {
                        message = it.take(2000)
                        draftIdempotencyKey = "idem_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                    },
                    label = { Text("Notification Message / Body (2–2000 chars) *") },
                    placeholder = { Text("Enter clear details about the service, deadline, or announcement...") },
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NotifTextWhite,
                        unfocusedTextColor = NotifTextWhite,
                        focusedBorderColor = NotifCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        focusedLabelColor = NotifCyan,
                        unfocusedLabelColor = NotifTextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notif_message_input")
                )

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it.trim() },
                    label = { Text("Optional Image URL (https://...)") },
                    placeholder = { Text("https://images.unsplash.com/...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NotifTextWhite,
                        unfocusedTextColor = NotifTextWhite,
                        focusedBorderColor = NotifCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        focusedLabelColor = NotifCyan,
                        unfocusedLabelColor = NotifTextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notif_image_input")
                )

                // Category Selector
                Text(
                    text = "1. Select Notification Category:",
                    color = NotifCyan,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NotificationTopicCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.key,
                            onClick = { selectedCategory = cat.key },
                            label = { Text(cat.labelEn, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NotifElectricBlue,
                                selectedLabelColor = Color.White,
                                containerColor = NotifCardElevated,
                                labelColor = NotifTextMuted
                            ),
                            modifier = Modifier.testTag("admin_notif_category_${cat.key}")
                        )
                    }
                }

                // Audience Selector
                Text(
                    text = "2. Select Target Audience:",
                    color = NotifCyan,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NotificationAudienceType.entries.forEach { aud ->
                        FilterChip(
                            selected = selectedAudience == aud.key,
                            onClick = { selectedAudience = aud.key },
                            label = { Text(aud.labelEn, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NotifViolet,
                                selectedLabelColor = Color.White,
                                containerColor = NotifCardElevated,
                                labelColor = NotifTextMuted
                            ),
                            modifier = Modifier.testTag("admin_notif_audience_${aud.key}")
                        )
                    }
                }

                if (selectedAudience == NotificationAudienceType.SPECIFIC_USER.key) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = targetUserId,
                            onValueChange = { targetUserId = it.trim() },
                            label = { Text("Customer UID") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = NotifTextWhite,
                                unfocusedTextColor = NotifTextWhite,
                                focusedBorderColor = NotifCyan,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_notif_target_user_input")
                        )
                        OutlinedTextField(
                            value = targetUserEmail,
                            onValueChange = { targetUserEmail = it.trim() },
                            label = { Text("Or Customer Email") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = NotifTextWhite,
                                unfocusedTextColor = NotifTextWhite,
                                focusedBorderColor = NotifCyan,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_notif_target_email_input")
                        )
                    }
                }

                if (selectedAudience == NotificationAudienceType.TEST_DEVICE.key) {
                    OutlinedTextField(
                        value = targetDeviceId,
                        onValueChange = { targetDeviceId = it.trim() },
                        label = { Text("Optional Test Device ID (leave blank for all registered admin test phones)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = NotifTextWhite,
                            unfocusedTextColor = NotifTextWhite,
                            focusedBorderColor = NotifCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notif_target_device_input")
                    )
                }

                // Deep Link Target Selector
                Text(
                    text = "3. Notification Tap Deep-Link Destination:",
                    color = NotifCyan,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "home" to "Home Screen",
                        "service" to "Specific Service",
                        "services" to "All Services",
                        "my_orders" to "My Orders",
                        "profile" to "Profile & Help"
                    ).forEach { (routeKey, label) ->
                        FilterChip(
                            selected = selectedDeepLinkType == routeKey,
                            onClick = {
                                selectedDeepLinkType = routeKey
                                if (routeKey == "service" && selectedServiceId.isBlank()) {
                                    selectedServiceId = activeServices.firstOrNull()?.id.orEmpty()
                                }
                            },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NotifElectricBlue,
                                selectedLabelColor = Color.White,
                                containerColor = NotifCardElevated,
                                labelColor = NotifTextMuted
                            ),
                            modifier = Modifier.testTag("admin_notif_deeplink_$routeKey")
                        )
                    }
                }

                if (selectedDeepLinkType == "service") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeServices.forEach { svc ->
                            FilterChip(
                                selected = selectedServiceId == svc.id,
                                onClick = { selectedServiceId = svc.id },
                                label = { Text(svc.title.take(30), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NotifCyan.copy(alpha = 0.25f),
                                    selectedLabelColor = NotifCyan,
                                    containerColor = NotifCardElevated,
                                    labelColor = NotifTextMuted
                                ),
                                modifier = Modifier.testTag("admin_notif_service_chip_${svc.id}")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = actionLabel,
                    onValueChange = { actionLabel = it.take(40) },
                    label = { Text("Action Button Text") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NotifTextWhite,
                        unfocusedTextColor = NotifTextWhite,
                        focusedBorderColor = NotifCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notif_action_label_input")
                )

                // 3. Live Notification Preview Card
                Surface(
                    color = NotifCardElevated,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NotifCyan.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notif_live_preview_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "LIVE ANDROID NOTIFICATION PREVIEW",
                                color = NotifCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Route: $effectiveDeepLinkRoute",
                                color = NotifTextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = title.ifBlank { "Your Notification Title Will Appear Here" },
                            color = NotifTextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = message.ifBlank {
                                "Your announcement message preview will be shown here exactly as customers see it on their phones."
                            },
                            color = NotifTextWhite.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Audience: $audienceSummaryText",
                            color = NotifAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Button(
                    onClick = { showSendConfirmDialog = true },
                    enabled = !isSending && title.trim().length >= 2 && message.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = NotifElectricBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_notif_send_button")
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Dispatching via FCM HTTP v1...", color = Color.White)
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "समीक्षा करें और अभी भेजें (Send Now)" else "Review & Send Notification Now",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // 4. Notification History & Delivery Audit Log
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NotifCardBg)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isHindi) "नोटिफिकेशन इतिहास (Notification History)" else "Notification History & Delivery Log",
                            color = NotifTextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Note: Accepted FCM count reflects server handoff to Firebase Cloud Messaging, not guaranteed display on offline devices.",
                            color = NotifTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Surface(
                        color = NotifCardElevated,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${notificationHistory.size} total",
                            color = NotifCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                notificationHistory.forEach { item ->
                    val statusColor = when (item.sendStatus) {
                        "SENT", "IN_APP_DELIVERED" -> NotifEmerald
                        "PARTIAL", "QUEUED" -> NotifAmber
                        else -> NotifRose
                    }

                    Surface(
                        color = NotifCardElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notif_history_item_${item.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    color = NotifTextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    color = statusColor.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, statusColor)
                                ) {
                                    Text(
                                        text = item.sendStatus,
                                        color = statusColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = item.message,
                                color = NotifTextMuted,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Audience: ${item.audienceType.uppercase()} (${item.targetTopic.ifBlank { item.category }})",
                                    color = NotifCyan,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "Attempted: ${item.attemptedCount} • Accepted FCM: ${item.acceptedFcmCount} • Failed: ${item.failedTokenCount}",
                                    color = NotifTextWhite.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "By ${item.createdByEmail.ifBlank { "Admin" }} • ${formatCampaignTimestamp(item.createdAt)}",
                                    color = NotifTextMuted,
                                    fontSize = 11.sp
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(
                                        onClick = { inspectingNotification = item },
                                        modifier = Modifier.testTag("admin_notif_details_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = NotifCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Details", color = NotifCyan, fontSize = 11.sp)
                                    }

                                    OutlinedButton(
                                        onClick = { confirmingResendItem = item },
                                        border = BorderStroke(1.dp, NotifViolet.copy(alpha = 0.6f)),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("admin_notif_resend_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            tint = NotifViolet,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Resend", color = NotifTextWhite, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation Dialog Before Sending New Notification
    if (showSendConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showSendConfirmDialog = false },
            containerColor = NotifCardBg,
            titleContentColor = NotifTextWhite,
            textContentColor = NotifTextMuted,
            title = {
                Text(
                    text = "Confirm Push Notification Dispatch",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Title: $title", color = NotifTextWhite, fontWeight = FontWeight.SemiBold)
                    Text("Message: $message", color = NotifTextMuted, fontSize = 12.sp)
                    Text("Target Audience: $audienceSummaryText", color = NotifCyan, fontSize = 12.sp)
                    Text("Deep Link: $effectiveDeepLinkRoute", color = NotifAmber, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSendConfirmDialog = false
                        onSendNotification(
                            title,
                            message,
                            imageUrl,
                            selectedCategory,
                            selectedAudience,
                            selectedCategory,
                            targetUserId,
                            targetUserEmail,
                            targetDeviceId,
                            effectiveDeepLinkRoute,
                            if (selectedDeepLinkType == "service") selectedServiceId else "",
                            actionLabel,
                            draftIdempotencyKey
                        )
                        // Reset form & generate fresh idempotency key for next campaign
                        title = ""
                        message = ""
                        imageUrl = ""
                        draftIdempotencyKey = "idem_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NotifElectricBlue),
                    modifier = Modifier.testTag("admin_notif_confirm_send_button")
                ) {
                    Text("Confirm & Dispatch Now", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSendConfirmDialog = false }) {
                    Text("Cancel", color = NotifTextMuted)
                }
            }
        )
    }

    // Confirmation Dialog Before Resending Historical Notification
    confirmingResendItem?.let { item ->
        AlertDialog(
            onDismissRequest = { confirmingResendItem = null },
            containerColor = NotifCardBg,
            titleContentColor = NotifTextWhite,
            textContentColor = NotifTextMuted,
            title = {
                Text("Confirm Resend Announcement", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Are you sure you want to resend '${item.title}' to ${item.audienceType.uppercase()}?",
                        color = NotifTextWhite
                    )
                    Text(
                        "A new idempotency key and audit log entry will be created.",
                        color = NotifTextMuted,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val resendItem = item
                        confirmingResendItem = null
                        onSendNotification(
                            resendItem.title,
                            resendItem.message,
                            resendItem.imageUrl,
                            resendItem.category,
                            resendItem.audienceType,
                            resendItem.targetTopic,
                            resendItem.targetUserId,
                            resendItem.targetUserEmail,
                            resendItem.targetDeviceId,
                            resendItem.deepLinkRoute,
                            resendItem.targetServiceId,
                            resendItem.actionLabel,
                            "idem_resend_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NotifElectricBlue),
                    modifier = Modifier.testTag("admin_notif_confirm_resend_button")
                ) {
                    Text("Resend Now", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmingResendItem = null }) {
                    Text("Cancel", color = NotifTextMuted)
                }
            }
        )
    }

    // Full Notification Details Audit Dialog
    inspectingNotification?.let { item ->
        AlertDialog(
            onDismissRequest = { inspectingNotification = null },
            containerColor = NotifCardBg,
            titleContentColor = NotifTextWhite,
            textContentColor = NotifTextMuted,
            title = {
                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Notification ID: ${item.id}", color = NotifCyan, fontSize = 11.sp)
                    Text("Category: ${item.category} • Audience: ${item.audienceType}", color = NotifTextWhite, fontSize = 12.sp)
                    Text("Deep Link Route: ${item.deepLinkRoute}", color = NotifAmber, fontSize = 12.sp)
                    Text("Created By: ${item.createdByEmail.ifBlank { item.createdByUid }}", color = NotifTextMuted, fontSize = 12.sp)
                    Text("Send Status: ${item.sendStatus}", color = NotifEmerald, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        "Attempted: ${item.attemptedCount} | Accepted by FCM: ${item.acceptedFcmCount} | Failed/Cleaned Tokens: ${item.failedTokenCount}",
                        color = NotifTextWhite,
                        fontSize = 12.sp
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    Text(item.message, color = NotifTextWhite, fontSize = 13.sp)
                    if (item.deliverySummary.isNotBlank()) {
                        Text(item.deliverySummary, color = NotifTextMuted, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectingNotification = null }) {
                    Text("Close", color = NotifCyan)
                }
            }
        )
    }
}
