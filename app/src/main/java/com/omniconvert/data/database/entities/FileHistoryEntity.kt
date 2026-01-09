package com.omniconvert.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index

/**
 * Database entity for file history
 */
@Entity(
    tableName = "file_history",
    indices = [
        Index(value = ["file_path"], unique = true),
        Index(value = ["created_at"]),
        Index(value = ["file_type"])
    ]
)
data class FileHistoryEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "file_name")
    val fileName: String,

    @ColumnInfo(name = "file_path")
    val filePath: String,

    @ColumnInfo(name = "file_type")
    val fileType: String, // PDF, IMAGE, TEXT, etc.

    @ColumnInfo(name = "file_size")
    val fileSize: Long,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "modified_at")
    val modifiedAt: Long,

    @ColumnInfo(name = "operation_type")
    val operationType: String, // SCAN, CONVERT, MERGE, SPLIT, etc.

    @ColumnInfo(name = "source_files")
    val sourceFiles: String? = null, // JSON array of source file paths

    @ColumnInfo(name = "tags")
    val tags: String? = null, // JSON array of tags

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    @ColumnInfo(name = "is_encrypted")
    val isEncrypted: Boolean = false,

    @ColumnInfo(name = "thumbnail_path")
    val thumbnailPath: String? = null,

    @ColumnInfo(name = "ocr_text")
    val ocrText: String? = null,

    @ColumnInfo(name = "ai_summary")
    val aiSummary: String? = null
)