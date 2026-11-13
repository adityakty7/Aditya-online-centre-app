package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ============================================================================
// PALETTE & THEME CONSTANTS (Matching Reference Image 10-Screen Neon Glass UI)
// ============================================================================

private val PayBgDeep = Color(0xFF050916)
private val PayBgCard = Color(0xFF0C152D)
private val PayBgCardElevated = Color(0xFF121F40)
private val PayNeonBlue = Color(0xFF38BDF8)
private val PayNeonCyan = Color(0xFF22D3EE)
private val PayNeonPurple = Color(0xFFA855F7)
private val PayNeonIndigo = Color(0xFF6366F1)
private val PayNeonGreen = Color(0xFF22C55E)
private val PayNeonAmber = Color(0xFFF59E0B)
private val PayNeonCoral = Color(0xFFF43F5E)
private val PayTextWhite = Color(0xFFF8FAFC)
private val PayTextMuted = Color(0xFF94A3B8)
private val PayBorderSubtle = Color(0xFF1E325C)

private val PayPrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF0EA5E9), Color(0xFF6366F1), Color(0xFFA855F7))
)

private val PayCardBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF38BDF8).copy(alpha = 0.65f),
        Color(0xFF6366F1).copy(alpha = 0.45f),
        Color(0xFFA855F7).copy(alpha = 0.65f)
    )
)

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
        mutableStateOf(activePayment?.customerName?.ifBlank { defaultCustomerName } ?: defaultCustomerName.ifBlank { "Rohan Kumar" })
    }
    var customerPhone by rememberSaveable {
        mutableStateOf(activePayment?.customerPhone?.ifBlank { defaultCustomerPhone } ?: defaultCustomerPhone.ifBlank { "9876543210" })
    }
    var customerEmail by rememberSaveable {
        mutableStateOf(activePayment?.customerEmail?.ifBlank { defaultCustomerEmail } ?: defaultCustomerEmail.ifBlank { "customer@adityaonline.in" })
    }
    var applicantNotes by rememberSaveable {
        mutableStateOf(activeOrder?.applicantDetailsSummary ?: "Apply for ${service.title} with verified documents")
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

    // Resolve effective PaymentRecord for screens 4..10
    val effectivePayment = remember(
        activePayment,
        activeOrder,
        service,
        customerName,
        customerPhone,
        customerEmail,
        breakdown,
        selectedMethod,
        paymentSettings
    ) {
        if (activePayment != null && (activePayment.serviceId == service.id || initialStepNumber >= 6)) {
            activePayment
        } else if (activeOrder != null) {
            ReceiptPdfGenerator.buildPaymentRecordFromOrder(activeOrder, paymentSettings)
        } else {
            val previewOrderNo = "AOC202610311234"
            PaymentRecord(
                id = "pay_preview_${service.id}",
                paymentId = "pay_preview_${service.id}",
                orderId = "ord_preview_${service.id}",
                orderNumber = previewOrderNo,
                receiptNumber = "AOC-R-20261031-001",
                userId = "customer_session",
                customerName = customerName,
                customerPhone = customerPhone,
                customerEmail = customerEmail,
                serviceId = service.id,
                serviceTitle = service.title.ifBlank { "Bihar Scholarship Form" },
                serviceCategory = service.category,
                serviceCharge = breakdown.serviceCharge,
                governmentFee = breakdown.governmentFeeApplied,
                governmentFeeNote = breakdown.governmentFeeRangeLabel,
                additionalCharges = breakdown.additionalCharges,
                taxAmount = breakdown.taxAmount,
                discountAmount = breakdown.discountAmount,
                couponCode = breakdown.couponCode,
                finalPayableAmount = breakdown.finalPayableAmount,
                paymentMethod = selectedMethod.key,
                upiIdUsed = paymentSettings.upiId.ifBlank { "adityaonlinecenter@okaxis" },
                transactionReference = "T261031094125",
                paymentTimestampText = "31 Oct 2026, 09:41 AM",
                paymentStatus = PaymentStatusType.PAID.key,
                orderStatusSnapshot = OrderStatusType.ORDER_RECEIVED.key
            )
        }
    }

    // PDF download & share helpers
    val triggerDownloadPdf: (PaymentRecord) -> Unit = { paymentRecord ->
        val res = ReceiptPdfGenerator.generateReceiptPdf(
            context = context,
            payment = paymentRecord,
            businessSettings = businessSettings,
            paymentSettings = paymentSettings,
            saveToPublicDownloads = true
        )
        res.fold(
            onSuccess = { gen ->
                onStatusMessage(
                    if (isHindi) "डिजिटल रसीद PDF डाउनलोड हो गई: ${gen.pdfFile.name}"
                    else "Digital Receipt PDF saved: ${gen.pdfFile.name}"
                )
            },
            onFailure = { e ->
                onStatusMessage("Could not generate PDF: ${e.localizedMessage ?: "Error"}")
            }
        )
    }

    val triggerSharePdf: (PaymentRecord) -> Unit = { paymentRecord ->
        val res = ReceiptPdfGenerator.generateReceiptPdf(
            context = context,
            payment = paymentRecord,
            businessSettings = businessSettings,
            paymentSettings = paymentSettings,
            saveToPublicDownloads = false
        )
        res.fold(
            onSuccess = { gen ->
                ReceiptPdfGenerator.shareReceiptPdf(context, paymentRecord, gen)
                onStatusMessage(
                    if (isHindi) "रसीद साझा करने के लिए तैयार है (${gen.pdfFile.name})"
                    else "Sharing Digital Receipt ${gen.pdfFile.name}..."
                )
            },
            onFailure = { e ->
                onStatusMessage("Could not share receipt: ${e.localizedMessage ?: "Error"}")
            }
        )
    }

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
                    colors = listOf(Color(0xFF040814), Color(0xFF09122A), Color(0xFF040711))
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
            PaymentTenScreenStepperBar(
                currentStep = currentStep,
                isHindi = isHindi,
                onSelectStep = { currentStep = it }
            )

            AnimatedContent(
                targetState = currentStep,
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
                            attachedDocuments = customerDocuments,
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
                            onProceedToPay = {
                                val docRefs = customerDocuments.take(5).map { it.toOrderAttachmentReference() }
                                onInitiateOrderAndPayment(
                                    customerName,
                                    customerPhone,
                                    customerEmail,
                                    applicantNotes,
                                    docRefs,
                                    breakdown.discountAmount,
                                    breakdown.couponCode,
                                    selectedMethod
                                ) { _, _ ->
                                    currentStep = OnlinePaymentScreenStep.SCREEN_4_UPI_PAYMENT
                                }
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_4_UPI_PAYMENT -> {
                        PaymentScreen4UpiPayment(
                            payment = effectivePayment,
                            paymentSettings = paymentSettings,
                            isHindi = isHindi,
                            onCopyUpiId = { upi ->
                                copyToClipboard(context, "UPI ID", upi)
                                onStatusMessage("UPI ID copied: $upi")
                            },
                            onLaunchUpiApp = { appName, packageHint ->
                                launchUpiPaymentIntent(
                                    context = context,
                                    upiId = paymentSettings.upiId.ifBlank { "adityaonlinecenter@okaxis" },
                                    payeeName = paymentSettings.payeeDisplayName.ifBlank { "Aditya Online Center" },
                                    amount = effectivePayment.finalPayableAmount,
                                    orderNumber = effectivePayment.orderNumber,
                                    serviceTitle = effectivePayment.serviceTitle,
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
                        PaymentScreen5VerifyingPayment(
                            payment = effectivePayment,
                            isHindi = isHindi,
                            isAdminUser = isAdminUser,
                            onBack = { currentStep = OnlinePaymentScreenStep.SCREEN_4_UPI_PAYMENT },
                            onSubmitManualVerification = { utr, timestampText, screenshotUri ->
                                onSubmitManualPaymentClaim(
                                    effectivePayment.effectiveId,
                                    effectivePayment.orderId,
                                    utr,
                                    timestampText,
                                    screenshotUri,
                                    selectedMethod
                                ) {
                                    currentStep = OnlinePaymentScreenStep.SCREEN_7_ORDER_CONFIRMATION
                                }
                            },
                            onAdminApproveNow = { utr ->
                                onAdminVerifyPayment(
                                    effectivePayment.effectiveId,
                                    PaymentStatusType.PAID,
                                    "Verified by Admin Desk (UTR: ${utr.ifBlank { effectivePayment.transactionReference }})"
                                )
                                currentStep = OnlinePaymentScreenStep.SCREEN_6_PAYMENT_SUCCESS
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_6_PAYMENT_SUCCESS -> {
                        PaymentScreen6PaymentSuccess(
                            payment = effectivePayment,
                            isHindi = isHindi,
                            isAdminUser = isAdminUser,
                            onCopyOrderId = { ordNo ->
                                copyToClipboard(context, "Order ID", ordNo)
                                onStatusMessage("Order ID copied: $ordNo")
                            },
                            onAdminMarkPaid = {
                                onAdminVerifyPayment(
                                    effectivePayment.effectiveId,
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
                        PaymentScreen7OrderConfirmation(
                            payment = effectivePayment,
                            isHindi = isHindi,
                            onCopyOrderId = { ordNo ->
                                copyToClipboard(context, "Order ID", ordNo)
                                onStatusMessage("Order ID copied: $ordNo")
                            },
                            onTrackOrder = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_9_ORDER_TRACKING
                            },
                            onViewReceipt = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_8_DIGITAL_RECEIPT
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_8_DIGITAL_RECEIPT -> {
                        PaymentScreen8DigitalReceipt(
                            payment = effectivePayment,
                            businessSettings = businessSettings,
                            paymentSettings = paymentSettings,
                            isHindi = isHindi,
                            onBack = { currentStep = OnlinePaymentScreenStep.SCREEN_7_ORDER_CONFIRMATION },
                            onDownloadPdf = { triggerDownloadPdf(effectivePayment) },
                            onShareReceipt = { triggerSharePdf(effectivePayment) },
                            onOpenReceiptOptions = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_10_RECEIPT_OPTIONS
                            }
                        )
                    }

                    OnlinePaymentScreenStep.SCREEN_9_ORDER_TRACKING -> {
                        PaymentScreen9OrderTracking(
                            payment = effectivePayment,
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
                        PaymentScreen10ReceiptOptions(
                            payment = effectivePayment,
                            businessSettings = businessSettings,
                            isHindi = isHindi,
                            onBack = { currentStep = OnlinePaymentScreenStep.SCREEN_8_DIGITAL_RECEIPT },
                            onViewReceipt = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_8_DIGITAL_RECEIPT
                            },
                            onDownloadPdf = { triggerDownloadPdf(effectivePayment) },
                            onShareReceipt = { triggerSharePdf(effectivePayment) },
                            onOrderDetails = {
                                currentStep = OnlinePaymentScreenStep.SCREEN_9_ORDER_TRACKING
                            },
                            onContactSupport = {
                                val phone = businessSettings.whatsappNumber.ifBlank { "7488329525" }
                                val url = "https://wa.me/91$phone?text=" + Uri.encode(
                                    "Hello Aditya Online Center, I need help with Order #${effectivePayment.orderNumber} / Receipt ${effectivePayment.receiptNumber}."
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
private fun PaymentTenScreenStepperBar(
    currentStep: OnlinePaymentScreenStep,
    isHindi: Boolean,
    onSelectStep: (OnlinePaymentScreenStep) -> Unit
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF070D1F))
            .horizontalScroll(scrollState)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("payment_10_screen_stepper_bar"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OnlinePaymentScreenStep.entries.forEach { step ->
            val selected = step == currentStep
            val completed = step.stepNumber < currentStep.stepNumber
            val borderColor = when {
                selected -> PayNeonCyan
                completed -> PayNeonGreen.copy(alpha = 0.7f)
                else -> PayBorderSubtle
            }
            val bgColor = when {
                selected -> Color(0xFF132854)
                completed -> Color(0xFF0D2438)
                else -> Color(0xFF0B1328)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = bgColor,
                modifier = Modifier
                    .border(1.dp, borderColor, RoundedCornerShape(50))
                    .clickable { onSelectStep(step) }
                    .testTag("payment_step_chip_${step.stepNumber}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (completed) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = PayNeonGreen,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = if (isHindi) step.shortTitleHi else step.shortTitleEn,
                        color = if (selected) PayTextWhite else PayTextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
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
                            .background(PayBgCard)
                            .border(1.dp, PayBorderSubtle, CircleShape)
                            .testTag("payment_screen1_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PayTextWhite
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
                            color = PayTextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isHindi) "आपका डिजिटल सेवा साथी" else "Your Digital Service Partner",
                            color = PayTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PayBgCard)
                        .border(1.dp, PayBorderSubtle, CircleShape)
                        .testTag("payment_screen1_favorite_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Bookmark Service",
                        tint = if (isBookmarked) PayNeonCoral else PayTextWhite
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
                            color = PayTextWhite,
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
                            color = PayTextMuted,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = PayNeonCoral.copy(alpha = 0.9f),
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
                            color = PayTextMuted,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "₹${breakdown.serviceCharge}",
                            color = PayTextWhite,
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
                            color = PayTextMuted,
                            fontSize = 14.sp
                        )
                        Text(
                            text = breakdown.governmentFeeRangeLabel,
                            color = PayTextWhite,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    HorizontalDivider(color = PayBorderSubtle)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "कुल राशि (Total Amount)" else "Total Amount",
                            color = PayTextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "₹${breakdown.finalPayableAmount}",
                            color = PayNeonGreen,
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
                    .border(1.dp, PayNeonBlue.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = PayNeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isHindi) {
                            paymentSettings.defaultGovernmentFeeNoteHi
                        } else {
                            paymentSettings.defaultGovernmentFeeNoteEn
                        },
                        color = PayTextWhite.copy(alpha = 0.9f),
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
                            color = PayNeonCyan,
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
                                tint = PayNeonGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = service.turnaroundTime.ifBlank { "24 - 48 Hours" },
                                color = PayNeonGreen,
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
                                tint = PayNeonGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = req,
                                color = PayTextMuted,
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
                            color = PayTextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isHindi) "फॉर्म भरना और पोर्टल सबमिशन" else "Form Filling & Submission",
                            color = PayTextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "₹${breakdown.serviceCharge}",
                        color = PayTextWhite,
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
                        color = PayTextWhite,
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
                                tint = PayNeonGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = feature,
                                color = PayTextWhite.copy(alpha = 0.92f),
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
                            color = PayNeonCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (showEditDetails) (if (isHindi) "बंद करें" else "Done")
                            else (if (isHindi) "संपादित करें" else "Edit Details"),
                            color = PayNeonBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { showEditDetails = !showEditDetails }
                                .testTag("payment_screen2_edit_details_toggle")
                        )
                    }

                    Text(
                        text = "$customerName • +91 $customerPhone",
                        color = PayTextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${attachedDocuments.size} verified document(s) linked from My Documents",
                        color = PayTextMuted,
                        fontSize = 12.sp
                    )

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
                                colors = ButtonDefaults.buttonColors(containerColor = PayNeonIndigo),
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
                        color = PayTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isHindi) "सेवा शुल्क" else "Service Charge",
                            color = PayTextMuted,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "₹${breakdown.serviceCharge}",
                            color = PayTextWhite,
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
                            color = PayTextMuted,
                            fontSize = 13.sp
                        )
                        Text(
                            text = breakdown.governmentFeeRangeLabel,
                            color = PayTextWhite,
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
                                color = PayNeonGreen,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "- ₹${breakdown.discountAmount}",
                                color = PayNeonGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    HorizontalDivider(color = PayBorderSubtle)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "कुल देय राशि" else "Total Amount",
                            color = PayTextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "₹${breakdown.finalPayableAmount}",
                            color = PayTextWhite,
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
                    .border(1.dp, PayNeonGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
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
                            .background(PayNeonGreen),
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
                        color = PayNeonGreen,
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
                    tint = PayNeonGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isHindi) "100% सुरक्षित और प्रमाणित भुगतान" else "100% Secure & Safe Payment",
                    color = PayNeonCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Active Option 1: UPI (Recommended) - Dynamic QR + Installed UPI Apps
        item {
            val isSelected = selectedMethod == PaymentMethodType.UPI_QR
            Surface(
                color = if (isSelected) Color(0xFF101F44) else PayBgCard,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        brush = if (isSelected) PayPrimaryGradient else Brush.linearGradient(listOf(PayBorderSubtle, PayBorderSubtle)),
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
                                color = PayTextWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (isHindi) "(अनुशंसित)" else "(Recommended)",
                                color = PayNeonCyan,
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
                subtitle = if (isHindi) "${paymentSettings.upiId} पर भुगतान करें और 12-अंकीय UTR दर्ज करें"
                else "Pay to ${paymentSettings.upiId} & submit 12-digit UTR reference",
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
    val configuredUpiId = paymentSettings.upiId.ifBlank { "adityaonlinecenter@okaxis" }
    val payeeName = paymentSettings.payeeDisplayName.ifBlank { "Aditya Online Center" }
    val qrPayload = remember(configuredUpiId, payeeName, payment.finalPayableAmount, payment.orderNumber) {
        "upi://pay?pa=${Uri.encode(configuredUpiId)}&pn=${Uri.encode(payeeName)}" +
            "&am=${payment.finalPayableAmount}&cu=INR&tn=${Uri.encode("Order ${payment.orderNumber}")}" +
            "&tr=${Uri.encode(payment.orderNumber)}"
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

        // Center Brand Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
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
                        fontSize = 18.sp
                    )
                }
                Column {
                    Text(
                        text = payeeName,
                        color = PayTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "UPI Payment",
                        color = PayTextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // White QR Code Card with Scan & Pay ₹150
        item {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .border(2.dp, PayNeonBlue.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .testTag("payment_screen4_qr_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                color = PayBgCard,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PayBorderSubtle, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "UPI ID: $configuredUpiId",
                        color = PayTextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Button(
                        onClick = { onCopyUpiId(configuredUpiId) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(34.dp)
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
                    .border(1.dp, PayNeonBlue.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = PayNeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isHindi) paymentSettings.paymentInstructionsHi
                        else "After payment, submit your UTR reference to verify & confirm your order.",
                        color = PayTextWhite.copy(alpha = 0.9f),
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
        mutableStateOf(payment.transactionReference.ifBlank { "430519283746" })
    }
    var paymentTimeInput by rememberSaveable(payment.paymentTimestampText) {
        mutableStateOf(
            payment.paymentTimestampText.ifBlank {
                SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
            }
        )
    }
    var screenshotUriText by rememberSaveable(payment.screenshotPath) {
        mutableStateOf(payment.screenshotPath)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val screenshotPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            screenshotUriText = uri.toString()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "verify_pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_sweep"
    )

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

        // Neon Glowing Concentric Radar Circle with Payment Card Icon
        item {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .padding(top = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerOffset = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension / 2f
                    drawCircle(
                        color = Color(0xFF3B82F6).copy(alpha = 0.14f),
                        radius = maxR * pulseRadius,
                        center = centerOffset
                    )
                    drawCircle(
                        color = Color(0xFF6366F1).copy(alpha = 0.24f),
                        radius = maxR * 0.76f,
                        center = centerOffset,
                        style = Stroke(width = 6f)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color.Transparent, PayNeonCyan, PayNeonPurple)
                        ),
                        startAngle = sweepAngle,
                        sweepAngle = 220f,
                        useCenter = false,
                        topLeft = Offset(centerOffset.x - maxR * 0.76f, centerOffset.y - maxR * 0.76f),
                        size = Size(maxR * 1.52f, maxR * 1.52f),
                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF1E3A8A), Color(0xFF4F46E5))
                            )
                        )
                        .border(1.5.dp, PayNeonCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CreditCard,
                        contentDescription = null,
                        tint = PayNeonCyan,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isHindi) "आपके भुगतान की जांच की जा रही है..." else "Checking your payment...",
                    color = PayTextWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp
                )
                Text(
                    text = if (isHindi) "कृपया नीचे अपना 12-अंकीय UPI Ref/UTR दर्ज करें।"
                    else "Please wait while we verify your payment with our secure system.",
                    color = PayTextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 4-Step Verification Timeline
        item {
            NeonGlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VerificationStepRow(
                        title = if (isHindi) "भुगतान भेजा गया (Payment sent)" else "Payment sent",
                        trailingTime = "09:41 AM",
                        state = VerificationStepState.DONE
                    )
                    VerificationStepRow(
                        title = if (isHindi) "बैंक / UTR से सत्यापन (Verifying with bank)" else "Verifying with bank",
                        trailingTime = "",
                        state = VerificationStepState.ACTIVE
                    )
                    VerificationStepRow(
                        title = if (isHindi) "भुगतान की पुष्टि (Confirming payment)" else "Confirming payment",
                        trailingTime = "",
                        state = VerificationStepState.PENDING
                    )
                    VerificationStepRow(
                        title = if (isHindi) "आपका ऑर्डर तैयार हो रहा है (Creating your order)" else "Creating your order",
                        trailingTime = "",
                        state = VerificationStepState.PENDING,
                        isLast = true
                    )
                }
            }
        }

        // Manual UPI UTR & Screenshot Submission Form (Enforces Pending Verification until Admin approves)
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
                        color = PayNeonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (isHindi) {
                            "सुरक्षा नियम: भुगतान स्क्रीनशॉट या क्लिक से स्वतः 'Paid' नहीं होता। एडमिन सत्यापन तक यह 'Pending Verification' रहेगा।"
                        } else {
                            "Security Notice: Submitting a UTR or screenshot marks your payment as 'Pending Verification' until verified by an authorized Admin."
                        },
                        color = PayTextMuted,
                        fontSize = 11.sp
                    )

                    OutlinedTextField(
                        value = utrInput,
                        onValueChange = {
                            utrInput = it
                            validationError = null
                        },
                        label = { Text(if (isHindi) "12-अंकीय UTR / UPI Ref ID *" else "12-Digit UTR / UPI Ref ID *") },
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

                    // Optional Payment Screenshot Picker (Zero-permission PickVisualMedia)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                screenshotPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = androidx.compose.foundation.BorderStroke(1.dp, PayNeonBlue),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("payment_screen5_pick_screenshot_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = null,
                                tint = PayNeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (screenshotUriText.isNotBlank()) "Screenshot Attached"
                                else "Attach Screenshot (Optional)",
                                color = PayTextWhite,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (validationError != null) {
                        Text(
                            text = validationError.orEmpty(),
                            color = PayNeonCoral,
                            fontSize = 12.sp
                        )
                    }

                    NeonGradientButton(
                        text = if (isHindi) "सत्यापन के लिए UTR सबमिट करें" else "Submit Payment for Verification",
                        testTag = "payment_screen5_submit_verification_button",
                        onClick = {
                            if (utrInput.trim().length < 6) {
                                validationError = "Please enter a valid UTR / UPI Transaction ID (at least 6 characters)."
                            } else {
                                onSubmitManualVerification(utrInput.trim(), paymentTimeInput.trim(), screenshotUriText)
                            }
                        }
                    )

                    if (isAdminUser) {
                        OutlinedButton(
                            onClick = { onAdminApproveNow(utrInput.trim()) },
                            border = androidx.compose.foundation.BorderStroke(1.dp, PayNeonGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payment_screen5_admin_verify_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = PayNeonGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Admin Desk: Verify & Mark Paid Now",
                                color = PayNeonGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Bottom Info Banner
        item {
            Surface(
                color = Color(0xFF0A1936),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, PayBorderSubtle, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = PayNeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isHindi) "इसमें कुछ सेकंड लग सकते हैं। कृपया ऐप बंद न करें।"
                        else "This may take a few seconds.\nDo not close the app.",
                        color = PayTextMuted,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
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
                            if (isPaid) PayNeonGreen.copy(alpha = 0.18f)
                            else PayNeonAmber.copy(alpha = 0.18f)
                        )
                        .border(
                            width = 3.dp,
                            color = if (isPaid) PayNeonGreen else PayNeonAmber,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPaid) Icons.Default.Check else Icons.Default.HourglassTop,
                        contentDescription = null,
                        tint = if (isPaid) PayNeonGreen else PayNeonAmber,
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
                    color = PayTextWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    modifier = Modifier.testTag("payment_screen6_headline")
                )
                Text(
                    text = "₹${payment.finalPayableAmount}",
                    color = if (isPaid) PayNeonGreen else PayNeonAmber,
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
                    color = PayTextMuted,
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
                        Text(text = "Order ID", color = PayTextMuted, fontSize = 13.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = cleanOrderNo,
                                color = PayTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Order ID",
                                tint = PayNeonCyan,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onCopyOrderId(cleanOrderNo) }
                                    .testTag("payment_screen6_copy_order_id")
                            )
                        }
                    }

                    HorizontalDivider(color = PayBorderSubtle)

                    PaymentKeyValueRow(
                        label = "Transaction ID",
                        value = payment.transactionReference.ifBlank { "T261031094125" }
                    )

                    HorizontalDivider(color = PayBorderSubtle)

                    PaymentKeyValueRow(
                        label = "Payment Method",
                        value = "UPI",
                        trailingBadgeColor = PayNeonGreen
                    )

                    HorizontalDivider(color = PayBorderSubtle)

                    PaymentKeyValueRow(
                        label = "Paid On",
                        value = payment.formattedDateTime(),
                        trailingBadgeColor = PayNeonGreen
                    )
                }
            }
        }

        if (!isPaid && isAdminUser) {
            item {
                OutlinedButton(
                    onClick = onAdminMarkPaid,
                    border = androidx.compose.foundation.BorderStroke(1.dp, PayNeonGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_screen6_admin_mark_paid_button")
                ) {
                    Text(
                        text = "Admin: Approve & Mark Payment as Paid",
                        color = PayNeonGreen,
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
                    border = androidx.compose.foundation.BorderStroke(1.dp, PayNeonCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("payment_screen6_view_receipt_button")
                ) {
                    Text(
                        text = if (isHindi) "डिजिटल रसीद देखें" else "View Payment Receipt",
                        color = PayNeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onBackToHome,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PayBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("payment_screen6_home_button")
                ) {
                    Text(
                        text = if (isHindi) "होम पर वापस जाएं" else "Back to Home",
                        color = PayTextWhite,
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
                    color = PayTextWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    modifier = Modifier.testTag("payment_screen7_title")
                )
                Text(
                    text = if (isHindi) "आपका ऑर्डर सफलतापूर्वक बना दिया गया है और अब समीक्षाधीन है।"
                    else "Your order has been successfully created and is now under review.",
                    color = PayTextMuted,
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
                        Text(text = "Order ID", color = PayTextMuted, fontSize = 13.sp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = cleanOrderNo,
                                color = PayTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Order ID",
                                tint = PayNeonCyan,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onCopyOrderId(cleanOrderNo) }
                            )
                        }
                    }

                    HorizontalDivider(color = PayBorderSubtle)

                    PaymentKeyValueRow(
                        label = "Service",
                        value = payment.serviceTitle.ifBlank { "Bihar Scholarship Form" }
                    )

                    HorizontalDivider(color = PayBorderSubtle)

                    PaymentKeyValueRow(
                        label = "Total Amount",
                        value = "₹${payment.finalPayableAmount}"
                    )

                    HorizontalDivider(color = PayBorderSubtle)

                    // Payment Status Pill (Green 'Paid' vs Amber 'Pending Verification')
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Payment Status", color = PayTextMuted, fontSize = 13.sp)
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

                    HorizontalDivider(color = PayBorderSubtle)

                    // Order Status Pill (Blue 'Received')
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Order Status", color = PayTextMuted, fontSize = 13.sp)
                        Surface(
                            color = Color(0xFF2563EB),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("payment_screen7_order_status_badge")
                        ) {
                            Text(
                                text = "Received",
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
                    border = androidx.compose.foundation.BorderStroke(1.dp, PayBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("payment_screen7_view_receipt_button")
                ) {
                    Text(
                        text = if (isHindi) "रसीद देखें (View Receipt)" else "View Receipt",
                        color = PayTextWhite,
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
                    title = if (isHindi) "भुगतान रसीद" else "Payment Receipt",
                    onBack = onBack,
                    backTestTag = "payment_screen8_back_button",
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (isHindi) "विकल्प" else "Options",
                    color = PayNeonCyan,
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
                    .border(2.dp, PayNeonBlue.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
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
                            color = if (isPaid) Color(0xFF16A34A) else Color(0xFFD97706),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isPaid) "PAID" else "PENDING",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Payment Receipt",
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
                        value = payment.receiptNumber.ifBlank { "AOC-R-20261031-001" }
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
                                text = payment.serviceTitle.ifBlank { "Bihar Scholarship Form" },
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
                        value = payment.transactionReference.ifBlank { "T261031094125" }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Download PDF & Share Receipt Buttons inside Receipt Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDownloadPdf,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF2563EB)),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("payment_screen8_download_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Download PDF",
                                color = Color(0xFF2563EB),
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
                                .height(44.dp)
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
                                text = "Share Receipt",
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
                            text = payment.serviceTitle.ifBlank { "Bihar Scholarship Form" },
                            color = PayTextWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = cleanOrderNo,
                            color = PayTextMuted,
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
                    border = androidx.compose.foundation.BorderStroke(1.dp, PayNeonCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("payment_screen9_view_receipt_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = PayNeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHindi) "रसीद देखें" else "View Receipt",
                        color = PayNeonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = onOpenReceiptOptions,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PayNeonPurple),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("payment_screen9_receipt_options_button")
                ) {
                    Text(
                        text = if (isHindi) "रसीद विकल्प" else "Receipt Options",
                        color = PayTextWhite,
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
                    // Mini White Receipt Thumbnail
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .width(56.dp)
                            .height(68.dp)
                            .border(1.dp, PayNeonBlue, RoundedCornerShape(8.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(5.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "AOC",
                                    color = Color(0xFF0F172A),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 6.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(0xFF16A34A))
                                        .padding(horizontal = 2.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "PAID",
                                        color = Color.White,
                                        fontSize = 4.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            HorizontalDivider(color = Color(0xFFCBD5E1))
                            Text(
                                text = payment.receiptNumber.take(12),
                                color = Color(0xFF475569),
                                fontSize = 5.sp,
                                maxLines = 1
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFFDCFCE7))
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "₹${payment.finalPayableAmount}",
                                    color = Color(0xFF15803D),
                                    fontSize = 6.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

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
                                text = payment.serviceTitle.ifBlank { "Bihar Scholarship Form" },
                                color = PayTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "₹${payment.finalPayableAmount}",
                                color = PayTextWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            text = "Paid on ${payment.formattedDateTime()}",
                            color = PayTextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 4 Receipt Action Rows (View Receipt, Download PDF, Share Receipt, Order Details)
        item {
            NeonGlassCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ReceiptOptionActionRow(
                        icon = Icons.Default.Visibility,
                        title = if (isHindi) "रसीद देखें (View Receipt)" else "View Receipt",
                        testTag = "payment_screen10_view_receipt_row",
                        onClick = onViewReceipt
                    )
                    HorizontalDivider(color = PayBorderSubtle)
                    ReceiptOptionActionRow(
                        icon = Icons.Default.Download,
                        title = if (isHindi) "PDF डाउनलोड करें (Download PDF)" else "Download PDF",
                        testTag = "payment_screen10_download_pdf_row",
                        onClick = onDownloadPdf
                    )
                    HorizontalDivider(color = PayBorderSubtle)
                    ReceiptOptionActionRow(
                        icon = Icons.Default.Share,
                        title = if (isHindi) "रसीद साझा करें (Share Receipt)" else "Share Receipt",
                        testTag = "payment_screen10_share_receipt_row",
                        onClick = onShareReceipt
                    )
                    HorizontalDivider(color = PayBorderSubtle)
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
                    .border(1.dp, PayNeonCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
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
                            .border(1.dp, PayNeonCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HeadsetMic,
                            contentDescription = null,
                            tint = PayNeonCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "सहायता चाहिए? (Need Help?)" else "Need Help?",
                            color = PayNeonCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isHindi) "भुगतान या रसीद से संबंधित किसी भी समस्या के लिए संपर्क करें।"
                            else "If you face any issue with payment or receipt, contact us.",
                            color = PayTextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = PayTextMuted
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
        color = PayBgCard,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, PayCardBorderBrush, RoundedCornerShape(16.dp)),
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(PayPrimaryGradient)
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
            if (showArrow) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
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
                .background(PayBgCard)
                .border(1.dp, PayBorderSubtle, CircleShape)
                .testTag(backTestTag)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = PayTextWhite
            )
        }
        Text(
            text = title,
            color = PayTextWhite,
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
        color = PayBgCard,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .border(1.dp, PayNeonBlue.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PayNeonCyan,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                color = PayTextWhite,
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
            .background(if (selected) PayNeonBlue else Color.Transparent)
            .border(
                width = 2.dp,
                color = if (selected) PayNeonBlue else PayTextMuted,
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
        color = if (selected) Color(0xFF101F44) else PayBgCard,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) PayNeonCyan else PayBorderSubtle,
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
                tint = PayNeonCyan,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = PayTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle,
                    color = PayTextMuted,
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
        color = PayBgCard.copy(alpha = 0.65f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PayBorderSubtle.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PayTextMuted,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = PayTextWhite.copy(alpha = 0.75f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle,
                    color = PayTextMuted.copy(alpha = 0.75f),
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
    val gridSize = 21
    val hashSeed = remember(qrData) { qrData.hashCode() }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellSize = size.width / gridSize

            fun isFinderPattern(r: Int, c: Int): Boolean {
                val topLeft = r in 0..6 && c in 0..6
                val topRight = r in 0..6 && c in (gridSize - 7) until gridSize
                val bottomLeft = r in (gridSize - 7) until gridSize && c in 0..6
                return topLeft || topRight || bottomLeft
            }

            fun drawFinderSquare(startRow: Int, startCol: Int) {
                for (r in 0..6) {
                    for (c in 0..6) {
                        val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                        val isInner = r in 2..4 && c in 2..4
                        if (isBorder || isInner) {
                            drawRect(
                                color = Color(0xFF0F172A),
                                topLeft = Offset((startCol + c) * cellSize, (startRow + r) * cellSize),
                                size = Size(cellSize * 0.96f, cellSize * 0.96f)
                            )
                        }
                    }
                }
            }

            drawFinderSquare(0, 0)
            drawFinderSquare(0, gridSize - 7)
            drawFinderSquare(gridSize - 7, 0)

            for (r in 0 until gridSize) {
                for (c in 0 until gridSize) {
                    if (isFinderPattern(r, c)) continue
                    if (r in 8..12 && c in 8..12) continue // Reserve center for UPI emblem
                    val bit = ((hashSeed xor (r * 31 + c * 17) xor (r * c * 13)) and 1) == 0
                    if (bit) {
                        drawRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset(c * cellSize, r * cellSize),
                            size = Size(cellSize * 0.92f, cellSize * 0.92f)
                        )
                    }
                }
            }
        }

        // Center UPI Tricolor Emblem
        Surface(
            color = Color.White,
            shape = CircleShape,
            shadowElevation = 2.dp,
            modifier = Modifier
                .size(38.dp)
                .border(1.5.dp, Color(0xFFE2E8F0), CircleShape)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "UPI",
                    color = Color(0xFF15803D),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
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
                .border(1.dp, PayBorderSubtle, RoundedCornerShape(14.dp))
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
            color = PayTextWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private enum class VerificationStepState { DONE, ACTIVE, PENDING }

@Composable
private fun VerificationStepRow(
    title: String,
    trailingTime: String,
    state: VerificationStepState,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val circleColor = when (state) {
            VerificationStepState.DONE -> PayNeonGreen
            VerificationStepState.ACTIVE -> PayNeonBlue
            VerificationStepState.PENDING -> PayBorderSubtle
        }
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(circleColor.copy(alpha = 0.22f))
                .border(2.dp, circleColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (state == VerificationStepState.DONE) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = PayNeonGreen,
                    modifier = Modifier.size(14.dp)
                )
            } else if (state == VerificationStepState.ACTIVE) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PayNeonCyan)
                )
            }
        }

        Text(
            text = title,
            color = if (state == VerificationStepState.PENDING) PayTextMuted else PayTextWhite,
            fontWeight = if (state == VerificationStepState.PENDING) FontWeight.Normal else FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )

        if (trailingTime.isNotBlank()) {
            Text(
                text = trailingTime,
                color = PayTextMuted,
                fontSize = 11.sp
            )
        }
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
                .background(PayNeonGreen)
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
        Text(text = label, color = PayTextMuted, fontSize = 13.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = value,
                color = PayTextWhite,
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
                        if (isCompletedOrActive) PayNeonGreen.copy(alpha = 0.2f)
                        else Color(0xFF14213D)
                    )
                    .border(
                        width = 2.dp,
                        color = if (isCompletedOrActive) PayNeonGreen else PayBorderSubtle,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompletedOrActive) Icons.Default.Check else Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = if (isCompletedOrActive) PayNeonGreen else PayTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
            if (showBottomLine) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(42.dp)
                        .background(if (isCompletedOrActive) PayNeonGreen.copy(alpha = 0.6f) else PayBorderSubtle)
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
                color = if (isCompletedOrActive) PayTextWhite else PayTextMuted,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            if (timestamp.isNotBlank()) {
                Text(
                    text = timestamp,
                    color = PayNeonCyan,
                    fontSize = 11.sp
                )
            }
            Text(
                text = subtitle,
                color = PayTextMuted,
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
            tint = PayNeonCyan,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            color = PayTextWhite,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = PayTextMuted
        )
    }
}

@Composable
private fun paymentTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PayTextWhite,
    unfocusedTextColor = PayTextWhite,
    focusedBorderColor = PayNeonCyan,
    unfocusedBorderColor = PayBorderSubtle,
    focusedLabelColor = PayNeonCyan,
    unfocusedLabelColor = PayTextMuted,
    cursorColor = PayNeonCyan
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
