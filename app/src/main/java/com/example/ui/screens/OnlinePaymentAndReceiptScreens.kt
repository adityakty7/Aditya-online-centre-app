package com.example.ui.screens

import com.example.ui.components.FuturisticGradientButton
import com.example.ui.theme.ElectricBlue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import com.example.ui.theme.FuturisticCardBorderBrush
import com.example.ui.theme.BlueToPurpleGradientBrush
import com.example.ui.theme.CharcoalCardBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusPendingAmber
import com.example.ui.theme.StatusVerifiedGreen
import com.example.ui.theme.VividViolet
import com.example.ui.theme.LuminousPurple
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ObsidianBlack
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.BusinessSettings
import com.example.data.model.CustomerDocument
import com.example.data.model.OrderStatusType
import com.example.data.model.PaymentMethodType
import com.example.data.model.PaymentNotificationBuilder
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentSettingsConfig
import com.example.data.model.PaymentStatusType
import com.example.data.model.ServiceItem
import com.example.data.model.ServiceOrder
import com.example.data.model.ServicePaymentBreakdown
import com.example.data.repository.ReceiptPdfGenerator
import java.util.Locale

// ============================================================================
// PALETTE & THEME CONSTANTS (Matching Reference Image 10-Screen Neon Glass UI)
// ============================================================================




/**
 * Enumerates all 10 screens of the Online Payment & Digital Receipt System
 * from the visual reference design.
 */
enum class OnlinePaymentScreenStep(
    val stepNumber: Int,
    val shortTitleEn: String,
    val shortTitleHi: String,
    val fullTitleEn: String,
    val fullTitleHi: String
) {
    SCREEN_1_SERVICE_DETAILS(1, "1. Service", "1. सेवा विवरण", "Service Details", "सेवा विवरण"),
    SCREEN_2_ORDER_SUMMARY(2, "2. Summary", "2. ऑर्डर सारांश", "Order Summary", "ऑर्डर सारांश"),
    SCREEN_3_PAYMENT_METHOD(3, "3. Method", "3. भुगतान विधि", "Payment Method", "भुगतान का तरीका"),
    SCREEN_4_UPI_PAYMENT(4, "4. UPI QR", "4. UPI भुगतान", "UPI Payment", "UPI भुगतान"),
    SCREEN_5_VERIFYING_PAYMENT(5, "5. Verify", "5. भुगतान जांच", "Verifying Payment", "भुगतान सत्यापन"),
    SCREEN_6_PAYMENT_SUCCESS(6, "6. Success", "6. भुगतान सफल", "Payment Successful", "भुगतान सफल"),
    SCREEN_7_ORDER_CONFIRMATION(7, "7. Confirmed", "7. ऑर्डर कन्फर्म", "Order Confirmed", "ऑर्डर की पुष्टि"),
    SCREEN_8_DIGITAL_RECEIPT(8, "8. Receipt", "8. डिजिटल रसीद", "Payment Receipt", "भुगतान रसीद"),
    SCREEN_9_ORDER_TRACKING(9, "9. Tracking", "9. ऑर्डर ट्रैकिंग", "Order Details", "ऑर्डर विवरण"),
    SCREEN_10_RECEIPT_OPTIONS(10, "10. Options", "10. रसीद विकल्प", "Receipt Options", "रसीद विकल्प");

    companion object {
        fun fromStepNumber(num: Int): OnlinePaymentScreenStep =
            entries.firstOrNull { it.stepNumber == num } ?: SCREEN_1_SERVICE_DETAILS
    }
}

/**
 * Master 10-Screen Online Payment & Digital Receipt Flow Container.
 * Connects Service Details -> Order Summary -> Payment Method -> Dynamic UPI QR & Intent ->
 * Payment Verification -> Payment Success -> Order Confirmation -> Digital Receipt (PDF/Share) ->
 * Order Tracking -> Receipt Options.
 */
@Composable
fun OnlinePaymentAndReceiptFlowScreen(
    service: ServiceItem,
    activeOrder: ServiceOrder?,
    activePayment: PaymentRecord?,
    customerDocuments: List<CustomerDocument>,
    businessSettings: BusinessSettings,
    paymentSettings: PaymentSettingsConfig,
    language: AppLanguage,
    defaultCustomerName: String,
    defaultCustomerPhone: String,
    defaultCustomerEmail: String,
    isAdminUser: Boolean = false,
    initialStepNumber: Int = 1,
    onInitiateOrderAndPayment: (
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        applicantSummary: String,
        documentLinks: List<String>,
        discountAmount: Int,
        couponCode: String,
        paymentMethod: PaymentMethodType,
        onCreated: (ServiceOrder, PaymentRecord) -> Unit
    ) -> Unit,
    onSubmitManualPaymentClaim: (
        paymentId: String,
        orderId: String,
        utrReference: String,
        paymentTimestampText: String,
        screenshotPath: String,
        paymentMethod: PaymentMethodType,
        onSubmitted: (PaymentRecord) -> Unit
    ) -> Unit,
    onAdminVerifyPayment: (
        paymentId: String,
        newStatus: PaymentStatusType,
        note: String
    ) -> Unit = { _, _, _ -> },
    onOpenclassicOrderForm: () -> Unit = {},
    onOpenDocumentVault: () -> Unit = {},
    onBackToHome: () -> Unit,
    onStatusMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val isHindi = language == AppLanguage.HINDI

    var currentStep by rememberSaveable(initialStepNumber) {
        mutableStateOf(OnlinePaymentScreenStep.fromStepNumber(initialStepNumber))
    }

    // Editable order & customer state across screens 1-5
    var customerName by rememberSaveable {
        mutableStateOf(activePayment?.customerName?.ifBlank { defaultCustomerName } ?: defaultCustomerName)
    }
    var customerPhone by rememberSaveable {
        mutableStateOf(activePayment?.customerPhone?.ifBlank { defaultCustomerPhone } ?: defaultCustomerPhone)
    }
    var customerEmail by rememberSaveable {
        mutableStateOf(activePayment?.customerEmail?.ifBlank { defaultCustomerEmail } ?: defaultCustomerEmail)
    }
    var applicantNotes by rememberSaveable {
        mutableStateOf(activeOrder?.applicantDetailsSummary ?: "Apply for ${service.title}")
    }
    var couponCode by rememberSaveable { mutableStateOf(activePayment?.couponCode.orEmpty()) }
    var discountAmount by rememberSaveable { mutableStateOf(activePayment?.discountAmount ?: 0) }
    var selectedMethod by rememberSaveable {
        mutableStateOf(activePayment?.parsedMethod ?: PaymentMethodType.UPI_QR)
    }
    var isBookmarked by rememberSaveable { mutableStateOf(false) }

    val breakdown = remember(service, discountAmount, couponCode) {
        ServicePaymentBreakdown.calculateForService(
            service = service,
            discountAmount = discountAmount,
            couponCode = couponCode
        )
    }

    var confirmedPayment by remember { mutableStateOf<PaymentRecord?>(null) }
    val effectivePayment = activePayment?.takeIf {
        it.orderId.isNotBlank() && (it.orderId == activeOrder?.id || it.orderId == confirmedPayment?.orderId)
    }?.takeIf { confirmedPayment?.updatedAt?.let { local -> it.updatedAt != null && it.updatedAt >= local } ?: true } ?: confirmedPayment
    val displayStep = when {
        effectivePayment == null && currentStep.stepNumber >= 4 -> OnlinePaymentScreenStep.SCREEN_3_PAYMENT_METHOD
        currentStep.stepNumber in 4..5 && effectivePayment?.upiIdUsed.isNullOrBlank() ->
            OnlinePaymentScreenStep.SCREEN_7_ORDER_CONFIRMATION
        currentStep == OnlinePaymentScreenStep.SCREEN_6_PAYMENT_SUCCESS &&
            effectivePayment?.parsedStatus != PaymentStatusType.PAID -> OnlinePaymentScreenStep.SCREEN_7_ORDER_CONFIRMATION
        else -> currentStep
    }

    val pdfAction = paymentPdfAction(businessSettings, paymentSettings, onStatusMessage)
    var selectedDocumentIds by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    val uploads = remember(customerDocuments) {
        customerDocuments.filter(com.example.data.repository.DocumentStorageManager::hasPrivateUpload)
    }
    val selectedUploads = uploads.filter { it.id in selectedDocumentIds }

    BackHandler {
        if (currentStep.stepNumber > 1 && currentStep.stepNumber != initialStepNumber) {
            currentStep = OnlinePaymentScreenStep.fromStepNumber(currentStep.stepNumber - 1)
        } else {
            onBackToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBlack, CharcoalSurface)
                )
            )
            .testTag("online_payment_flow_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            // Interactive 10-Screen Step Selector Bar (Allows instant navigation & full visibility of all 10 screens)
            PaymentPhaseNavigation(
                currentStep = displayStep,
                isHindi = isHindi,
                onSelectStep = { currentStep = it }
            )

            AnimatedContent(
                targetState = displayStep,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "payment_10_screen_transition",
                modifier = Modifier.weight(1f)
            ) { step ->
                when (step) {
                    OnlinePaymentScreenStep.SCREEN_1_SERVICE_DETAILS -> {
                        PaymentScreen1ServiceDetails(
                            service = service,
                            breakdown = breakdown,
                            paymentSettings = paymentSettings,
                            isHindi = isHindi,
                            isBookmarked = isBookmarked,
                            onToggleBookmark = {
                                isBookmarked = !isBookmarked
                                onStatusMessage(
                                    if (isBookmarked) "Saved ${service.title} to Bookmarks"
                                    else "Removed ${service.title} from Bookmarks"
                                )
                            },
                            onBack = onBackToHome,
                            onProceedToOrder = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_2_ORDER_SUMMARY
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_2_ORDER_SUMMARY -> {
                        PaymentScreen2OrderSummary(
                            service = service,
                            breakdown = breakdown,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            applicantNotes = applicantNotes,
                            attachedDocuments = uploads,
                            selectedIds = selectedUploads.map { it.id },
                            savedOrder = activeOrder,
                            onToggleDocument = { id ->
                                selectedDocumentIds = ArrayList(if (id in selectedDocumentIds) selectedDocumentIds - id else selectedDocumentIds + id)
                            },
                            couponCode = couponCode,
                            isHindi = isHindi,
                            onUpdateCustomerInfo = { name, phone, notes ->
                                customerName = name
                                customerPhone = phone
                                applicantNotes = notes
                            },
                            onApplyCoupon = { code ->
                                val clean = code.trim().uppercase(Locale.US)
                                couponCode = clean
                                discountAmount = when (clean) {
                                    "ADITYA10", "BIHAR10" -> (service.price.toInt() * 10 / 100).coerceAtLeast(10)
                                    "WELCOME20" -> 20.coerceAtMost((service.price.toInt() / 2).coerceAtLeast(0))
                                    else -> 0
                                }
                                if (discountAmount > 0) {
                                    onStatusMessage("Coupon $clean applied: ₹$discountAmount saved!")
                                } else if (clean.isNotBlank()) {
                                    onStatusMessage("Invalid coupon. Try ADITYA10 or WELCOME20.")
                                }
                            },
                            onOpenDocumentVault = onOpenDocumentVault,
                            onBack = { currentStep = OnlinePaymentScreenStep.SCREEN_1_SERVICE_DETAILS },
                            onContinueToPayment = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_3_PAYMENT_METHOD
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_3_PAYMENT_METHOD -> {
                        PaymentScreen3PaymentMethod(
                            payableAmount = breakdown.finalPayableAmount,
                            selectedMethod = selectedMethod,
                            paymentSettings = paymentSettings,
                            isHindi = isHindi,
                            onSelectMethod = { selectedMethod = it },
                            onBack = { currentStep = OnlinePaymentScreenStep.SCREEN_2_ORDER_SUMMARY },
                            onProceedToPay = proceed@{
                                if (effectivePayment != null) {
                                    currentStep = if (effectivePayment.parsedStatus == PaymentStatusType.INITIATED &&
                                        effectivePayment.upiIdUsed.isNotBlank()) {
                                        OnlinePaymentScreenStep.SCREEN_4_UPI_PAYMENT
                                    } else OnlinePaymentScreenStep.SCREEN_7_ORDER_CONFIRMATION
                                    return@proceed
                                }
                                if (selectedUploads.size != selectedDocumentIds.size) {
                                    selectedDocumentIds = ArrayList(selectedUploads.map { it.id })
                                    currentStep = OnlinePaymentScreenStep.SCREEN_2_ORDER_SUMMARY
                                    onStatusMessage(if (isHindi) "दस्तावेज़ सूची बदल गई है। चयन फिर से जाँचें।" else "Your documents changed. Review your selection.")
                                    return@proceed
                                }
                                val docRefs = selectedUploads.map { it.toOrderAttachmentReference() }
                                onInitiateOrderAndPayment(
                                    customerName,
                                    customerPhone,
                                    customerEmail,
                                    applicantNotes,
                                    docRefs,
                                    breakdown.discountAmount,
                                    breakdown.couponCode,
                                    selectedMethod
                                ) { _, savedPayment ->
                                    confirmedPayment = savedPayment
                                    currentStep = OnlinePaymentScreenStep.SCREEN_4_UPI_PAYMENT
                                }
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_4_UPI_PAYMENT -> {
                        val payment = effectivePayment ?: return@AnimatedContent
                        PaymentScreen4UpiPayment(
                            payment = payment,
                            paymentSettings = paymentSettings,
                            isHindi = isHindi,
                            onCopyUpiId = { upi ->
                                copyToClipboard(context, "UPI ID", upi)
                                onStatusMessage("UPI ID copied: $upi")
                            },
                            onLaunchUpiApp = { appName, packageHint ->
                                launchUpiPaymentIntent(
                                    context = context,
                                    upiId = payment.upiIdUsed,
                                    payeeName = paymentSettings.payeeDisplayName.ifBlank { "Aditya Online Center" },
                                    amount = payment.finalPayableAmount,
                                    orderNumber = payment.orderId,
                                    serviceTitle = payment.serviceTitle,
                                    packageNameHint = packageHint,
                                    onStatus = onStatusMessage
                                )
                            },
                            onBack = { currentStep = OnlinePaymentScreenStep.SCREEN_3_PAYMENT_METHOD },
                            onMadePaymentClick = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_5_VERIFYING_PAYMENT
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_5_VERIFYING_PAYMENT -> {
                        val payment = effectivePayment ?: return@AnimatedContent
                        PaymentScreen5VerifyingPayment(
                            payment = payment,
                            isHindi = isHindi,
                            isAdminUser = isAdminUser,
                            onBack = { currentStep = OnlinePaymentScreenStep.SCREEN_4_UPI_PAYMENT },
                            onSubmitManualVerification = { utr, timestampText, screenshotUri ->
                                onSubmitManualPaymentClaim(
                                    payment.effectiveId,
                                    payment.orderId,
                                    utr,
                                    timestampText,
                                    screenshotUri,
                                    selectedMethod
                                ) { submitted ->
                                    confirmedPayment = submitted
                                    currentStep = OnlinePaymentScreenStep.SCREEN_7_ORDER_CONFIRMATION
                                }
                            },
                            onAdminApproveNow = { utr ->
                                onAdminVerifyPayment(
                                    payment.effectiveId,
                                    PaymentStatusType.PAID,
                                    "Verified by Admin Desk (UTR: ${utr.ifBlank { payment.transactionReference }})"
                                )
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_6_PAYMENT_SUCCESS -> {
                        val payment = effectivePayment ?: return@AnimatedContent
                        PaymentScreen6PaymentSuccess(
                            payment = payment,
                            isHindi = isHindi,
                            isAdminUser = isAdminUser,
                            onCopyOrderId = { ordNo ->
                                copyToClipboard(context, "Order ID", ordNo)
                                onStatusMessage("Order ID copied: $ordNo")
                            },
                            onAdminMarkPaid = {
                                onAdminVerifyPayment(
                                    payment.effectiveId,
                                    PaymentStatusType.PAID,
                                    "Verified via Admin Quick Action"
                                )
                            },
                            onViewOrderDetails = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_7_ORDER_CONFIRMATION
                            },
                            onViewReceipt = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_8_DIGITAL_RECEIPT
                            },
                            onBackToHome = onBackToHome
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_7_ORDER_CONFIRMATION -> {
                        val payment = effectivePayment ?: return@AnimatedContent
                        PaymentScreen7OrderConfirmation(
                            payment = payment,
                            isHindi = isHindi,
                            onCopyOrderId = { ordNo ->
                                copyToClipboard(context, "Order ID", ordNo)
                                onStatusMessage("Order ID copied: $ordNo")
                            },
                            onEditUtr = { currentStep = OnlinePaymentScreenStep.SCREEN_5_VERIFYING_PAYMENT },
                            onTrackOrder = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_9_ORDER_TRACKING
                            },
                            onViewReceipt = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_8_DIGITAL_RECEIPT
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_8_DIGITAL_RECEIPT -> {
                        val payment = effectivePayment ?: return@AnimatedContent
                        PaymentScreen8DigitalReceipt(
                            payment = payment,
                            businessSettings = businessSettings,
                            paymentSettings = paymentSettings,
                            isHindi = isHindi,
                            onBack = { currentStep = OnlinePaymentScreenStep.SCREEN_7_ORDER_CONFIRMATION },
                            onDownloadPdf = { pdfAction(payment, false) },
                            onShareReceipt = { pdfAction(payment, true) },
                            onOpenReceiptOptions = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_10_RECEIPT_OPTIONS
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_9_ORDER_TRACKING -> {
                        val payment = effectivePayment ?: return@AnimatedContent
                        PaymentScreen9OrderTracking(
                            payment = payment,
                            order = activeOrder,
                            isHindi = isHindi,
                            onBack = { currentStep = OnlinePaymentScreenStep.SCREEN_7_ORDER_CONFIRMATION },
                            onOpenDigitalReceipt = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_8_DIGITAL_RECEIPT
                            },
                            onOpenReceiptOptions = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_10_RECEIPT_OPTIONS
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_10_RECEIPT_OPTIONS -> {
                        val payment = effectivePayment ?: return@AnimatedContent
                        PaymentScreen10ReceiptOptions(
                            payment = payment,
                            businessSettings = businessSettings,
                            isHindi = isHindi,
                            onBack = { currentStep = OnlinePaymentScreenStep.SCREEN_8_DIGITAL_RECEIPT },
                            onViewReceipt = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_8_DIGITAL_RECEIPT
                            },
                            onDownloadPdf = { pdfAction(payment, false) },
                            onShareReceipt = { pdfAction(payment, true) },
                            onOrderDetails = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_9_ORDER_TRACKING
                            },
                            onContactSupport = {
                                val phone = businessSettings.whatsappNumber.ifBlank { "7488329525" }
                                val url = "https://wa.me/91$phone?text=" + Uri.encode(
                                    "Hello Aditya Online Center, I need help with Order #${payment.orderNumber} / Receipt ${payment.receiptNumber}."
                                )
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }.onFailure {
                                    onStatusMessage("Support WhatsApp: +91 $phone")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// TOP 10-SCREEN INTERACTIVE STEPPER BAR
// ============================================================================

@Composable
private fun PaymentPhaseNavigation(
    currentStep: OnlinePaymentScreenStep,
    isHindi: Boolean,
    onSelectStep: (OnlinePaymentScreenStep) -> Unit
) {
    var openPhase by remember { mutableStateOf<Int?>(null) }
    val labels = if (isHindi) listOf("समीक्षा", "भुगतान", "सत्यापन") else listOf("Review", "Pay", "Verify")
    val ranges = listOf(1..2, 3..4, 5..10)
    Row(
        modifier = Modifier.fillMaxWidth().background(ObsidianBlack).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ranges.forEachIndexed { index, steps ->
            Box(Modifier.weight(1f)) {
                FilterChip(
                    selected = currentStep.stepNumber in steps,
                    onClick = { openPhase = index },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("payment_phase_$index"),
                    label = { Text(labels[index]) }
                )
                DropdownMenu(expanded = openPhase == index, onDismissRequest = { openPhase = null }) {
                    OnlinePaymentScreenStep.entries.filter { it.stepNumber in steps }.forEach { step ->
                        DropdownMenuItem(
                            text = {
                                Text(when (step) {
                                    OnlinePaymentScreenStep.SCREEN_6_PAYMENT_SUCCESS ->
                                        if (isHindi) "भुगतान की स्थिति" else "Payment status"
                                    else -> if (isHindi) step.fullTitleHi else step.fullTitleEn
                                })
                            },
                            onClick = {
                                openPhase = null
                                onSelectStep(step)
                            },
                            modifier = Modifier.testTag("payment_step_chip_${step.stepNumber}")
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// SCREEN 1: SERVICE DETAILS (1. Service Details)
// ============================================================================

@Composable
fun PaymentScreen1ServiceDetails(
    service: ServiceItem,
    breakdown: ServicePaymentBreakdown,
    paymentSettings: PaymentSettingsConfig,
    isHindi: Boolean,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onBack: () -> Unit,
    onProceedToOrder: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_screen_1_service_details"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CharcoalSurface)
                            .border(1.dp, CharcoalCardBorder, CircleShape)
                            .testTag("payment_screen1_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = CrispWhite
                        )
                    }

                    // Neon 'A' Emblem
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF38BDF8), Color(0xFFA855F7))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "A",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                    }

                    Column {
                        Text(
                            text = "Aditya Online Center",
                            color = CrispWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isHindi) "आपका डिजिटल सेवा साथी" else "Your Digital Service Partner",
                            color = MutedSlate,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CharcoalSurface)
                        .border(1.dp, CharcoalCardBorder, CircleShape)
                        .testTag("payment_screen1_favorite_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Bookmark Service",
                        tint = if (isBookmarked) StatusErrorRed else CrispWhite
                    )
                }
            }
        }

        // Hero Service Card (3D Scholarship/Service Artwork + Badges)
        item {
            NeonGlassCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ServiceHeroArtworkTile(
                        category = service.category,
                        modifier = Modifier.size(84.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isHindi && service.titleHi.isNotBlank()) service.titleHi else service.title,
                            color = CrispWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (isHindi && service.descriptionHi.isNotBlank()) {
                                service.descriptionHi
                            } else {
                                service.shortDescription.ifBlank {
                                    "Apply for ${service.title} with expert verification & portal support."
                                }
                            },
                            color = MutedSlate,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = StatusErrorRed.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "लोकप्रिय" else "Popular",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = Color(0xFF1D4ED8),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (isHindi) "सरकारी सेवा" else "Government Service",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4 Process Feature Tiles (Form Filling, Document Check, Upload & Submit, Status Tracking)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProcessFeatureTile(
                    icon = Icons.Default.Edit,
                    title = if (isHindi) "फॉर्म भरना" else "Form\nFilling",
                    modifier = Modifier.weight(1f)
                )
                ProcessFeatureTile(
                    icon = Icons.Default.FactCheck,
                    title = if (isHindi) "दस्तावेज़ जांच" else "Document\nCheck",
                    modifier = Modifier.weight(1f)
                )
                ProcessFeatureTile(
                    icon = Icons.Default.CloudUpload,
                    title = if (isHindi) "अपलोड व सबमिट" else "Upload &\nSubmit",
                    modifier = Modifier.weight(1f)
                )
                ProcessFeatureTile(
                    icon = Icons.Default.TrackChanges,
                    title = if (isHindi) "स्टेटस ट्रैकिंग" else "Status\nTracking",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Price Breakdown Card
        item {
            NeonGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "सेवा शुल्क (Service Charge)" else "Service Charge",
                            color = MutedSlate,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "₹${breakdown.serviceCharge}",
                            color = CrispWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "सरकारी शुल्क (लगभग)" else "Government Fee (Approx)",
                            color = MutedSlate,
                            fontSize = 14.sp
                        )
                        Text(
                            text = breakdown.governmentFeeRangeLabel,
                            color = CrispWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    HorizontalDivider(color = CharcoalCardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "कुल राशि (Total Amount)" else "Total Amount",
                            color = CrispWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "₹${breakdown.finalPayableAmount}",
                            color = StatusVerifiedGreen,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            modifier = Modifier.testTag("payment_screen1_total_amount")
                        )
                    }
                }
            }
        }

        // Info Notice Box
        item {
            Surface(
                color = Color(0xFF0A1936),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElectricBlueBright.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isHindi) {
                            paymentSettings.defaultGovernmentFeeNoteHi
                        } else {
                            paymentSettings.defaultGovernmentFeeNoteEn
                        },
                        color = CrispWhite.copy(alpha = 0.9f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Required Documents & Turnaround Time Summary
        item {
            NeonGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "आवश्यक दस्तावेज़ और समय" else "Required Documents & Turnaround",
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = StatusVerifiedGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = service.turnaroundTime.ifBlank { "24 - 48 Hours" },
                                color = StatusVerifiedGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    val reqs = if (service.requirements.isNotEmpty()) {
                        service.requirements.take(4)
                    } else {
                        listOf("Aadhaar Card", "Passport-size Photo", "Mobile Number linked with Aadhaar")
                    }
                    reqs.forEach { req ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = StatusVerifiedGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = req,
                                color = MutedSlate,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Primary CTA: Proceed to Order ->
        item {
            Spacer(modifier = Modifier.height(4.dp))
            NeonGradientButton(
                text = if (isHindi) "ऑर्डर के लिए आगे बढ़ें" else "Proceed to Order",
                testTag = "payment_screen1_proceed_button",
                onClick = onProceedToOrder
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ============================================================================
// SCREEN 2: ORDER SUMMARY (2. Order Summary)
// ============================================================================

@Composable
fun PaymentScreen2OrderSummary(
    service: ServiceItem,
    breakdown: ServicePaymentBreakdown,
    customerName: String,
    customerPhone: String,
    applicantNotes: String,
    attachedDocuments: List<CustomerDocument>,
    selectedIds: List<String> = emptyList(),
    savedOrder: ServiceOrder? = null,
    onToggleDocument: (String) -> Unit = {},
    couponCode: String,
    isHindi: Boolean,
    onUpdateCustomerInfo: (name: String, phone: String, notes: String) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onOpenDocumentVault: () -> Unit,
    onBack: () -> Unit,
    onContinueToPayment: () -> Unit
) {
    var showEditDetails by rememberSaveable { mutableStateOf(false) }
    var draftName by rememberSaveable(customerName) { mutableStateOf(customerName) }
    var draftPhone by rememberSaveable(customerPhone) { mutableStateOf(customerPhone) }
    var draftNotes by rememberSaveable(applicantNotes) { mutableStateOf(applicantNotes) }
    var draftCoupon by rememberSaveable(couponCode) { mutableStateOf(couponCode) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_screen_2_order_summary"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PaymentScreenTopBar(
                title = if (isHindi) "ऑर्डर सारांश" else "Order Summary",
                onBack = onBack,
                backTestTag = "payment_screen2_back_button"
            )
        }

        // Selected Service Mini Card
        item {
            NeonGlassCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ServiceHeroArtworkTile(
                        category = service.category,
                        modifier = Modifier.size(56.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi && service.titleHi.isNotBlank()) service.titleHi else service.title,
                            color = CrispWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isHindi) "फॉर्म भरना और पोर्टल सबमिशन" else "Form Filling & Submission",
                            color = MutedSlate,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "₹${breakdown.serviceCharge}",
                        color = CrispWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
            }
        }

        // What's Included? Checklist Card
        item {
            NeonGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHindi) "इसमें क्या शामिल है?" else "What's Included?",
                        color = CrispWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    val items = if (isHindi) breakdown.includedFeaturesHi else breakdown.includedFeaturesEn
                    items.forEach { feature ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = StatusVerifiedGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = feature,
                                color = CrispWhite.copy(alpha = 0.92f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Customer & Documents Summary + Edit Option
        item {
            NeonGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "ग्राहक और दस्तावेज़ विवरण" else "Customer & Attached Documents",
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (showEditDetails) (if (isHindi) "बंद करें" else "Done")
                            else (if (isHindi) "संपादित करें" else "Edit Details"),
                            color = ElectricBlueBright,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { showEditDetails = !showEditDetails }
                                .testTag("payment_screen2_edit_details_toggle")
                        )
                    }

                    Text(
                        text = "$customerName • +91 $customerPhone",
                        color = CrispWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (savedOrder != null) {
                            if (isHindi) "ऑर्डर से जुड़े दस्तावेज़: ${savedOrder.documentLinks.size}" else "Linked to order: ${savedOrder.documentLinks.size}"
                        } else if (isHindi) "इस ऑर्डर के लिए चुने गए: ${selectedIds.size}/10" else "Selected for this order: ${selectedIds.size}/10",
                        color = MutedSlate,
                        fontSize = 12.sp
                    )

                    if (savedOrder == null) attachedDocuments.forEach { doc ->
                        val selected = doc.id in selectedIds
                        Row(
                            Modifier.fillMaxWidth().toggleable(
                                value = selected,
                                enabled = selected || selectedIds.size < 10,
                                role = androidx.compose.ui.semantics.Role.Checkbox,
                                onValueChange = { onToggleDocument(doc.id) }
                            ).minimumInteractiveComponentSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.Checkbox(checked = selected, onCheckedChange = null)
                            Text("${doc.documentName} · ${doc.fileName}", Modifier.padding(start = 8.dp), color = CrispWhite)
                        }
                    }

                    if (showEditDetails) {
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = {
                                draftName = it
                                onUpdateCustomerInfo(draftName, draftPhone, draftNotes)
                            },
                            label = { Text("Applicant Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_screen2_name_input"),
                            colors = paymentTextFieldColors()
                        )
                        OutlinedTextField(
                            value = draftPhone,
                            onValueChange = {
                                draftPhone = it.filter { ch -> ch.isDigit() }.take(10)
                                onUpdateCustomerInfo(draftName, draftPhone, draftNotes)
                            },
                            label = { Text("10-Digit Mobile Number") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_screen2_phone_input"),
                            colors = paymentTextFieldColors()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = draftCoupon,
                                onValueChange = { draftCoupon = it },
                                label = { Text("Promo Code (ADITYA10)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("payment_screen2_coupon_input"),
                                colors = paymentTextFieldColors()
                            )
                            Button(
                                onClick = { onApplyCoupon(draftCoupon) },
                                colors = ButtonDefaults.buttonColors(containerColor = VividViolet),
                                modifier = Modifier.testTag("payment_screen2_apply_coupon_button")
                            ) {
                                Text("Apply")
                            }
                        }
                    }
                }
            }
        }

        // Price Details Card
        item {
            NeonGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHindi) "मूल्य विवरण (Price Details)" else "Price Details",
                        color = CrispWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isHindi) "सेवा शुल्क" else "Service Charge",
                            color = MutedSlate,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "₹${breakdown.serviceCharge}",
                            color = CrispWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isHindi) "सरकारी शुल्क (लगभग)" else "Government Fee (Approx)",
                            color = MutedSlate,
                            fontSize = 13.sp
                        )
                        Text(
                            text = breakdown.governmentFeeRangeLabel,
                            color = CrispWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    if (breakdown.discountAmount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Discount (${breakdown.couponCode})",
                                color = StatusVerifiedGreen,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "- ₹${breakdown.discountAmount}",
                                color = StatusVerifiedGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    HorizontalDivider(color = CharcoalCardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "कुल देय राशि" else "Total Amount",
                            color = CrispWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "₹${breakdown.finalPayableAmount}",
                            color = CrispWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }

        // Green Highlight Banner: Pay now to confirm your order.
        item {
            Surface(
                color = Color(0xFF072922),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StatusVerifiedGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(StatusVerifiedGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = if (isHindi) "अपना ऑर्डर कन्फर्म करने के लिए अभी भुगतान करें।"
                        else "Pay now to confirm your order.",
                        color = StatusVerifiedGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Primary CTA: Continue to Payment ->
        item {
            Spacer(modifier = Modifier.height(4.dp))
            NeonGradientButton(
                text = if (isHindi) "भुगतान के लिए आगे बढ़ें" else "Continue to Payment",
                testTag = "payment_screen2_continue_button",
                onClick = onContinueToPayment
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ============================================================================
// SCREEN 3: PAYMENT METHOD (3. Payment Method)
// ============================================================================

@Composable
fun PaymentScreen3PaymentMethod(
    payableAmount: Int,
    selectedMethod: PaymentMethodType,
    paymentSettings: PaymentSettingsConfig,
    isHindi: Boolean,
    onSelectMethod: (PaymentMethodType) -> Unit,
    onBack: () -> Unit,
    onProceedToPay: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_screen_3_payment_method"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PaymentScreenTopBar(
                title = if (isHindi) "भुगतान का तरीका" else "Payment Method",
                onBack = onBack,
                backTestTag = "payment_screen3_back_button"
            )
        }

        // 100% Secure & Safe Payment Badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = StatusVerifiedGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHindi) "100% सुरक्षित और प्रमाणित भुगतान" else "100% Secure & Safe Payment",
                    color = ElectricCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Active Option 1: UPI (Recommended) - Dynamic QR + Installed UPI Apps
        item {
            val isSelected = selectedMethod == PaymentMethodType.UPI_QR
            Surface(
                color = if (isSelected) Color(0xFF101F44) else CharcoalSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        brush = if (isSelected) BlueToPurpleGradientBrush else Brush.linearGradient(listOf(CharcoalCardBorder, CharcoalCardBorder)),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onSelectMethod(PaymentMethodType.UPI_QR) }
                    .testTag("payment_method_option_upi_qr")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    RadioCheckCircle(selected = isSelected)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "UPI ",
                                color = CrispWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (isHindi) "(अनुशंसित)" else "(Recommended)",
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        // Brand Pills: PhonePe, GPay, Paytm, BHIM
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            UpiMiniBrandChip(label = "PhonePe", bg = Color(0xFFF8FAFC), textColor = Color(0xFF5F259F))
                            UpiMiniBrandChip(label = "G Pay", bg = Color(0xFFF8FAFC), textColor = Color(0xFF1D4ED8))
                            UpiMiniBrandChip(label = "Paytm", bg = Color(0xFFF8FAFC), textColor = Color(0xFF0284C7))
                            UpiMiniBrandChip(label = "BHIM", bg = Color(0xFFF8FAFC), textColor = Color(0xFF15803D))
                        }
                    }
                }
            }
        }

        // Active Option 2: Direct UPI App Intent
        item {
            PaymentMethodSelectableCard(
                title = if (isHindi) "सीधे UPI ऐप से भुगतान (UPI Intent)" else "UPI App Direct Intent",
                subtitle = if (isHindi) "PhonePe, Google Pay, Paytm या BHIM सीधे खोलें"
                else "Open installed UPI app with pre-filled ₹$payableAmount & order ID",
                icon = Icons.Default.QrCode2,
                selected = selectedMethod == PaymentMethodType.UPI_INTENT,
                testTag = "payment_method_option_upi_intent",
                onClick = { onSelectMethod(PaymentMethodType.UPI_INTENT) }
            )
        }

        // Active Option 3: Manual UPI Transfer + UTR Verification
        item {
            PaymentMethodSelectableCard(
                title = if (isHindi) "मैनुअल UPI ट्रांसफर + UTR सत्यापन" else "UPI ID Transfer + UTR Verification",
                subtitle = if (isHindi) "UPI से भुगतान करें और UTR दर्ज करें"
                else "Pay by UPI and submit your UPI transaction reference",
                icon = Icons.Default.Verified,
                selected = selectedMethod == PaymentMethodType.MANUAL_UPI,
                testTag = "payment_method_option_manual_upi",
                onClick = { onSelectMethod(PaymentMethodType.MANUAL_UPI) }
            )
        }

        // Gateway Architecture Cards (Shown clearly as Gateway-Ready / Requires Merchant Gateway Configuration, NOT active fake inputs)
        item {
            GatewayComingSoonMethodRow(
                title = "Debit / Credit Card",
                subtitle = "VISA • MasterCard • RuPay (Activates when Merchant PG is enabled)",
                icon = Icons.Default.CreditCard
            )
        }
        item {
            GatewayComingSoonMethodRow(
                title = "Net Banking",
                subtitle = "All major banks (Gateway-ready module)",
                icon = Icons.Default.AccountBalance
            )
        }
        item {
            GatewayComingSoonMethodRow(
                title = "Wallet",
                subtitle = "Paytm, Amazon Pay, etc. (Gateway-ready module)",
                icon = Icons.Default.AccountBalanceWallet
            )
        }

        // Primary CTA: Pay ₹150 ->
        item {
            Spacer(modifier = Modifier.height(6.dp))
            NeonGradientButton(
                text = if (isHindi) "₹$payableAmount का भुगतान करें" else "Pay ₹$payableAmount",
                testTag = "payment_screen3_pay_button",
                onClick = onProceedToPay
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ============================================================================
// SCREEN 4: UPI PAYMENT (4. UPI Payment - Dynamic QR + Installed UPI Apps)
// ============================================================================

@Composable
fun PaymentScreen4UpiPayment(
    payment: PaymentRecord,
    paymentSettings: PaymentSettingsConfig,
    isHindi: Boolean,
    onCopyUpiId: (String) -> Unit,
    onLaunchUpiApp: (appName: String, packageHint: String?) -> Unit,
    onBack: () -> Unit,
    onMadePaymentClick: () -> Unit
) {
    val configuredUpiId = payment.upiIdUsed
    val payeeName = paymentSettings.payeeDisplayName.ifBlank { "Aditya Online Center" }
    val qrPayload = remember(configuredUpiId, payeeName, payment.finalPayableAmount, payment.orderId) {
        "upi://pay?pa=${Uri.encode(configuredUpiId)}&pn=${Uri.encode(payeeName)}" +
            "&am=${payment.finalPayableAmount}&cu=INR&tn=${Uri.encode("Order ${payment.orderNumber}")}" +
            "&tr=${Uri.encode(payment.orderId)}"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_screen_4_upi_payment"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            PaymentScreenTopBar(
                title = if (isHindi) "UPI भुगतान" else "UPI Payment",
                onBack = onBack,
                backTestTag = "payment_screen4_back_button"
            )
        }

        // White QR Code Card with Scan & Pay ₹150
        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .border(2.dp, ElectricBlueBright.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .testTag("payment_screen4_qr_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(payeeName, color = Color(0xFF0F172A), style = MaterialTheme.typography.titleMedium)
                    DynamicUpiQrCanvas(
                        qrData = qrPayload,
                        modifier = Modifier.size(185.dp)
                    )
                    Text(
                        text = if (isHindi) "स्कैन और भुगतान करें" else "Scan & Pay",
                        color = Color(0xFF334155),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "₹${payment.finalPayableAmount}",
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        modifier = Modifier.testTag("payment_screen4_amount_text")
                    )
                }
            }
        }

        // UPI ID Bar + Copy Button
        item {
            Surface(
                color = CharcoalSurface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CharcoalCardBorder, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "UPI ID · $configuredUpiId",
                        color = CrispWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { onCopyUpiId(configuredUpiId) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("payment_screen4_copy_upi_button")
                    ) {
                        Text(
                            text = if (isHindi) "कॉपी" else "Copy",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4 Installed UPI App Launch Tiles: PhonePe, Google Pay, Paytm, BHIM
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                UpiAppLauncherTile(
                    appName = "PhonePe",
                    badgeText = "पे",
                    badgeBg = Color(0xFF5F259F),
                    badgeFg = Color.White,
                    testTag = "upi_app_phonepe",
                    onClick = { onLaunchUpiApp("PhonePe", "com.phonepe.app") }
                )
                UpiAppLauncherTile(
                    appName = "Google Pay",
                    badgeText = "G Pay",
                    badgeBg = Color.White,
                    badgeFg = Color(0xFF1D4ED8),
                    testTag = "upi_app_gpay",
                    onClick = { onLaunchUpiApp("Google Pay", "com.google.android.apps.nbu.paisa.user") }
                )
                UpiAppLauncherTile(
                    appName = "Paytm",
                    badgeText = "Paytm",
                    badgeBg = Color.White,
                    badgeFg = Color(0xFF0284C7),
                    testTag = "upi_app_paytm",
                    onClick = { onLaunchUpiApp("Paytm", "net.one97.paytm") }
                )
                UpiAppLauncherTile(
                    appName = "BHIM",
                    badgeText = "BHIM",
                    badgeBg = Color.White,
                    badgeFg = Color(0xFF15803D),
                    testTag = "upi_app_bhim",
                    onClick = { onLaunchUpiApp("BHIM", "in.org.npci.upiapp") }
                )
            }
        }

        // Payment Instruction Notice
        item {
            Surface(
                color = Color(0xFF0A1936),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElectricBlueBright.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isHindi) paymentSettings.paymentInstructionsHi
                        else "After payment, submit your UTR reference to verify & confirm your order.",
                        color = CrispWhite.copy(alpha = 0.9f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Primary CTA: I Have Made the Payment
        item {
            NeonGradientButton(
                text = if (isHindi) "मैंने भुगतान कर दिया है (I Have Made the Payment)" else "I Have Made the Payment",
                testTag = "payment_screen4_made_payment_button",
                onClick = onMadePaymentClick,
                showArrow = false
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ============================================================================
// SCREEN 5: VERIFYING PAYMENT (5. Payment Processing / Verification)
// ============================================================================

@Composable
fun PaymentScreen5VerifyingPayment(
    payment: PaymentRecord,
    isHindi: Boolean,
    isAdminUser: Boolean,
    onBack: () -> Unit,
    onSubmitManualVerification: (utr: String, timestampText: String, screenshotUri: String) -> Unit,
    onAdminApproveNow: (utr: String) -> Unit
) {
    var utrInput by rememberSaveable(payment.transactionReference) {
        mutableStateOf(payment.transactionReference)
    }
    var paymentTimeInput by rememberSaveable(payment.paymentTimestampText) {
        mutableStateOf(payment.paymentTimestampText)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_screen_5_verifying_payment"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            PaymentScreenTopBar(
                title = if (isHindi) "भुगतान की जांच" else "Verifying Payment",
                onBack = onBack,
                backTestTag = "payment_screen5_back_button"
            )
        }

        item {
            val awaitingVerification = payment.parsedStatus == PaymentStatusType.PENDING_VERIFICATION
            Text(
                text = if (awaitingVerification) {
                    if (isHindi) "सत्यापन लंबित" else "Verification pending"
                } else if (isHindi) "भुगतान के बाद अपना UTR दर्ज करें" else "Enter your UTR after payment",
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = CrispWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                textAlign = TextAlign.Center
            )
        }

        item {
            NeonGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isHindi) "UPI UTR / ट्रांजेक्शन रेफरेंस दर्ज करें"
                        else "Submit UPI Transaction / UTR Reference",
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (isHindi) {
                            "UTR भेजने के बाद, एडमिन की जाँच तक सत्यापन लंबित रहेगा।"
                        } else {
                            "After you submit your UTR, verification stays pending until an authorized admin checks the payment."
                        },
                        color = MutedSlate,
                        fontSize = 11.sp
                    )

                    OutlinedTextField(
                        value = utrInput,
                        supportingText = { Text(if (isHindi) "अपने UPI ऐप की रसीद पर दिया रेफ़रेंस नंबर लिखें।" else "Find the reference number on the receipt in your UPI app.") },
                        onValueChange = {
                            utrInput = it
                            validationError = null
                        },
                        label = { Text(if (isHindi) "UTR / UPI Ref ID *" else "UTR / UPI Ref ID *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_screen5_utr_input"),
                        colors = paymentTextFieldColors()
                    )

                    OutlinedTextField(
                        value = paymentTimeInput,
                        onValueChange = { paymentTimeInput = it },
                        label = { Text(if (isHindi) "भुगतान का समय" else "Payment Date & Time") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_screen5_time_input"),
                        colors = paymentTextFieldColors()
                    )

                    if (validationError != null) {
                        Text(
                            text = validationError.orEmpty(),
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            color = StatusErrorRed,
                            fontSize = 12.sp
                        )
                    }

                    NeonGradientButton(
                        text = if (isHindi) "सत्यापन के लिए UTR सबमिट करें" else "Submit Payment for Verification",
                        testTag = "payment_screen5_submit_verification_button",
                        onClick = {
                            if (!com.example.data.model.isValidUpiReference(utrInput)) {
                                validationError = if (isHindi) "6–50 अंग्रेज़ी अक्षर या अंक दर्ज करें।" else "Enter the 6–50 letters or digits from your UPI transaction."
                            } else {
                                onSubmitManualVerification(utrInput.trim(), paymentTimeInput.trim(), "")
                            }
                        }
                    )

                    if (isAdminUser) {
                        OutlinedButton(
                            onClick = { onAdminApproveNow(utrInput.trim()) },
                            border = androidx.compose.foundation.BorderStroke(1.dp, StatusVerifiedGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_screen5_admin_verify_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = StatusVerifiedGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Admin Desk: Verify & Mark Paid Now",
                                color = StatusVerifiedGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }


    }
}

// ============================================================================
// SCREEN 6: PAYMENT SUCCESS (6. Payment Success)
// ============================================================================

@Composable
fun PaymentScreen6PaymentSuccess(
    payment: PaymentRecord,
    isHindi: Boolean,
    isAdminUser: Boolean,
    onCopyOrderId: (String) -> Unit,
    onAdminMarkPaid: () -> Unit,
    onViewOrderDetails: () -> Unit,
    onViewReceipt: () -> Unit,
    onBackToHome: () -> Unit
) {
    val isPaid = payment.parsedStatus == PaymentStatusType.PAID
    val cleanOrderNo = "#${payment.orderNumber.removePrefix("#")}"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_screen_6_payment_success"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Celebratory Glowing Green Checkmark + Confetti Canvas
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
                contentAlignment = Alignment.Center
            ) {
                ConfettiSparklesCanvas(modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPaid) StatusVerifiedGreen.copy(alpha = 0.18f)
                            else StatusPendingAmber.copy(alpha = 0.18f)
                        )
                        .border(
                            width = 3.dp,
                            color = if (isPaid) StatusVerifiedGreen else StatusPendingAmber,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPaid) Icons.Default.Check else Icons.Default.HourglassTop,
                        contentDescription = null,
                        tint = if (isPaid) StatusVerifiedGreen else StatusPendingAmber,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }

        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isPaid) {
                        if (isHindi) "भुगतान सफल!" else "Payment Successful!"
                    } else {
                        if (isHindi) "भुगतान सत्यापन लंबित" else "Payment Pending Verification"
                    },
                    color = CrispWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    modifier = Modifier.testTag("payment_screen6_headline")
                )
                Text(
                    text = "₹${payment.finalPayableAmount}",
                    color = if (isPaid) StatusVerifiedGreen else StatusPendingAmber,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 34.sp
                )
                Text(
                    text = if (isPaid) {
                        if (isHindi) "आपका भुगतान सफलतापूर्वक सत्यापित हो गया है।"
                        else "Your payment has been confirmed."
                    } else {
                        if (isHindi) "आपका UTR सबमिट हो गया है और एडमिन सत्यापन की प्रतीक्षा में है।"
                        else "Your UTR claim is submitted and awaiting Admin verification."
                    },
                    color = MutedSlate,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Transaction Details Card
        item {
            NeonGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Order ID", color = MutedSlate, fontSize = 13.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = cleanOrderNo,
                                color = CrispWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Order ID",
                                tint = ElectricCyan,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onCopyOrderId(cleanOrderNo) }
                                    .testTag("payment_screen6_copy_order_id")
                            )
                        }
                    }

                    HorizontalDivider(color = CharcoalCardBorder)

                    PaymentKeyValueRow(
                        label = "Transaction ID",
                        value = payment.transactionReference.ifBlank { "—" }
                    )

                    HorizontalDivider(color = CharcoalCardBorder)

                    PaymentKeyValueRow(
                        label = "Payment Method",
                        value = "UPI",
                        trailingBadgeColor = StatusVerifiedGreen
                    )

                    HorizontalDivider(color = CharcoalCardBorder)

                    PaymentKeyValueRow(
                        label = "Paid On",
                        value = payment.formattedDateTime(),
                        trailingBadgeColor = StatusVerifiedGreen
                    )
                }
            }
        }

        if (!isPaid && isAdminUser) {
            item {
                OutlinedButton(
                    onClick = onAdminMarkPaid,
                    border = androidx.compose.foundation.BorderStroke(1.dp, StatusVerifiedGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_screen6_admin_mark_paid_button")
                ) {
                    Text(
                        text = "Admin: Approve & Mark Payment as Paid",
                        color = StatusVerifiedGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Actions: View Order Details & Back to Home
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeonGradientButton(
                    text = if (isHindi) "ऑर्डर विवरण देखें" else "View Order Details",
                    testTag = "payment_screen6_view_order_button",
                    onClick = onViewOrderDetails,
                    showArrow = false
                )

                OutlinedButton(
                    onClick = onViewReceipt,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("payment_screen6_view_receipt_button")
                ) {
                    Text(
                        text = if (isHindi) "डिजिटल रसीद देखें" else "View Payment Receipt",
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onBackToHome,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CharcoalCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("payment_screen6_home_button")
                ) {
                    Text(
                        text = if (isHindi) "होम पर वापस जाएं" else "Back to Home",
                        color = CrispWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ============================================================================
// SCREEN 7: ORDER CONFIRMATION (7. Order Confirmation)
// ============================================================================

@Composable
fun PaymentScreen7OrderConfirmation(
    payment: PaymentRecord,
    isHindi: Boolean,
    onCopyOrderId: (String) -> Unit,
    onEditUtr: () -> Unit = {},
    onTrackOrder: () -> Unit,
    onViewReceipt: () -> Unit
) {
    val cleanOrderNo = "#${payment.orderNumber.removePrefix("#")}"
    val isPaid = payment.parsedStatus == PaymentStatusType.PAID

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_screen_7_order_confirmation"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 3D Isometric Parcel Box Illustration with Green Checkmark
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp),
                contentAlignment = Alignment.Center
            ) {
                ConfettiSparklesCanvas(modifier = Modifier.fillMaxSize())
                ParcelBox3DIllustration(modifier = Modifier.size(96.dp))
            }
        }

        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isHindi) "ऑर्डर कन्फर्म हो गया" else "Order Confirmed",
                    color = CrispWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    modifier = Modifier.testTag("payment_screen7_title")
                )
                Text(
                    text = if (isHindi) "आपका ऑर्डर सफलतापूर्वक बना दिया गया है और अब समीक्षाधीन है।"
                    else "Your order has been successfully created and is now under review.",
                    color = MutedSlate,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Order Confirmation Details Card with Separate Payment Status & Order Status Pills
        item {
            NeonGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Order ID", color = MutedSlate, fontSize = 13.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = cleanOrderNo,
                                color = CrispWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Order ID",
                                tint = ElectricCyan,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onCopyOrderId(cleanOrderNo) }
                            )
                        }
                    }

                    HorizontalDivider(color = CharcoalCardBorder)

                    PaymentKeyValueRow(
                        label = "Service",
                        value = payment.serviceTitle.ifBlank { if (isHindi) "सेवा" else "Service" }
                    )

                    HorizontalDivider(color = CharcoalCardBorder)

                    PaymentKeyValueRow(
                        label = "Total Amount",
                        value = "₹${payment.finalPayableAmount}"
                    )

                    HorizontalDivider(color = CharcoalCardBorder)

                    // Payment Status Pill (Green 'Paid' vs Amber 'Pending Verification')
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Payment Status", color = MutedSlate, fontSize = 13.sp)
                        Surface(
                            color = if (isPaid) Color(0xFF15803D) else Color(0xFFB45309),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("payment_screen7_payment_status_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPaid) Icons.Default.CheckCircle else Icons.Default.HourglassTop,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isPaid) "Paid" else payment.parsedStatus.badgeTextEn,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = CharcoalCardBorder)

                    if (payment.transactionReference.isNotBlank()) {
                        PaymentKeyValueRow("UTR", payment.transactionReference)
                        PaymentKeyValueRow(if (isHindi) "भुगतान समय" else "Payment time", payment.formattedDateTime())
                    }
                    if (payment.upiIdUsed.isNotBlank() && payment.parsedStatus in listOf(
                            PaymentStatusType.INITIATED, PaymentStatusType.PENDING_VERIFICATION, PaymentStatusType.FAILED
                        ) && payment.orderStatusSnapshot in listOf("pending", "order_received", "accepted", "action_required", "document_required", "on_hold")) {
                        TextButton(onClick = onEditUtr) {
                            Text(if (isHindi) "UTR दर्ज करें या सुधारें" else "Enter or correct UTR")
                        }
                    }
                    if (payment.verificationNote.isNotBlank()) {
                        PaymentKeyValueRow(if (isHindi) "एडमिन का संदेश" else "Verification note", payment.verificationNote)
                    }
                    // Order Status Pill (Blue 'Received')
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Order Status", color = MutedSlate, fontSize = 13.sp)
                        Surface(
                            color = Color(0xFF2563EB),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("payment_screen7_order_status_badge")
                        ) {
                            Text(
                                text = com.example.data.model.OrderStatusType.fromKey(payment.orderStatusSnapshot).labelEn,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Actions: Track Your Order -> & View Receipt
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeonGradientButton(
                    text = if (isHindi) "अपना ऑर्डर ट्रैक करें" else "Track Your Order",
                    testTag = "payment_screen7_track_order_button",
                    onClick = onTrackOrder
                )

                OutlinedButton(
                    onClick = onViewReceipt,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CharcoalCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("payment_screen7_view_receipt_button")
                ) {
                    Text(
                        text = payment.documentTitle(isHindi),
                        color = CrispWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ============================================================================
// SCREEN 8: DIGITAL RECEIPT (8. Digital Receipt)
// ============================================================================

@Composable
fun PaymentScreen8DigitalReceipt(
    payment: PaymentRecord,
    businessSettings: BusinessSettings,
    paymentSettings: PaymentSettingsConfig,
    isHindi: Boolean,
    onBack: () -> Unit,
    onDownloadPdf: () -> Unit,
    onShareReceipt: () -> Unit,
    onOpenReceiptOptions: () -> Unit
) {
    val isPaid = payment.parsedStatus == PaymentStatusType.PAID
    val cleanOrderNo = "#${payment.orderNumber.removePrefix("#")}"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_screen_8_digital_receipt"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PaymentScreenTopBar(
                    title = payment.documentTitle(isHindi),
                    onBack = onBack,
                    backTestTag = "payment_screen8_back_button",
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (isHindi) "विकल्प" else "Options",
                    color = ElectricCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onOpenReceiptOptions() }
                        .padding(8.dp)
                        .testTag("payment_screen8_options_link")
                )
            }
        }

        // Crisp White Paper Receipt Card inside Neon Frame (Exact match to Screen 8 in Reference Image)
        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, ElectricBlueBright.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                    .testTag("payment_screen8_white_receipt_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Receipt Header: Aditya Online Center + PAID Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFF38BDF8), Color(0xFFA855F7))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "A",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                            Column {
                                Text(
                                    text = businessSettings.centerName.ifBlank { "Aditya Online Center" },
                                    color = Color(0xFF0F172A),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Your Digital Service Partner",
                                    color = Color(0xFF64748B),
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Surface(
                            color = if (isPaid) Color(0xFF166534) else Color(0xFF854D0E),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isHindi) payment.parsedStatus.badgeTextHi else payment.parsedStatus.badgeTextEn,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = payment.documentTitle(isHindi),
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    // Receipt No, Order ID, Date & Time
                    ReceiptPaperRow(
                        label = "Receipt No.",
                        value = payment.receiptNumber.ifBlank { "—" }
                    )
                    ReceiptPaperRow(
                        label = "Order ID",
                        value = cleanOrderNo
                    )
                    ReceiptPaperRow(
                        label = "Date & Time",
                        value = payment.formattedDateTime()
                    )

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    // Service Details Section
                    Text(
                        text = "Service Details",
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ServiceHeroArtworkTile(
                            category = payment.serviceCategory,
                            modifier = Modifier.size(40.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = payment.serviceTitle.ifBlank { if (isHindi) "सेवा" else "Service" },
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Form Filling & Submission",
                                color = Color(0xFF64748B),
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "₹${payment.serviceCharge}",
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    // Payment Details Breakdown
                    Text(
                        text = "Payment Details",
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    ReceiptPaperRow(label = "Service Charge", value = "₹${payment.serviceCharge}")
                    ReceiptPaperRow(label = "Government Fee (Approx)", value = "₹${payment.governmentFee}")
                    if (payment.discountAmount > 0) {
                        ReceiptPaperRow(label = "Discount", value = "- ₹${payment.discountAmount}")
                    }

                    // Green Highlight Bar for Total Paid
                    Surface(
                        color = if (isPaid) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isPaid) "Total Paid" else "Total Payable",
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "₹${payment.finalPayableAmount}",
                                color = if (isPaid) Color(0xFF15803D) else Color(0xFFB45309),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    ReceiptPaperRow(
                        label = "Payment Method",
                        value = payment.formattedMethodDisplay()
                    )
                    ReceiptPaperRow(
                        label = "Transaction ID",
                        value = payment.transactionReference.ifBlank { "—" }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Download PDF & Share Receipt Buttons inside Receipt Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onDownloadPdf,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("payment_screen8_download_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHindi) "PDF डाउनलोड" else "Download PDF",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        OutlinedButton(
                            onClick = onShareReceipt,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF2563EB)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("payment_screen8_share_receipt_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHindi) "PDF साझा करें" else "Share PDF",
                                color = Color(0xFF2563EB),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// SCREEN 9: ORDER TRACKING / ORDER DETAILS (9. Order Tracking)
// ============================================================================

@Composable
fun PaymentScreen9OrderTracking(
    payment: PaymentRecord,
    order: ServiceOrder?,
    isHindi: Boolean,
    onBack: () -> Unit,
    onOpenDigitalReceipt: () -> Unit,
    onOpenReceiptOptions: () -> Unit
) {
    val cleanOrderNo = "#${payment.orderNumber.removePrefix("#")}"
    val currentStatusKey = (order?.status ?: payment.orderStatusSnapshot).lowercase(Locale.US)

    val activeStageIndex = remember(currentStatusKey) {
        when (currentStatusKey) {
            "completed" -> 4
            "submitted" -> 3
            "processing", "in_progress" -> 2
            "accepted", "under_review", "document_required" -> 1
            else -> 0
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_screen_9_order_tracking"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PaymentScreenTopBar(
                title = if (isHindi) "ऑर्डर विवरण" else "Order Details",
                onBack = onBack,
                backTestTag = "payment_screen9_back_button"
            )
        }

        // Order Header Card
        item {
            NeonGlassCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ServiceHeroArtworkTile(
                        category = payment.serviceCategory,
                        modifier = Modifier.size(64.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = payment.serviceTitle.ifBlank { if (isHindi) "सेवा" else "Service" },
                            color = CrispWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = cleanOrderNo,
                            color = MutedSlate,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Surface(
                            color = Color(0xFF2563EB),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = when (activeStageIndex) {
                                    4 -> "Completed"
                                    3 -> "Submitted"
                                    2 -> "Processing"
                                    1 -> "Under Review"
                                    else -> "Received"
                                },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // Vertical Progress Timeline Card
        item {
            NeonGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    OrderTrackingTimelineStage(
                        title = if (isHindi) "ऑर्डर प्राप्त हुआ (Order Received)" else "Order Received",
                        timestamp = payment.formattedDateTime(),
                        subtitle = if (isHindi) "आपका ऑर्डर प्राप्त हो गया है और भुगतान प्रक्रिया दर्ज है।"
                        else "Your order has been received and payment confirmed.",
                        isCompletedOrActive = activeStageIndex >= 0,
                        isCurrent = activeStageIndex == 0,
                        showBottomLine = true
                    )
                    OrderTrackingTimelineStage(
                        title = if (isHindi) "दस्तावेज़ जांच (Under Review)" else "Under Review",
                        timestamp = "",
                        subtitle = if (isHindi) "आपके दस्तावेज़ों की जांच की जा रही है।"
                        else "Your documents are being checked.",
                        isCompletedOrActive = activeStageIndex >= 1,
                        isCurrent = activeStageIndex == 1,
                        showBottomLine = true
                    )
                    OrderTrackingTimelineStage(
                        title = if (isHindi) "प्रोसेसिंग (Processing)" else "Processing",
                        timestamp = "",
                        subtitle = if (isHindi) "हम आपका फॉर्म भर रहे हैं और सबमिट कर रहे हैं।"
                        else "We are filling and submitting your form.",
                        isCompletedOrActive = activeStageIndex >= 2,
                        isCurrent = activeStageIndex == 2,
                        showBottomLine = true
                    )
                    OrderTrackingTimelineStage(
                        title = if (isHindi) "पोर्टल पर सबमिट (Submitted)" else "Submitted",
                        timestamp = "",
                        subtitle = if (isHindi) "फॉर्म सरकारी पोर्टल पर सबमिट कर दिया गया है।"
                        else "Form has been submitted to portal.",
                        isCompletedOrActive = activeStageIndex >= 3,
                        isCurrent = activeStageIndex == 3,
                        showBottomLine = true
                    )
                    OrderTrackingTimelineStage(
                        title = if (isHindi) "पूर्ण (Completed)" else "Completed",
                        timestamp = "",
                        subtitle = if (isHindi) "आपको आवेदन संख्या और अंतिम पावती यहाँ मिलेगी।"
                        else "You will get the application number and final update here.",
                        isCompletedOrActive = activeStageIndex >= 4,
                        isCurrent = activeStageIndex == 4,
                        showBottomLine = false
                    )
                }
            }
        }

        // Bottom Quick Actions to Digital Receipt & Receipt Options
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDigitalReceipt,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("payment_screen9_view_receipt_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = payment.documentTitle(isHindi),
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = onOpenReceiptOptions,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LuminousPurple),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("payment_screen9_receipt_options_button")
                ) {
                    Text(
                        text = if (isHindi) "रसीद विकल्प" else "Receipt Options",
                        color = CrispWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ============================================================================
// SCREEN 10: RECEIPT OPTIONS (10. Receipt Options)
// ============================================================================

@Composable
fun PaymentScreen10ReceiptOptions(
    payment: PaymentRecord,
    businessSettings: BusinessSettings,
    isHindi: Boolean,
    onBack: () -> Unit,
    onViewReceipt: () -> Unit,
    onDownloadPdf: () -> Unit,
    onShareReceipt: () -> Unit,
    onOrderDetails: () -> Unit,
    onContactSupport: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("payment_screen_10_receipt_options"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PaymentScreenTopBar(
                title = if (isHindi) "रसीद विकल्प" else "Receipt Options",
                onBack = onBack,
                backTestTag = "payment_screen10_back_button"
            )
        }

        // Miniature Receipt Preview Card
        item {
            NeonGlassCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(Icons.Default.ReceiptLong, null, tint = ElectricCyan, modifier = Modifier.size(32.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = payment.serviceTitle.ifBlank { if (isHindi) "सेवा" else "Service" },
                                color = CrispWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "₹${payment.finalPayableAmount}",
                                color = CrispWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            text = listOf(
                                if (isHindi) payment.parsedStatus.badgeTextHi else payment.parsedStatus.badgeTextEn,
                                payment.orderNumber.ifBlank { payment.orderId }
                            ).filter { it.isNotBlank() }.joinToString(" · "),
                            color = MutedSlate,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            NeonGradientButton(
                text = if (isHindi) "PDF डाउनलोड करें" else "Download PDF",
                testTag = "payment_screen10_download_pdf_row",
                showArrow = false,
                onClick = onDownloadPdf
            )
        }
        item {
            NeonGlassCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ReceiptOptionActionRow(
                        icon = Icons.Default.Visibility,
                        title = payment.documentTitle(isHindi),
                        testTag = "payment_screen10_view_receipt_row",
                        onClick = onViewReceipt
                    )
                    HorizontalDivider(color = CharcoalCardBorder)
                    ReceiptOptionActionRow(
                        icon = Icons.Default.Share,
                        title = if (isHindi) "PDF साझा करें" else "Share PDF",
                        testTag = "payment_screen10_share_receipt_row",
                        onClick = onShareReceipt
                    )
                    HorizontalDivider(color = CharcoalCardBorder)
                    ReceiptOptionActionRow(
                        icon = Icons.Default.Description,
                        title = if (isHindi) "ऑर्डर विवरण (Order Details)" else "Order Details",
                        testTag = "payment_screen10_order_details_row",
                        onClick = onOrderDetails
                    )
                }
            }
        }

        // Need Help? Support Card
        item {
            Surface(
                color = Color(0xFF0A1936),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .clickable { onContactSupport() }
                    .testTag("payment_screen10_need_help_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF102A56))
                            .border(1.dp, ElectricCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HeadsetMic,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "सहायता चाहिए? (Need Help?)" else "Need Help?",
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isHindi) "भुगतान या रसीद से संबंधित किसी भी समस्या के लिए संपर्क करें।"
                            else "If you face any issue with payment or receipt, contact us.",
                            color = MutedSlate,
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MutedSlate
                    )
                }
            }
        }
    }
}

// ============================================================================
// SHARED NEON GLASS UI COMPONENTS & DYNAMIC QR / 3D CANVAS ARTWORK
// ============================================================================

@Composable
private fun NeonGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        color = CharcoalSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, FuturisticCardBorderBrush, RoundedCornerShape(16.dp)),
        content = content
    )
}

@Composable
private fun NeonGradientButton(
    text: String,
    testTag: String,
    onClick: () -> Unit,
    showArrow: Boolean = true
) {
    FuturisticGradientButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag(testTag).heightIn(min = 52.dp),
        cornerRadius = 14.dp
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        if (showArrow) {
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun PaymentScreenTopBar(
    title: String,
    onBack: () -> Unit,
    backTestTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(CharcoalSurface)
                .border(1.dp, CharcoalCardBorder, CircleShape)
                .testTag(backTestTag)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = CrispWhite
            )
        }
        Text(
            text = title,
            color = CrispWhite,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp
        )
    }
}

@Composable
private fun ProcessFeatureTile(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CharcoalSurface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .border(1.dp, ElectricBlueBright.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                color = CrispWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun ServiceHeroArtworkTile(
    category: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1D4ED8), Color(0xFF38BDF8), Color(0xFF0F172A))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle Indian tricolor ribbon + form card illustration
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(size.width * 0.16f, size.height * 0.14f),
                size = Size(size.width * 0.68f, size.height * 0.72f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRect(
                color = Color(0xFFF97316),
                topLeft = Offset(size.width * 0.16f, size.height * 0.14f),
                size = Size(size.width * 0.68f, size.height * 0.11f)
            )
            drawRect(
                color = Color(0xFF16A34A),
                topLeft = Offset(size.width * 0.16f, size.height * 0.25f),
                size = Size(size.width * 0.68f, size.height * 0.08f)
            )
            // Form lines
            val lineY1 = size.height * 0.45f
            val lineY2 = size.height * 0.58f
            val lineY3 = size.height * 0.71f
            drawLine(
                color = Color(0xFF2563EB),
                start = Offset(size.width * 0.26f, lineY1),
                end = Offset(size.width * 0.72f, lineY1),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(size.width * 0.26f, lineY2),
                end = Offset(size.width * 0.66f, lineY2),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF16A34A),
                start = Offset(size.width * 0.26f, lineY3),
                end = Offset(size.width * 0.58f, lineY3),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun RadioCheckCircle(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (selected) ElectricBlueBright else Color.Transparent)
            .border(
                width = 2.dp,
                color = if (selected) ElectricBlueBright else MutedSlate,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun UpiMiniBrandChip(
    label: String,
    bg: Color,
    textColor: Color
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun PaymentMethodSelectableCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) Color(0xFF101F44) else CharcoalSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) ElectricCyan else CharcoalCardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            RadioCheckCircle(selected = selected)
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = CrispWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle,
                    color = MutedSlate,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun GatewayComingSoonMethodRow(
    title: String,
    subtitle: String,
    icon: ImageVector
) {
    Surface(
        color = CharcoalSurface.copy(alpha = 0.65f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CharcoalCardBorder.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MutedSlate,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = CrispWhite.copy(alpha = 0.75f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle,
                    color = MutedSlate.copy(alpha = 0.75f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun DynamicUpiQrCanvas(
    qrData: String,
    modifier: Modifier = Modifier
) {
    val matrix = remember(qrData) {
        com.google.zxing.qrcode.QRCodeWriter().encode(qrData, com.google.zxing.BarcodeFormat.QR_CODE, 1, 1)
    }
    Canvas(modifier.semantics { contentDescription = "UPI payment QR code" }) {
        val cell = size.minDimension / matrix.width
        drawRect(Color.White)
        for (row in 0 until matrix.height) {
            for (column in 0 until matrix.width) {
                if (matrix[column, row]) {
                    drawRect(Color.Black, Offset(column * cell, row * cell), Size(cell, cell))
                }
            }
        }
    }
}

@Composable
private fun UpiAppLauncherTile(
    appName: String,
    badgeText: String,
    badgeBg: Color,
    badgeFg: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Surface(
            color = badgeBg,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .size(50.dp)
                .border(1.dp, CharcoalCardBorder, RoundedCornerShape(14.dp))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = badgeText,
                    color = badgeFg,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
        }
        Text(
            text = appName,
            color = CrispWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ConfettiSparklesCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val spots = listOf(
            Triple(0.18f, 0.25f, Color(0xFF38BDF8)),
            Triple(0.82f, 0.22f, Color(0xFFF43F5E)),
            Triple(0.14f, 0.72f, Color(0xFFFACC15)),
            Triple(0.86f, 0.68f, Color(0xFF22C55E)),
            Triple(0.28f, 0.14f, Color(0xFFA855F7)),
            Triple(0.74f, 0.16f, Color(0xFF22D3EE)),
            Triple(0.25f, 0.82f, Color(0xFFF97316)),
            Triple(0.76f, 0.80f, Color(0xFF6366F1))
        )
        spots.forEach { (fx, fy, col) ->
            drawCircle(
                color = col,
                radius = 5.5f,
                center = Offset(size.width * fx, size.height * fy)
            )
        }
    }
}

@Composable
private fun ParcelBox3DIllustration(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Top face
            val topPath = Path().apply {
                moveTo(w * 0.5f, h * 0.12f)
                lineTo(w * 0.88f, h * 0.30f)
                lineTo(w * 0.5f, h * 0.48f)
                lineTo(w * 0.12f, h * 0.30f)
                close()
            }
            drawPath(topPath, color = Color(0xFFFBBF24))

            // Left face
            val leftPath = Path().apply {
                moveTo(w * 0.12f, h * 0.30f)
                lineTo(w * 0.5f, h * 0.48f)
                lineTo(w * 0.5f, h * 0.86f)
                lineTo(w * 0.12f, h * 0.68f)
                close()
            }
            drawPath(leftPath, color = Color(0xFFD97706))

            // Right face
            val rightPath = Path().apply {
                moveTo(w * 0.5f, h * 0.48f)
                lineTo(w * 0.88f, h * 0.30f)
                lineTo(w * 0.88f, h * 0.68f)
                lineTo(w * 0.5f, h * 0.86f)
                close()
            }
            drawPath(rightPath, color = Color(0xFFB45309))
        }

        // Green Check Badge on bottom-right of parcel
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .size(30.dp)
                .clip(CircleShape)
                .background(StatusVerifiedGreen)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PaymentKeyValueRow(
    label: String,
    value: String,
    trailingBadgeColor: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = MutedSlate, fontSize = 13.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = value,
                color = CrispWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            if (trailingBadgeColor != null) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = trailingBadgeColor,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun ReceiptPaperRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color(0xFF64748B),
            fontSize = 12.sp
        )
        Text(
            text = value,
            color = Color(0xFF0F172A),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun OrderTrackingTimelineStage(
    title: String,
    timestamp: String,
    subtitle: String,
    isCompletedOrActive: Boolean,
    isCurrent: Boolean,
    showBottomLine: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCompletedOrActive) StatusVerifiedGreen.copy(alpha = 0.2f)
                        else Color(0xFF14213D)
                    )
                    .border(
                        width = 2.dp,
                        color = if (isCompletedOrActive) StatusVerifiedGreen else CharcoalCardBorder,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompletedOrActive) Icons.Default.Check else Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = if (isCompletedOrActive) StatusVerifiedGreen else MutedSlate,
                    modifier = Modifier.size(16.dp)
                )
            }
            if (showBottomLine) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(42.dp)
                        .background(if (isCompletedOrActive) StatusVerifiedGreen.copy(alpha = 0.6f) else CharcoalCardBorder)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (showBottomLine) 14.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                color = if (isCompletedOrActive) CrispWhite else MutedSlate,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            if (timestamp.isNotBlank()) {
                Text(
                    text = timestamp,
                    color = ElectricCyan,
                    fontSize = 11.sp
                )
            }
            Text(
                text = subtitle,
                color = MutedSlate,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun ReceiptOptionActionRow(
    icon: ImageVector,
    title: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            color = CrispWhite,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MutedSlate
        )
    }
}

@Composable
private fun paymentTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = CrispWhite,
    unfocusedTextColor = CrispWhite,
    focusedBorderColor = ElectricCyan,
    unfocusedBorderColor = CharcoalCardBorder,
    focusedLabelColor = ElectricCyan,
    unfocusedLabelColor = MutedSlate,
    cursorColor = ElectricCyan
)

private fun copyToClipboard(context: Context, label: String, text: String) {
    runCatching {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}

private fun launchUpiPaymentIntent(
    context: Context,
    upiId: String,
    payeeName: String,
    amount: Int,
    orderNumber: String,
    serviceTitle: String,
    packageNameHint: String?,
    onStatus: (String) -> Unit
) {
    val uri = Uri.parse(
        "upi://pay?pa=${Uri.encode(upiId)}&pn=${Uri.encode(payeeName)}" +
            "&am=$amount&cu=INR&tn=${Uri.encode("$serviceTitle ($orderNumber)")}" +
            "&tr=${Uri.encode(orderNumber)}"
    )
    val specificIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (!packageNameHint.isNullOrBlank()) {
            setPackage(packageNameHint)
        }
    }
    try {
        context.startActivity(specificIntent)
    } catch (_: Exception) {
        try {
            val genericIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(genericIntent)
        } catch (_: Exception) {
            copyToClipboard(context, "UPI ID", upiId)
            onStatus("No UPI app detected on this device. UPI ID ($upiId) copied to clipboard!")
        }
    }
}
