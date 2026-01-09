package com.omniconvert.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index

/**
 * Database entity for secure vault files
 */
@Entity(
    tableName = "vault_files",
    indices = [
        Index(value = ["encrypted_path"], unique = true),
        Index(value = ["created_at"]),
        Index(value = ["access_count"])
    ]
)
data class VaultFileEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "original_name")
    val originalName: String,

    @ColumnInfo(name = "encrypted_path")
    val encryptedPath: String,

    @ColumnInfo(name = "file_type")
    val fileType: String,

    @ColumnInfo(name = "original_size")
    val originalSize: Long,

    @ColumnInfo(name = "encrypted_size")
    val encryptedSize: Long,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "last_accessed")
    val lastAccessed: Long,

    @ColumnInfo(name = "access_count")
    val accessCount: Int = 0,

    @ColumnInfo(name = "encryption_algorithm")
    val encryptionAlgorithm: String,

    @ColumnInfo(name = "key_alias")
    val keyAlias: String,

    @ColumnInfo(name = "initialization_vector")
    val initializationVector: String,

    @ColumnInfo(name = "checksum")
    val checksum: String,

    @ColumnInfo(name = "tags")
    val tags: String? = null,

    @ColumnInfo(name = "thumbnail_path")
    val thumbnailPath: String? = null,

    @ColumnInfo(name = "is_locked")
    val isLocked: Boolean = true,

    @ColumnInfo(name = "auto_lock_timeout")
    val autoLockTimeout: Long = 300000L // 5 minutes default
)