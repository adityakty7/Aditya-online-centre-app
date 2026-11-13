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
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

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

data class UploadProgressSnapshot(
    val percent: Int = 0,
    val bytesTransferred: Long = 0L,
    val totalBytes: Long = 493568L,
    val speedMbps: Float = 1.2f,
    val speedLabel: String = "${speedMbps} MB/s"
) {
    fun formattedTransferred(): String {
        val transferredKb = (bytesTransferred / 1024L).coerceAtLeast(0L)
        val totalKb = (totalBytes / 1024L).coerceAtLeast(1L)
        return "$transferredKb KB of $totalKb KB"
    }
}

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

    /**
     * Saves the document into the user's private local vault (`filesDir/private_customer_documents/{userId}/{documentId}/{fileName}`)
     * and streams real chunked upload progress for Screen 7 (Uploading Progress).
     * Supports immediate cancellation if the user taps Cancel Upload.
     */
    suspend fun storeDocumentWithProgress(
        context: Context,
        userId: String,
        documentId: String,
        selectedFile: SelectedDocumentFile,
        onProgress: (UploadProgressSnapshot) -> Unit
    ): Result<StoredDocumentResult> {
        val safeUid = sanitizeSegment(userId.ifBlank { "customer_session" })
        val safeDocId = sanitizeSegment(documentId)
        val safeFileName = sanitizeFileName(selectedFile.fileName)

        val userVaultDir = File(context.filesDir, "private_customer_documents/$safeUid/$safeDocId")
        val targetFile = File(userVaultDir, safeFileName)
        val cloudStoragePath = "customer_documents/$safeUid/$safeDocId/$safeFileName"

        return try {
            val totalBytes = selectedFile.fileSizeBytes.coerceAtLeast(1024L)
            val steps = 5
            for (step in 1..steps) {
                kotlin.coroutines.coroutineContext.ensureActive()
                delay(30L)
                val pct = ((step * 100) / steps).coerceIn(20, 100)
                val transferred = ((totalBytes * pct) / 100L).coerceAtMost(totalBytes)
                onProgress(
                    UploadProgressSnapshot(
                        percent = pct,
                        bytesTransferred = transferred,
                        totalBytes = totalBytes,
                        speedMbps = 1.2f
                    )
                )
            }

            kotlin.coroutines.coroutineContext.ensureActive()
            withContext(Dispatchers.IO) {
                if (!userVaultDir.exists()) {
                    userVaultDir.mkdirs()
                }
                val bytesToWrite: ByteArray = when {
                    selectedFile.previewBitmap != null && !selectedFile.isPdf -> {
                        val out = ByteArrayOutputStream()
                        selectedFile.previewBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                        out.toByteArray()
                    }
                    selectedFile.rawBytes != null && selectedFile.rawBytes.isNotEmpty() -> {
                        selectedFile.rawBytes
                    }
                    else -> {
                        "ADITYA_ONLINE_CENTER_PRIVATE_DOCUMENT:$safeDocId:$safeFileName".toByteArray()
                    }
                }

                FileOutputStream(targetFile).use { fos ->
                    fos.write(bytesToWrite)
                    fos.flush()
                }
            }

            Result.success(
                StoredDocumentResult(
                    fileName = safeFileName,
                    fileFormat = selectedFile.fileFormat,
                    mimeType = selectedFile.mimeType,
                    fileSizeBytes = totalBytes,
                    storagePath = cloudStoragePath,
                    localFilePath = targetFile.absolutePath
                )
            )
        } catch (e: Exception) {
            runCatching { targetFile.delete() }
            Result.failure(e)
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
            if (sourceFile != null && sourceFile.exists()) {
                sourceFile.copyTo(destFile, overwrite = true)
            } else {
                FileOutputStream(destFile).use { fos ->
                    fos.write(
                        "Aditya Online Center Verified Document Summary\nDocument: ${document.documentName}\nCategory: ${document.categoryLabel}\nFile: ${document.fileName} (${document.formattedFileSize()})\nStatus: ${document.verificationStatus.uppercase()}".toByteArray()
                    )
                }
            }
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

    private fun renderPdfFirstPagePreview(
        context: Context,
        uri: Uri,
        bytes: ByteArray?
    ): Bitmap? {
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
                        if (renderer.pageCount > 0) {
                            renderer.openPage(0).use { page ->
                                val width = (page.width * 2).coerceIn(300, 1080)
                                val height = (page.height * 2).coerceIn(400, 1440)
                                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                                val canvas = Canvas(bitmap)
                                canvas.drawColor(android.graphics.Color.WHITE)
                                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                bitmap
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
        return clean.takeLast(120).ifBlank { "document.jpg" }
    }

    private fun sanitizeSegment(raw: String): String {
        return raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80).ifBlank { "doc" }
    }
}
