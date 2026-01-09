package com.omniconvert.data.database.dao

import androidx.room.*
import com.omniconvert.data.database.entities.VaultFileEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for vault file operations
 */
@Dao
interface VaultFileDao {

    @Query("SELECT * FROM vault_files ORDER BY created_at DESC")
    fun getAllVaultFiles(): Flow<List<VaultFileEntity>>

    @Query("SELECT * FROM vault_files WHERE id = :id")
    suspend fun getVaultFileById(id: String): VaultFileEntity?

    @Query("SELECT * FROM vault_files WHERE encrypted_path = :encryptedPath")
    suspend fun getVaultFileByPath(encryptedPath: String): VaultFileEntity?

    @Query("SELECT * FROM vault_files WHERE file_type = :fileType ORDER BY created_at DESC")
    fun getVaultFilesByType(fileType: String): Flow<List<VaultFileEntity>>

    @Query("SELECT * FROM vault_files WHERE original_name LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY created_at DESC")
    fun searchVaultFiles(query: String): Flow<List<VaultFileEntity>>

    @Query("SELECT * FROM vault_files WHERE created_at BETWEEN :startDate AND :endDate ORDER BY created_at DESC")
    fun getVaultFilesByDateRange(startDate: Long, endDate: Long): Flow<List<VaultFileEntity>>

    @Query("SELECT * FROM vault_files WHERE is_locked = 0 ORDER BY last_accessed DESC")
    fun getUnlockedFiles(): Flow<List<VaultFileEntity>>

    @Query("SELECT * FROM vault_files WHERE is_locked = 1 ORDER BY created_at DESC")
    fun getLockedFiles(): Flow<List<VaultFileEntity>>

    @Query("SELECT * FROM vault_files ORDER BY access_count DESC LIMIT :limit")
    fun getMostAccessedFiles(limit: Int): Flow<List<VaultFileEntity>>

    @Query("SELECT * FROM vault_files ORDER BY last_accessed DESC LIMIT :limit")
    fun getRecentlyAccessedFiles(limit: Int): Flow<List<VaultFileEntity>>

    @Query("SELECT DISTINCT file_type FROM vault_files ORDER BY file_type")
    fun getAllVaultFileTypes(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM vault_files")
    suspend fun getVaultFilesCount(): Int

    @Query("SELECT COUNT(*) FROM vault_files WHERE is_locked = 0")
    suspend fun getUnlockedFilesCount(): Int

    @Query("SELECT SUM(original_size) FROM vault_files")
    suspend fun getTotalOriginalSize(): Long

    @Query("SELECT SUM(encrypted_size) FROM vault_files")
    suspend fun getTotalEncryptedSize(): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultFile(file: VaultFileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultFiles(files: List<VaultFileEntity>)

    @Update
    suspend fun updateVaultFile(file: VaultFileEntity)

    @Query("UPDATE vault_files SET is_locked = :isLocked WHERE id = :id")
    suspend fun updateLockStatus(id: String, isLocked: Boolean)

    @Query("UPDATE vault_files SET last_accessed = :lastAccessed, access_count = access_count + 1 WHERE id = :id")
    suspend fun updateAccess(id: String, lastAccessed: Long)

    @Query("UPDATE vault_files SET tags = :tags WHERE id = :id")
    suspend fun updateTags(id: String, tags: String?)

    @Query("UPDATE vault_files SET auto_lock_timeout = :timeout WHERE id = :id")
    suspend fun updateAutoLockTimeout(id: String, timeout: Long)

    @Query("UPDATE vault_files SET is_locked = 1 WHERE last_accessed < :timestamp AND is_locked = 0")
    suspend fun lockInactiveFiles(timestamp: Long)

    @Delete
    suspend fun deleteVaultFile(file: VaultFileEntity)

    @Query("DELETE FROM vault_files WHERE id = :id")
    suspend fun deleteVaultFileById(id: String)

    @Query("DELETE FROM vault_files WHERE encrypted_path = :encryptedPath")
    suspend fun deleteVaultFileByPath(encryptedPath: String)

    @Query("DELETE FROM vault_files WHERE created_at < :timestamp")
    suspend fun deleteOldVaultFiles(timestamp: Long)

    @Query("DELETE FROM vault_files WHERE file_type = :fileType")
    suspend fun deleteVaultFilesByType(fileType: String)

    @Query("DELETE FROM vault_files")
    suspend fun deleteAllVaultFiles()

    // Security and Analytics queries
    @Query("SELECT COUNT(*) FROM vault_files WHERE file_type = :fileType")
    suspend fun getCountByFileType(fileType: String): Int

    @Query("SELECT COUNT(*) FROM vault_files WHERE created_at >= :timestamp")
    suspend fun getRecentVaultFilesCount(timestamp: Long): Int

    @Query("SELECT AVG(original_size) FROM vault_files WHERE file_type = :fileType")
    suspend fun getAverageFileSize(fileType: String): Double

    @Query("SELECT AVG(access_count) FROM vault_files")
    suspend fun getAverageAccessCount(): Double

    @Query("SELECT encryption_algorithm FROM vault_files GROUP BY encryption_algorithm")
    suspend fun getEncryptionAlgorithms(): List<String>

    @Query("SELECT COUNT(*) FROM vault_files WHERE encryption_algorithm = :algorithm")
    suspend fun getCountByEncryptionAlgorithm(algorithm: String): Int

    // Maintenance queries
    @Query("SELECT * FROM vault_files WHERE checksum IS NULL OR checksum = ''")
    suspend fun getFilesWithoutChecksum(): List<VaultFileEntity>

    @Query("UPDATE vault_files SET checksum = :checksum WHERE id = :id")
    suspend fun updateChecksum(id: String, checksum: String)
}