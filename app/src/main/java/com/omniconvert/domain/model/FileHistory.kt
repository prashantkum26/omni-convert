package com.omniconvert.domain.model

import java.util.UUID

/**
 * Domain model for file history
 */
data class FileHistory(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val filePath: String,
    val fileType: FileType,
    val fileSize: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val modifiedAt: Long = System.currentTimeMillis(),
    val operationType: OperationType,
    val sourceFiles: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val isEncrypted: Boolean = false,
    val thumbnailPath: String? = null,
    val ocrText: String? = null,
    val aiSummary: String? = null
)

/**
 * Supported file types
 */
enum class FileType(val extension: String, val mimeType: String) {
    PDF("pdf", "application/pdf"),
    IMAGE_PNG("png", "image/png"),
    IMAGE_JPEG("jpg", "image/jpeg"),
    IMAGE_WEBP("webp", "image/webp"),
    TEXT("txt", "text/plain"),
    DOCUMENT("doc", "application/msword");

    companion object {
        fun fromExtension(extension: String): FileType {
            return values().find { it.extension.equals(extension, ignoreCase = true) } ?: PDF
        }

        fun fromMimeType(mimeType: String): FileType {
            return values().find { it.mimeType == mimeType } ?: PDF
        }
    }
}

/**
 * Types of operations performed on files
 */
enum class OperationType(val displayName: String) {
    SCAN("Document Scan"),
    CONVERT_IMAGE_TO_PDF("Image to PDF"),
    CONVERT_TEXT_TO_PDF("Text to PDF"),
    CONVERT_WEB_TO_PDF("Web to PDF"),
    MERGE_PDF("Merge PDFs"),
    SPLIT_PDF("Split PDF"),
    ADD_PASSWORD("Password Protected"),
    REMOVE_PASSWORD("Password Removed"),
    OCR_EXTRACT("Text Extracted"),
    AI_SUMMARIZE("AI Summary Generated"),
    IMPORT("File Imported"),
    EXPORT("File Exported");

    companion object {
        fun fromString(value: String): OperationType {
            return values().find { it.name == value } ?: IMPORT
        }
    }
}

/**
 * File processing status
 */
enum class ProcessingStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED,
    CANCELLED
}

/**
 * File metadata for operations
 */
data class FileMetadata(
    val name: String,
    val size: Long,
    val lastModified: Long,
    val mimeType: String,
    val isDirectory: Boolean = false
)

/**
 * Conversion options for PDF operations
 */
data class ConversionOptions(
    val quality: ImageQuality = ImageQuality.HIGH,
    val pageSize: PageSize = PageSize.A4,
    val orientation: PageOrientation = PageOrientation.PORTRAIT,
    val margins: PageMargins = PageMargins.DEFAULT,
    val passwordProtect: Boolean = false,
    val password: String? = null,
    val enableOcr: Boolean = false,
    val enableAiSummary: Boolean = false
)

/**
 * Image quality options
 */
enum class ImageQuality(val value: Int) {
    LOW(50),
    MEDIUM(75),
    HIGH(90),
    ORIGINAL(100)
}

/**
 * Page size options
 */
enum class PageSize(val width: Float, val height: Float) {
    A4(595f, 842f),
    A5(420f, 595f),
    LETTER(612f, 792f),
    LEGAL(612f, 1008f)
}

/**
 * Page orientation
 */
enum class PageOrientation {
    PORTRAIT,
    LANDSCAPE
}

/**
 * Page margins
 */
data class PageMargins(
    val top: Float,
    val bottom: Float,
    val left: Float,
    val right: Float
) {
    companion object {
        val DEFAULT = PageMargins(72f, 72f, 72f, 72f) // 1 inch margins
        val NARROW = PageMargins(36f, 36f, 36f, 36f) // 0.5 inch margins
        val WIDE = PageMargins(108f, 108f, 108f, 108f) // 1.5 inch margins
    }
}