package com.example.ui.screens

import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.StatusPendingAmber
import com.example.ui.theme.StatusVerifiedGreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BusinessSettings
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentSettingsConfig
import com.example.data.model.PaymentStatusType
import com.example.data.repository.ReceiptPdfGenerator
import java.util.Calendar
import java.util.Locale


@Composable
fun AdminPaymentManagementTab(
    payments: List<PaymentRecord>,
    paymentSettings: PaymentSettingsConfig,
    businessSettings: BusinessSettings = BusinessSettings(),
    isHindi: Boolean,
    onVerifyOrUpdatePayment: (
        paymentId: String,
        newStatus: PaymentStatusType,
        verificationNote: String,
        utrOverride: String,
        refundAmount: Int,
        refundReason: String
    ) -> Unit,
    onSavePaymentSettings: (PaymentSettingsConfig) -> Unit,
    initialStatusFilter: String = "all",
    onStatusMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable(initialStatusFilter) { mutableStateOf(initialStatusFilter) }
    var showSettingsEditor by rememberSaveable { mutableStateOf(false) }

    // UPI & Payment settings draft
    var draftUpiId by rememberSaveable(paymentSettings.upiId) { mutableStateOf(paymentSettings.upiId) }
    var draftPayeeName by rememberSaveable(paymentSettings.payeeDisplayName) { mutableStateOf(paymentSettings.payeeDisplayName) }
    var draftReceiptPrefix by rememberSaveable(paymentSettings.receiptPrefix) { mutableStateOf(paymentSettings.receiptPrefix) }
    var draftGovFeeNoteEn by rememberSaveable(paymentSettings.defaultGovernmentFeeNoteEn) {
        mutableStateOf(paymentSettings.defaultGovernmentFeeNoteEn)
    }
    var draftInstructionsEn by rememberSaveable(paymentSettings.paymentInstructionsEn) {
        mutableStateOf(paymentSettings.paymentInstructionsEn)
    }
    var draftQrEnabled by rememberSaveable(paymentSettings.qrEnabled) { mutableStateOf(paymentSettings.qrEnabled) }
    var draftIntentEnabled by rememberSaveable(paymentSettings.upiIntentEnabled) { mutableStateOf(paymentSettings.upiIntentEnabled) }
    var draftManualEnabled by rememberSaveable(paymentSettings.manualUpiEnabled) { mutableStateOf(paymentSettings.manualUpiEnabled) }

    // Compute Summary Metrics
    val paidPayments = remember(payments) {
        payments.filter { it.parsedStatus == PaymentStatusType.PAID }
    }
    val totalCollected = remember(paidPayments) {
        paidPayments.sumOf { (it.finalPayableAmount - it.refundAmount).coerceAtLeast(0) }
    }
    val todayCollected = remember(paidPayments) {
        val calNow = Calendar.getInstance()
        val yearNow = calNow.get(Calendar.YEAR)
        val dayNow = calNow.get(Calendar.DAY_OF_YEAR)
        paidPayments.filter { p ->
            val ts = p.verifiedAt ?: p.updatedAt ?: p.createdAt
            if (ts == null) true
            else {
                val c = Calendar.getInstance().apply { time = ts.toDate() }
                c.get(Calendar.YEAR) == yearNow && c.get(Calendar.DAY_OF_YEAR) == dayNow
            }
        }.sumOf { (it.finalPayableAmount - it.refundAmount).coerceAtLeast(0) }
    }
    val monthlyCollected = remember(paidPayments) {
        val calNow = Calendar.getInstance()
        val yearNow = calNow.get(Calendar.YEAR)
        val monthNow = calNow.get(Calendar.MONTH)
        paidPayments.filter { p ->
            val ts = p.verifiedAt ?: p.updatedAt ?: p.createdAt
            if (ts == null) true
            else {
                val c = Calendar.getInstance().apply { time = ts.toDate() }
                c.get(Calendar.YEAR) == yearNow && c.get(Calendar.MONTH) == monthNow
            }
        }.sumOf { (it.finalPayableAmount - it.refundAmount).coerceAtLeast(0) }
    }
    val pendingVerificationCount = remember(payments) {
        payments.count { it.parsedStatus == PaymentStatusType.PENDING_VERIFICATION }
    }
    val failedPaymentsCount = remember(payments) {
        payments.count { it.parsedStatus == PaymentStatusType.FAILED || it.parsedStatus == PaymentStatusType.EXPIRED }
    }
    val refundedTotal = remember(payments) {
        payments.filter {
            it.parsedStatus == PaymentStatusType.REFUNDED ||
                it.parsedStatus == PaymentStatusType.PARTIALLY_REFUNDED ||
                it.refundAmount > 0
        }.sumOf { it.refundAmount.coerceAtLeast(if (it.parsedStatus == PaymentStatusType.REFUNDED) it.finalPayableAmount else 0) }
    }

    val filteredPayments = remember(payments, searchQuery, statusFilter) {
        val q = searchQuery.trim().lowercase(Locale.US)
        payments.filter { p ->
            val matchesStatus = when (statusFilter) {
                "all" -> true
                "pending_verification" -> p.parsedStatus == PaymentStatusType.PENDING_VERIFICATION
                "paid" -> p.parsedStatus == PaymentStatusType.PAID
                "initiated" -> p.parsedStatus == PaymentStatusType.INITIATED
                "failed" -> p.parsedStatus == PaymentStatusType.FAILED || p.parsedStatus == PaymentStatusType.EXPIRED
                "refunded" -> p.parsedStatus == PaymentStatusType.REFUNDED || p.parsedStatus == PaymentStatusType.PARTIALLY_REFUNDED
                else -> true
            }
            val matchesSearch = q.isEmpty() ||
                p.orderNumber.lowercase(Locale.US).contains(q) ||
                p.receiptNumber.lowercase(Locale.US).contains(q) ||
                p.customerName.lowercase(Locale.US).contains(q) ||
                p.customerPhone.lowercase(Locale.US).contains(q) ||
                p.transactionReference.lowercase(Locale.US).contains(q) ||
                p.serviceTitle.lowercase(Locale.US).contains(q)
            matchesStatus && matchesSearch
        }
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = if (initialStatusFilter == "pending_verification") 1 else 0)
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_payments_tab_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Collection Summary Dashboard Cards (6 Metrics)
        item(key = "payment_summary_metrics") {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "भुगतान और डिजिटल रसीद प्रबंधन" else "Online Payments & Digital Receipts",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "Configured UPI ID: ${paymentSettings.upiId}",
                                color = ElectricCyan,
                                fontSize = 12.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showSettingsEditor = !showSettingsEditor },
                                border = BorderStroke(1.dp, ElectricCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("admin_toggle_upi_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isHindi) "UPI सेटिंग्स" else "UPI Config",
                                    color = ElectricCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val res = ReceiptPdfGenerator.exportPaymentsCsvReport(context, filteredPayments)
                                    res.fold(
                                        onSuccess = { csvFile ->
                                            onStatusMessage("Exported ${filteredPayments.size} payments to ${csvFile.name}")
                                        },
                                        onFailure = { e ->
                                            onStatusMessage("CSV Export error: ${e.localizedMessage}")
                                        }
                                    )
                                },
                                border = BorderStroke(1.dp, StatusVerifiedGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("admin_payments_export_csv_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileDownload,
                                    contentDescription = null,
                                    tint = StatusVerifiedGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "CSV",
                                    color = StatusVerifiedGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // 2x3 Grid of Summary Metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaymentMetricMiniTile(
                            label = if (isHindi) "कुल संग्रह" else "Total Collected",
                            value = "₹$totalCollected",
                            accent = StatusVerifiedGreen,
                            modifier = Modifier.weight(1f)
                        )
                        PaymentMetricMiniTile(
                            label = if (isHindi) "आज का संग्रह" else "Today's Collection",
                            value = "₹$todayCollected",
                            accent = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        PaymentMetricMiniTile(
                            label = if (isHindi) "मासिक संग्रह" else "Monthly Collection",
                            value = "₹$monthlyCollected",
                            accent = Color(0xFFA855F7),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaymentMetricMiniTile(
                            label = if (isHindi) "सत्यापन लंबित" else "Pending Verify",
                            value = "$pendingVerificationCount",
                            accent = StatusPendingAmber,
                            modifier = Modifier.weight(1f)
                        )
                        PaymentMetricMiniTile(
                            label = if (isHindi) "अस्वीकृत / विफल" else "Failed / Expired",
                            value = "$failedPaymentsCount",
                            accent = StatusErrorRed,
                            modifier = Modifier.weight(1f)
                        )
                        PaymentMetricMiniTile(
                            label = if (isHindi) "कुल रिफंड" else "Refunds",
                            value = "₹$refundedTotal",
                            accent = Color(0xFF38BDF8),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Collapsible Business UPI & Receipt Settings Editor
        if (showSettingsEditor) {
            item(key = "upi_payment_settings_editor") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, Color(0xFFA855F7)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_upi_settings_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isHindi) "व्यापारिक UPI और डिजिटल रसीद कॉन्फ़िगरेशन"
                            else "Business UPI & Digital Receipt Configuration",
                            color = ElectricCyan,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )

                        OutlinedTextField(
                            value = draftUpiId,
                            onValueChange = { draftUpiId = it },
                            label = { Text("Business UPI ID (e.g., adityaonlinecenter@okaxis)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_upi_id_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = draftPayeeName,
                                onValueChange = { draftPayeeName = it },
                                label = { Text("Payee Display Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = draftReceiptPrefix,
                                onValueChange = { draftReceiptPrefix = it },
                                label = { Text("Receipt Prefix (AOC-R)") },
                                singleLine = true,
                                modifier = Modifier.weight(0.55f)
                            )
                        }

                        OutlinedTextField(
                            value = draftGovFeeNoteEn,
                            onValueChange = { draftGovFeeNoteEn = it },
                            label = { Text("Government Portal Fee Note") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = draftInstructionsEn,
                            onValueChange = { draftInstructionsEn = it },
                            label = { Text("Customer Payment Instructions") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Enable Dynamic UPI QR Code", color = Color.White, fontSize = 13.sp)
                            Switch(checked = draftQrEnabled, onCheckedChange = { draftQrEnabled = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Enable Direct UPI App Intent", color = Color.White, fontSize = 13.sp)
                            Switch(checked = draftIntentEnabled, onCheckedChange = { draftIntentEnabled = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Enable Manual UTR Verification", color = Color.White, fontSize = 13.sp)
                            Switch(checked = draftManualEnabled, onCheckedChange = { draftManualEnabled = it })
                        }

                        Button(
                            onClick = {
                                onSavePaymentSettings(
                                    paymentSettings.copy(
                                        upiId = draftUpiId.trim().ifBlank { "adityaonlinecenter@okaxis" },
                                        payeeDisplayName = draftPayeeName.trim().ifBlank { "Aditya Online Center" },
                                        receiptPrefix = draftReceiptPrefix.trim().ifBlank { "AOC-R" },
                                        defaultGovernmentFeeNoteEn = draftGovFeeNoteEn.trim(),
                                        paymentInstructionsEn = draftInstructionsEn.trim(),
                                        qrEnabled = draftQrEnabled,
                                        upiIntentEnabled = draftIntentEnabled,
                                        manualUpiEnabled = draftManualEnabled
                                    )
                                )
                                showSettingsEditor = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_save_upi_settings_btn")
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Payment Configuration", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // 3. Search & Filter Bar
        item(key = "payment_search_and_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            if (isHindi) "ऑर्डर ID, रसीद नंबर, ग्राहक नाम, मोबाइल या UTR खोजें..."
                            else "Search Order ID, Receipt No, Customer, Mobile, or UTR..."
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_payments_search_input")
                )

                val filters = listOf(
                    "all" to (if (isHindi) "सभी (${payments.size})" else "All (${payments.size})"),
                    "pending_verification" to (if (isHindi) "सत्यापन लंबित ($pendingVerificationCount)" else "Pending Verify ($pendingVerificationCount)"),
                    "paid" to (if (isHindi) "सफल (${paidPayments.size})" else "Paid (${paidPayments.size})"),
                    "initiated" to (if (isHindi) "प्रारंभ" else "Initiated"),
                    "failed" to (if (isHindi) "अस्वीकृत" else "Failed"),
                    "refunded" to (if (isHindi) "रिफंड" else "Refunded")
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { (key, label) ->
                        FilterChip(
                            selected = statusFilter == key,
                            onClick = { statusFilter = key },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.testTag("admin_payment_filter_$key")
                        )
                    }
                }
            }
        }

        // 4. Payment Record Cards
        items(
            items = filteredPayments,
            key = { it.effectiveId }
        ) { payment ->
            AdminPaymentVerificationCard(
                payment = payment,
                businessSettings = businessSettings,
                paymentSettings = paymentSettings,
                isHindi = isHindi,
                onVerifyOrUpdate = { newStatus, note, utr, refundAmt, refundReason ->
                    onVerifyOrUpdatePayment(
                        payment.effectiveId,
                        newStatus,
                        note,
                        utr,
                        refundAmt,
                        refundReason
                    )
                },
                onDownloadPdf = {
                    val res = ReceiptPdfGenerator.generateReceiptPdf(
                        context = context,
                        payment = payment,
                        businessSettings = businessSettings,
                        paymentSettings = paymentSettings,
                        saveToPublicDownloads = true
                    )
                    res.fold(
                        onSuccess = { gen ->
                            onStatusMessage("Receipt PDF generated: ${gen.pdfFile.name}")
                        },
                        onFailure = { e ->
                            onStatusMessage("PDF Error: ${e.localizedMessage}")
                        }
                    )
                },
                onSharePdf = {
                    val res = ReceiptPdfGenerator.generateReceiptPdf(
                        context = context,
                        payment = payment,
                        businessSettings = businessSettings,
                        paymentSettings = paymentSettings,
                        saveToPublicDownloads = false
                    )
                    res.onSuccess { gen ->
                        ReceiptPdfGenerator.shareReceiptPdf(context, payment, gen)
                    }
                }
            )
        }
    }
}

@Composable
private fun PaymentMetricMiniTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CharcoalElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 10.sp,
                maxLines = 1
            )
            Text(
                text = value,
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminPaymentVerificationCard(
    payment: PaymentRecord,
    businessSettings: BusinessSettings,
    paymentSettings: PaymentSettingsConfig,
    isHindi: Boolean,
    onVerifyOrUpdate: (
        newStatus: PaymentStatusType,
        note: String,
        utrOverride: String,
        refundAmount: Int,
        refundReason: String
    ) -> Unit,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit
) {
    val parsedStatus = payment.parsedStatus
    val statusColor = when (parsedStatus) {
        PaymentStatusType.PAID -> StatusVerifiedGreen
        PaymentStatusType.PENDING_VERIFICATION -> StatusPendingAmber
        PaymentStatusType.FAILED, PaymentStatusType.EXPIRED -> StatusErrorRed
        else -> ElectricCyan
    }

    var adminNoteInput by rememberSaveable(payment.verificationNote) {
        mutableStateOf(payment.verificationNote)
    }
    var utrInput by rememberSaveable(payment.transactionReference) {
        mutableStateOf(payment.transactionReference)
    }
    var showRefundControls by rememberSaveable { mutableStateOf(false) }
    var refundAmountInput by rememberSaveable(payment.refundAmount) {
        mutableStateOf(if (payment.refundAmount > 0) payment.refundAmount.toString() else payment.finalPayableAmount.toString())
    }
    var refundReasonInput by rememberSaveable(payment.refundReason) {
        mutableStateOf(payment.refundReason)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_payment_card_${payment.effectiveId}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${payment.serviceTitle} • ₹${payment.finalPayableAmount}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = listOf(payment.orderNumber.ifBlank { payment.orderId }, payment.receiptNumber).filter { it.isNotBlank() }.joinToString(" · "),
                        color = ElectricCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Surface(
                    color = statusColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, statusColor)
                ) {
                    Text(
                        text = if (isHindi) parsedStatus.badgeTextHi else parsedStatus.badgeTextEn,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Customer: ${payment.customerName} (+91 ${payment.customerPhone})",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp
                )
                Text(
                    text = payment.formattedDateTime(),
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Method: ${payment.formattedMethodDisplay()}",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp
                )
                Text(
                    text = "UTR · ${payment.transactionReference.ifBlank { if (isHindi) "प्राप्त नहीं" else "Not submitted" }}",
                    color = if (payment.transactionReference.isNotBlank()) StatusPendingAmber else Color.White.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            // Admin UTR & Verification Note Inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = utrInput,
                    onValueChange = { utrInput = it },
                    label = { Text("UTR / Txn ID") },
                    singleLine = true,
                    modifier = Modifier.weight(0.45f)
                )
                OutlinedTextField(
                    value = adminNoteInput,
                    onValueChange = { adminNoteInput = it },
                    label = { Text("Admin Verification Note") },
                    singleLine = true,
                    modifier = Modifier.weight(0.55f)
                )
            }

            // Primary Verification Actions: Approve & Mark Paid | Reject | Refund | PDF Receipt
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onVerifyOrUpdate(
                            PaymentStatusType.PAID,
                            adminNoteInput.ifBlank { "Payment verified by Admin Desk" },
                            utrInput,
                            0,
                            ""
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusVerifiedGreen, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_verify_paid_btn_${payment.effectiveId}")
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isHindi) "भुगतान सत्यापित करें" else "Verify payment",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = {
                        onVerifyOrUpdate(
                            PaymentStatusType.FAILED,
                            adminNoteInput.ifBlank { "UTR reference could not be matched in bank statement" },
                            utrInput,
                            0,
                            ""
                        )
                    },
                    border = BorderStroke(1.dp, StatusErrorRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("admin_reject_payment_btn_${payment.effectiveId}")
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = StatusErrorRed, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isHindi) "अस्वीकृत" else "Reject",
                        color = StatusErrorRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            // Receipt PDF & Refund Toggle Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDownloadPdf,
                    border = BorderStroke(1.dp, ElectricCyan),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Receipt PDF", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onSharePdf,
                    border = BorderStroke(1.dp, ElectricCyan),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { showRefundControls = !showRefundControls },
                    border = BorderStroke(1.dp, Color(0xFFA855F7)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, tint = Color(0xFFA855F7), modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Refund", color = Color(0xFFA855F7), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (showRefundControls) {
                Surface(
                    color = CharcoalElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = refundAmountInput,
                                onValueChange = { refundAmountInput = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Refund Amount (₹)") },
                                singleLine = true,
                                modifier = Modifier.weight(0.45f)
                            )
                            OutlinedTextField(
                                value = refundReasonInput,
                                onValueChange = { refundReasonInput = it },
                                label = { Text("Refund Reason") },
                                singleLine = true,
                                modifier = Modifier.weight(0.55f)
                            )
                        }
                        Button(
                            onClick = {
                                val parsedAmt = refundAmountInput.toIntOrNull()?.coerceIn(0, payment.finalPayableAmount)
                                    ?: payment.finalPayableAmount
                                val refundStatus = if (parsedAmt < payment.finalPayableAmount && parsedAmt > 0) {
                                    PaymentStatusType.PARTIALLY_REFUNDED
                                } else {
                                    PaymentStatusType.REFUNDED
                                }
                                onVerifyOrUpdate(
                                    refundStatus,
                                    adminNoteInput.ifBlank { "Refund processed: ₹$parsedAmt" },
                                    utrInput,
                                    parsedAmt,
                                    refundReasonInput.ifBlank { "Order cancelled / refunded" }
                                )
                                showRefundControls = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA855F7)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Confirm Refund Record", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
