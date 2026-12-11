package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.model.ApplicationTracking
import com.example.data.model.CustomerDocument
import com.example.data.model.OrderStatusType
import com.example.data.model.ServiceOrder
import com.example.data.repository.DocumentStorageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

@Composable
internal fun ApplicationTrackingSection(
    order: ServiceOrder,
    isHindi: Boolean,
    isOwner: Boolean,
    isAdmin: Boolean,
    documents: List<CustomerDocument>,
    onPreviewDocument: (String) -> Unit,
    onUploadRequestedDocument: () -> Unit,
    onUseUploadedDocument: (CustomerDocument) -> Unit,
    onSaveTracking: (ApplicationTracking) -> Unit,
    onRequestDocument: (String) -> Unit,
    onCloseRequest: (String, Boolean) -> Unit,
    onUploadDelivery: (Uri) -> Unit,
    isSaving: Boolean
) {
    val request = order.documentRequest
    val pendingRequest = order.pendingDocumentRequest()
    val tracking = order.applicationTracking
    var chooseExisting by rememberSaveable(order.id, request?.id) { mutableStateOf(false) }

    if (tracking != null || request != null || order.privateDeliveryId.isNotBlank()) {
        Card(Modifier.fillMaxWidth().testTag("application_tracking")) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isHindi) "आवेदन की प्रगति" else "Application tracking", style = MaterialTheme.typography.titleLarge)
                tracking?.let {
                    if (it.acknowledgementNumber.isNotBlank()) {
                        Text(if (isHindi) "पावती नंबर · ${it.acknowledgementNumber}" else "Acknowledgement number · ${it.acknowledgementNumber}")
                    }
                    if (it.submittedDate.isNotBlank()) {
                        Text(if (isHindi) "पोर्टल पर जमा · ${it.submittedDate}" else "Submitted to portal · ${it.submittedDate}")
                    }
                    if (it.expectedUpdateDate.isNotBlank()) {
                        Text(if (isHindi) "अगला संभावित अपडेट · ${it.expectedUpdateDate}" else "Expected next update · ${it.expectedUpdateDate}")
                    }
                }
                if (request != null) {
                    HorizontalDivider()
                    val status = when {
                        request.reviewed -> if (isHindi) "दस्तावेज़ की समीक्षा हो गई" else "Document reviewed"
                        request.responseDocumentId.isNotBlank() -> if (isHindi) "फ़ाइल भेजी गई · एडमिन की समीक्षा बाकी है" else "File submitted · Awaiting admin review"
                        pendingRequest != null -> if (isHindi) "आपका अगला कदम · दस्तावेज़ भेजें" else "Your next step · Send the requested document"
                        else -> if (isHindi) "दस्तावेज़ अनुरोध बंद है" else "Document request closed"
                    }
                    Text(status, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.titleMedium)
                    Text(request.instructions)
                    val response = documents.firstOrNull { it.id == request.responseDocumentId }
                    if (response != null) {
                        TextButton(onClick = { onPreviewDocument(response.id) }) {
                            Text(if (isHindi) "भेजी गई फ़ाइल खोलें" else "Open submitted file")
                        }
                    }
                    if (isOwner && pendingRequest != null) {
                        Button(onClick = onUploadRequestedDocument, enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth().testTag("application_upload_requested_document")) {
                            Text(if (isHindi) "माँगा गया दस्तावेज़ अपलोड करें" else "Upload requested document")
                        }
                        if (documents.isNotEmpty()) OutlinedButton(
                            onClick = { chooseExisting = true },
                            enabled = !isSaving, modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isHindi) "अपलोड की गई फ़ाइल चुनें" else "Choose an uploaded file")
                        }
                    }
                }
                if (order.privateDeliveryId.isNotBlank()) PrivateDeliveryDownload(order, isHindi)
            }
        }
    }

    if (chooseExisting && isOwner && pendingRequest != null) {
        AlertDialog(
            onDismissRequest = { chooseExisting = false },
            title = { Text(if (isHindi) "इस आवेदन के लिए फ़ाइल चुनें" else "Choose a file for this application") },
            text = {
                Column(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState())) {
                    documents.forEach { doc ->
                        TextButton(onClick = {
                            chooseExisting = false
                            onUseUploadedDocument(doc)
                        }) { Text("${doc.documentName} · ${doc.fileName}") }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { chooseExisting = false }) { Text(if (isHindi) "बंद करें" else "Close") }
            }
        )
    }

    if (isAdmin) {
        ApplicationAdminControls(order, isHindi, onSaveTracking, onRequestDocument, onCloseRequest, onUploadDelivery, isSaving)
    }
}

@Composable
private fun PrivateDeliveryDownload(order: ServiceOrder, isHindi: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by rememberSaveable(order.id, order.privateDeliveryId) { mutableStateOf("") }
    var saving by androidx.compose.runtime.remember { mutableStateOf(false) }
    var stagedPath by rememberSaveable(order.id) { mutableStateOf("") }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val staged = File(stagedPath)
        stagedPath = ""
        scope.launch {
            saving = true
            try {
                if (uri != null) {
                    withContext(Dispatchers.IO) {
                        staged.inputStream().use { input ->
                            checkNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { output -> input.copyTo(output) }
                        }
                    }
                    message = if (isHindi) "PDF सेव हो गई।" else "PDF saved."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = if (isHindi) "PDF सेव नहीं हुई। फिर कोशिश करें।" else "Could not save PDF. Try again."
            } finally {
                staged.delete()
                saving = false
            }
        }
    }
    Button(
        onClick = {
            saving = true
            message = ""
            scope.launch {
                try {
                    val file = withTimeout(30_000) {
                        DocumentStorageManager.loadOrderDelivery(context, order.userId, order.id, order.privateDeliveryId)
                    }
                    stagedPath = file.absolutePath
                    try {
                        save.launch("${order.orderNumber}.pdf")
                    } catch (e: Exception) {
                        stagedPath = ""
                        file.delete()
                        throw e
                    }
                } catch (e: CancellationException) {
                    if (e !is TimeoutCancellationException) throw e
                    message = if (isHindi) "PDF नहीं मिली। फिर कोशिश करें।" else "Could not download PDF. Try again."
                } catch (e: Exception) {
                    message = if (isHindi) "PDF नहीं मिली। फिर कोशिश करें।" else "Could not download PDF. Try again."
                } finally {
                    saving = false
                }
            }
        },
        enabled = !saving && stagedPath.isBlank(),
        modifier = Modifier.fillMaxWidth().testTag("application_download_private_pdf")
    ) {
        Text(if (isHindi) "तैयार PDF सेव करें" else "Save completed PDF")
    }
    if (message.isNotBlank()) Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}

@Composable
private fun ApplicationAdminControls(
    order: ServiceOrder,
    isHindi: Boolean,
    onSaveTracking: (ApplicationTracking) -> Unit,
    onRequestDocument: (String) -> Unit,
    onCloseRequest: (String, Boolean) -> Unit,
    onUploadDelivery: (Uri) -> Unit,
    isSaving: Boolean
) {
    val tracking = order.applicationTracking
    val request = order.documentRequest
    var editing by rememberSaveable(order.id) { mutableStateOf(false) }
    var acknowledgement by rememberSaveable(order.id, tracking) { mutableStateOf(tracking?.acknowledgementNumber.orEmpty()) }
    var submitted by rememberSaveable(order.id, tracking) { mutableStateOf(tracking?.submittedDate.orEmpty()) }
    var expected by rememberSaveable(order.id, tracking) { mutableStateOf(tracking?.expectedUpdateDate.orEmpty()) }
    var instructions by rememberSaveable(order.id, request?.id) { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let(onUploadDelivery)
    }

    OutlinedButton(onClick = { editing = !editing }, modifier = Modifier.fillMaxWidth()) {
        Text(if (isHindi) "एडमिन · आवेदन अपडेट करें" else "Admin · Update application")
    }
    if (!editing) return
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                acknowledgement, { acknowledgement = it.take(120) }, Modifier.fillMaxWidth(),
                label = { Text(if (isHindi) "पावती नंबर" else "Acknowledgement number") }, singleLine = true
            )
            OutlinedTextField(
                submitted, { submitted = it.take(10) }, Modifier.fillMaxWidth(),
                label = { Text(if (isHindi) "जमा करने की तारीख" else "Portal submission date") },
                supportingText = { Text("YYYY-MM-DD") }, singleLine = true
            )
            OutlinedTextField(
                expected, { expected = it.take(10) }, Modifier.fillMaxWidth(),
                label = { Text(if (isHindi) "अगला संभावित अपडेट" else "Expected next update") },
                supportingText = { Text("YYYY-MM-DD") }, singleLine = true
            )
            Button(
                onClick = { onSaveTracking(ApplicationTracking(acknowledgement.trim(), submitted.trim(), expected.trim())) },
                enabled = !isSaving, modifier = Modifier.fillMaxWidth()
            ) { Text(if (isHindi) "प्रगति सेव करें" else "Save tracking") }

            if (order.acceptsRequestedDocument()) {
                HorizontalDivider()
                if (request == null || request.reviewed) {
                    OutlinedTextField(
                        instructions, { instructions = it.take(600) }, Modifier.fillMaxWidth(),
                        label = { Text(if (isHindi) "कौन-सा दस्तावेज़ चाहिए?" else "Which document is needed?") }
                    )
                    Button(
                        onClick = { onRequestDocument(instructions) }, enabled = !isSaving && instructions.trim().length >= 2,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (isHindi) "दस्तावेज़ माँगें" else "Request document") }
                } else {
                    if (request.responseDocumentId.isNotBlank()) Button(
                        onClick = { onCloseRequest(request.id, true) }, enabled = !isSaving
                    ) { Text(if (isHindi) "समीक्षा पूरी" else "Mark reviewed") }
                    TextButton(onClick = { onCloseRequest(request.id, false) }, enabled = !isSaving) {
                        Text(if (isHindi) "अनुरोध हटाएँ" else "Withdraw request")
                    }
                }
            }
            if (OrderStatusType.fromKey(order.status) == OrderStatusType.COMPLETED) {
                HorizontalDivider()
                OutlinedButton(onClick = { picker.launch("application/pdf") }, enabled = !isSaving, modifier = Modifier.fillMaxWidth()) {
                    Text(if (isHindi) "तैयार PDF निजी रूप से अपलोड करें" else "Upload private completed PDF")
                }
                Text(if (isHindi) "PDF · अधिकतम 5 MB" else "PDF · Up to 5 MB", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
