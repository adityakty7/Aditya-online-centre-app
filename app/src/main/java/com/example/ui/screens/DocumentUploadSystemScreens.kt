package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.data.model.CustomerDocument
import com.example.data.model.DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES
import com.example.data.model.DocumentFilterCategory
import com.example.data.model.DocumentUploadCatalog
import com.example.data.model.DocumentVerificationStatus
import com.example.data.model.UploadDocumentTypeSpec
import com.example.data.repository.DocumentStorageManager
import com.example.data.repository.SelectedDocumentFile
import com.example.data.repository.UploadProgressSnapshot
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * All 10 screens of the Aditya Online Center Document Upload System,
 * matching the neon midnight-blue glass UI reference design.
 */
enum class DocumentUploadStep(val screenNumber: Int, val titleEn: String) {
    MY_DOCUMENTS_HOME(1, "My Documents"),
    SELECT_DOCUMENT_TYPE(2, "Upload Document"),
    CHOOSE_FILE_CAPTURE(3, "Choose File / Capture"),
    PREVIEW_AND_EDIT(4, "Preview Document"),
    DOCUMENT_DETAILS_FORM(5, "Document Details"),
    REVIEW_AND_UPLOAD(6, "Review & Upload"),
    UPLOADING_PROGRESS(7, "Uploading Document"),
    UPLOAD_SUCCESS(8, "Upload Successful!"),
    MY_DOCUMENTS_LIST(9, "My Documents List"),
    DOCUMENT_DETAILS_OPTIONS(10, "Document Details")
}

// Neon midnight design palette matching the 10-screen reference artwork
private val DocBgDeepNavy = Color(0xFF040915)
private val DocBgMidnight = Color(0xFF071024)
private val DocCardSurface = Color(0xFF0B162C)
private val DocCardElevated = Color(0xFF101F3D)
private val DocBorderSubtle = Color(0xFF1E325C)
private val DocNeonCyan = Color(0xFF00E5FF)
private val DocElectricBlue = Color(0xFF2563EB)
private val DocBrightBlue = Color(0xFF38BDF8)
private val DocNeonViolet = Color(0xFF8B5CF6)
private val DocNeonPurple = Color(0xFFA855F7)
private val DocVerifiedGreen = Color(0xFF10B981)
private val DocPendingAmber = Color(0xFFF59E0B)
private val DocDangerRed = Color(0xFFEF4444)
private val DocTextWhite = Color(0xFFF8FAFC)
private val DocTextSecondary = Color(0xFF94A3B8)

private val NeonPrimaryButtonBrush = Brush.horizontalGradient(
    colors = listOf(Color(0xFF00C6FF), Color(0xFF3B82F6), Color(0xFF9333EA))
)

private val NeonCardBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF38BDF8).copy(alpha = 0.65f),
        Color(0xFF6366F1).copy(alpha = 0.35f),
        Color(0xFFA855F7).copy(alpha = 0.55f)
    )
)

@Composable
fun DocumentUploadSystemRootScreen(
    isHindi: Boolean,
    isAdmin: Boolean,
    currentUserId: String,
    documents: List<CustomerDocument>,
    initialReplacingDocumentId: String = "",
    initialPreselectedTypeKey: String = "",
    attachToOrderId: String = "",
    attachToOrderNumber: String = "",
    onOpenNotifications: () -> Unit = {},
    onSaveOrReplaceDocument: (
        existingDocumentId: String,
        documentName: String,
        documentTypeKey: String,
        categoryKey: String,
        categoryLabel: String,
        fileName: String,
        fileFormat: String,
        mimeType: String,
        fileSizeBytes: Long,
        storagePath: String,
        localFilePath: String,
        expiryDate: String,
        saveForFutureOrders: Boolean,
        attachedOrderId: String,
        attachedOrderNumber: String,
        onSaved: (CustomerDocument) -> Unit
    ) -> Unit,
    onDeleteDocument: (documentId: String, localFilePath: String, onDeleted: () -> Unit) -> Unit,
    onAdminVerifyOrReject: (documentId: String, statusKey: String, remarks: String) -> Unit,
    onStatusMessage: (String) -> Unit,
    onReturnToOrderIfAttached: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Determine initial step based on navigation parameters
    val initialStep = remember(initialReplacingDocumentId, initialPreselectedTypeKey) {
        when {
            initialReplacingDocumentId.isNotBlank() -> {
                val existing = documents.find { it.id == initialReplacingDocumentId }
                if (existing != null) DocumentUploadStep.CHOOSE_FILE_CAPTURE else DocumentUploadStep.SELECT_DOCUMENT_TYPE
            }
            initialPreselectedTypeKey.isNotBlank() -> DocumentUploadStep.CHOOSE_FILE_CAPTURE
            else -> DocumentUploadStep.MY_DOCUMENTS_HOME
        }
    }

    var currentStep by rememberSaveable { mutableStateOf(initialStep) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilterCategory by rememberSaveable { mutableStateOf(DocumentFilterCategory.ALL.key) }

    // Wizard state across Screens 2 -> 8
    val initialSpec = remember(initialReplacingDocumentId, initialPreselectedTypeKey) {
        val existingDoc = documents.find { it.id == initialReplacingDocumentId }
        when {
            existingDoc != null -> DocumentUploadCatalog.findByKey(existingDoc.documentTypeKey)
            initialPreselectedTypeKey.isNotBlank() -> DocumentUploadCatalog.findByKey(initialPreselectedTypeKey)
            else -> DocumentUploadCatalog.types.first()
        }
    }

    var replacingDocumentId by rememberSaveable { mutableStateOf(initialReplacingDocumentId) }
    var selectedTypeKey by rememberSaveable { mutableStateOf(initialSpec.key) }
    var documentNameInput by rememberSaveable {
        val existingDoc = documents.find { it.id == initialReplacingDocumentId }
        mutableStateOf(existingDoc?.documentName ?: initialSpec.titleEn)
    }
    var documentCategoryKey by rememberSaveable {
        val existingDoc = documents.find { it.id == initialReplacingDocumentId }
        mutableStateOf(existingDoc?.categoryKey ?: initialSpec.category.key)
    }
    var documentCategoryLabel by rememberSaveable {
        val existingDoc = documents.find { it.id == initialReplacingDocumentId }
        mutableStateOf(existingDoc?.categoryLabel ?: initialSpec.categorySubtitle)
    }
    var expiryDateInput by rememberSaveable {
        val existingDoc = documents.find { it.id == initialReplacingDocumentId }
        mutableStateOf(existingDoc?.expiryDate ?: "")
    }
    var useForFutureOrders by rememberSaveable {
        val existingDoc = documents.find { it.id == initialReplacingDocumentId }
        mutableStateOf(existingDoc?.saveForFutureOrders ?: true)
    }

    var selectedFile by remember { mutableStateOf<SelectedDocumentFile?>(null) }
    var fileValidationError by remember { mutableStateOf<String?>(null) }

    // Image transformation state in Screen 4 (Preview & Edit)
    var rotationDegrees by rememberSaveable { mutableIntStateOf(0) }
    var isCropped by rememberSaveable { mutableStateOf(false) }
    var isEnhanced by rememberSaveable { mutableStateOf(false) }

    // Upload progress state in Screen 7
    var uploadProgress by remember { mutableStateOf(UploadProgressSnapshot(0, 0L, 482 * 1024L, 1.2f)) }
    var activeUploadJob by remember { mutableStateOf<Job?>(null) }

    // Selected document for Screen 8 (Success) and Screen 10 (Document Options)
    var activeDocumentId by rememberSaveable { mutableStateOf("") }
    val activeDocument = remember(documents, activeDocumentId) {
        documents.find { it.id == activeDocumentId } ?: documents.firstOrNull()
    }

    // Dialog states
    var showFullDocumentPreviewDialog by remember { mutableStateOf(false) }
    var documentPendingDeletion by remember { mutableStateOf<CustomerDocument?>(null) }
    var showExpiryDatePickerDialog by remember { mutableStateOf(false) }

    // Clean up any running upload job if composable leaves composition
    DisposableEffect(Unit) {
        onDispose {
            activeUploadJob?.cancel()
        }
    }

    // Back navigation handler across the 10 screens
    BackHandler(enabled = currentStep != DocumentUploadStep.MY_DOCUMENTS_HOME) {
        when (currentStep) {
            DocumentUploadStep.SELECT_DOCUMENT_TYPE -> {
                if (attachToOrderId.isNotBlank()) onReturnToOrderIfAttached()
                else currentStep = DocumentUploadStep.MY_DOCUMENTS_HOME
            }
            DocumentUploadStep.CHOOSE_FILE_CAPTURE -> {
                currentStep = DocumentUploadStep.SELECT_DOCUMENT_TYPE
            }
            DocumentUploadStep.PREVIEW_AND_EDIT -> {
                currentStep = DocumentUploadStep.CHOOSE_FILE_CAPTURE
            }
            DocumentUploadStep.DOCUMENT_DETAILS_FORM -> {
                currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
            }
            DocumentUploadStep.REVIEW_AND_UPLOAD -> {
                currentStep = DocumentUploadStep.DOCUMENT_DETAILS_FORM
            }
            DocumentUploadStep.UPLOADING_PROGRESS -> {
                activeUploadJob?.cancel()
                activeUploadJob = null
                currentStep = DocumentUploadStep.REVIEW_AND_UPLOAD
            }
            DocumentUploadStep.UPLOAD_SUCCESS -> {
                if (attachToOrderId.isNotBlank()) onReturnToOrderIfAttached()
                else currentStep = DocumentUploadStep.MY_DOCUMENTS_HOME
            }
            DocumentUploadStep.MY_DOCUMENTS_LIST -> {
                currentStep = DocumentUploadStep.MY_DOCUMENTS_HOME
            }
            DocumentUploadStep.DOCUMENT_DETAILS_OPTIONS -> {
                currentStep = DocumentUploadStep.MY_DOCUMENTS_HOME
            }
            DocumentUploadStep.MY_DOCUMENTS_HOME -> Unit
        }
    }

    // Helper to select a document type and transition to Screen 3
    val selectDocumentTypeAndProceed: (UploadDocumentTypeSpec, String) -> Unit = { spec, existingId ->
        replacingDocumentId = existingId
        selectedTypeKey = spec.key
        val existingDoc = documents.find { it.id == existingId }
        documentNameInput = existingDoc?.documentName ?: spec.titleEn
        documentCategoryKey = existingDoc?.categoryKey ?: spec.category.key
        documentCategoryLabel = existingDoc?.categoryLabel ?: spec.categorySubtitle
        expiryDateInput = existingDoc?.expiryDate ?: ""
        useForFutureOrders = existingDoc?.saveForFutureOrders ?: true
        fileValidationError = null
        rotationDegrees = 0
        isCropped = false
        isEnhanced = false
        currentStep = DocumentUploadStep.CHOOSE_FILE_CAPTURE
    }

    // Helper to start the chunked upload on Screen 7
    val triggerDocumentUpload: () -> Unit = {
        val currentSpec = DocumentUploadCatalog.findByKey(selectedTypeKey)
        val fileToUpload = selectedFile ?: DocumentStorageManager.createSampleDocumentFile(
            typeKey = currentSpec.key,
            titleEn = documentNameInput.ifBlank { currentSpec.titleEn }
        )
        selectedFile = fileToUpload
        val targetDocId = replacingDocumentId.ifBlank {
            "doc_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        }

        uploadProgress = UploadProgressSnapshot(
            percent = 5,
            bytesTransferred = fileToUpload.sizeBytes / 20L,
            totalBytes = fileToUpload.sizeBytes,
            speedMbps = 1.2f
        )
        currentStep = DocumentUploadStep.UPLOADING_PROGRESS

        activeUploadJob?.cancel()
        activeUploadJob = coroutineScope.launch {
            val storeResult = DocumentStorageManager.storeDocumentWithProgress(
                context = context,
                userId = currentUserId,
                documentId = targetDocId,
                selectedFile = fileToUpload,
                onProgress = { snapshot ->
                    uploadProgress = snapshot
                }
            )
            storeResult.fold(
                onSuccess = { storedResult ->
                    onSaveOrReplaceDocument(
                        replacingDocumentId,
                        documentNameInput.trim().ifBlank { currentSpec.titleEn },
                        selectedTypeKey,
                        documentCategoryKey,
                        documentCategoryLabel,
                        storedResult.fileName,
                        storedResult.fileFormat,
                        storedResult.mimeType,
                        storedResult.fileSizeBytes,
                        storedResult.storagePath,
                        storedResult.localFilePath,
                        expiryDateInput.trim(),
                        useForFutureOrders,
                        attachToOrderId,
                        attachToOrderNumber
                    ) { savedDoc ->
                        activeDocumentId = savedDoc.id
                        replacingDocumentId = ""
                        currentStep = DocumentUploadStep.UPLOAD_SUCCESS
                    }
                },
                onFailure = { error ->
                    if (error !is kotlinx.coroutines.CancellationException) {
                        fileValidationError = error.message ?: "Upload failed. Please try again."
                        currentStep = DocumentUploadStep.REVIEW_AND_UPLOAD
                    }
                }
            )
        }
    }

    // Activity Result Launchers for Camera, Photo Picker (Gallery), and PDF Document Picker
    val cameraCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { capturedBitmap: Bitmap? ->
        val spec = DocumentUploadCatalog.findByKey(selectedTypeKey)
        if (capturedBitmap != null) {
            DocumentStorageManager.fromCapturedBitmap(
                bitmap = capturedBitmap,
                defaultTitle = spec.key,
                maxSizeBytes = DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES
            ).fold(
                onSuccess = { picked ->
                    selectedFile = picked
                    fileValidationError = null
                    rotationDegrees = 0
                    isCropped = false
                    isEnhanced = false
                    currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
                },
                onFailure = { err ->
                    fileValidationError = err.message
                }
            )
        } else {
            // In streaming/headless emulator where camera hardware returns null, generate high-res capture preview
            val sample = DocumentStorageManager.createSampleDocumentFile(
                typeKey = spec.key,
                titleEn = documentNameInput.ifBlank { spec.titleEn }
            )
            selectedFile = sample
            fileValidationError = null
            rotationDegrees = 0
            isCropped = false
            isEnhanced = false
            currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { cameraCaptureLauncher.launch(null) }.onFailure {
                val spec = DocumentUploadCatalog.findByKey(selectedTypeKey)
                selectedFile = DocumentStorageManager.createSampleDocumentFile(spec.key, spec.titleEn)
                currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
            }
        } else {
            onStatusMessage("Camera permission denied. Using sample document capture preview.")
            val spec = DocumentUploadCatalog.findByKey(selectedTypeKey)
            selectedFile = DocumentStorageManager.createSampleDocumentFile(spec.key, spec.titleEn)
            currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            DocumentStorageManager.inspectPickedUri(
                context = context,
                uri = uri,
                maxSizeBytes = DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES
            ).fold(
                onSuccess = { picked ->
                    selectedFile = picked
                    fileValidationError = null
                    rotationDegrees = 0
                    isCropped = false
                    isEnhanced = false
                    currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
                },
                onFailure = { err ->
                    fileValidationError = err.message
                }
            )
        }
    }

    val pdfOrFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            DocumentStorageManager.inspectPickedUri(
                context = context,
                uri = uri,
                maxSizeBytes = DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES
            ).fold(
                onSuccess = { picked ->
                    selectedFile = picked
                    fileValidationError = null
                    rotationDegrees = 0
                    isCropped = false
                    isEnhanced = false
                    currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
                },
                onFailure = { err ->
                    fileValidationError = err.message
                }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DocBgDeepNavy, DocBgMidnight, DocBgDeepNavy)
                )
            )
            .testTag("document_upload_system_root")
    ) {
        AnimatedContent(
            targetState = currentStep,
            label = "document_upload_step_transition"
        ) { step ->
            when (step) {
                DocumentUploadStep.MY_DOCUMENTS_HOME -> {
                    Screen1MyDocumentsHome(
                        isHindi = isHindi,
                        documents = documents,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        selectedCategoryKey = selectedFilterCategory,
                        onSelectCategoryKey = { selectedFilterCategory = it },
                        attachToOrderNumber = attachToOrderNumber,
                        onOpenNotifications = onOpenNotifications,
                        onSwitchToListView = { currentStep = DocumentUploadStep.MY_DOCUMENTS_LIST },
                        onUploadNewDocumentClick = {
                            replacingDocumentId = ""
                            currentStep = DocumentUploadStep.SELECT_DOCUMENT_TYPE
                        },
                        onUploadedDocumentClick = { doc ->
                            activeDocumentId = doc.id
                            currentStep = DocumentUploadStep.DOCUMENT_DETAILS_OPTIONS
                        },
                        onUnuploadedSlotClick = { spec ->
                            selectDocumentTypeAndProceed(spec, "")
                        }
                    )
                }

                DocumentUploadStep.SELECT_DOCUMENT_TYPE -> {
                    Screen2SelectDocumentType(
                        isHindi = isHindi,
                        onBack = {
                            if (attachToOrderId.isNotBlank()) onReturnToOrderIfAttached()
                            else currentStep = DocumentUploadStep.MY_DOCUMENTS_HOME
                        },
                        onSelectType = { spec ->
                            selectDocumentTypeAndProceed(spec, replacingDocumentId)
                        }
                    )
                }

                DocumentUploadStep.CHOOSE_FILE_CAPTURE -> {
                    val spec = DocumentUploadCatalog.findByKey(selectedTypeKey)
                    Screen3ChooseFileCapture(
                        isHindi = isHindi,
                        documentTypeSpec = spec,
                        validationError = fileValidationError,
                        onBack = { currentStep = DocumentUploadStep.SELECT_DOCUMENT_TYPE },
                        onLaunchCamera = {
                            val hasCameraPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasCameraPerm) {
                                runCatching { cameraCaptureLauncher.launch(null) }.onFailure {
                                    selectedFile = DocumentStorageManager.createSampleDocumentFile(spec.key, spec.titleEn)
                                    currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
                                }
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        onLaunchGallery = {
                            runCatching {
                                galleryPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }.onFailure {
                                selectedFile = DocumentStorageManager.createSampleDocumentFile(spec.key, spec.titleEn)
                                currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
                            }
                        },
                        onLaunchPdfPicker = {
                            runCatching {
                                pdfOrFilePickerLauncher.launch(
                                    arrayOf("application/pdf", "image/jpeg", "image/png")
                                )
                            }.onFailure {
                                selectedFile = DocumentStorageManager.createSampleDocumentFile(
                                    typeKey = spec.key,
                                    titleEn = spec.titleEn,
                                    format = "PDF",
                                    sizeBytes = 410 * 1024L
                                )
                                currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
                            }
                        },
                        onUseSampleDocument = { format ->
                            selectedFile = DocumentStorageManager.createSampleDocumentFile(
                                typeKey = spec.key,
                                titleEn = documentNameInput.ifBlank { spec.titleEn },
                                format = format,
                                sizeBytes = 482 * 1024L
                            )
                            fileValidationError = null
                            rotationDegrees = 0
                            isCropped = false
                            isEnhanced = false
                            currentStep = DocumentUploadStep.PREVIEW_AND_EDIT
                        }
                    )
                }

                DocumentUploadStep.PREVIEW_AND_EDIT -> {
                    val spec = DocumentUploadCatalog.findByKey(selectedTypeKey)
                    val effectiveFile = selectedFile ?: DocumentStorageManager.createSampleDocumentFile(
                        typeKey = spec.key,
                        titleEn = documentNameInput.ifBlank { spec.titleEn }
                    )
                    Screen4PreviewAndEdit(
                        isHindi = isHindi,
                        documentTypeSpec = spec,
                        selectedFile = effectiveFile,
                        rotationDegrees = rotationDegrees,
                        isCropped = isCropped,
                        isEnhanced = isEnhanced,
                        onBack = { currentStep = DocumentUploadStep.CHOOSE_FILE_CAPTURE },
                        onRotate = {
                            rotationDegrees = (rotationDegrees + 90) % 360
                            effectiveFile.previewBitmap?.let { bmp ->
                                val rotated = DocumentStorageManager.rotateBitmap(bmp, 90f)
                                selectedFile = effectiveFile.copy(previewBitmap = rotated)
                            }
                        },
                        onToggleCrop = {
                            isCropped = !isCropped
                            effectiveFile.previewBitmap?.let { bmp ->
                                val cropped = DocumentStorageManager.cropBitmapForDocument(bmp)
                                selectedFile = effectiveFile.copy(previewBitmap = cropped)
                            }
                        },
                        onToggleEnhance = {
                            isEnhanced = !isEnhanced
                            effectiveFile.previewBitmap?.let { bmp ->
                                val enhanced = DocumentStorageManager.enhanceDocumentBitmap(bmp)
                                selectedFile = effectiveFile.copy(previewBitmap = enhanced)
                            }
                        },
                        onReplaceFile = {
                            currentStep = DocumentUploadStep.CHOOSE_FILE_CAPTURE
                        },
                        onNext = {
                            selectedFile = effectiveFile
                            currentStep = DocumentUploadStep.DOCUMENT_DETAILS_FORM
                        }
                    )
                }

                DocumentUploadStep.DOCUMENT_DETAILS_FORM -> {
                    Screen5DocumentDetailsForm(
                        isHindi = isHindi,
                        documentName = documentNameInput,
                        onDocumentNameChange = { documentNameInput = it },
                        categoryKey = documentCategoryKey,
                        categoryLabel = documentCategoryLabel,
                        onCategorySelected = { key, label ->
                            documentCategoryKey = key
                            documentCategoryLabel = label
                        },
                        expiryDate = expiryDateInput,
                        onExpiryDateChange = { expiryDateInput = it },
                        onOpenDatePicker = { showExpiryDatePickerDialog = true },
                        useForFutureOrders = useForFutureOrders,
                        onUseForFutureOrdersChange = { useForFutureOrders = it },
                        onBack = { currentStep = DocumentUploadStep.PREVIEW_AND_EDIT },
                        onNext = {
                            if (documentNameInput.isBlank()) {
                                val spec = DocumentUploadCatalog.findByKey(selectedTypeKey)
                                documentNameInput = spec.titleEn
                            }
                            currentStep = DocumentUploadStep.REVIEW_AND_UPLOAD
                        }
                    )
                }

                DocumentUploadStep.REVIEW_AND_UPLOAD -> {
                    val spec = DocumentUploadCatalog.findByKey(selectedTypeKey)
                    val effectiveFile = selectedFile ?: DocumentStorageManager.createSampleDocumentFile(
                        typeKey = spec.key,
                        titleEn = documentNameInput.ifBlank { spec.titleEn }
                    )
                    Screen6ReviewAndUpload(
                        isHindi = isHindi,
                        documentTypeSpec = spec,
                        documentName = documentNameInput.ifBlank { spec.titleEn },
                        categoryLabel = documentCategoryLabel,
                        expiryDate = expiryDateInput,
                        useForFutureOrders = useForFutureOrders,
                        selectedFile = effectiveFile,
                        errorMessage = fileValidationError,
                        onBack = { currentStep = DocumentUploadStep.DOCUMENT_DETAILS_FORM },
                        onConfirmUpload = triggerDocumentUpload
                    )
                }

                DocumentUploadStep.UPLOADING_PROGRESS -> {
                    val spec = DocumentUploadCatalog.findByKey(selectedTypeKey)
                    Screen7UploadingProgress(
                        isHindi = isHindi,
                        documentName = documentNameInput.ifBlank { spec.titleEn },
                        progressSnapshot = uploadProgress,
                        onCancelUpload = {
                            activeUploadJob?.cancel()
                            activeUploadJob = null
                            onStatusMessage("Document upload cancelled safely.")
                            currentStep = DocumentUploadStep.REVIEW_AND_UPLOAD
                        }
                    )
                }

                DocumentUploadStep.UPLOAD_SUCCESS -> {
                    val uploadedDoc = activeDocument ?: CustomerDocument(
                        id = activeDocumentId.ifBlank { "doc_uploaded" },
                        documentName = documentNameInput,
                        documentTypeKey = selectedTypeKey,
                        categoryKey = documentCategoryKey,
                        categoryLabel = documentCategoryLabel,
                        fileName = selectedFile?.fileName ?: "aadhaar.jpg",
                        fileFormat = selectedFile?.fileFormat ?: "JPG",
                        fileSizeBytes = selectedFile?.sizeBytes ?: 482 * 1024L
                    )
                    Screen8UploadSuccess(
                        isHindi = isHindi,
                        uploadedDocument = uploadedDoc,
                        attachToOrderNumber = attachToOrderNumber,
                        onViewDocument = {
                            activeDocumentId = uploadedDoc.id
                            currentStep = DocumentUploadStep.DOCUMENT_DETAILS_OPTIONS
                        },
                        onUploadAnother = {
                            replacingDocumentId = ""
                            selectedFile = null
                            currentStep = DocumentUploadStep.SELECT_DOCUMENT_TYPE
                        },
                        onBackToDocumentsOrOrder = {
                            if (attachToOrderId.isNotBlank()) onReturnToOrderIfAttached()
                            else currentStep = DocumentUploadStep.MY_DOCUMENTS_HOME
                        }
                    )
                }

                DocumentUploadStep.MY_DOCUMENTS_LIST -> {
                    Screen9MyDocumentsList(
                        isHindi = isHindi,
                        documents = documents,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        selectedCategoryKey = selectedFilterCategory,
                        onSelectCategoryKey = { selectedFilterCategory = it },
                        onSwitchToGridView = { currentStep = DocumentUploadStep.MY_DOCUMENTS_HOME },
                        onViewDocument = { doc ->
                            activeDocumentId = doc.id
                            currentStep = DocumentUploadStep.DOCUMENT_DETAILS_OPTIONS
                        },
                        onReplaceDocument = { doc ->
                            val spec = DocumentUploadCatalog.findByKey(doc.documentTypeKey)
                            selectDocumentTypeAndProceed(spec, doc.id)
                        },
                        onDeleteDocumentRequest = { doc ->
                            documentPendingDeletion = doc
                        },
                        onStartUploadForSlot = { spec ->
                            selectDocumentTypeAndProceed(spec, "")
                        },
                        onUploadNewDocumentClick = {
                            replacingDocumentId = ""
                            currentStep = DocumentUploadStep.SELECT_DOCUMENT_TYPE
                        }
                    )
                }

                DocumentUploadStep.DOCUMENT_DETAILS_OPTIONS -> {
                    val targetDoc = activeDocument
                    if (targetDoc != null) {
                        Screen10DocumentDetailsOptions(
                            isHindi = isHindi,
                            isAdmin = isAdmin,
                            document = targetDoc,
                            onBack = { currentStep = DocumentUploadStep.MY_DOCUMENTS_HOME },
                            onViewDocument = { showFullDocumentPreviewDialog = true },
                            onDownloadDocument = {
                                DocumentStorageManager.exportDocumentToDownloads(
                                    context = context,
                                    documentName = targetDoc.documentName,
                                    fileName = targetDoc.fileName,
                                    localFilePath = targetDoc.localFilePath,
                                    documentTypeKey = targetDoc.documentTypeKey
                                ).fold(
                                    onSuccess = { savedPath ->
                                        onStatusMessage("Downloaded '${targetDoc.fileName}' to device storage ($savedPath).")
                                    },
                                    onFailure = { err ->
                                        onStatusMessage("Download failed: ${err.message}")
                                    }
                                )
                            },
                            onReplaceDocument = {
                                val spec = DocumentUploadCatalog.findByKey(targetDoc.documentTypeKey)
                                selectDocumentTypeAndProceed(spec, targetDoc.id)
                            },
                            onShareDocument = {
                                DocumentStorageManager.shareDocumentSummary(
                                    context = context,
                                    documentName = targetDoc.documentName,
                                    categoryLabel = targetDoc.categoryLabel,
                                    fileName = targetDoc.fileName,
                                    formattedSize = targetDoc.formattedFileSize(),
                                    verificationLabel = targetDoc.verificationEnum.labelEn
                                )
                            },
                            onDeleteDocument = {
                                documentPendingDeletion = targetDoc
                            },
                            onAdminVerifyOrReject = { statusKey, remarks ->
                                onAdminVerifyOrReject(targetDoc.id, statusKey, remarks)
                            }
                        )
                    } else {
                        currentStep = DocumentUploadStep.MY_DOCUMENTS_HOME
                    }
                }
            }
        }
    }

    // Full-screen zoomable/detailed Document Preview Dialog (from Screen 10 "View Document")
    if (showFullDocumentPreviewDialog && activeDocument != null) {
        FullDocumentViewerDialog(
            document = activeDocument,
            onDismiss = { showFullDocumentPreviewDialog = false }
        )
    }

    // Delete Document Confirmation Dialog
    val docToDelete = documentPendingDeletion
    if (docToDelete != null) {
        AlertDialog(
            onDismissRequest = { documentPendingDeletion = null },
            containerColor = DocCardElevated,
            titleContentColor = DocTextWhite,
            textContentColor = DocTextSecondary,
            title = {
                Text(
                    text = if (isHindi) "दस्तावेज़ हटाएं?" else "Delete Document?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isHindi) {
                        "क्या आप वाकई '${docToDelete.documentName}' (${docToDelete.fileName}) को अपने दस्तावेज़ वॉल्ट से हटाना चाहते हैं?"
                    } else {
                        "Are you sure you want to permanently delete '${docToDelete.documentName}' (${docToDelete.fileName}) from My Documents?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val deletingId = docToDelete.id
                        val deletingPath = docToDelete.localFilePath
                        documentPendingDeletion = null
                        onDeleteDocument(deletingId, deletingPath) {
                            if (currentStep == DocumentUploadStep.DOCUMENT_DETAILS_OPTIONS) {
                                currentStep = DocumentUploadStep.MY_DOCUMENTS_HOME
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DocDangerRed),
                    modifier = Modifier.testTag("doc_delete_confirm_button")
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { documentPendingDeletion = null },
                    modifier = Modifier.testTag("doc_delete_cancel_button")
                ) {
                    Text("Cancel", color = DocBrightBlue)
                }
            }
        )
    }

    // Quick Expiry Date Picker Dialog (from Screen 5)
    if (showExpiryDatePickerDialog) {
        ExpiryDateQuickPickerDialog(
            currentValue = expiryDateInput,
            onSelectDate = { picked ->
                expiryDateInput = picked
                showExpiryDatePickerDialog = false
            },
            onDismiss = { showExpiryDatePickerDialog = false }
        )
    }
}

// ============================================================================
// SCREEN 1: MY DOCUMENTS HOME (GRID VIEW)
// ============================================================================

private data class DocumentSlotCardItem(
    val typeSpec: UploadDocumentTypeSpec,
    val uploadedDocument: CustomerDocument?
)

@Composable
private fun Screen1MyDocumentsHome(
    isHindi: Boolean,
    documents: List<CustomerDocument>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategoryKey: String,
    onSelectCategoryKey: (String) -> Unit,
    attachToOrderNumber: String,
    onOpenNotifications: () -> Unit,
    onSwitchToListView: () -> Unit,
    onUploadNewDocumentClick: () -> Unit,
    onUploadedDocumentClick: (CustomerDocument) -> Unit,
    onUnuploadedSlotClick: (UploadDocumentTypeSpec) -> Unit
) {
    // Combine core 4 featured slots from the reference image (Aadhaar, PAN, Marksheet, Photo)
    // with any additional uploaded documents
    val slotItems = remember(documents, searchQuery, selectedCategoryKey) {
        val coreKeys = listOf("aadhaar_card", "pan_card", "marksheet", "passport_photo")
        val builtSlots = mutableListOf<DocumentSlotCardItem>()

        for (key in coreKeys) {
            val spec = DocumentUploadCatalog.findByKey(key)
            val uploaded = documents.firstOrNull { it.documentTypeKey == key }
            builtSlots.add(DocumentSlotCardItem(spec, uploaded))
        }
        // Add any extra uploaded documents not already shown in the 4 core slots
        val shownDocIds = builtSlots.mapNotNull { it.uploadedDocument?.id }.toSet()
        for (doc in documents) {
            if (doc.id !in shownDocIds) {
                val spec = DocumentUploadCatalog.findByKey(doc.documentTypeKey)
                builtSlots.add(DocumentSlotCardItem(spec, doc))
            }
        }

        builtSlots.filter { item ->
            val title = item.uploadedDocument?.documentName ?: item.typeSpec.titleEn
            val catKey = item.uploadedDocument?.categoryKey ?: item.typeSpec.category.key
            val matchesCategory = selectedCategoryKey == DocumentFilterCategory.ALL.key ||
                catKey.equals(selectedCategoryKey, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                title.contains(searchQuery, ignoreCase = true) ||
                item.typeSpec.titleHi.contains(searchQuery, ignoreCase = true) ||
                item.typeSpec.categorySubtitle.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("doc_screen_1_home"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Header Bar matching Screen 1 reference
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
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
                                colors = listOf(DocNeonCyan, DocElectricBlue, DocNeonPurple)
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
                        color = DocTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Your Digital Service Partner",
                        color = DocTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onSwitchToListView,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DocCardSurface)
                        .border(1.dp, DocBorderSubtle, CircleShape)
                        .testTag("doc_toggle_list_view_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.List,
                        contentDescription = "Switch to List View",
                        tint = DocBrightBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DocCardSurface)
                        .border(1.dp, DocBorderSubtle, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = DocTextWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (attachToOrderNumber.isNotBlank()) {
            Surface(
                color = DocElectricBlue.copy(alpha = 0.18f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DocNeonCyan.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = DocNeonCyan
                    )
                    Text(
                        text = "Uploading or selecting document for Order $attachToOrderNumber",
                        color = DocTextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Title & Subtitle
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "मेरे दस्तावेज़ (My Documents)" else "My Documents",
                    color = DocTextWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                )
                TextButton(
                    onClick = onSwitchToListView,
                    modifier = Modifier.testTag("doc_open_list_screen_button")
                ) {
                    Text(
                        text = if (isHindi) "सूची देखें" else "List View",
                        color = DocNeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text(
                text = if (isHindi) {
                    "तेज़ सेवा के लिए अपने महत्वपूर्ण दस्तावेज़ अपलोड और प्रबंधित करें।"
                } else {
                    "Upload and manage your important documents for faster service."
                },
                color = DocTextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }

        // Neon Search Bar
        DocumentNeonSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            testTag = "doc_search_input"
        )

        // Category Filter Pills: All, Identity, Education, Address, Government
        DocumentCategoryFilterBar(
            selectedCategoryKey = selectedCategoryKey,
            onSelectCategoryKey = onSelectCategoryKey
        )

        // 2-Column Grid of Document Cards matching Screen 1
        val chunkedRows = slotItems.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (rowItems in chunkedRows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (slot in rowItems) {
                        val uploaded = slot.uploadedDocument
                        val cardTag = if (uploaded != null) {
                            "doc_grid_card_${slot.typeSpec.key}"
                        } else {
                            "doc_grid_slot_${slot.typeSpec.key}"
                        }
                        MyDocumentGridCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag(cardTag),
                            spec = slot.typeSpec,
                            uploadedDoc = uploaded,
                            onClick = {
                                if (uploaded != null) {
                                    onUploadedDocumentClick(uploaded)
                                } else {
                                    onUnuploadedSlotClick(slot.typeSpec)
                                }
                            }
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Dashed Neon "+ Upload New Document" Card matching Screen 1
        UploadNewDocumentDashedCard(
            isHindi = isHindi,
            onClick = onUploadNewDocumentClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("doc_upload_new_card")
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun MyDocumentGridCard(
    modifier: Modifier = Modifier,
    spec: UploadDocumentTypeSpec,
    uploadedDoc: CustomerDocument?,
    onClick: () -> Unit
) {
    val isUploaded = uploadedDoc != null
    val statusEnum = uploadedDoc?.verificationEnum
    val borderBrush = if (isUploaded) {
        NeonCardBorderBrush
    } else {
        Brush.linearGradient(listOf(DocBorderSubtle, DocBorderSubtle.copy(alpha = 0.5f)))
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = DocCardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, borderBrush)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DocumentMiniatureIllustration(
                typeKey = spec.key,
                size = 42.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = uploadedDoc?.documentName ?: spec.shortLabel,
                    color = DocTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (uploadedDoc != null && statusEnum != null) {
                    val statusColor = when (statusEnum) {
                        DocumentVerificationStatus.VERIFIED -> DocVerifiedGreen
                        DocumentVerificationStatus.PENDING -> DocPendingAmber
                        DocumentVerificationStatus.REJECTED -> DocDangerRed
                        DocumentVerificationStatus.NOT_UPLOADED -> DocTextSecondary
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "1 file •",
                            color = DocTextSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = statusEnum.labelEn,
                            color = statusColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Text(
                        text = "Not uploaded",
                        color = DocTextSecondary.copy(alpha = 0.75f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun UploadNewDocumentDashedCard(
    isHindi: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(DocCardSurface.copy(alpha = 0.65f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(DocNeonCyan, DocElectricBlue, DocNeonViolet)
                ),
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                ),
                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Upload New Document",
                tint = DocTextWhite,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = if (isHindi) "नया दस्तावेज़ अपलोड करें (Upload New Document)" else "Upload New Document",
                color = DocTextWhite,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

// ============================================================================
// SCREEN 2: SELECT DOCUMENT TYPE
// ============================================================================

@Composable
private fun Screen2SelectDocumentType(
    isHindi: Boolean,
    onBack: () -> Unit,
    onSelectType: (UploadDocumentTypeSpec) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("doc_screen_2_select_type"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DocumentWizardTopBar(
            title = if (isHindi) "दस्तावेज़ अपलोड करें" else "Upload Document",
            onBack = onBack
        )

        DocumentUploadStepper(activeStep = 1)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (isHindi) "दस्तावेज़ का प्रकार चुनें" else "Select Document Type",
                color = DocTextWhite,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            )
            Text(
                text = if (isHindi) {
                    "वह दस्तावेज़ श्रेणी चुनें जिसे आप अपलोड करना चाहते हैं"
                } else {
                    "Choose the document category you want to upload"
                },
                color = DocTextSecondary,
                fontSize = 13.sp
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(DocumentUploadCatalog.types, key = { it.key }) { spec ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectType(spec) }
                        .testTag("doc_type_row_${spec.key}"),
                    color = DocCardSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NeonCardBorderBrush)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DocumentMiniatureIllustration(
                            typeKey = spec.key,
                            size = 44.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isHindi) "${spec.titleEn} (${spec.titleHi})" else spec.titleEn,
                                color = DocTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = spec.categorySubtitle,
                                color = DocTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Select ${spec.titleEn}",
                            tint = DocTextSecondary
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// SCREEN 3: CHOOSE FILE / CAPTURE
// ============================================================================

@Composable
private fun Screen3ChooseFileCapture(
    isHindi: Boolean,
    documentTypeSpec: UploadDocumentTypeSpec,
    validationError: String?,
    onBack: () -> Unit,
    onLaunchCamera: () -> Unit,
    onLaunchGallery: () -> Unit,
    onLaunchPdfPicker: () -> Unit,
    onUseSampleDocument: (format: String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("doc_screen_3_choose_file"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DocumentWizardTopBar(
            title = "Upload ${documentTypeSpec.titleEn}",
            onBack = onBack
        )

        DocumentUploadStepper(activeStep = 2)

        // Large Dashed Electric-Blue Dropzone Box matching Screen 3 reference
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(DocCardSurface.copy(alpha = 0.85f))
                .clickable { onUseSampleDocument("JPG") }
                .testTag("doc_choose_file_box"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(DocNeonCyan, DocElectricBlue, DocBrightBlue)
                    ),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                    ),
                    cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudUpload,
                    contentDescription = "Choose File or Take Photo",
                    tint = DocNeonCyan,
                    modifier = Modifier.size(54.dp)
                )
                Text(
                    text = if (isHindi) "फ़ाइल चुनें या फ़ोटो लें" else "Choose File or Take Photo",
                    color = DocTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Text(
                    text = "PDF, JPG, JPEG, PNG (Max 5 MB)",
                    color = DocTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // Camera & Gallery Neon Cards side-by-side matching Screen 3
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onLaunchCamera)
                    .testTag("doc_camera_button"),
                color = DocCardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, DocNeonCyan.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Camera",
                        tint = DocNeonCyan,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isHindi) "कैमरा (Camera)" else "Camera",
                        color = DocTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onLaunchGallery)
                    .testTag("doc_gallery_button"),
                color = DocCardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, DocNeonCyan.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Gallery",
                        tint = DocNeonCyan,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isHindi) "गैलरी (Gallery)" else "Gallery",
                        color = DocTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // PDF File Picker & Quick Sample Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onLaunchPdfPicker,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("doc_pdf_picker_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DocBrightBlue.copy(alpha = 0.65f))
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = DocNeonCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Pick PDF / File",
                    color = DocTextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = { onUseSampleDocument("JPG") },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("doc_use_sample_file_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DocNeonPurple.copy(alpha = 0.65f))
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = DocNeonPurple,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Sample ${documentTypeSpec.shortLabel}",
                    color = DocTextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (!validationError.isNullOrBlank()) {
            Surface(
                color = DocDangerRed.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DocDangerRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("doc_file_validation_error")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = DocDangerRed
                    )
                    Text(
                        text = validationError,
                        color = Color(0xFFFECACA),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Tips for better image checklist matching Screen 3 reference
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isHindi) "बेहतर फ़ोटो के लिए सुझाव" else "Tips for better image",
                color = DocTextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            val tips = listOf(
                "Use clear and well-lit photo",
                "All corners should be visible",
                "No blur or glare",
                "Supported formats: PDF, JPG, PNG"
            )
            tips.forEach { tip ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = DocVerifiedGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tip,
                        color = DocTextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

// ============================================================================
// SCREEN 4: PREVIEW & EDIT
// ============================================================================

@Composable
private fun Screen4PreviewAndEdit(
    isHindi: Boolean,
    documentTypeSpec: UploadDocumentTypeSpec,
    selectedFile: SelectedDocumentFile,
    rotationDegrees: Int,
    isCropped: Boolean,
    isEnhanced: Boolean,
    onBack: () -> Unit,
    onRotate: () -> Unit,
    onToggleCrop: () -> Unit,
    onToggleEnhance: () -> Unit,
    onReplaceFile: () -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("doc_screen_4_preview_edit"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DocumentWizardTopBar(
            title = if (isHindi) "दस्तावेज़ पूर्वावलोकन (Preview Document)" else "Preview Document",
            onBack = onBack
        )

        DocumentUploadStepper(activeStep = 3, completedSteps = setOf(1, 2))

        // Large Realistic Document Card Preview with floating "Crop" pill button matching Screen 4
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF1A2744))
                .border(1.5.dp, NeonCardBorderBrush, RoundedCornerShape(18.dp))
                .testTag("doc_preview_container"),
            contentAlignment = Alignment.Center
        ) {
            RealisticDocumentCardCanvasPreview(
                spec = documentTypeSpec,
                selectedFile = selectedFile,
                rotationDegrees = rotationDegrees,
                isCropped = isCropped,
                isEnhanced = isEnhanced
            )

            // Floating top-right Crop button matching Screen 4 reference
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onToggleCrop)
                    .testTag("doc_floating_crop_button"),
                color = Color(0xFF0A1224).copy(alpha = 0.85f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, DocBorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Crop,
                        contentDescription = "Crop",
                        tint = DocTextWhite,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isCropped) "Cropped" else "Crop",
                        color = DocTextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // File metadata & edit badges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${selectedFile.fileName} • ${selectedFile.formattedSize()} • ${selectedFile.fileFormat}",
                color = DocTextSecondary,
                fontSize = 12.sp
            )
            TextButton(
                onClick = onReplaceFile,
                modifier = Modifier.testTag("doc_preview_replace_button")
            ) {
                Text(
                    text = if (isHindi) "फ़ाइल बदलें" else "Replace File",
                    color = DocNeonCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Three Circular Edit Action Buttons: Rotate, Crop, Enhance matching Screen 4 reference
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PreviewCircularToolButton(
                icon = Icons.Default.RotateRight,
                label = if (rotationDegrees > 0) "Rotate (${rotationDegrees}°)" else "Rotate",
                isActive = rotationDegrees > 0,
                onClick = onRotate,
                testTag = "doc_rotate_button"
            )
            PreviewCircularToolButton(
                icon = Icons.Default.Crop,
                label = if (isCropped) "Cropped" else "Crop",
                isActive = isCropped,
                onClick = onToggleCrop,
                testTag = "doc_crop_button"
            )
            PreviewCircularToolButton(
                icon = Icons.Default.AutoFixHigh,
                label = if (isEnhanced) "Enhanced" else "Enhance",
                isActive = isEnhanced,
                onClick = onToggleEnhance,
                testTag = "doc_enhance_button"
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Glowing "Next ->" Button matching Screen 4 reference
        NeonGradientPrimaryButton(
            text = if (isHindi) "आगे बढ़ें (Next)" else "Next",
            showForwardArrow = true,
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("doc_preview_next_button")
        )
    }
}

@Composable
private fun PreviewCircularToolButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .testTag(testTag),
            color = if (isActive) DocElectricBlue.copy(alpha = 0.3f) else DocCardSurface,
            shape = CircleShape,
            border = BorderStroke(
                width = 1.2.dp,
                color = if (isActive) DocNeonCyan else DocBorderSubtle
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) DocNeonCyan else DocTextWhite,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Text(
            text = label,
            color = if (isActive) DocNeonCyan else DocTextSecondary,
            fontSize = 12.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
        )
    }
}

// ============================================================================
// SCREEN 5: DOCUMENT DETAILS FORM
// ============================================================================

@Composable
private fun Screen5DocumentDetailsForm(
    isHindi: Boolean,
    documentName: String,
    onDocumentNameChange: (String) -> Unit,
    categoryKey: String,
    categoryLabel: String,
    onCategorySelected: (String, String) -> Unit,
    expiryDate: String,
    onExpiryDateChange: (String) -> Unit,
    onOpenDatePicker: () -> Unit,
    useForFutureOrders: Boolean,
    onUseForFutureOrdersChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    val categoryOptions = listOf(
        DocumentFilterCategory.IDENTITY.key to "Identity Proof",
        DocumentFilterCategory.EDUCATION.key to "Education Document",
        DocumentFilterCategory.ADDRESS.key to "Address Proof",
        DocumentFilterCategory.GOVERNMENT.key to "Government Document",
        DocumentFilterCategory.OTHER.key to "Other Document"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("doc_screen_5_details_form"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DocumentWizardTopBar(
            title = if (isHindi) "दस्तावेज़ विवरण (Document Details)" else "Document Details",
            onBack = onBack
        )

        DocumentUploadStepper(activeStep = 4, completedSteps = setOf(1, 2, 3))

        // Field 1: Document Name
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (isHindi) "दस्तावेज़ का नाम (Document Name)" else "Document Name",
                color = DocTextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            OutlinedTextField(
                value = documentName,
                onValueChange = onDocumentNameChange,
                singleLine = true,
                placeholder = { Text("e.g. Aadhaar Card", color = DocTextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DocCardSurface,
                    unfocusedContainerColor = DocCardSurface,
                    focusedBorderColor = DocNeonCyan,
                    unfocusedBorderColor = DocElectricBlue.copy(alpha = 0.65f),
                    focusedTextColor = DocTextWhite,
                    unfocusedTextColor = DocTextWhite
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("doc_name_input")
            )
        }

        // Field 2: Document Category Dropdown
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (isHindi) "दस्तावेज़ श्रेणी (Document Category)" else "Document Category",
                color = DocTextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { categoryDropdownExpanded = true }
                        .testTag("doc_category_selector"),
                    color = DocCardSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DocElectricBlue.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = categoryLabel,
                            color = DocTextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Select Category",
                            tint = DocTextSecondary
                        )
                    }
                }

                DropdownMenu(
                    expanded = categoryDropdownExpanded,
                    onDismissRequest = { categoryDropdownExpanded = false },
                    modifier = Modifier.background(DocCardElevated)
                ) {
                    categoryOptions.forEach { (key, label) ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = label,
                                    color = if (key == categoryKey) DocNeonCyan else DocTextWhite,
                                    fontWeight = if (key == categoryKey) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                onCategorySelected(key, label)
                                categoryDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Field 3: Expiry Date (Optional)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (isHindi) "समाप्ति तिथि (वैकल्पिक)" else "Expiry Date (Optional)",
                color = DocTextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            OutlinedTextField(
                value = expiryDate,
                onValueChange = onExpiryDateChange,
                singleLine = true,
                placeholder = { Text("Select date", color = DocTextSecondary) },
                trailingIcon = {
                    IconButton(onClick = onOpenDatePicker) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Pick Expiry Date",
                            tint = DocTextSecondary
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DocCardSurface,
                    unfocusedContainerColor = DocCardSurface,
                    focusedBorderColor = DocNeonCyan,
                    unfocusedBorderColor = DocBorderSubtle,
                    focusedTextColor = DocTextWhite,
                    unfocusedTextColor = DocTextWhite
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("doc_expiry_date_input")
            )
        }

        // Field 4: Use for future orders Toggle Switch Card matching Screen 5 reference
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DocCardSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, DocBorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isHindi) "भविष्य के ऑर्डर के लिए उपयोग करें" else "Use for future orders",
                        color = DocTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (isHindi) {
                            "सेवाओं के लिए आवश्यक होने पर इस दस्तावेज़ का उपयोग किया जा सकता है।"
                        } else {
                            "This document can be used automatically when required for services."
                        },
                        color = DocTextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
                Switch(
                    checked = useForFutureOrders,
                    onCheckedChange = onUseForFutureOrdersChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = DocBrightBlue,
                        uncheckedThumbColor = DocTextSecondary,
                        uncheckedTrackColor = DocBgDeepNavy
                    ),
                    modifier = Modifier.testTag("doc_future_orders_switch")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        NeonGradientPrimaryButton(
            text = if (isHindi) "समीक्षा करें (Next)" else "Next",
            showForwardArrow = true,
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("doc_details_next_button")
        )
    }
}

// ============================================================================
// SCREEN 6: REVIEW & UPLOAD
// ============================================================================

@Composable
private fun Screen6ReviewAndUpload(
    isHindi: Boolean,
    documentTypeSpec: UploadDocumentTypeSpec,
    documentName: String,
    categoryLabel: String,
    expiryDate: String,
    useForFutureOrders: Boolean,
    selectedFile: SelectedDocumentFile,
    errorMessage: String?,
    onBack: () -> Unit,
    onConfirmUpload: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("doc_screen_6_review_upload"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DocumentWizardTopBar(
            title = if (isHindi) "समीक्षा और अपलोड (Review & Upload)" else "Review & Upload",
            onBack = onBack
        )

        DocumentUploadStepper(activeStep = 4, completedSteps = setOf(1, 2, 3))

        // Summary Card with Document Thumbnail + File & Size matching Screen 6 reference
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DocCardSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, NeonCardBorderBrush)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(68.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1A2744))
                            .border(1.dp, DocBorderSubtle, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        DocumentMiniatureIllustration(
                            typeKey = documentTypeSpec.key,
                            size = 56.dp
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = documentName,
                            color = DocTextWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = categoryLabel,
                            color = DocTextSecondary,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "File: ${selectedFile.fileName}",
                            color = DocTextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Size: ${selectedFile.formattedSize()}",
                            color = DocTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                HorizontalDivider(color = DocBorderSubtle.copy(alpha = 0.6f))

                // Metadata Key-Value Rows matching Screen 6 reference
                ReviewSummaryRow(label = "Document Name", value = documentName)
                HorizontalDivider(color = DocBorderSubtle.copy(alpha = 0.4f))
                ReviewSummaryRow(label = "Category", value = categoryLabel)
                HorizontalDivider(color = DocBorderSubtle.copy(alpha = 0.4f))
                ReviewSummaryRow(
                    label = "Expiry Date",
                    value = expiryDate.ifBlank { "Not added" }
                )
                HorizontalDivider(color = DocBorderSubtle.copy(alpha = 0.4f))
                ReviewSummaryRow(
                    label = "Use for future orders",
                    value = if (useForFutureOrders) "Yes" else "No"
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Surface(
                color = DocDangerRed.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DocDangerRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFFECACA),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom Row: "<- Back" + Glowing "Upload Document" Button matching Screen 6 reference
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .height(52.dp)
                    .testTag("doc_review_back_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DocBorderSubtle)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = DocTextWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Back",
                    color = DocTextWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NeonPrimaryButtonBrush)
                    .clickable(onClick = onConfirmUpload)
                    .testTag("doc_confirm_upload_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isHindi) "दस्तावेज़ अपलोड करें" else "Upload Document",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = DocTextSecondary,
            fontSize = 13.sp
        )
        Text(
            text = value,
            color = DocTextWhite,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ============================================================================
// SCREEN 7: UPLOADING PROGRESS
// ============================================================================

@Composable
private fun Screen7UploadingProgress(
    isHindi: Boolean,
    documentName: String,
    progressSnapshot: UploadProgressSnapshot,
    onCancelUpload: () -> Unit
) {
    val animatedFraction by animateFloatAsState(
        targetValue = (progressSnapshot.percent / 100f).coerceIn(0.05f, 1f),
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "upload_progress_anim"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("doc_screen_7_uploading"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        DocumentWizardTopBar(
            title = if (isHindi) "दस्तावेज़ अपलोड हो रहा है" else "Uploading Document",
            onBack = onCancelUpload
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Glowing Cloud Icon
            Icon(
                imageVector = Icons.Default.CloudUpload,
                contentDescription = "Uploading",
                tint = DocNeonCyan,
                modifier = Modifier.size(72.dp)
            )

            // Neon Circular Progress Ring with Percentage matching Screen 7 reference
            Box(
                modifier = Modifier.size(150.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 12.dp.toPx()
                    drawArc(
                        color = DocCardElevated,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(DocNeonCyan, DocElectricBlue, DocNeonPurple, DocNeonCyan)
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedFraction,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${progressSnapshot.percent}%",
                    color = DocTextWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Uploading $documentName...",
                    color = DocTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isHindi) {
                        "कृपया प्रतीक्षा करें, ऐप बंद न करें।"
                    } else {
                        "Please wait, do not close the app."
                    },
                    color = DocTextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Linear Progress Bar + KB of KB & Speed readout matching Screen 7 reference
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { animatedFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = DocNeonCyan,
                    trackColor = DocCardElevated
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val transferredKb = (progressSnapshot.bytesTransferred / 1024L).coerceAtLeast(1L)
                    val totalKb = (progressSnapshot.totalBytes / 1024L).coerceAtLeast(1L)
                    Text(
                        text = "$transferredKb KB of $totalKb KB",
                        color = DocTextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${progressSnapshot.speedMbps} MB/s",
                        color = DocTextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onCancelUpload,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("doc_cancel_upload_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, DocBorderSubtle)
        ) {
            Text(
                text = if (isHindi) "अपलोड रद्द करें" else "Cancel Upload",
                color = DocTextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ============================================================================
// SCREEN 8: UPLOAD SUCCESS
// ============================================================================

@Composable
private fun Screen8UploadSuccess(
    isHindi: Boolean,
    uploadedDocument: CustomerDocument,
    attachToOrderNumber: String,
    onViewDocument: () -> Unit,
    onUploadAnother: () -> Unit,
    onBackToDocumentsOrOrder: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .testTag("doc_screen_8_upload_success"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Glowing Green Checkmark with Celebratory Confetti Particles matching Screen 8 reference
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                // Subtle outer emerald glow rings
                drawCircle(
                    color = DocVerifiedGreen.copy(alpha = 0.12f),
                    radius = 68.dp.toPx(),
                    center = center
                )
                drawCircle(
                    color = DocVerifiedGreen.copy(alpha = 0.24f),
                    radius = 50.dp.toPx(),
                    center = center
                )
                // Celebratory confetti dots
                val confettiSpecs = listOf(
                    Triple(Offset(center.x - 110f, center.y - 70f), DocNeonCyan, 5.dp.toPx()),
                    Triple(Offset(center.x + 115f, center.y - 60f), DocPendingAmber, 5.dp.toPx()),
                    Triple(Offset(center.x - 85f, center.y + 55f), DocNeonPurple, 4.dp.toPx()),
                    Triple(Offset(center.x + 95f, center.y + 50f), DocDangerRed, 4.dp.toPx()),
                    Triple(Offset(center.x - 50f, center.y - 95f), DocVerifiedGreen, 4.dp.toPx()),
                    Triple(Offset(center.x + 60f, center.y - 90f), DocBrightBlue, 5.dp.toPx())
                )
                confettiSpecs.forEach { (pos, color, radius) ->
                    drawCircle(color = color, radius = radius, center = pos)
                }
            }

            Surface(
                modifier = Modifier.size(78.dp),
                shape = CircleShape,
                color = DocVerifiedGreen.copy(alpha = 0.25f),
                border = BorderStroke(3.dp, DocVerifiedGreen)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Upload Successful",
                        tint = DocVerifiedGreen,
                        modifier = Modifier.size(42.dp)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (isHindi) "अपलोड सफल रहा!" else "Upload Successful!",
                color = DocTextWhite,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp
            )
            Text(
                text = if (isHindi) {
                    "आपका दस्तावेज़ सफलतापूर्वक अपलोड हो गया है।"
                } else {
                    "Your document has been uploaded successfully."
                },
                color = DocTextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }

        // Uploaded Document Summary Card matching Screen 8 reference
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DocCardSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, NeonCardBorderBrush)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(74.dp)
                        .height(54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1A2744)),
                    contentAlignment = Alignment.Center
                ) {
                    DocumentMiniatureIllustration(
                        typeKey = uploadedDocument.documentTypeKey,
                        size = 46.dp
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = uploadedDocument.documentName,
                        color = DocTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = uploadedDocument.categoryLabel,
                        color = DocTextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Uploaded on ${uploadedDocument.formattedUploadedDate()}",
                        color = DocTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Primary CTA: "View Document"
        NeonGradientPrimaryButton(
            text = if (isHindi) "दस्तावेज़ देखें (View Document)" else "View Document",
            showForwardArrow = false,
            onClick = onViewDocument,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("doc_success_view_button")
        )

        // Secondary CTA: "Upload Another"
        OutlinedButton(
            onClick = onUploadAnother,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("doc_success_upload_another_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, DocBrightBlue.copy(alpha = 0.6f))
        ) {
            Text(
                text = if (isHindi) "दूसरा दस्तावेज़ अपलोड करें (Upload Another)" else "Upload Another",
                color = DocTextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        TextButton(
            onClick = onBackToDocumentsOrOrder,
            modifier = Modifier.testTag("doc_success_home_button")
        ) {
            Text(
                text = if (attachToOrderNumber.isNotBlank()) {
                    "Return to Order $attachToOrderNumber"
                } else {
                    "Back to My Documents"
                },
                color = DocNeonCyan,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ============================================================================
// SCREEN 9: MY DOCUMENTS LIST VIEW
// ============================================================================

@Composable
private fun Screen9MyDocumentsList(
    isHindi: Boolean,
    documents: List<CustomerDocument>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategoryKey: String,
    onSelectCategoryKey: (String) -> Unit,
    onSwitchToGridView: () -> Unit,
    onViewDocument: (CustomerDocument) -> Unit,
    onReplaceDocument: (CustomerDocument) -> Unit,
    onDeleteDocumentRequest: (CustomerDocument) -> Unit,
    onStartUploadForSlot: (UploadDocumentTypeSpec) -> Unit,
    onUploadNewDocumentClick: () -> Unit
) {
    val listSlots = remember(documents, searchQuery, selectedCategoryKey) {
        val coreKeys = listOf("aadhaar_card", "pan_card", "marksheet", "passport_photo")
        val items = mutableListOf<DocumentSlotCardItem>()
        for (key in coreKeys) {
            val spec = DocumentUploadCatalog.findByKey(key)
            val uploaded = documents.firstOrNull { it.documentTypeKey == key }
            items.add(DocumentSlotCardItem(spec, uploaded))
        }
        val shownIds = items.mapNotNull { it.uploadedDocument?.id }.toSet()
        for (doc in documents) {
            if (doc.id !in shownIds) {
                items.add(DocumentSlotCardItem(DocumentUploadCatalog.findByKey(doc.documentTypeKey), doc))
            }
        }
        items.filter { item ->
            val title = item.uploadedDocument?.documentName ?: item.typeSpec.titleEn
            val catKey = item.uploadedDocument?.categoryKey ?: item.typeSpec.category.key
            val matchesCat = selectedCategoryKey == DocumentFilterCategory.ALL.key ||
                catKey.equals(selectedCategoryKey, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                title.contains(searchQuery, ignoreCase = true) ||
                item.typeSpec.categorySubtitle.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("doc_screen_9_list_view"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isHindi) "मेरे दस्तावेज़ (My Documents)" else "My Documents",
                color = DocTextWhite,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp
            )
            IconButton(
                onClick = onSwitchToGridView,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(DocCardSurface)
                    .border(1.dp, DocBorderSubtle, CircleShape)
                    .testTag("doc_toggle_grid_view_button")
            ) {
                Icon(
                    imageVector = Icons.Default.GridView,
                    contentDescription = "Switch to Grid View",
                    tint = DocNeonCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DocumentNeonSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            testTag = "doc_list_search_input"
        )

        DocumentCategoryFilterBar(
            selectedCategoryKey = selectedCategoryKey,
            onSelectCategoryKey = onSelectCategoryKey
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(
                items = listSlots,
                key = { it.uploadedDocument?.id ?: "slot_${it.typeSpec.key}" }
            ) { slot ->
                DocumentListRowCard(
                    spec = slot.typeSpec,
                    uploadedDoc = slot.uploadedDocument,
                    onView = {
                        if (slot.uploadedDocument != null) {
                            onViewDocument(slot.uploadedDocument)
                        } else {
                            onStartUploadForSlot(slot.typeSpec)
                        }
                    },
                    onReplace = {
                        if (slot.uploadedDocument != null) {
                            onReplaceDocument(slot.uploadedDocument)
                        } else {
                            onStartUploadForSlot(slot.typeSpec)
                        }
                    },
                    onDelete = {
                        slot.uploadedDocument?.let(onDeleteDocumentRequest)
                    }
                )
            }
        }

        NeonGradientPrimaryButton(
            text = if (isHindi) "+ नया दस्तावेज़ अपलोड करें" else "+ Upload New Document",
            showForwardArrow = false,
            onClick = onUploadNewDocumentClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("doc_list_upload_new_button")
        )
    }
}

@Composable
private fun DocumentListRowCard(
    spec: UploadDocumentTypeSpec,
    uploadedDoc: CustomerDocument?,
    onView: () -> Unit,
    onReplace: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val statusEnum = uploadedDoc?.verificationEnum

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onView)
            .testTag("doc_list_row_${spec.key}"),
        color = DocCardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (uploadedDoc != null) NeonCardBorderBrush else Brush.linearGradient(listOf(DocBorderSubtle, DocBorderSubtle)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DocumentMiniatureIllustration(
                typeKey = spec.key,
                size = 46.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = uploadedDoc?.documentName ?: spec.shortLabel,
                    color = DocTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (uploadedDoc != null && statusEnum != null) {
                    val statusColor = when (statusEnum) {
                        DocumentVerificationStatus.VERIFIED -> DocVerifiedGreen
                        DocumentVerificationStatus.PENDING -> DocPendingAmber
                        DocumentVerificationStatus.REJECTED -> DocDangerRed
                        DocumentVerificationStatus.NOT_UPLOADED -> DocTextSecondary
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "1 file •",
                            color = DocTextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = statusEnum.labelEn,
                            color = statusColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Text(
                        text = "Not uploaded",
                        color = DocTextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Status Badge Icon on Right matching Screen 9 reference
            if (uploadedDoc != null && statusEnum == DocumentVerificationStatus.VERIFIED) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(DocVerifiedGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Verified",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (statusEnum == DocumentVerificationStatus.REJECTED) DocDangerRed.copy(alpha = 0.25f)
                            else DocPendingAmber.copy(alpha = 0.25f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = statusEnum?.labelEn ?: "Not uploaded",
                        tint = if (statusEnum == DocumentVerificationStatus.REJECTED) DocDangerRed else DocPendingAmber,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("doc_list_menu_${spec.key}")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More options",
                        tint = DocTextSecondary
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(DocCardElevated)
                ) {
                    if (uploadedDoc != null) {
                        DropdownMenuItem(
                            text = { Text("View Document", color = DocTextWhite) },
                            onClick = {
                                menuExpanded = false
                                onView()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Replace Document", color = DocNeonCyan) },
                            onClick = {
                                menuExpanded = false
                                onReplace()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Document", color = DocDangerRed) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("Upload Now", color = DocNeonCyan) },
                            onClick = {
                                menuExpanded = false
                                onReplace()
                            }
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// SCREEN 10: DOCUMENT DETAILS & OPTIONS
// ============================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Screen10DocumentDetailsOptions(
    isHindi: Boolean,
    isAdmin: Boolean,
    document: CustomerDocument,
    onBack: () -> Unit,
    onViewDocument: () -> Unit,
    onDownloadDocument: () -> Unit,
    onReplaceDocument: () -> Unit,
    onShareDocument: () -> Unit,
    onDeleteDocument: () -> Unit,
    onAdminVerifyOrReject: (statusKey: String, remarks: String) -> Unit
) {
    var adminRemarksInput by remember(document.id) { mutableStateOf(document.adminRemarks) }
    val statusEnum = document.verificationEnum

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("doc_screen_10_document_options"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DocumentWizardTopBar(
            title = document.documentName,
            onBack = onBack,
            backButtonTestTag = "doc_options_back_button"
        )

        // Detailed Document Summary Card matching Screen 10 reference
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DocCardSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, NeonCardBorderBrush)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(74.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1A2744))
                        .border(1.dp, DocBorderSubtle, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    DocumentMiniatureIllustration(
                        typeKey = document.documentTypeKey,
                        size = 62.dp
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = document.documentName,
                        color = DocTextWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = document.categoryLabel,
                        color = DocTextSecondary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Uploaded on ${document.formattedUploadedDate().substringBefore(",")}",
                        color = DocTextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${document.formattedFileSize()} • ${document.fileFormat.uppercase()}",
                        color = DocTextWhite,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Verification Badge Pill matching Screen 10 reference
                    val badgeColor = when (statusEnum) {
                        DocumentVerificationStatus.VERIFIED -> DocVerifiedGreen
                        DocumentVerificationStatus.PENDING -> DocPendingAmber
                        DocumentVerificationStatus.REJECTED -> DocDangerRed
                        DocumentVerificationStatus.NOT_UPLOADED -> DocTextSecondary
                    }
                    Surface(
                        color = badgeColor.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = statusEnum.labelEn,
                                color = badgeColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (document.adminRemarks.isNotBlank()) {
            Surface(
                color = DocCardElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DocBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Admin Verification Note:",
                        color = DocNeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = document.adminRemarks,
                        color = DocTextWhite,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (document.attachedOrderNumbers.isNotEmpty()) {
            Surface(
                color = DocCardSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DocBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Attached to Orders:",
                        color = DocTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        document.attachedOrderNumbers.forEach { ordNum ->
                            Surface(
                                color = DocElectricBlue.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, DocBrightBlue.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = ordNum,
                                    color = DocNeonCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action Options List Card matching Screen 10 reference
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DocCardSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, DocBorderSubtle)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                DocumentOptionActionRow(
                    icon = Icons.Default.Visibility,
                    label = if (isHindi) "दस्तावेज़ देखें (View Document)" else "View Document",
                    tint = DocTextWhite,
                    onClick = onViewDocument,
                    testTag = "doc_action_view"
                )
                HorizontalDivider(color = DocBorderSubtle.copy(alpha = 0.5f))
                DocumentOptionActionRow(
                    icon = Icons.Default.Download,
                    label = if (isHindi) "डाउनलोड करें (Download)" else "Download",
                    tint = DocTextWhite,
                    onClick = onDownloadDocument,
                    testTag = "doc_action_download"
                )
                HorizontalDivider(color = DocBorderSubtle.copy(alpha = 0.5f))
                DocumentOptionActionRow(
                    icon = Icons.Default.FindReplace,
                    label = if (isHindi) "दस्तावेज़ बदलें (Replace Document)" else "Replace Document",
                    tint = DocTextWhite,
                    onClick = onReplaceDocument,
                    testTag = "doc_action_replace"
                )
                HorizontalDivider(color = DocBorderSubtle.copy(alpha = 0.5f))
                DocumentOptionActionRow(
                    icon = Icons.Default.Share,
                    label = if (isHindi) "शेयर करें (Share)" else "Share",
                    tint = DocTextWhite,
                    onClick = onShareDocument,
                    testTag = "doc_action_share"
                )
                HorizontalDivider(color = DocBorderSubtle.copy(alpha = 0.5f))
                DocumentOptionActionRow(
                    icon = Icons.Default.DeleteOutline,
                    label = if (isHindi) "दस्तावेज़ हटाएं (Delete Document)" else "Delete Document",
                    tint = Color(0xFFF87171),
                    onClick = onDeleteDocument,
                    testTag = "doc_action_delete"
                )
            }
        }

        // Admin Verification Controls (visible when Admin is signed in / active)
        if (isAdmin) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DocCardElevated,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DocNeonCyan.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Admin Document Verification",
                        color = DocNeonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    OutlinedTextField(
                        value = adminRemarksInput,
                        onValueChange = { adminRemarksInput = it },
                        singleLine = true,
                        placeholder = { Text("Verification note or rejection reason...", color = DocTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DocCardSurface,
                            unfocusedContainerColor = DocCardSurface,
                            focusedBorderColor = DocNeonCyan,
                            unfocusedBorderColor = DocBorderSubtle,
                            focusedTextColor = DocTextWhite,
                            unfocusedTextColor = DocTextWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("doc_admin_remarks_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onAdminVerifyOrReject(
                                    DocumentVerificationStatus.VERIFIED.key,
                                    adminRemarksInput.ifBlank { "Verified by Aditya Online Center Admin" }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DocVerifiedGreen),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("doc_admin_verify_button")
                        ) {
                            Text("Verify", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                onAdminVerifyOrReject(
                                    DocumentVerificationStatus.REJECTED.key,
                                    adminRemarksInput.ifBlank { "Please re-upload a clearer copy." }
                                )
                            },
                            border = BorderStroke(1.dp, DocDangerRed),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("doc_admin_reject_button")
                        ) {
                            Text("Reject", color = DocDangerRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentOptionActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            color = tint,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ============================================================================
// SHARED NEON COMPONENTS, STEPPER & MINIATURE DOCUMENT ILLUSTRATIONS
// ============================================================================

@Composable
private fun DocumentWizardTopBar(
    title: String,
    onBack: () -> Unit,
    backButtonTestTag: String = "doc_step_back_button"
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(DocCardSurface)
                .border(1.dp, DocBorderSubtle, CircleShape)
                .testTag(backButtonTestTag)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = DocTextWhite,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = title,
            color = DocTextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 4-Step Neon Horizontal Stepper matching Screens 2, 3, 4, 5, 6:
 * 1: Type, 2: File, 3: Details, 4: Review
 */
@Composable
fun DocumentUploadStepper(
    activeStep: Int,
    completedSteps: Set<Int> = (1 until activeStep).toSet()
) {
    val steps = listOf(
        1 to "Type",
        2 to "File",
        3 to "Details",
        4 to "Review"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, (stepNum, stepLabel) ->
                val isCompleted = stepNum in completedSteps
                val isCurrent = stepNum == activeStep

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCompleted -> Brush.linearGradient(listOf(DocNeonCyan, DocElectricBlue))
                                    isCurrent -> Brush.linearGradient(listOf(DocElectricBlue, DocNeonViolet))
                                    else -> Brush.linearGradient(listOf(DocCardSurface, DocCardSurface))
                                }
                            )
                            .border(
                                width = 1.5.dp,
                                color = when {
                                    isCompleted || isCurrent -> DocNeonCyan
                                    else -> DocBorderSubtle
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "$stepLabel Completed",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = stepNum.toString(),
                                color = if (isCurrent) Color.White else DocTextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Text(
                        text = stepLabel,
                        color = when {
                            isCurrent -> DocTextWhite
                            isCompleted -> DocNeonCyan
                            else -> DocTextSecondary
                        },
                        fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 11.sp
                    )
                }

                if (index < steps.lastIndex) {
                    val connectorActive = stepNum in completedSteps
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 18.dp, start = 4.dp, end = 4.dp)
                            .height(2.dp)
                            .background(
                                if (connectorActive) DocNeonCyan else DocBorderSubtle
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun DocumentNeonSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    testTag: String
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = DocTextSecondary
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = DocTextSecondary
                    )
                }
            }
        },
        placeholder = {
            Text(
                text = "Search document...",
                color = DocTextSecondary,
                fontSize = 14.sp
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = DocCardSurface,
            unfocusedContainerColor = DocCardSurface,
            focusedBorderColor = DocNeonCyan,
            unfocusedBorderColor = DocElectricBlue.copy(alpha = 0.55f),
            focusedTextColor = DocTextWhite,
            unfocusedTextColor = DocTextWhite
        ),
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun DocumentCategoryFilterBar(
    selectedCategoryKey: String,
    onSelectCategoryKey: (String) -> Unit
) {
    val filterCategories = listOf(
        DocumentFilterCategory.ALL,
        DocumentFilterCategory.IDENTITY,
        DocumentFilterCategory.EDUCATION,
        DocumentFilterCategory.ADDRESS,
        DocumentFilterCategory.GOVERNMENT
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 8.dp)
    ) {
        items(filterCategories, key = { it.key }) { cat ->
            val isSelected = selectedCategoryKey.equals(cat.key, ignoreCase = true)
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onSelectCategoryKey(cat.key) }
                    .testTag("doc_filter_chip_${cat.key}"),
                color = if (isSelected) DocBrightBlue else DocCardSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) DocNeonCyan else DocBorderSubtle
                )
            ) {
                Text(
                    text = cat.labelEn,
                    color = if (isSelected) Color(0xFF031024) else DocTextSecondary,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun NeonGradientPrimaryButton(
    text: String,
    showForwardArrow: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(NeonPrimaryButtonBrush)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = text,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            if (showForwardArrow) {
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

/**
 * Custom miniature document icon artwork matching the reference image cards:
 * Aadhaar Card, PAN Card, Voter ID, Passport, Marksheet, Caste/Income/Residence Certificate, Photo, Other.
 */
@Composable
fun DocumentMiniatureIllustration(
    typeKey: String,
    size: Dp = 44.dp
) {
    when (typeKey.lowercase()) {
        "aadhaar_card" -> {
            Surface(
                modifier = Modifier.size(width = size, height = size * 0.78f),
                color = Color(0xFFF8FAFC),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFEA580C).copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Color(0xFFF97316))
                    )
                    Canvas(modifier = Modifier.size(size * 0.36f)) {
                        drawArc(
                            color = Color(0xFFEF4444),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFFF97316),
                            radius = size.toPx() * 0.08f
                        )
                    }
                    Text(
                        text = "AADHAAR",
                        color = Color(0xFFB91C1C),
                        fontSize = 6.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        "pan_card" -> {
            Surface(
                modifier = Modifier.size(width = size, height = size * 0.78f),
                color = Color(0xFFE0F2FE),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFF0284C7))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Color(0xFF1D4ED8),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "PAN",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        "voter_id" -> {
            Surface(
                modifier = Modifier.size(width = size, height = size * 0.78f),
                color = Color(0xFFFEF3C7),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFD97706))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(size * 0.32f)
                            .clip(CircleShape)
                            .background(Color(0xFF92400E))
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(
                            modifier = Modifier
                                .width(size * 0.34f)
                                .height(3.dp)
                                .background(Color(0xFFF97316))
                        )
                        Box(
                            modifier = Modifier
                                .width(size * 0.34f)
                                .height(3.dp)
                                .background(Color(0xFF16A34A))
                        )
                    }
                }
            }
        }

        "passport" -> {
            Surface(
                modifier = Modifier.size(width = size * 0.8f, height = size * 0.92f),
                color = Color(0xFF1E3A8A),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, Color(0xFFFBBF24))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(size * 0.28f)
                            .clip(CircleShape)
                            .background(Color(0xFFFBBF24))
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "PASSPORT",
                        color = Color(0xFFFDE68A),
                        fontSize = 5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        "marksheet" -> {
            Surface(
                modifier = Modifier.size(width = size, height = size * 0.82f),
                color = Color(0xFFF1F5F9),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFF10B981))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Color(0xFF059669))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(3.dp)
                            .background(Color(0xFF64748B))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(3.dp)
                            .background(Color(0xFF94A3B8))
                    )
                }
            }
        }

        "passport_photo" -> {
            Surface(
                modifier = Modifier.size(width = size, height = size * 0.82f),
                color = Color(0xFFFEF9C3),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFEAB308))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(size * 0.26f)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .width(size * 0.45f)
                            .height(size * 0.2f)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(Color(0xFF2563EB))
                    )
                }
            }
        }

        else -> {
            Surface(
                modifier = Modifier.size(width = size, height = size * 0.82f),
                color = Color(0xFFF3E8FF),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFF9333EA))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Color(0xFF9333EA))
                    )
                    Box(
                        modifier = Modifier
                            .size(size * 0.28f)
                            .clip(CircleShape)
                            .background(Color(0xFFC084FC))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(3.dp)
                            .background(Color(0xFF6B21A8))
                    )
                }
            }
        }
    }
}

/**
 * Renders the realistic document preview on Screen 4 (Preview & Edit),
 * closely matching the Aadhaar card / document preview in the reference image.
 */
@Composable
private fun RealisticDocumentCardCanvasPreview(
    spec: UploadDocumentTypeSpec,
    selectedFile: SelectedDocumentFile,
    rotationDegrees: Int,
    isCropped: Boolean,
    isEnhanced: Boolean
) {
    val cardPadding = if (isCropped) 6.dp else 16.dp
    val cardBackground = if (isEnhanced) Color(0xFFFFFFFF) else Color(0xFFF8FAFC)

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(cardPadding)
            .rotate(rotationDegrees.toFloat()),
        color = cardBackground,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 6.dp
    ) {
        if (selectedFile.isPdf) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "PDF Preview",
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = selectedFile.fileName,
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "PDF Document • ${selectedFile.formattedSize()}",
                    color = Color(0xFF475569),
                    fontSize = 12.sp
                )
            }
        } else {
            // Realistic Aadhaar / Indian ID Card Preview matching Screen 4 of the reference image
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Tricolor / Govt Header Bar
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "भारत सरकार • GOVERNMENT OF INDIA",
                            color = Color(0xFF1E293B),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = spec.shortLabel.uppercase(),
                            color = Color(0xFFDC2626),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .background(Color(0xFFF97316))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .background(Color(0xFF16A34A))
                        )
                    }
                }

                // Middle Row: Portrait + Blurred Details + QR Matrix
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Portrait Box
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(66.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF475569))
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(Color(0xFF475569))
                            )
                        }
                    }

                    // Simulated ID Lines
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFF94A3B8))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.65f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFFCBD5E1))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFFCBD5E1))
                        )
                    }

                    // QR Code Matrix
                    Canvas(modifier = Modifier.size(54.dp)) {
                        val cell = size.width / 6f
                        for (r in 0 until 6) {
                            for (c in 0 until 6) {
                                if ((r + c) % 2 == 0 || (r == 0 && c == 5) || (r == 5 && c == 0)) {
                                    drawRect(
                                        color = Color(0xFF0F172A),
                                        topLeft = Offset(c * cell, r * cell),
                                        size = Size(cell * 0.85f, cell * 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Number & Footer Tagline matching Screen 4 reference
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "1234 5678 9012",
                        color = Color(0xFF0F172A),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    HorizontalDivider(color = Color(0xFFEF4444), thickness = 1.5.dp)
                    Text(
                        text = "मेरा आधार, मेरी पहचान",
                        color = Color(0xFF1E293B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FullDocumentViewerDialog(
    document: CustomerDocument,
    onDismiss: () -> Unit
) {
    val spec = DocumentUploadCatalog.findByKey(document.documentTypeKey)
    val localBitmap = remember(document.localFilePath) {
        if (document.localFilePath.isNotBlank()) {
            val f = File(document.localFilePath)
            if (f.exists()) runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull() else null
        } else null
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .testTag("doc_full_preview_dialog"),
            color = DocCardElevated,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, NeonCardBorderBrush)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = document.documentName,
                            color = DocTextWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "${document.categoryLabel} • ${document.formattedFileSize()} • ${document.fileFormat}",
                            color = DocTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Preview",
                            tint = DocTextWhite
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DocBgDeepNavy)
                        .border(1.dp, DocBorderSubtle, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (localBitmap != null) {
                        Image(
                            bitmap = localBitmap.asImageBitmap(),
                            contentDescription = document.documentName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                    } else {
                        RealisticDocumentCardCanvasPreview(
                            spec = spec,
                            selectedFile = DocumentStorageManager.createSampleDocumentFile(
                                typeKey = document.documentTypeKey,
                                titleEn = document.documentName,
                                format = document.fileFormat,
                                sizeBytes = document.fileSizeBytes
                            ),
                            rotationDegrees = 0,
                            isCropped = false,
                            isEnhanced = true
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "File: ${document.fileName}",
                        color = DocTextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Uploaded: ${document.formattedUploadedDate()}",
                        color = DocTextSecondary,
                        fontSize = 12.sp
                    )
                    if (document.expiryDate.isNotBlank()) {
                        Text(
                            text = "Expiry Date: ${document.expiryDate}",
                            color = DocTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                NeonGradientPrimaryButton(
                    text = "Close Preview",
                    showForwardArrow = false,
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doc_close_preview_dialog_button")
                )
            }
        }
    }
}

@Composable
private fun ExpiryDateQuickPickerDialog(
    currentValue: String,
    onSelectDate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val presetDates = listOf(
        "31 Dec 2027",
        "31 Mar 2028",
        "31 Dec 2030",
        "15 Aug 2032",
        "No Expiry (Lifetime)"
    )
    var customDate by remember { mutableStateOf(currentValue) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocCardElevated,
        titleContentColor = DocTextWhite,
        textContentColor = DocTextSecondary,
        title = {
            Text("Select Document Expiry Date", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = customDate,
                    onValueChange = { customDate = it },
                    singleLine = true,
                    placeholder = { Text("DD MMM YYYY (e.g. 31 Dec 2028)", color = DocTextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DocCardSurface,
                        unfocusedContainerColor = DocCardSurface,
                        focusedBorderColor = DocNeonCyan,
                        unfocusedBorderColor = DocBorderSubtle,
                        focusedTextColor = DocTextWhite,
                        unfocusedTextColor = DocTextWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Quick Select:", color = DocTextSecondary, fontSize = 12.sp)
                presetDates.forEach { preset ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectDate(preset) },
                        color = DocCardSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, DocBorderSubtle)
                    ) {
                        Text(
                            text = preset,
                            color = DocTextWhite,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSelectDate(customDate.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = DocElectricBlue)
            ) {
                Text("Apply", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = DocBrightBlue)
            }
        }
    )
}
