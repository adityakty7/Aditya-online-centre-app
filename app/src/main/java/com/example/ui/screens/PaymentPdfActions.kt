package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.BusinessSettings
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentSettingsConfig
import com.example.data.repository.ReceiptPdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
internal fun paymentPdfAction(
    business: BusinessSettings,
    settings: PaymentSettingsConfig,
    onMessage: (String) -> Unit
): (PaymentRecord, Boolean) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingFile by rememberSaveable { mutableStateOf("") }
    val destination = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val file = File(pendingFile)
        pendingFile = ""
        if (uri != null) scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    file.inputStream().use { input ->
                        checkNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { input.copyTo(it) }
                    }
                }
            }
            onMessage(if (result.isSuccess) "PDF saved." else "Could not save PDF. Try again.")
        }
    }
    return { payment, share ->
        scope.launch {
            val generated = withContext(Dispatchers.IO) {
                ReceiptPdfGenerator.generateReceiptPdf(context, payment, business, settings, saveToPublicDownloads = false)
            }
            generated.mapCatching { pdf ->
                if (share) {
                    ReceiptPdfGenerator.shareReceiptPdf(context, payment, pdf)
                } else {
                    pendingFile = pdf.pdfFile.absolutePath
                    destination.launch("${payment.documentTitle()}-${payment.receiptNumber.ifBlank { payment.orderId }}.pdf")
                }
            }.onFailure { onMessage("Could not open PDF action. Try again.") }
        }
    }
}
