package com.example.data.repository

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.data.model.CustomerDocument
import com.example.data.model.DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES
import com.example.data.model.DocumentUploadCatalog
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await

data class SelectedDocumentFile(
    val sourceUri: Uri? = null,
    val fileName: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val rawBytes: ByteArray? = null,
    val previewBitmap: Bitmap? = null,
    val isPdf: Boolean = false,
    val rotationDegrees: Int = 0,
    val isCropped: Boolean = false,
    val isEnhanced: Boolean = false
) {
    val sizeBytes: Long get() = fileSizeBytes

    val fileFormat: String
        get() = when {
            isPdf || mimeType.contains("pdf", ignoreCase = true) || fileName.endsWith(".pdf", ignoreCase = true) -> "PDF"
            mimeType.contains("png", ignoreCase = true) || fileName.endsWith(".png", ignoreCase = true) -> "PNG"
            else -> "JPG"
        }

    fun formattedSize(): String {
        val safeBytes = fileSizeBytes.coerceAtLeast(1024L)
        return if (safeBytes >= 1024L * 1024L) {
            String.format(java.util.Locale.US, "%.2f MB", safeBytes.toDouble() / (1024.0 * 1024.0))
        } else {
            "${(safeBytes / 1024L).coerceAtLeast(1L)} KB"
        }
    }
}

data class DocumentPreview(val bitmap: Bitmap, val pageCount: Int)

data class StoredDocumentResult(
    val fileName: String,
    val fileFormat: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val storagePath: String,
    val localFilePath: String
)

object DocumentStorageManager {

    /**
     * Validates a file's MIME type, extension, and size against configurable limits.
     */
    fun validateFileMetadata(
        fileName: String,
        mimeType: String,
        fileSizeBytes: Long,
        maxFileSizeBytes: Long = DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES
    ): Result<Unit> {
        val cleanName = fileName.trim()
        val ext = cleanName.substringAfterLast('.', "").lowercase()
        val cleanMime = mimeType.trim().lowercase()

        val validMime = cleanMime in DocumentUploadCatalog.supportedMimeTypes
        val validExt = ext in DocumentUploadCatalog.supportedExtensions

        if (!validMime && !validExt) {
            return Result.failure(
                IllegalArgumentException(
                    "Unsupported file format ($cleanName). Allowed formats: PDF, JPG, JPEG, and PNG."
                )
            )
        }
        if (fileSizeBytes <= 0L) {
            return Result.failure(
                IllegalArgumentException("Selected file is empty (0 bytes). Please choose a valid file.")
            )
        }
        if (fileSizeBytes > maxFileSizeBytes) {
            val maxMb = maxFileSizeBytes / (1024L * 1024L)
            val actualMb = String.format(java.util.Locale.US, "%.2f MB", fileSizeBytes.toDouble() / (1024.0 * 1024.0))
            return Result.failure(
                IllegalArgumentException(
                    "File size ($actualMb) exceeds the maximum allowed limit of $maxMb MB."
                )
            )
        }
        return Result.success(Unit)
    }

    /**
     * Inspects a picked Uri from Gallery or PDF/Document Picker, validates format & size,
     * and extracts a preview Bitmap (or renders page 1 for PDFs).
     */
    fun inspectPickedUri(
        context: Context,
        uri: Uri,
        fallbackTypeKey: String = "document",
        maxSizeBytes: Long = DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES,
        maxFileSizeBytes: Long = maxSizeBytes
    ): Result<SelectedDocumentFile> {
        return try {
            val resolver: ContentResolver = context.contentResolver
            var displayName = ""
            var sizeBytes = 0L

            resolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIdx >= 0) displayName = cursor.getString(nameIdx).orEmpty()
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) sizeBytes = cursor.getLong(sizeIdx)
                }
            }

            val rawMime = resolver.getType(uri).orEmpty().lowercase()
            val ext = displayName.substringAfterLast('.', "").lowercase()
            val resolvedMime = when {
                rawMime.isNotBlank() -> rawMime
                ext == "pdf" -> "application/pdf"
                ext == "png" -> "image/png"
                else -> "image/jpeg"
            }

            if (displayName.isBlank()) {
                val defaultExt = when {
                    resolvedMime.contains("pdf") -> "pdf"
                    resolvedMime.contains("png") -> "png"
                    else -> "jpg"
                }
                displayName = "${fallbackTypeKey}_${System.currentTimeMillis().toString().takeLast(5)}.$defaultExt"
            }

            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null && sizeBytes <= 0L) {
                sizeBytes = bytes.size.toLong()
            }
            if (sizeBytes <= 0L) {
                sizeBytes = 493568L // 482 KB fallback if content provider omits size
            }

            validateFileMetadata(
                fileName = displayName,
                mimeType = resolvedMime,
                fileSizeBytes = sizeBytes,
                maxFileSizeBytes = maxFileSizeBytes
            ).getOrThrow()

            val isPdf = resolvedMime.contains("pdf") || displayName.lowercase().endsWith(".pdf")
            val previewBitmap = if (isPdf) {
                renderPdfFirstPagePreview(context, uri, bytes)
            } else if (bytes != null && bytes.isNotEmpty()) {
                decodeSampledBitmap(bytes, maxDimension = 1280)
            } else {
                null
            }

            Result.success(
                SelectedDocumentFile(
                    sourceUri = uri,
                    fileName = sanitizeFileName(displayName),
                    mimeType = if (isPdf) "application/pdf" else if (resolvedMime.contains("png")) "image/png" else "image/jpeg",
                    fileSizeBytes = sizeBytes,
                    rawBytes = bytes,
                    previewBitmap = previewBitmap,
                    isPdf = isPdf
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Converts a captured camera Bitmap into a validated `SelectedDocumentFile`.
     */
    fun fromCapturedBitmap(
        bitmap: Bitmap,
        typeKey: String = "document",
        defaultTitle: String = typeKey,
        maxSizeBytes: Long = DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES,
        maxFileSizeBytes: Long = maxSizeBytes
    ): Result<SelectedDocumentFile> {
        return try {
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos)
            val bytes = baos.toByteArray()
            val cleanBase = defaultTitle.ifBlank { typeKey }.lowercase().replace(Regex("[^a-z0-9_]+"), "_")
            val fileName = "${cleanBase}_camera_${System.currentTimeMillis().toString().takeLast(4)}.jpg"
            val effectiveSize = bytes.size.toLong().coerceAtLeast(245760L)

            validateFileMetadata(
                fileName = fileName,
                mimeType = "image/jpeg",
                fileSizeBytes = effectiveSize,
                maxFileSizeBytes = maxFileSizeBytes
            ).getOrThrow()

            Result.success(
                SelectedDocumentFile(
                    sourceUri = null,
                    fileName = fileName,
                    mimeType = "image/jpeg",
                    fileSizeBytes = effectiveSize,
                    rawBytes = bytes,
                    previewBitmap = bitmap,
                    isPdf = false
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Creates a ready-to-preview sample document file (e.g. when testing or using quick capture in emulator).
     */
    fun createSampleDocumentFile(
        typeKey: String,
        titleEn: String = "",
        format: String = "JPG",
        sizeBytes: Long = 493568L,
        isPdf: Boolean = format.equals("PDF", ignoreCase = true)
    ): SelectedDocumentFile {
        val spec = DocumentUploadCatalog.fromTypeKey(typeKey)
        val fileName = when {
            isPdf -> "${spec.typeKey}_document.pdf"
            format.equals("PNG", ignoreCase = true) -> "${spec.typeKey}_document.png"
            else -> spec.sampleFileName
        }
        val mimeType = when {
            fileName.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
            fileName.endsWith(".png", ignoreCase = true) -> "image/png"
            else -> "image/jpeg"
        }
        return SelectedDocumentFile(
            sourceUri = null,
            fileName = fileName,
            mimeType = mimeType,
            fileSizeBytes = sizeBytes.coerceAtLeast(1024L),
            rawBytes = ByteArray(4096) { (it % 251).toByte() },
            previewBitmap = null,
            isPdf = fileName.endsWith(".pdf", ignoreCase = true)
        )
    }

    /**
     * Rotates a Bitmap by `degrees` (default 90 degrees clockwise) for Screen 4 (Preview & Edit).
     */
    fun rotateBitmap(source: Bitmap, degrees: Float = 90f): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    /**
     * Crops the outer border of a Bitmap to a clean ID card / document aspect ratio for Screen 4.
     */
    fun cropBitmapForDocument(source: Bitmap): Bitmap {
        val cropMarginX = (source.width * 0.06f).toInt().coerceAtLeast(1)
        val cropMarginY = (source.height * 0.08f).toInt().coerceAtLeast(1)
        val newWidth = (source.width - cropMarginX * 2).coerceAtLeast(32)
        val newHeight = (source.height - cropMarginY * 2).coerceAtLeast(32)
        return Bitmap.createBitmap(source, cropMarginX, cropMarginY, newWidth, newHeight)
    }

    /**
     * Enhances document readability (higher contrast & clean brightness) for Screen 4.
     */
    fun enhanceDocumentBitmap(source: Bitmap): Bitmap {
        val config = source.config ?: Bitmap.Config.ARGB_8888
        val result = Bitmap.createBitmap(source.width, source.height, config)
        val canvas = Canvas(result)
        val contrast = 1.22f
        val brightness = 12f
        val cm = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, brightness,
                0f, contrast, 0f, 0f, brightness,
                0f, 0f, contrast, 0f, brightness,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(cm)
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return result
    }

    /** Saves the selected bytes in the account's private, non-backed-up vault. */
    suspend fun storeDocumentLocally(
        context: Context,
        userId: String,
        documentId: String,
        selectedFile: SelectedDocumentFile
    ): Result<StoredDocumentResult> = withContext(Dispatchers.IO) {
        require(userId.isNotBlank() && userId != "customer_session")
        val vault = File(localVault(context.noBackupFilesDir, userId), sanitizeSegment(documentId))
        val fileName = sanitizeFileName(selectedFile.fileName)
        val target = android.util.AtomicFile(File(vault, fileName))
        try {
            val preview = selectedFile.previewBitmap
            val bytes = if (!selectedFile.isPdf && preview != null &&
                (selectedFile.rotationDegrees != 0 || selectedFile.isCropped || selectedFile.isEnhanced)) {
                val format = if (selectedFile.mimeType == "image/png") Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
                ByteArrayOutputStream().also { check(preview.compress(format, 92, it)) }.toByteArray()
            } else selectedFile.rawBytes?.takeIf { it.isNotEmpty() }
                ?: error("Choose a file before saving.")
            validateFileMetadata(fileName, selectedFile.mimeType, bytes.size.toLong()).getOrThrow()
            check(vault.isDirectory || vault.mkdirs())
            val output = target.startWrite()
            try {
                output.write(bytes)
                target.finishWrite(output)
            } catch (e: Exception) {
                target.failWrite(output)
                throw e
            }
            Result.success(StoredDocumentResult(fileName, selectedFile.fileFormat, selectedFile.mimeType,
                bytes.size.toLong(), "", target.baseFile.absolutePath))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun localVault(noBackupDir: File, userId: String): File {
        val account = java.util.UUID.nameUUIDFromBytes(userId.toByteArray())
        return File(noBackupDir, "private_customer_documents/$account")
    }

    fun saveLocalDocumentRecord(noBackupDir: File, document: CustomerDocument) {
        val folder = File(localVault(noBackupDir, document.userId), sanitizeSegment(document.id))
        check(File(document.localFilePath).canonicalFile.parentFile == folder.canonicalFile)
        val metadata = org.json.JSONObject(mapOf(
            "name" to document.documentName, "type" to document.documentTypeKey,
            "category" to document.categoryKey, "categoryLabel" to document.categoryLabel,
            "fileName" to document.fileName, "mimeType" to document.mimeType,
            "fileFormat" to document.fileFormat, "expiry" to document.expiryDate,
            "reuse" to document.saveForFutureOrders
        ))
        val target = android.util.AtomicFile(File(folder, "document.json"))
        val output = target.startWrite()
        try {
            output.write(metadata.toString().toByteArray(Charsets.UTF_8))
            target.finishWrite(output)
        } catch (e: Exception) {
            target.failWrite(output)
            throw e
        }
    }

    fun readLocalDocumentRecords(noBackupDir: File, userId: String): List<CustomerDocument> =
        localVault(noBackupDir, userId).listFiles().orEmpty().mapNotNull { folder ->
            runCatching {
                val record = File(folder, "document.json")
                val data = org.json.JSONObject(String(android.util.AtomicFile(record).readFully(), Charsets.UTF_8))
                val name = data.getString("fileName")
                val file = File(folder, name)
                if (!file.isFile || file.canonicalFile.parentFile != folder.canonicalFile) return@mapNotNull null
                CustomerDocument(
                    id = folder.name, userId = userId, documentName = data.getString("name"),
                    documentTypeKey = data.getString("type"), categoryKey = data.getString("category"),
                    categoryLabel = data.getString("categoryLabel"), fileName = name,
                    mimeType = data.getString("mimeType"), fileFormat = data.getString("fileFormat"),
                    fileSizeBytes = file.length(), localFilePath = file.absolutePath,
                    expiryDate = data.optString("expiry"), saveForFutureOrders = data.optBoolean("reuse"),
                    updatedAt = com.google.firebase.Timestamp(java.util.Date(record.lastModified()))
                )
            }.getOrNull()
        }

    fun deleteLocalDocumentRecord(noBackupDir: File, document: CustomerDocument) {
        val folder = File(localVault(noBackupDir, document.userId), sanitizeSegment(document.id))
        folder.deleteRecursively()
    }

    private fun privateStoragePath(userId: String, documentId: String, fileName: String): String =
        "private_customer_documents/$userId/$documentId/$fileName"

    suspend fun uploadPrivateDocument(document: CustomerDocument): String {
        check(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid == document.userId)
        val file = File(document.localFilePath)
        check(file.isFile && file.length() == document.fileSizeBytes)
        val path = privateStoragePath(document.userId, document.id, document.fileName)
        val reference = com.google.firebase.storage.FirebaseStorage.getInstance().reference.child(path)
        val metadata = com.google.firebase.storage.StorageMetadata.Builder()
            .setContentType(document.mimeType)
            .build()
        reference.putFile(Uri.fromFile(file), metadata).await()
        val saved = reference.metadata.await()
        check(saved.sizeBytes == document.fileSizeBytes)
        return path
    }

    suspend fun checkPrivateUpload(document: CustomerDocument) {
        check(hasPrivateUpload(document))
        val metadata = com.google.firebase.storage.FirebaseStorage.getInstance().reference
            .child(document.storagePath).metadata.await()
        check(metadata.sizeBytes == document.fileSizeBytes && metadata.sizeBytes > 0)
    }

    private fun deliveryReference(userId: String, orderId: String, deliveryId: String) =
        com.google.firebase.storage.FirebaseStorage.getInstance().reference
            .child("order_deliveries/$userId/$orderId/$deliveryId.pdf")

    suspend fun uploadOrderDelivery(context: Context, uri: Uri, userId: String, orderId: String, deliveryId: String) {
        val bytes = withContext(Dispatchers.IO) {
            val input = checkNotNull(context.contentResolver.openInputStream(uri)) { "Could not read the PDF." }
            input.use {
                val out = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                while (true) {
                    val count = it.read(buffer)
                    if (count < 0) break
                    require(out.size() + count <= DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES) { "Choose a PDF up to 5 MB." }
                    out.write(buffer, 0, count)
                }
                out.toByteArray()
            }
        }
        require(bytes.size > 5 && String(bytes, 0, 5, Charsets.US_ASCII) == "%PDF-") { "Choose a valid PDF." }
        val ref = deliveryReference(userId, orderId, deliveryId)
        try {
            ref.putBytes(bytes, com.google.firebase.storage.StorageMetadata.Builder()
                .setContentType("application/pdf").build()).await()
        } catch (e: com.google.firebase.storage.StorageException) {
            // An earlier attempt may have uploaded this immutable file before its order update failed.
            if (e.errorCode != com.google.firebase.storage.StorageException.ERROR_NOT_AUTHORIZED) throw e
        }
        val metadata = ref.metadata.await()
        val hash = java.security.MessageDigest.getInstance("MD5").digest(bytes)
        check(metadata.sizeBytes == bytes.size.toLong() &&
            (metadata.md5Hash.isNullOrEmpty() || metadata.md5Hash == android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP)))
    }

    suspend fun loadOrderDelivery(context: Context, userId: String, orderId: String, deliveryId: String): File {
        check(deliveryId.isNotBlank())
        val bytes = deliveryReference(userId, orderId, deliveryId).getBytes(DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES).await()
        check(bytes.isNotEmpty())
        return withContext(Dispatchers.IO) {
            File.createTempFile("delivery-", ".pdf", context.cacheDir).apply { writeBytes(bytes) }
        }
    }

    fun hasPrivateUpload(document: CustomerDocument): Boolean =
        document.storagePath == privateStoragePath(document.userId, document.id, document.fileName)

    suspend fun deletePrivateUpload(document: CustomerDocument) {
        if (!hasPrivateUpload(document)) return
        try {
            com.google.firebase.storage.FirebaseStorage.getInstance().reference
                .child(document.storagePath).delete().await()
        } catch (e: com.google.firebase.storage.StorageException) {
            if (e.errorCode != com.google.firebase.storage.StorageException.ERROR_OBJECT_NOT_FOUND) throw e
        }
    }

    suspend fun readPrivateDocument(document: CustomerDocument, currentUserId: String): ByteArray? =
        withContext(Dispatchers.IO) {
            val localFile = File(document.localFilePath)
            if (document.userId == currentUserId && document.localFilePath.isNotBlank() && localFile.isFile) {
                localFile.readBytes()
            } else if (hasPrivateUpload(document)) {
                com.google.firebase.storage.FirebaseStorage.getInstance().reference
                    .child(document.storagePath).getBytes(DEFAULT_MAX_DOCUMENT_FILE_SIZE_BYTES).await()
            } else null
        }

    suspend fun renderPrivateDocumentPage(
        context: Context, document: CustomerDocument, bytes: ByteArray, pageIndex: Int
    ): DocumentPreview? = withContext(Dispatchers.IO) {
        if (document.mimeType == "application/pdf") {
            renderPdfPage(context, Uri.EMPTY, bytes, pageIndex)
        } else {
            decodeSampledBitmap(bytes, 1440)?.let { DocumentPreview(it, 1) }
        }
    }

    /**
     * Deletes the private local file associated with a document when the document is deleted or replaced.
     */
    fun deletePrivateLocalFile(localFilePath: String) {
        if (localFilePath.isBlank()) return
        runCatching {
            val file = File(localFilePath)
            if (file.exists()) {
                file.delete()
            }
            file.parentFile?.let { parent ->
                if (parent.exists() && parent.listFiles().isNullOrEmpty()) {
                    parent.delete()
                }
            }
        }
    }

    /**
     * Exports a document to the app's external downloads directory and returns the exported file.
     */
    fun exportDocumentToDownloads(
        context: Context,
        document: CustomerDocument
    ): Result<File> {
        return try {
            val downloadsDir = File(context.getExternalFilesDir(null) ?: context.filesDir, "Aditya_Downloads")
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }
            val safeName = sanitizeFileName(document.fileName.ifBlank { "${document.documentTypeKey}.jpg" })
            val destFile = File(downloadsDir, safeName)

            val sourceFile = document.localFilePath.takeIf { it.isNotBlank() }?.let { File(it) }
            check(sourceFile?.isFile == true) { "The document file is unavailable on this phone." }
            sourceFile.copyTo(destFile, overwrite = true)
            Result.success(destFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportDocumentToDownloads(
        context: Context,
        documentName: String,
        fileName: String,
        localFilePath: String,
        documentTypeKey: String
    ): Result<String> {
        val tempDoc = CustomerDocument(
            documentName = documentName,
            fileName = fileName,
            localFilePath = localFilePath,
            documentTypeKey = documentTypeKey
        )
        return exportDocumentToDownloads(context, tempDoc).map { it.absolutePath }
    }

    /**
     * Launches Android's system share sheet with the document metadata and summary.
     */
    fun shareDocumentSummary(
        context: Context,
        document: CustomerDocument
    ): Result<Unit> {
        return shareDocumentSummary(
            context = context,
            documentName = document.documentName,
            categoryLabel = document.categoryLabel,
            fileName = document.fileName,
            formattedSize = document.formattedFileSize(),
            verificationLabel = document.parsedVerificationStatus.labelEn
        )
    }

    fun shareDocumentSummary(
        context: Context,
        documentName: String,
        categoryLabel: String,
        fileName: String,
        formattedSize: String,
        verificationLabel: String
    ): Result<Unit> {
        return try {
            val shareText = buildString {
                appendLine("Aditya Online Center — Document Reference")
                appendLine("Document: $documentName")
                appendLine("Category: $categoryLabel")
                appendLine("File: $fileName ($formattedSize)")
                appendLine("Verification Status: $verificationLabel")
            }
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Document: $documentName")
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(sendIntent, "Share $documentName").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun renderPdfFirstPagePreview(context: Context, uri: Uri, bytes: ByteArray?): Bitmap? =
        renderPdfPage(context, uri, bytes, pageIndex = 0)?.bitmap

    private fun renderPdfPage(
        context: Context, uri: Uri, bytes: ByteArray?, pageIndex: Int
    ): DocumentPreview? {
        return runCatching {
            val tempFile = File.createTempFile("pdf_preview_", ".pdf", context.cacheDir)
            try {
                if (bytes != null && bytes.isNotEmpty()) {
                    tempFile.writeBytes(bytes)
                } else {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(tempFile).use { output -> input.copyTo(output) }
                    }
                }
                ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        if (pageIndex in 0 until renderer.pageCount) {
                            renderer.openPage(pageIndex).use { page ->
                                val width = (page.width * 2).coerceIn(300, 1080)
                                val height = (page.height * 2).coerceIn(400, 1440)
                                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                                val canvas = Canvas(bitmap)
                                canvas.drawColor(android.graphics.Color.WHITE)
                                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                DocumentPreview(bitmap, renderer.pageCount)
                            }
                        } else null
                    }
                }
            } finally {
                tempFile.delete()
            }
        }.getOrNull()
    }

    private fun decodeSampledBitmap(bytes: ByteArray, maxDimension: Int): Bitmap? {
        return runCatching {
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOptions)
            var sampleSize = 1
            while (boundsOptions.outWidth / sampleSize > maxDimension ||
                boundsOptions.outHeight / sampleSize > maxDimension
            ) {
                sampleSize *= 2
            }
            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions)
        }.getOrNull()
    }

    private fun sanitizeFileName(raw: String): String {
        val clean = raw.trim().replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
        return clean.takeLast(120).takeUnless { it.isBlank() || it == "." || it == ".." } ?: "document.jpg"
    }

    private fun sanitizeSegment(raw: String): String {
        return raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80).ifBlank { "doc" }
    }
}
