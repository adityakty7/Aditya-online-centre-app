package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CenterContactConfig
import com.example.data.model.OrderStatusNotificationBuilder
import com.example.data.model.OrderStatusType
import com.example.data.model.ServiceOrder
import com.example.data.model.UserProfile
import com.example.data.model.WhatsAppOrderHelper
import java.util.Date
import com.example.ui.components.AdityaBrandEmblem
import com.example.ui.components.ConnectWithMeCard
import com.example.ui.components.DynamicUpiQrAndPayCard
import com.example.ui.components.Glowing3DIconBadge
import com.example.ui.components.OrderReceiptPreviewDialog
import com.example.ui.components.PulsingDotIndicator
import com.example.ui.components.SocialMediaOfficialProfilesCard
import com.example.ui.components.StaggeredEntranceItem
import com.example.ui.components.WhatsAppBrandGreen
import com.example.ui.components.bounceClick
import com.example.ui.components.glassCardContainerColor
import com.example.ui.components.glassSpecularBorderBrush
import com.example.ui.components.glassSurfaceOverlayBrush
import com.example.ui.components.launchExternalUriSafely
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LuminousPurple
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusPendingAmber
import com.example.ui.theme.StatusProcessingBlue
import com.example.ui.theme.StatusVerifiedGreen
import com.example.ui.theme.VividViolet
import com.example.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MyOrdersScreen(
    ordersState: UiState<List<ServiceOrder>>,
    selectedStatusFilter: String,
    isHindi: Boolean,
    onSelectStatusFilter: (String) -> Unit,
    onSelectOrder: (ServiceOrder) -> Unit,
    onBrowseServices: () -> Unit
) {
    val statusFilters = remember {
        listOf(
            "all" to ("All Orders" to "सभी ऑर्डर"),
            "pending" to ("Order Received" to "प्राप्त / लंबित"),
            "accepted" to ("Accepted" to "स्वीकृत"),
            "processing" to ("Processing" to "प्रक्रिया में"),
            "action_required" to ("Document Required" to "दस्तावेज़ आवश्यक"),
            "on_hold" to ("On Hold" to "होल्ड पर"),
            "completed" to ("Completed" to "पूर्ण"),
            "rejected" to ("Rejected" to "अस्वीकृत"),
            "cancelled" to ("Cancelled" to "रद्द")
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("my_orders_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "orders_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isHindi) "मेरे ऑर्डर और लाइव ट्रैकिंग" else "My Orders",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isHindi) {
                        "वेबसाइट या ऐप से किए गए आपके सभी आवेदनों की लाइव स्थिति यहाँ देखें।"
                    } else {
                        "Track live status updates and download completed documents."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "orders_filter_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                statusFilters.forEach { (key, labels) ->
                    val selected = key == selectedStatusFilter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectStatusFilter(key) },
                        shape = RoundedCornerShape(12.dp),
                        label = {
                            Text(
                                text = if (isHindi) labels.second else labels.first,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = NeonOrange,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = NeonOrange
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .bounceClick(scaleDown = 0.94f)
                            .testTag("order_filter_chip_$key")
                    )
                }
            }
        }

        when (ordersState) {
            is UiState.Loading -> {
                item(key = "orders_loading") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 44.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = NeonOrange)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isHindi) "ऑर्डर लोड हो रहे हैं…" else "Loading your orders…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            is UiState.Error -> {
                item(key = "orders_error") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = ordersState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            is UiState.Success -> {
                val filtered = if (selectedStatusFilter == "all") {
                    ordersState.data
                } else {
                    ordersState.data.filter { OrderStatusType.matchesFilter(it.status, selectedStatusFilter) }
                }

                if (filtered.isEmpty()) {
                    item(key = "orders_empty") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.ReceiptLong,
                                            contentDescription = null,
                                            tint = NeonOrange,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = if (isHindi) "कोई ऑर्डर नहीं मिला" else "No Orders Found",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isHindi) {
                                        "अपना पहला रिज्यूमे, बायोडाटा, छात्रवृत्ति या प्रमाण पत्र आवेदन अभी शुरू करें।"
                                    } else {
                                        "Start your first Resume, Biodata, Scholarship, or RTPS order from the catalogue."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Button(
                                    onClick = onBrowseServices,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .minimumInteractiveComponentSize()
                                        .bounceClick()
                                        .testTag("empty_orders_browse_button")
                                ) {
                                    Text(
                                        text = if (isHindi) "सेवाएं देखें (Browse Services)" else "Browse Services",
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(filtered, key = { _, it -> it.id }) { index, order ->
                        StaggeredEntranceItem(
                            index = index,
                            modifier = Modifier.animateItem()
                        ) {
                            CustomerOrderCard(
                                order = order,
                                isHindi = isHindi,
                                onClick = { onSelectOrder(order) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerOrderCard(
    order: ServiceOrder,
    isHindi: Boolean,
    onClick: () -> Unit
) {
    val statusColor = statusBadgeColor(order.status)
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.US) }
    val dateStr = order.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Just now"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(scaleDown = 0.97f)
            .clickable(onClick = onClick)
            .testTag("order_card_${order.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Order ID + Source Pill + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = order.orderNumber,
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonOrange,
                        maxLines = 1,
                        softWrap = false
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = order.sourceChannel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        PulsingDotIndicator(color = statusColor, dotSize = 6.dp)
                        Text(
                            text = localizedOrderStatus(order.status, isHindi),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Middle: Service Name & Timestamp
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = order.serviceTitleSnapshot,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Visual 3-Stage Order Status Progression (Submitted -> In Progress -> Completed)
            CompactOrderProgressionStrip(
                status = order.status,
                isHindi = isHindi
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))

            // Footer: Price + Payment Verification Status + View Arrow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "₹${order.priceSnapshot}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = NeonOrange,
                        maxLines = 1,
                        softWrap = false
                    )
                    Surface(
                        color = if (order.paymentStatus == "verified") {
                            StatusVerifiedGreen.copy(alpha = 0.14f)
                        } else {
                            StatusPendingAmber.copy(alpha = 0.14f)
                        },
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = localizedPaymentStatus(order.paymentStatus, isHindi),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (order.paymentStatus == "verified") StatusVerifiedGreen else StatusPendingAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isHindi) "ट्रैक करें" else "Details",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonOrange,
                        maxLines = 1,
                        softWrap = false
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = NeonOrange,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactOrderProgressionStrip(
    status: String,
    isHindi: Boolean
) {
    val canonical = OrderStatusType.fromKey(status)
    if (canonical == OrderStatusType.CANCELLED || canonical == OrderStatusType.REJECTED) {
        Surface(
            color = StatusErrorRed.copy(alpha = 0.12f),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Cancel,
                    contentDescription = null,
                    tint = StatusErrorRed,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (canonical == OrderStatusType.REJECTED) {
                        if (isHindi) "यह ऑर्डर अस्वीकृत (Rejected) है" else "Order Rejected"
                    } else {
                        if (isHindi) "यह ऑर्डर रद्द कर दिया गया है" else "Order Cancelled"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusErrorRed
                )
            }
        }
        return
    }

    val activeStage = when (canonical) {
        OrderStatusType.COMPLETED -> 3
        OrderStatusType.ACCEPTED,
        OrderStatusType.PROCESSING,
        OrderStatusType.DOCUMENT_REQUIRED,
        OrderStatusType.ON_HOLD -> 2
        else -> 1
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ProgressionStagePill(
                label = if (isHindi) "1. प्राप्त" else "1. Submitted",
                isDone = activeStage >= 1,
                isActive = activeStage == 1
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
                    .height(2.dp)
                    .background(
                        if (activeStage >= 2) NeonOrange else MaterialTheme.colorScheme.outline
                    )
            )
            ProgressionStagePill(
                label = if (isHindi) "2. प्रगति पर" else "2. In Progress",
                isDone = activeStage >= 2,
                isActive = activeStage == 2
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
                    .height(2.dp)
                    .background(
                        if (activeStage >= 3) StatusVerifiedGreen else MaterialTheme.colorScheme.outline
                    )
            )
            ProgressionStagePill(
                label = if (isHindi) "3. पूर्ण" else "3. Completed",
                isDone = activeStage >= 3,
                isActive = activeStage == 3,
                isFinal = true
            )
        }
    }
}

@Composable
private fun ProgressionStagePill(
    label: String,
    isDone: Boolean,
    isActive: Boolean,
    isFinal: Boolean = false
) {
    val tintColor = when {
        isFinal && isDone -> StatusVerifiedGreen
        isActive -> NeonOrange
        isDone -> StatusVerifiedGreen
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(tintColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isActive || isDone) FontWeight.Bold else FontWeight.Normal,
            color = tintColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun OrderDetailScreen(
    order: ServiceOrder,
    isHindi: Boolean,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onSubmitUpiReference: (orderId: String, upiRef: String) -> Unit,
    onCancelOrder: (orderId: String) -> Unit,
    onAdminUpdateOrder: (
        orderId: String,
        status: String,
        paymentStatus: String,
        adminNotes: String,
        deliveryFileUrl: String,
        rejectionOrCancelReason: String
    ) -> Unit,
    paymentConfig: com.example.data.model.PaymentSettingsConfig? = null,
    contactConfig: CenterContactConfig = CenterContactConfig(),
    onOpenDocumentUploadForOrder: (orderId: String, orderNumber: String) -> Unit = { _, _ -> },
    onOpenDigitalReceiptFlow: (order: ServiceOrder, initialStep: Int) -> Unit = { _, _ -> }
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var upiInput by remember(order.upiReference) { mutableStateOf(order.upiReference) }

    // Admin fulfillment state
    var adminStatus by remember(order.status) { mutableStateOf(OrderStatusType.fromKey(order.status).key) }
    var adminPaymentStatus by remember(order.paymentStatus) { mutableStateOf(order.paymentStatus) }
    var adminNotesInput by remember(order.adminNotes) { mutableStateOf(order.adminNotes) }
    var adminReasonInput by remember(order.rejectionOrCancelReason) { mutableStateOf(order.rejectionOrCancelReason) }
    var adminDeliveryUrlInput by remember(order.deliveryFileUrl) { mutableStateOf(order.deliveryFileUrl) }

    val canonicalOrderStatus = OrderStatusType.fromKey(order.status)
    val historyEntries = remember(
        order.status,
        order.statusHistorySpec,
        order.adminNotes,
        order.rejectionOrCancelReason,
        order.lastNotificationEventId,
        order.lastNotificationSendStatus
    ) {
        order.parsedStatusHistory()
    }
    val historyFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("order_detail_scroll_container"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("order_detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.orderNumber,
                    style = MaterialTheme.typography.titleLarge,
                    color = NeonOrange,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("order_detail_order_number")
                )
                Text(
                    text = order.serviceTitleSnapshot,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 1. Live Order Progress Stepper
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "लाइव आवेदन स्थिति" else "Live Order Progress",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = statusBadgeColor(order.status).copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, statusBadgeColor(order.status)),
                        modifier = Modifier.testTag("order_detail_status_badge")
                    ) {
                        Text(
                            text = localizedOrderStatus(order.status, isHindi),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusBadgeColor(order.status),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = if (isHindi) canonicalOrderStatus.defaultHeadlineHi else canonicalOrderStatus.defaultHeadlineEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val currentStepIndex = when (canonicalOrderStatus) {
                    OrderStatusType.ORDER_RECEIVED -> 1
                    OrderStatusType.ACCEPTED,
                    OrderStatusType.DOCUMENT_REQUIRED,
                    OrderStatusType.ON_HOLD -> 2
                    OrderStatusType.PROCESSING -> 3
                    OrderStatusType.COMPLETED -> 4
                    OrderStatusType.REJECTED,
                    OrderStatusType.CANCELLED -> 0
                }

                TimelineStepRow(
                    stepNumber = 1,
                    title = if (isHindi) "आवेदन प्राप्त हुआ" else "Order Received (${order.sourceChannel.uppercase()})",
                    subtitle = if (isHindi) "यूनिक आईडी: ${order.orderNumber}" else "Order ID: ${order.orderNumber}",
                    isCompleted = currentStepIndex >= 1,
                    isCurrent = currentStepIndex == 1
                )
                TimelineStepRow(
                    stepNumber = 2,
                    title = if (isHindi) "स्वीकृति, भुगतान और दस्तावेज़ जाँच" else "Acceptance, Payment & Document Check",
                    subtitle = localizedPaymentStatus(order.paymentStatus, isHindi),
                    isCompleted = order.paymentStatus == "verified" || currentStepIndex >= 3,
                    isCurrent = currentStepIndex == 2
                )
                TimelineStepRow(
                    stepNumber = 3,
                    title = if (isHindi) "सेंटर पर कार्य प्रगति पर" else "Processing at Aditya Online Center",
                    subtitle = if (isHindi) "कटेया डेस्क पर फॉर्म/पीडीएफ तैयार किया जा रहा है" else "Operator preparing your document/application",
                    isCompleted = currentStepIndex >= 3,
                    isCurrent = currentStepIndex == 3
                )
                TimelineStepRow(
                    stepNumber = 4,
                    title = if (isHindi) "पूर्ण एवं डाउनलोड हेतु तैयार" else "Completed & Document Delivered",
                    subtitle = if (order.deliveryFileUrl.isNotBlank()) {
                        if (isHindi) "तैयार दस्तावेज़ डाउनलोड के लिए उपलब्ध है" else "Final document link ready for download"
                    } else {
                        if (isHindi) "पूरा होने पर लिंक यहाँ दिखाई देगा" else "Download link appears here upon completion"
                    },
                    isCompleted = canonicalOrderStatus == OrderStatusType.COMPLETED,
                    isCurrent = canonicalOrderStatus == OrderStatusType.COMPLETED
                )
            }
        }

        // 2. Final Document Delivery Download Card
        if (order.deliveryFileUrl.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = StatusVerifiedGreen.copy(alpha = 0.12f)
                ),
                border = BorderStroke(1.5.dp, StatusVerifiedGreen)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHindi) "तैयार दस्तावेज़ डाउनलोड करें" else "Completed Document Delivery",
                        style = MaterialTheme.typography.titleLarge,
                        color = StatusVerifiedGreen
                    )
                    Text(
                        text = order.deliveryFileUrl,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(order.deliveryFileUrl))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                clipboardManager.setText(AnnotatedString(order.deliveryFileUrl))
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("download_completed_doc_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StatusVerifiedGreen,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "तैयार पीडीएफ खोलें" else "Download Completed Document",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // 3a. Rejection / Cancellation / Hold Reason (if any)
        if (order.rejectionOrCancelReason.isNotBlank()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_rejection_reason_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = StatusErrorRed.copy(alpha = 0.12f)
                ),
                border = BorderStroke(1.dp, StatusErrorRed)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "अस्वीकृति / रद्दीकरण कारण (Reason)" else "Rejection / Cancellation / Hold Reason",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StatusErrorRed
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = order.rejectionOrCancelReason,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 3b. Admin Remarks / Update Note (if any)
        if (order.adminNotes.isNotBlank()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_admin_notes_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, NeonOrange)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) "एडमिन संदेश / निर्देश" else "Message from Aditya Online Center Admin",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonOrange
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = order.adminNotes,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 3c. Order Status & Update History Timeline
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("order_status_history_section"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "स्टेटस और अपडेट इतिहास" else "Order Status & Update History",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan
                    )
                    Text(
                        text = "${historyEntries.size} update(s)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (order.lastNotificationSendStatus.isNotBlank() || order.lastNotificationSummary.isNotBlank()) {
                    Surface(
                        color = ElectricBlue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_notification_status_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isHindi) {
                                        "पुश नोटिफिकेशन स्थिति: ${order.lastNotificationSendStatus.ifBlank { "DELIVERED" }}"
                                    } else {
                                        "Push Notification Processing: ${order.lastNotificationSendStatus.ifBlank { "IN_APP_DELIVERED" }}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCyan
                                )
                            }
                            if (order.lastNotificationSummary.isNotBlank()) {
                                Text(
                                    text = order.lastNotificationSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (order.lastNotificationEventId.isNotBlank()) {
                                Text(
                                    text = "Event ID: ${order.lastNotificationEventId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                }

                historyEntries.forEachIndexed { idx, item ->
                    val entryStatus = OrderStatusType.fromKey(item.statusKey)
                    val timeLabel = if (item.timestampEpochMs > 0L) {
                        historyFormatter.format(Date(item.timestampEpochMs))
                    } else {
                        if (isHindi) "हाल ही में" else "Just now"
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_history_entry_$idx")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isHindi) entryStatus.labelHi else entryStatus.labelEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = statusBadgeColor(entryStatus.key)
                                )
                                Text(
                                    text = timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (item.reason.isNotBlank()) {
                                Text(
                                    text = if (isHindi) "कारण: ${item.reason}" else "Reason: ${item.reason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusErrorRed
                                )
                            }
                            if (item.note.isNotBlank()) {
                                Text(
                                    text = if (isHindi) "नोट: ${item.note}" else "Note: ${item.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Application Snapshot & Customer UPI Reference Update
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isHindi) "आवेदन और शुल्क विवरण" else "Application & Payment Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonOrange
                )
                Text(
                    text = "${order.customerName} • ${order.customerPhone}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = order.applicantDetailsSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (order.documentLinks.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = if (isHindi) "संलग्न दस्तावेज़:" else "Attached Document References:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    order.documentLinks.forEach { doc ->
                        Text(
                            text = "• $doc",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan
                        )
                    }
                }

                if (order.status !in listOf("completed", "rejected", "cancelled")) {
                    val isDocRequired = canonicalOrderStatus == OrderStatusType.DOCUMENT_REQUIRED
                    Surface(
                        color = if (isDocRequired) NeonOrange.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isDocRequired) NeonOrange else ElectricCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isDocRequired) {
                                    if (isHindi) "⚠️ अतिरिक्त दस्तावेज़ आवश्यक है" else "⚠️ Additional Document Required for this Order"
                                } else {
                                    if (isHindi) "ऑर्डर के लिए दस्तावेज़ अपलोड या बदलें" else "Upload or Replace Document for this Order"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isDocRequired) NeonOrange else ElectricCyan
                            )
                            Button(
                                onClick = { onOpenDocumentUploadForOrder(order.id, order.orderNumber) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDocRequired) NeonOrange else ElectricBlue,
                                    contentColor = if (isDocRequired) Color.Black else Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("order_detail_upload_document_button")
                            ) {
                                Text(
                                    text = if (isHindi) "दस्तावेज़ अपलोड / बदलें" else "Upload / Replace Document",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (order.status in listOf("pending", "order_received", "accepted", "action_required", "document_required", "on_hold") &&
                    order.paymentStatus != "verified"
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    if (paymentConfig != null && order.priceSnapshot > 0L && order.paymentStatus != "paid") {
                        DynamicUpiQrAndPayCard(
                            amountInr = order.priceSnapshot,
                            orderNote = order.id,
                            isHindi = isHindi,
                            upiId = paymentConfig.upiId,
                            payeeName = paymentConfig.payeeDisplayName
                        )
                    }
                    Text(
                        text = if (isHindi) {
                            "UPI भुगतान रेफरेंस (UTR) अपडेट करें (शुल्क: ₹${order.priceSnapshot})"
                        } else {
                            "Submit / Update UPI UTR Reference (Fee: ₹${order.priceSnapshot})"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = upiInput,
                            onValueChange = { upiInput = it.take(40) },
                            label = { Text("12-Digit UPI UTR") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("update_upi_input")
                        )
                        Button(
                            onClick = {
                                onSubmitUpiReference(order.id, upiInput)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("submit_upi_update_button")
                        ) {
                            Text(
                                text = if (isHindi) "UTR रेफरेंस भेजें" else "Submit UTR Reference"
                            )
                        }
                    }
                }

                var showOrderReceiptDialog by remember { mutableStateOf(false) }

                OutlinedButton(
                    onClick = { showOrderReceiptDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .minimumInteractiveComponentSize()
                        .bounceClick()
                        .testTag("order_detail_receipt_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = NeonOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "आधिकारिक बिल रसीद (PDF) देखें / सेव करें" else "View & Save Official PDF Receipt",
                        fontWeight = FontWeight.Bold,
                        color = NeonOrange,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                if (showOrderReceiptDialog) {
                    OrderReceiptPreviewDialog(
                        order = order,
                        isHindi = isHindi,
                        contactConfig = contactConfig,
                        onDismiss = { showOrderReceiptDialog = false }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenDigitalReceiptFlow(order, 8) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricCyan),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("order_detail_digital_receipt_flow_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "डिजिटल रसीद (PDF)" else "Digital Receipt",
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = { onOpenDigitalReceiptFlow(order, 10) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricBlue),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("order_detail_receipt_options_button")
                    ) {
                        Text(
                            text = if (isHindi) "रसीद विकल्प" else "Receipt Options",
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan,
                            maxLines = 1
                        )
                    }
                }

                Button(
                    onClick = {
                        val waUrl = WhatsAppOrderHelper.buildConfirmedOrderWhatsAppUrl(
                            contactConfig = contactConfig,
                            order = order,
                            isHindi = isHindi
                        )
                        launchExternalUriSafely(context, waUrl)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppBrandGreen,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .minimumInteractiveComponentSize()
                        .bounceClick()
                        .testTag("order_detail_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "व्हाट्सएप पर ऑर्डर विवरण भेजें" else "Send Order Details on WhatsApp",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                if (order.status in listOf("pending", "order_received")) {
                    OutlinedButton(
                        onClick = { onCancelOrder(order.id) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("cancel_pending_order_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusErrorRed),
                        border = BorderStroke(1.dp, StatusErrorRed.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "लंबित ऑर्डर रद्द करें" else "Cancel Pending Order",
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // 5. Authorized Admin Fulfillment Controls
        if (isAdmin) {
            val selectedAdminStatusType = OrderStatusType.fromKey(adminStatus)
            val statusWillChange = selectedAdminStatusType != canonicalOrderStatus
            val (previewNotifTitle, previewNotifBody) = remember(
                order,
                adminStatus,
                adminNotesInput,
                adminReasonInput
            ) {
                OrderStatusNotificationBuilder.buildTitleAndMessage(
                    order = order,
                    newStatusKey = adminStatus,
                    adminNotes = adminNotesInput,
                    rejectionOrCancelReason = adminReasonInput
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, NeonOrange.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = NeonOrange
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "एडमिन ऑर्डर प्रबंधन (Admin Tools)" else "Admin Order Fulfillment Tools",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = if (isHindi) "ऑर्डर स्टेटस चुनें (8 समर्थित स्थितियाँ):" else "Order Status (All 8 Supported Statuses):",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OrderStatusType.entries.forEach { st ->
                            val isSelected = selectedAdminStatusType == st
                            FilterChip(
                                selected = isSelected,
                                onClick = { adminStatus = st.key },
                                label = {
                                    Text(
                                        text = st.labelEn,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                modifier = Modifier.testTag("admin_order_status_chip_${st.key}")
                            )
                        }
                    }

                    // Automatic Customer Push Notification Preview Banner
                    Surface(
                        color = if (statusWillChange) {
                            ElectricBlue.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (statusWillChange) ElectricCyan else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_auto_notif_preview_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (statusWillChange) {
                                    "Automatic Push Notification -> Customer (${order.customerName.ifBlank { order.userId }})"
                                } else {
                                    "Status Unchanged (${selectedAdminStatusType.labelEn}) — No Duplicate Notification Will Be Sent"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (statusWillChange) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (statusWillChange) {
                                Text(
                                    text = previewNotifTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = previewNotifBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = "Manual UPI Payment Verification:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("unpaid", "pending_verification", "verified", "rejected").forEach { pst ->
                            FilterChip(
                                selected = adminPaymentStatus == pst,
                                onClick = { adminPaymentStatus = pst },
                                label = {
                                    Text(
                                        text = pst.uppercase(),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                modifier = Modifier.testTag("admin_payment_status_chip_$pst")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = adminNotesInput,
                        onValueChange = { adminNotesInput = it },
                        label = { Text("Custom Update Note / Admin Remarks (Optional)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_order_notes_input")
                    )

                    OutlinedTextField(
                        value = adminReasonInput,
                        onValueChange = { adminReasonInput = it },
                        label = {
                            Text(
                                if (selectedAdminStatusType.requiresReason) {
                                    "Rejection / Cancellation Reason (Recommended)"
                                } else {
                                    "Rejection / Cancellation / Hold Reason (Optional)"
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_order_reason_input")
                    )

                    OutlinedTextField(
                        value = adminDeliveryUrlInput,
                        onValueChange = { adminDeliveryUrlInput = it },
                        label = { Text("Final Completed Document HTTPS URL") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_order_delivery_url_input")
                    )

                    Button(
                        onClick = {
                            onAdminUpdateOrder(
                                order.id,
                                adminStatus,
                                adminPaymentStatus,
                                adminNotesInput,
                                adminDeliveryUrlInput,
                                adminReasonInput
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("admin_save_order_update_button")
                    ) {
                        Text(
                            text = if (isHindi) "स्टेटस और डिलीवरी अपडेट करें" else "Publish Order Update",
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineStepRow(
    stepNumber: Int,
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    isCurrent: Boolean
) {
    val circleColor = when {
        isCompleted -> StatusVerifiedGreen
        isCurrent -> NeonOrange
        else -> MaterialTheme.colorScheme.outline
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = stepNumber.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ProfileAndHelpScreen(
    userProfile: UserProfile?,
    userEmail: String?,
    userDisplayName: String?,
    isHindi: Boolean,
    isDarkTheme: Boolean,
    isAdmin: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onSaveProfile: (name: String, phone: String, address: String, preferredLanguage: String) -> Unit,
    onSignOut: () -> Unit,
    contactConfig: CenterContactConfig = CenterContactConfig(),
    onUpdateContactConfig: (CenterContactConfig) -> Unit = {},
    onOpenAuthOptions: () -> Unit = {},
    onGoogleAdminLoginAndOpenPanel: () -> Unit = {},
    onOpenAdminDashboard: () -> Unit = {},
    notificationPreferencesState: com.example.data.model.CustomerNotificationPreferencesState = com.example.data.model.CustomerNotificationPreferencesState(),
    onRequestOrOpenSystemNotificationPermission: () -> Unit = {},
    onMasterNotificationsToggle: (Boolean) -> Unit = {},
    onPromotionalNotificationsToggle: (Boolean) -> Unit = {},
    onTopicSubscriptionToggle: (String, Boolean) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val initialName = remember(userProfile, userDisplayName) {
        userProfile?.name?.ifBlank { userDisplayName ?: "" } ?: (userDisplayName ?: "")
    }
    val initialPhone = remember(userProfile) {
        userProfile?.phone ?: ""
    }
    val initialAddress = remember(userProfile) {
        userProfile?.address?.ifBlank { "Kateya, Gopalganj, Bihar" } ?: "Kateya, Gopalganj, Bihar"
    }

    var nameInput by remember(initialName) { mutableStateOf(initialName) }
    var phoneInput by remember(initialPhone) { mutableStateOf(initialPhone) }
    var addressInput by remember(initialAddress) { mutableStateOf(initialAddress) }
    var profileValidationMessage by remember { mutableStateOf<String?>(null) }
    var profileSavedConfirmation by remember { mutableStateOf<String?>(null) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showHelpSupportDialog by remember { mutableStateOf(false) }
    var isEditingSocialLinks by remember { mutableStateOf(false) }

    var whatsappInput by remember(contactConfig) { mutableStateOf(contactConfig.whatsappNumber) }
    var directPhoneInput by remember(contactConfig) { mutableStateOf(contactConfig.phoneNumber) }
    var emailInput by remember(contactConfig) { mutableStateOf(contactConfig.email) }
    var locationInput by remember(contactConfig) { mutableStateOf(contactConfig.location) }
    var instagramInput by remember(contactConfig) { mutableStateOf(contactConfig.instagramUrl) }
    var facebookInput by remember(contactConfig) { mutableStateOf(contactConfig.facebookUrl) }
    var youtubeInput by remember(contactConfig) { mutableStateOf(contactConfig.youtubeUrl) }
    var telegramInput by remember(contactConfig) { mutableStateOf(contactConfig.telegramUrl) }
    var githubInput by remember(contactConfig) { mutableStateOf(contactConfig.githubUrl) }
    var websiteInput by remember(contactConfig) { mutableStateOf(contactConfig.websiteUrl) }

    val displayInitial = remember(nameInput, userEmail) {
        nameInput.trim().firstOrNull()?.uppercaseChar()?.toString()
            ?: userEmail?.firstOrNull()?.uppercaseChar()?.toString()
            ?: "A"
    }

    // Show a Verified status badge only when verification has actually been confirmed
    val isAccountVerified = remember(isAdmin, userEmail, userProfile) {
        isAdmin ||
            !userEmail.isNullOrBlank() ||
            (!userProfile?.userId.isNullOrBlank() && userProfile?.phone?.filter { it.isDigit() }?.length == 10)
    }

    val hasUnsavedProfileChanges = remember(nameInput, phoneInput, addressInput, initialName, initialPhone, initialAddress) {
        nameInput.trim() != initialName.trim() ||
            phoneInput.trim() != initialPhone.trim() ||
            addressInput.trim() != initialAddress.trim()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompactNarrow = maxWidth < 360.dp
        val showHeadingIllustration = maxWidth >= 340.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("profile_and_help_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Profile & Help Heading with subtle blue-purple decorative profile illustration
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_help_heading_section"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            if (isHindi) {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                    append("प्रोफ़ाइल और ")
                                }
                                withStyle(
                                    SpanStyle(
                                        brush = Brush.linearGradient(
                                            colors = listOf(ElectricCyan, ElectricBlueBright, LuminousPurple)
                                        ),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                ) {
                                    append("सहायता")
                                }
                            } else {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                    append("Profile & ")
                                }
                                withStyle(
                                    SpanStyle(
                                        brush = Brush.linearGradient(
                                            colors = listOf(ElectricCyan, ElectricBlueBright, LuminousPurple)
                                        ),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                ) {
                                    append("Help")
                                }
                            }
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isHindi) {
                            "अपना खाता विवरण, व्हाट्सएप संपर्क, सोशल मीडिया लिंक और प्राथमिकताएं प्रबंधित करें।"
                        } else {
                            "Manage your account details, WhatsApp contact, social media links, and preferences."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF94A3B8)
                    )
                }

                if (showHeadingIllustration) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("profile_decorative_illustration"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = CircleShape,
                            color = Color(0xFF0A162E),
                            border = BorderStroke(
                                width = 1.6.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(ElectricCyan, ElectricBlueBright, LuminousPurple)
                                )
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                VividViolet.copy(alpha = 0.42f),
                                                ElectricBlue.copy(alpha = 0.28f),
                                                Color.Transparent
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color(0xFF93C5FD),
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp),
                            shape = CircleShape,
                            color = ElectricBlue,
                            border = BorderStroke(1.dp, ElectricCyan)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Business Contact Card (WhatsApp, Call Now, Email)
            ConnectWithMeCard(
                contactConfig = contactConfig,
                isHindi = isHindi,
                showSocialLinks = false,
                onEditContactsClick = if (isAdmin) ({ isEditingSocialLinks = !isEditingSocialLinks }) else null
            )

            // Admin-only Contact & Social Media Editor
            AnimatedVisibility(visible = isAdmin && isEditingSocialLinks) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_contact_social_editor_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = glassCardContainerColor(alpha = 0.90f)),
                    border = BorderStroke(
                        width = 1.2.dp,
                        brush = glassSpecularBorderBrush(
                            primaryAccent = ElectricCyan,
                            secondaryAccent = NeonOrange
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isHindi) "व्हाट्सएप, फोन और सोशल मीडिया लिंक अपडेट करें"
                            else "Customize Connect & Social Media Links",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        )

                        OutlinedTextField(
                            value = whatsappInput,
                            onValueChange = { whatsappInput = it.filter { ch -> ch.isDigit() }.take(12) },
                            label = { Text(if (isHindi) "व्हाट्सएप नंबर (WhatsApp Number)" else "WhatsApp Number (10 digits)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_whatsapp_number_input")
                        )

                        OutlinedTextField(
                            value = directPhoneInput,
                            onValueChange = { directPhoneInput = it.filter { ch -> ch.isDigit() }.take(12) },
                            label = { Text(if (isHindi) "कॉलिंग नंबर (Phone Number)" else "Phone Call Number") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_phone_number_input")
                        )

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text(if (isHindi) "संपर्क ईमेल (Email)" else "Official Contact Email") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_email_input")
                        )

                        OutlinedTextField(
                            value = locationInput,
                            onValueChange = { locationInput = it },
                            label = { Text(if (isHindi) "सेंटर का पता (Business Address)" else "Business Address") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_business_address_input")
                        )

                        OutlinedTextField(
                            value = instagramInput,
                            onValueChange = { instagramInput = it },
                            label = { Text("Instagram Profile URL") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_instagram_url_input")
                        )

                        OutlinedTextField(
                            value = facebookInput,
                            onValueChange = { facebookInput = it },
                            label = { Text("Facebook Profile URL") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_facebook_url_input")
                        )

                        OutlinedTextField(
                            value = youtubeInput,
                            onValueChange = { youtubeInput = it },
                            label = { Text("YouTube Channel URL") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_youtube_url_input")
                        )

                        OutlinedTextField(
                            value = telegramInput,
                            onValueChange = { telegramInput = it },
                            label = { Text("Telegram Channel / Profile URL") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_telegram_url_input")
                        )

                        OutlinedTextField(
                            value = githubInput,
                            onValueChange = { githubInput = it },
                            label = { Text("GitHub Profile URL") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = websiteInput,
                            onValueChange = { websiteInput = it },
                            label = { Text("Official Website URL") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    whatsappInput = contactConfig.whatsappNumber
                                    directPhoneInput = contactConfig.phoneNumber
                                    emailInput = contactConfig.email
                                    locationInput = contactConfig.location
                                    instagramInput = contactConfig.instagramUrl
                                    facebookInput = contactConfig.facebookUrl
                                    youtubeInput = contactConfig.youtubeUrl
                                    telegramInput = contactConfig.telegramUrl
                                    githubInput = contactConfig.githubUrl
                                    websiteInput = contactConfig.websiteUrl
                                    isEditingSocialLinks = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("cancel_connect_links_button")
                            ) {
                                Text(if (isHindi) "रद्द करें" else "Cancel")
                            }

                            Button(
                                onClick = {
                                    onUpdateContactConfig(
                                        contactConfig.copy(
                                            whatsappNumber = whatsappInput.trim().ifBlank { "9876543210" },
                                            phoneNumber = directPhoneInput.trim().ifBlank { "9876543210" },
                                            email = emailInput.trim().ifBlank { "adityakty77@gmail.com" },
                                            location = locationInput.trim().ifBlank { contactConfig.location },
                                            instagramUrl = instagramInput.trim(),
                                            facebookUrl = facebookInput.trim(),
                                            youtubeUrl = youtubeInput.trim(),
                                            telegramUrl = telegramInput.trim(),
                                            githubUrl = githubInput.trim(),
                                            websiteUrl = websiteInput.trim()
                                        )
                                    )
                                    isEditingSocialLinks = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(48.dp)
                                    .minimumInteractiveComponentSize()
                                    .bounceClick()
                                    .testTag("save_connect_links_button")
                            ) {
                                Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isHindi) "सेव करें" else "Save Links",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // 3. Dedicated Social Media & Official Profiles Card
            SocialMediaOfficialProfilesCard(
                contactConfig = contactConfig,
                isHindi = isHindi
            )

            // 4. Unified Customer Account & Preferences Card (matching the reference image)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_account_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF071226).copy(alpha = 0.94f)),
                border = BorderStroke(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            ElectricCyan,
                            ElectricBlueBright,
                            LuminousPurple
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            glassSurfaceOverlayBrush(
                                topHighlightAlpha = 0.08f,
                                accentTint = ElectricBlue,
                                accentAlpha = 0.11f
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header: Customer Account + Verified badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.75f)),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(ElectricBlue, VividViolet)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "ग्राहक खाता (Customer Account)" else "Customer Account",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isHindi) {
                                    "आपकी खाता जानकारी और बुनियादी विवरण।"
                                } else {
                                    "Your account information and basic details."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!userEmail.isNullOrBlank()) {
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (isAccountVerified) {
                            Surface(
                                color = StatusVerifiedGreen.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, StatusVerifiedGreen.copy(alpha = 0.65f)),
                                modifier = Modifier.testTag("account_verified_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = StatusVerifiedGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isHindi) "सत्यापित ✓" else "Verified ✓",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = StatusVerifiedGreen,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    if (isAdmin) {
                        Button(
                            onClick = onOpenAdminDashboard,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = Color(0xFF06101E)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .bounceClick()
                                .testTag("profile_google_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "एडमिन पैनल खोलें (Open Admin Panel)" else "Open Admin Panel",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Rounded dark inner table for Full Name, 10-Digit Mobile Number, and Address/Locality
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF09152B),
                        border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.28f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CustomerAccountEditableFieldRow(
                                icon = Icons.Default.Person,
                                label = if (isHindi) "आपका पूरा नाम (Full Name)" else "Full Name",
                                value = nameInput,
                                onValueChange = {
                                    nameInput = it
                                    profileValidationMessage = null
                                    profileSavedConfirmation = null
                                },
                                testTag = "profile_name_input"
                            )

                            HorizontalDivider(color = ElectricBlueBright.copy(alpha = 0.16f))

                            CustomerAccountEditableFieldRow(
                                icon = Icons.Default.Phone,
                                label = if (isHindi) "10-अंकीय मोबाइल नंबर" else "10-Digit Mobile Number",
                                value = phoneInput,
                                onValueChange = {
                                    phoneInput = it.filter { ch -> ch.isDigit() }.take(10)
                                    profileValidationMessage = null
                                    profileSavedConfirmation = null
                                },
                                testTag = "profile_phone_input"
                            )

                            HorizontalDivider(color = ElectricBlueBright.copy(alpha = 0.16f))

                            CustomerAccountEditableFieldRow(
                                icon = Icons.Default.LocationOn,
                                label = if (isHindi) "पता (कटेया, गोपालगंज, बिहार)" else "Address / Locality (Kateya, Bihar)",
                                value = addressInput,
                                onValueChange = {
                                    addressInput = it
                                    profileValidationMessage = null
                                    profileSavedConfirmation = null
                                },
                                testTag = "profile_address_input"
                            )
                        }
                    }

                    if (profileValidationMessage != null) {
                        Text(
                            text = profileValidationMessage!!,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("profile_validation_error_text")
                        )
                    }

                    if (profileSavedConfirmation != null) {
                        Text(
                            text = profileSavedConfirmation!!,
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusVerifiedGreen,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.testTag("profile_saved_confirmation_text")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (hasUnsavedProfileChanges) {
                            OutlinedButton(
                                onClick = {
                                    nameInput = initialName
                                    phoneInput = initialPhone
                                    addressInput = initialAddress
                                    profileValidationMessage = null
                                    profileSavedConfirmation = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("cancel_profile_edits_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "रीसेट करें" else "Reset",
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (nameInput.trim().length < 2) {
                                    profileValidationMessage = if (isHindi) {
                                        "कृपया कम से कम 2 अक्षरों का नाम लिखें।"
                                    } else {
                                        "Please enter your full name (at least 2 characters)."
                                    }
                                    profileSavedConfirmation = null
                                    return@Button
                                }
                                if (phoneInput.isNotBlank() && phoneInput.length != 10) {
                                    profileValidationMessage = if (isHindi) {
                                        "कृपया वैध 10-अंकीय मोबाइल नंबर लिखें।"
                                    } else {
                                        "Please enter a valid 10-digit mobile number."
                                    }
                                    profileSavedConfirmation = null
                                    return@Button
                                }
                                profileValidationMessage = null
                                onSaveProfile(
                                    nameInput.trim(),
                                    phoneInput.trim(),
                                    addressInput.trim(),
                                    if (isHindi) "hi" else "en"
                                )
                                profileSavedConfirmation = if (isHindi) {
                                    "प्रोफ़ाइल सफलतापूर्वक सेव की गई।"
                                } else {
                                    "Profile saved successfully."
                                }
                            },
                            modifier = Modifier
                                .weight(1.5f)
                                .height(48.dp)
                                .minimumInteractiveComponentSize()
                                .bounceClick()
                                .testTag("save_profile_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricBlue,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "प्रोफ़ाइल सेव करें" else "Save Profile",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // 5. 2x2 Preferences Grid inside the card (matching the reference image)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preferences_card")
                    ) {
                        val useTwoColumns = maxWidth >= 310.dp

                        val appLanguageTile: @Composable (Modifier) -> Unit = { tileModifier ->
                            Surface(
                                modifier = tileModifier
                                    .height(64.dp)
                                    .minimumInteractiveComponentSize()
                                    .bounceClick(scaleDown = 0.97f)
                                    .clickable(onClick = onToggleLanguage)
                                    .testTag("profile_language_toggle_button"),
                                color = Color(0xFF0A162E),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = ElectricBlue.copy(alpha = 0.25f),
                                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Settings,
                                                    contentDescription = null,
                                                    tint = ElectricCyan,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isHindi) "ऐप की भाषा" else "App Language",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "हिंदी / English",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF94A3B8),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        val darkThemeTile: @Composable (Modifier) -> Unit = { tileModifier ->
                            Surface(
                                modifier = tileModifier.height(64.dp),
                                color = Color(0xFF0A162E),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, LuminousPurple.copy(alpha = 0.38f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = VividViolet.copy(alpha = 0.25f),
                                            border = BorderStroke(1.dp, LuminousPurple.copy(alpha = 0.5f)),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.DarkMode,
                                                    contentDescription = null,
                                                    tint = Color(0xFFC4B5FD),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isHindi) "डार्क थीम" else "Dark Theme",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isDarkTheme) "Neon Blue & Purple" else "Daylight Blue",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF94A3B8),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = isDarkTheme,
                                        onCheckedChange = { onToggleTheme() },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = LuminousPurple,
                                            uncheckedThumbColor = Color.White,
                                            uncheckedTrackColor = Color(0xFF334155)
                                        ),
                                        modifier = Modifier.testTag("theme_mode_switch")
                                    )
                                }
                            }
                        }

                        val privacyDataTile: @Composable (Modifier) -> Unit = { tileModifier ->
                            Surface(
                                modifier = tileModifier
                                    .height(64.dp)
                                    .minimumInteractiveComponentSize()
                                    .bounceClick(scaleDown = 0.97f)
                                    .clickable { showPrivacyDialog = true }
                                    .testTag("privacy_policy_button"),
                                color = Color(0xFF0A162E),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = ElectricBlue.copy(alpha = 0.25f),
                                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.VerifiedUser,
                                                    contentDescription = null,
                                                    tint = ElectricCyan,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isHindi) "गोपनीयता और डेटा" else "Privacy & Data",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isHindi) "गोपनीयता सेटिंग्स" else "Manage app privacy settings",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF94A3B8),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        val helpSupportTile: @Composable (Modifier) -> Unit = { tileModifier ->
                            Surface(
                                modifier = tileModifier
                                    .height(64.dp)
                                    .minimumInteractiveComponentSize()
                                    .bounceClick(scaleDown = 0.97f)
                                    .clickable { showHelpSupportDialog = true }
                                    .testTag("help_support_button"),
                                color = Color(0xFF0A162E),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, ElectricBlueBright.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = ElectricBlue.copy(alpha = 0.25f),
                                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.HelpOutline,
                                                    contentDescription = null,
                                                    tint = ElectricCyan,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isHindi) "सहायता और समर्थन" else "Help & Support",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isHindi) "सामान्य प्रश्न, सहायता केंद्र" else "FAQs, Help Center",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF94A3B8),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (useTwoColumns) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    appLanguageTile(Modifier.weight(1f))
                                    darkThemeTile(Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    privacyDataTile(Modifier.weight(1f))
                                    helpSupportTile(Modifier.weight(1f))
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                appLanguageTile(Modifier.fillMaxWidth())
                                darkThemeTile(Modifier.fillMaxWidth())
                                privacyDataTile(Modifier.fillMaxWidth())
                                helpSupportTile(Modifier.fillMaxWidth())
                            }
                        }
                    }

                    // Quick Email Support action button
                    OutlinedButton(
                        onClick = {
                            val cleanEmail = contactConfig.email.trim().ifBlank { "adityakty77@gmail.com" }
                            launchExternalUriSafely(context, "mailto:$cleanEmail")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("contact_email_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isHindi) "ईमेल सहायता (${contactConfig.email.ifBlank { "adityakty77@gmail.com" }})"
                            else "Email Support (${contactConfig.email.ifBlank { "adityakty77@gmail.com" }})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 5B. Push Notification & Topic Preferences Card
            CustomerNotificationPreferencesCard(
                isHindi = isHindi,
                preferencesState = notificationPreferencesState,
                onRequestOrOpenSystemPermission = onRequestOrOpenSystemNotificationPermission,
                onMasterToggleChanged = onMasterNotificationsToggle,
                onPromotionalToggleChanged = onPromotionalNotificationsToggle,
                onTopicToggleChanged = onTopicSubscriptionToggle
            )

            // 6. Sign Out Action
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusErrorRed),
                border = BorderStroke(1.dp, StatusErrorRed.copy(alpha = 0.7f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Sign Out",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "लॉग आउट करें (Sign Out)" else "Sign Out of Account",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            modifier = Modifier.testTag("privacy_data_dialog"),
            title = {
                Text(if (isHindi) "गोपनीयता नीति और डेटा सुरक्षा" else "Privacy & Data Controls")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isHindi) {
                            "1. डेटा सुरक्षा: आपके सभी ऑर्डर और प्रोफ़ाइल विवरण केवल आपके Google खाते (UID) और आदित्य ऑनलाइन सेंटर के अधिकृत एडमिन तक ही सीमित हैं।\n" +
                                "2. पासवर्ड या ओटीपी निषेध: हम कभी भी बैंकिंग पिन, पासवर्ड या ओटीपी संग्रहीत नहीं करते हैं।\n" +
                                "3. भुगतान सत्यापन: UPI UTR नंबर केवल मैन्युअल एडमिन सत्यापन के बाद ही 'Verified' माना जाता है।"
                        } else {
                            "1. Customer Isolation: Your orders and documents are strictly scoped to your authenticated Google UID and authorized Aditya Online Center admins.\n" +
                                "2. Zero Sensitive Credentials: We never request or store banking PINs, passwords, or OTPs.\n" +
                                "3. Manual UPI Verification: Submitting a UPI reference marks payment as 'Pending Verification' until verified against bank records by the admin."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showPrivacyDialog = false },
                    modifier = Modifier.testTag("privacy_dialog_close_button")
                ) {
                    Text("OK")
                }
            }
        )
    }

    if (showHelpSupportDialog) {
        AlertDialog(
            onDismissRequest = { showHelpSupportDialog = false },
            modifier = Modifier.testTag("help_support_dialog"),
            title = {
                Text(
                    if (isHindi) "आदित्य ऑनलाइन सेंटर • सहायता केंद्र"
                    else "${contactConfig.centerName.ifBlank { "Aditya Online Center" }} • Help Desk"
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = contactConfig.location.ifBlank {
                                "Main Market, Kateya, Dist. Gopalganj, Bihar — 841437"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = NeonOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = contactConfig.workingHours.ifBlank {
                                "8:00 AM – 8:00 PM (Mon – Sat)"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = if (isHindi) {
                            "व्हाट्सएप: +91 ${contactConfig.whatsappNumber.ifBlank { "उपलब्ध नहीं" }}\nईमेल: ${contactConfig.email.ifBlank { "उपलब्ध नहीं" }}"
                        } else {
                            "WhatsApp: +91 ${contactConfig.whatsappNumber.ifBlank { "Not configured" }}\nEmail: ${contactConfig.email.ifBlank { "Not configured" }}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showHelpSupportDialog = false },
                    modifier = Modifier.testTag("help_dialog_close_button")
                ) {
                    Text(if (isHindi) "बंद करें" else "Close")
                }
            }
        )
    }
}

@Composable
private fun CustomerAccountEditableFieldRow(
    icon: ImageVector,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF93C5FD),
            modifier = Modifier.size(18.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricCyan.copy(alpha = 0.65f),
                unfocusedBorderColor = ElectricBlueBright.copy(alpha = 0.22f),
                focusedContainerColor = Color(0xFF061022),
                unfocusedContainerColor = Color(0xFF061022)
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(testTag)
        )
        Surface(
            shape = CircleShape,
            color = ElectricBlue.copy(alpha = 0.25f),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

private fun statusBadgeColor(status: String): Color = when (OrderStatusType.fromKey(status)) {
    OrderStatusType.COMPLETED -> StatusVerifiedGreen
    OrderStatusType.ACCEPTED -> ElectricCyan
    OrderStatusType.PROCESSING -> StatusProcessingBlue
    OrderStatusType.DOCUMENT_REQUIRED -> NeonOrange
    OrderStatusType.ON_HOLD -> LuminousPurple
    OrderStatusType.REJECTED, OrderStatusType.CANCELLED -> StatusErrorRed
    OrderStatusType.ORDER_RECEIVED -> StatusPendingAmber
}

private fun localizedOrderStatus(status: String, isHindi: Boolean): String {
    val st = OrderStatusType.fromKey(status)
    return if (isHindi) st.labelHi else st.labelEn
}

private fun localizedPaymentStatus(paymentStatus: String, isHindi: Boolean): String = when (paymentStatus) {
    "verified" -> if (isHindi) "भुगतान सत्यापित" else "Payment Verified"
    "pending_verification" -> if (isHindi) "UTR जाँच में" else "UTR Pending"
    "rejected" -> if (isHindi) "भुगतान अस्वीकृत" else "Payment Rejected"
    else -> if (isHindi) "भुगतान शेष" else "Unpaid"
}
