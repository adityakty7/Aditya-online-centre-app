package com.example.data.repository

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.BusinessSettings
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentSettingsConfig
import com.example.data.model.PaymentStatusType
import com.example.data.model.ServiceOrder
import java.io.File
import java.io.FileOutputStream

/**
 * Generates real PDF Digital Payment Receipts (`AOC-R-YYYYMMDD-XXX.pdf`) using Android's
 * native `android.graphics.pdf.PdfDocument` API and exports Admin payment CSV reports.
 */
object ReceiptPdfGenerator {

    data class GeneratedReceiptResult(
        val pdfFile: File,
        val shareUri: Uri,
        val publicDownloadsSaved: Boolean,
        val displayPath: String
    )

    fun generateReceiptPdf(
        context: Context,
        payment: PaymentRecord,
        businessSettings: BusinessSettings = BusinessSettings(),
        paymentSettings: PaymentSettingsConfig = PaymentSettingsConfig(),
        saveToPublicDownloads: Boolean = true
    ): Result<GeneratedReceiptResult> = runCatching {
        val pageWidth = 595 // A4 width in points (72 dpi)
        val pageHeight = 842 // A4 height in points

        val receiptsDir = File(context.filesDir, "receipts").apply {
            if (!exists()) mkdirs()
        }
        val safeReceiptNo = payment.receiptNumber
            .ifBlank { "AOC-R-20261031-001" }
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val fileName = "${safeReceiptNo}.pdf"
        val pdfFile = File(receiptsDir, fileName)

        var wroteNativePdf = false
        runCatching {
            val pdfDocument = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas: Canvas? = page?.canvas
                if (canvas != null) {
                    drawReceiptCanvas(
                        canvas = canvas,
                        width = pageWidth.toFloat(),
                        height = pageHeight.toFloat(),
                        payment = payment,
                        businessSettings = businessSettings,
                        paymentSettings = paymentSettings
                    )
                }
                pdfDocument.finishPage(page)
                FileOutputStream(pdfFile).use { out ->
                    pdfDocument.writeTo(out)
                    out.flush()
                }
                wroteNativePdf = pdfFile.exists() && pdfFile.length() > 100L
            } finally {
                runCatching { pdfDocument.close() }
            }
        }

        if (!wroteNativePdf) {
            runCatching {
                val bitmap = android.graphics.Bitmap.createBitmap(
                    pageWidth,
                    pageHeight,
                    android.graphics.Bitmap.Config.ARGB_8888
                )
                val bitmapCanvas = Canvas(bitmap)
                drawReceiptCanvas(
                    canvas = bitmapCanvas,
                    width = pageWidth.toFloat(),
                    height = pageHeight.toFloat(),
                    payment = payment,
                    businessSettings = businessSettings,
                    paymentSettings = paymentSettings
                )
            }
            writeStandardPdf14Fallback(
                pdfFile = pdfFile,
                payment = payment,
                businessSettings = businessSettings,
                paymentSettings = paymentSettings
            )
        }

        var publicSaved = false
        if (saveToPublicDownloads && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/AdityaOnlineCenter")
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { outStream ->
                        pdfFile.inputStream().use { inStream ->
                            inStream.copyTo(outStream)
                        }
                    }
                    publicSaved = true
                }
            }
        }

        val shareUri = runCatching {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
        }.getOrElse { Uri.fromFile(pdfFile) }

        val displayPath = if (publicSaved) {
            "Downloads/AdityaOnlineCenter/$fileName"
        } else {
            pdfFile.absolutePath
        }

        GeneratedReceiptResult(
            pdfFile = pdfFile,
            shareUri = shareUri,
            publicDownloadsSaved = publicSaved,
            displayPath = displayPath
        )
    }

    private fun writeStandardPdf14Fallback(
        pdfFile: File,
        payment: PaymentRecord,
        businessSettings: BusinessSettings,
        paymentSettings: PaymentSettingsConfig
    ) {
        fun escPdf(text: String): String =
            text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")

        val lines = listOf(
            "${businessSettings.centerName.ifBlank { "Aditya Online Center" }} - OFFICIAL DIGITAL PAYMENT RECEIPT",
            "Location: ${businessSettings.location} | Phone: +91 ${businessSettings.phoneNumber}",
            "------------------------------------------------------------------------",
            "Receipt No.: ${payment.receiptNumber.ifBlank { "AOC-R-20261031-001" }}",
            "Order ID: #${payment.orderNumber.removePrefix("#")}",
            "Customer Name: ${payment.customerName.ifBlank { "Aditya Customer" }}",
            "Date & Time: ${payment.formattedDateTime()}",
            "Service: ${payment.serviceTitle.ifBlank { "Bihar Scholarship Form" }}",
            "Service Charge: Rs. ${payment.serviceCharge}",
            "Government Fee: Rs. ${payment.governmentFee} (${payment.governmentFeeNote})",
            "Discount: Rs. ${payment.discountAmount}",
            "Total Paid / Payable: Rs. ${payment.finalPayableAmount}",
            "Payment Method: ${payment.formattedMethodDisplay()}",
            "Transaction / UTR ID: ${payment.transactionReference.ifBlank { "Pending UTR Submission" }}",
            "Payment Status: ${payment.parsedStatus.labelEn}",
            "------------------------------------------------------------------------",
            paymentSettings.receiptFooterEn.ifBlank {
                "Thank you for choosing Aditya Online Center, Kateya, Gopalganj (Bihar)."
            }
        )

        val streamContent = buildString {
            appendLine("BT")
            appendLine("/F1 12 Tf")
            appendLine("50 780 Td")
            appendLine("18 TL")
            lines.forEachIndexed { idx, line ->
                if (idx == 0) {
                    appendLine("(${escPdf(line)}) Tj")
                } else {
                    appendLine("T* (${escPdf(line)}) Tj")
                }
            }
            appendLine("ET")
        }

        val pdfPayload = buildString {
            appendLine("%PDF-1.4")
            appendLine("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj")
            appendLine("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj")
            appendLine("3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj")
            appendLine("4 0 obj << /Length ${streamContent.toByteArray().size} >> stream")
            append(streamContent)
            appendLine("endstream endobj")
            appendLine("5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj")
            appendLine("xref")
            appendLine("0 6")
            appendLine("0000000000 65535 f ")
            appendLine("trailer << /Size 6 /Root 1 0 R >>")
            appendLine("startxref")
            appendLine("0")
            appendLine("%%EOF")
        }

        pdfFile.writeBytes(pdfPayload.toByteArray(Charsets.UTF_8))
    }

    private fun drawReceiptCanvas(
        canvas: Canvas,
        width: Float,
        height: Float,
        payment: PaymentRecord,
        businessSettings: BusinessSettings,
        paymentSettings: PaymentSettingsConfig
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        // Outer card
        val cardRect = RectF(32f, 32f, width - 32f, height - 32f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        canvas.drawRoundRect(cardRect, 16f, 16f, cardPaint)
        canvas.drawRoundRect(cardRect, 16f, 16f, borderPaint)

        // Top navy header bar
        val headerRect = RectF(32f, 32f, width - 32f, 130f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1530")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(headerRect, 16f, 16f, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#93C5FD")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        canvas.drawText(businessSettings.centerName.ifBlank { "Aditya Online Center" }, 56f, 68f, titlePaint)
        canvas.drawText("Your Digital Service Partner • ${businessSettings.location}", 56f, 88f, subPaint)
        canvas.drawText(
            "Phone: +91 ${businessSettings.phoneNumber} • Email: ${businessSettings.email}",
            56f,
            106f,
            subPaint
        )

        // Status badge on top right
        val isPaid = payment.parsedStatus == PaymentStatusType.PAID
        val badgeBgColor = when (payment.parsedStatus) {
            PaymentStatusType.PAID -> Color.parseColor("#16A34A")
            PaymentStatusType.PENDING_VERIFICATION -> Color.parseColor("#D97706")
            PaymentStatusType.FAILED -> Color.parseColor("#DC2626")
            else -> Color.parseColor("#2563EB")
        }
        val badgeText = when (payment.parsedStatus) {
            PaymentStatusType.PAID -> "PAID"
            PaymentStatusType.PENDING_VERIFICATION -> "PENDING VERIFICATION"
            else -> payment.parsedStatus.badgeTextEn.uppercase()
        }
        val badgeRect = RectF(width - 210f, 56f, width - 56f, 92f)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = badgeBgColor
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(badgeRect, 18f, 18f, badgePaint)
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(badgeText, badgeRect.centerX(), badgeRect.centerY() + 4f, badgeTextPaint)

        // Section Heading: PAYMENT RECEIPT
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 18f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("OFFICIAL DIGITAL PAYMENT RECEIPT", width / 2f, 168f, headingPaint)

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 1f
        }
        canvas.drawLine(56f, 184f, width - 56f, 184f, dividerPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 12f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        var y = 212f
        fun drawRow(label: String, value: String) {
            canvas.drawText(label, 56f, y, labelPaint)
            canvas.drawText(value, width - 56f, y, valuePaint)
            y += 24f
        }

        val cleanOrderNo = if (payment.orderNumber.startsWith("#")) payment.orderNumber else "#${payment.orderNumber}"
        drawRow("Receipt No.", payment.receiptNumber.ifBlank { "AOC-R-20261031-001" })
        drawRow("Order ID", cleanOrderNo)
        drawRow("Customer Name", payment.customerName.ifBlank { "Aditya Customer" })
        if (payment.customerPhone.isNotBlank()) {
            drawRow("Customer Mobile", "+91 ${payment.customerPhone}")
        }
        drawRow("Date & Time", payment.formattedDateTime())

        y += 8f
        canvas.drawLine(56f, y, width - 56f, y, dividerPaint)
        y += 26f

        canvas.drawText("Service Details", 56f, y, sectionTitlePaint)
        y += 24f
        drawRow("Service Name", payment.serviceTitle.ifBlank { "Bihar Scholarship Form" })
        drawRow("Category", payment.serviceCategory.replace("_", " ").replaceFirstChar { it.uppercase() })
        drawRow("Order Status", payment.orderStatusSnapshot.replace("_", " ").replaceFirstChar { it.uppercase() })

        y += 8f
        canvas.drawLine(56f, y, width - 56f, y, dividerPaint)
        y += 26f

        canvas.drawText("Payment Breakdown", 56f, y, sectionTitlePaint)
        y += 24f
        drawRow("Service Charge", "Rs. ${payment.serviceCharge}")
        drawRow(
            "Government Fee (Approx)",
            if (payment.governmentFee > 0) "Rs. ${payment.governmentFee}" else "Rs. 0 (${payment.governmentFeeNote})"
        )
        if (payment.additionalCharges > 0) {
            drawRow("Additional Charges", "Rs. ${payment.additionalCharges}")
        }
        if (payment.discountAmount > 0) {
            drawRow("Promo Discount (${payment.couponCode.ifBlank { "Applied" }})", "- Rs. ${payment.discountAmount}")
        }

        // Highlight box for Total Paid / Payable
        y += 6f
        val totalRect = RectF(56f, y - 16f, width - 56f, y + 22f)
        val totalBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPaid) Color.parseColor("#DCFCE7") else Color.parseColor("#FEF3C7")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(totalRect, 8f, 8f, totalBgPaint)

        val totalLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val totalValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPaid) Color.parseColor("#15803D") else Color.parseColor("#B45309")
            textSize = 15f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(if (isPaid) "Total Paid" else "Total Amount", 72f, y + 8f, totalLabelPaint)
        canvas.drawText("Rs. ${payment.finalPayableAmount}", width - 72f, y + 8f, totalValPaint)

        y += 46f
        drawRow("Payment Method", payment.formattedMethodDisplay())
        drawRow("Transaction / UTR ID", payment.transactionReference.ifBlank { "Pending UTR Submission" })
        drawRow("Verification Status", payment.parsedStatus.labelEn)
        if (payment.verificationNote.isNotBlank()) {
            drawRow("Verification Note", payment.verificationNote.take(60))
        }
        if (payment.refundAmount > 0) {
            drawRow("Refunded Amount", "Rs. ${payment.refundAmount} (${payment.refundReason.take(35)})")
        }

        // Footer note
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawLine(56f, height - 110f, width - 56f, height - 110f, dividerPaint)
        canvas.drawText(
            paymentSettings.receiptFooterEn.ifBlank {
                "Thank you for choosing Aditya Online Center, Kateya, Gopalganj (Bihar)."
            },
            width / 2f,
            height - 84f,
            footerPaint
        )
        canvas.drawText(
            "Computer-generated digital receipt • Website: ${businessSettings.websiteUrl}",
            width / 2f,
            height - 66f,
            footerPaint
        )
    }

    fun shareReceiptPdf(context: Context, payment: PaymentRecord, result: GeneratedReceiptResult) {
        val shareText = buildString {
            appendLine("Aditya Online Center - Digital Payment Receipt")
            appendLine("Receipt No: ${payment.receiptNumber}")
            appendLine("Order ID: #${payment.orderNumber.removePrefix("#")}")
            appendLine("Service: ${payment.serviceTitle}")
            appendLine("Amount: ₹${payment.finalPayableAmount} (${payment.parsedStatus.labelEn})")
            if (payment.transactionReference.isNotBlank()) {
                appendLine("UTR / Txn ID: ${payment.transactionReference}")
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, result.shareUri)
            putExtra(Intent.EXTRA_SUBJECT, "Payment Receipt ${payment.receiptNumber}")
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, "Share Payment Receipt").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    fun exportPaymentsCsvReport(
        context: Context,
        payments: List<PaymentRecord>
    ): Result<File> = runCatching {
        val reportsDir = File(context.filesDir, "receipts").apply {
            if (!exists()) mkdirs()
        }
        val csvFile = File(reportsDir, "aditya_payments_report_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder()
        sb.appendLine("ReceiptNumber,OrderNumber,CustomerName,CustomerPhone,ServiceTitle,ServiceCharge,GovFee,Discount,FinalPayableAmount,PaymentMethod,UTR_Reference,PaymentStatus,VerifiedBy,PaymentDate")
        payments.forEach { p ->
            fun esc(raw: String) = "\"${raw.replace("\"", "\"\"")}\""
            sb.appendLine(
                listOf(
                    esc(p.receiptNumber),
                    esc(p.orderNumber),
                    esc(p.customerName),
                    esc(p.customerPhone),
                    esc(p.serviceTitle),
                    p.serviceCharge.toString(),
                    p.governmentFee.toString(),
                    p.discountAmount.toString(),
                    p.finalPayableAmount.toString(),
                    esc(p.paymentMethod),
                    esc(p.transactionReference),
                    esc(p.paymentStatus),
                    esc(p.verifiedByEmail),
                    esc(p.formattedDateTime())
                ).joinToString(",")
            )
        }
        csvFile.writeText(sb.toString())
        csvFile
    }

    fun buildPaymentRecordFromOrder(
        order: ServiceOrder,
        paymentSettings: PaymentSettingsConfig = PaymentSettingsConfig()
    ): PaymentRecord {
        val cleanNo = order.orderNumber.removePrefix("#")
        val receiptNo = com.example.data.model.PaymentNotificationBuilder.generateReceiptNumber(
            orderNumber = cleanNo,
            prefix = paymentSettings.receiptPrefix.ifBlank { "AOC-R" }
        )
        val mappedStatus = when (order.paymentStatus.lowercase()) {
            "verified", "paid" -> PaymentStatusType.PAID.key
            "pending_verification" -> PaymentStatusType.PENDING_VERIFICATION.key
            "rejected", "failed" -> PaymentStatusType.FAILED.key
            "refunded" -> PaymentStatusType.REFUNDED.key
            else -> PaymentStatusType.INITIATED.key
        }
        return PaymentRecord(
            id = "pay_${order.id.ifBlank { cleanNo }}",
            paymentId = "pay_${order.id.ifBlank { cleanNo }}",
            tenantId = com.example.data.model.TENANT_ID_ADITYA,
            orderId = order.id.ifBlank { cleanNo },
            orderNumber = cleanNo,
            receiptNumber = receiptNo,
            userId = order.userId,
            customerName = order.customerName,
            customerPhone = order.customerPhone,
            customerEmail = order.customerEmail,
            serviceId = order.serviceId,
            serviceTitle = order.serviceTitleSnapshot,
            serviceCategory = "online_form_filling",
            serviceCharge = order.priceSnapshot.toInt(),
            governmentFee = 0,
            governmentFeeNote = "₹0 - ₹100",
            additionalCharges = 0,
            taxAmount = 0,
            discountAmount = 0,
            couponCode = "",
            finalPayableAmount = order.priceSnapshot.toInt(),
            paymentMethod = com.example.data.model.PaymentMethodType.UPI_QR.key,
            upiIdUsed = paymentSettings.upiId.ifBlank { "adityaonlinecenter@okaxis" },
            transactionReference = order.upiReference,
            paymentTimestampText = "",
            screenshotPath = "",
            paymentStatus = mappedStatus,
            orderStatusSnapshot = order.status,
            verificationNote = order.adminNotes,
            verifiedByUid = "",
            verifiedByEmail = "",
            verifiedAt = order.updatedAt,
            refundAmount = 0,
            refundReason = "",
            idempotencyKey = "idem_${order.id.ifBlank { cleanNo }}",
            createdAt = order.createdAt,
            updatedAt = order.updatedAt
        )
    }
}
