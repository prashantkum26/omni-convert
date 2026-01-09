package com.omniconvert.data.database.dao

import androidx.room.*
import com.omniconvert.data.database.entities.FileHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for file history operations
 */
@Dao
interface FileHistoryDao {

    @Query("SELECT * FROM file_history ORDER BY created_at DESC")
    fun getAllFiles(): Flow<List<FileHistoryEntity>>

    @Query("SELECT * FROM file_history WHERE id = :id")
    suspend fun getFileById(id: String): FileHistoryEntity?

    @Query("SELECT * FROM file_history WHERE file_path = :filePath")
    suspend fun getFileByPath(filePath: String): FileHistoryEntity?

    @Query("SELECT * FROM file_history WHERE file_type = :fileType ORDER BY created_at DESC")
    fun getFilesByType(fileType: String): Flow<List<FileHistoryEntity>>

    @Query("SELECT * FROM file_history WHERE operation_type = :operationType ORDER BY created_at DESC")
    fun getFilesByOperation(operationType: String): Flow<List<FileHistoryEntity>>

    @Query("SELECT * FROM file_history WHERE is_favorite = 1 ORDER BY created_at DESC")
    fun getFavoriteFiles(): Flow<List<FileHistoryEntity>>

    @Query("SELECT * FROM file_history WHERE file_name LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' OR ocr_text LIKE '%' || :query || '%' ORDER BY created_at DESC")
    fun searchFiles(query: String): Flow<List<FileHistoryEntity>>

    @Query("SELECT * FROM file_history WHERE created_at BETWEEN :startDate AND :endDate ORDER BY created_at DESC")
    fun getFilesByDateRange(startDate: Long, endDate: Long): Flow<List<FileHistoryEntity>>

    @Query("SELECT DISTINCT file_type FROM file_history ORDER BY file_type")
    fun getAllFileTypes(): Flow<List<String>>

    @Query("SELECT DISTINCT operation_type FROM file_history ORDER BY operation_type")
    fun getAllOperationTypes(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM file_history")
    suspend fun getFilesCount(): Int

    @Query("SELECT SUM(file_size) FROM file_history")
    suspend fun getTotalFileSize(): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: FileHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFiles(files: List<FileHistoryEntity>)

    @Update
    suspend fun updateFile(file: FileHistoryEntity)

    @Query("UPDATE file_history SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean)

    @Query("UPDATE file_history SET tags = :tags WHERE id = :id")
    suspend fun updateTags(id: String, tags: String?)

    @Query("UPDATE file_history SET ocr_text = :ocrText WHERE id = :id")
    suspend fun updateOcrText(id: String, ocrText: String?)

    @Query("UPDATE file_history SET ai_summary = :aiSummary WHERE id = :id")
    suspend fun updateAiSummary(id: String, aiSummary: String?)

    @Query("UPDATE file_history SET modified_at = :modifiedAt WHERE id = :id")
    suspend fun updateModifiedTime(id: String, modifiedAt: Long)

    @Delete
    suspend fun deleteFile(file: FileHistoryEntity)

    @Query("DELETE FROM file_history WHERE id = :id")
    suspend fun deleteFileById(id: String)

    @Query("DELETE FROM file_history WHERE file_path = :filePath")
    suspend fun deleteFileByPath(filePath: String)

    @Query("DELETE FROM file_history WHERE created_at < :timestamp")
    suspend fun deleteOldFiles(timestamp: Long)

    @Query("DELETE FROM file_history WHERE file_type = :fileType")
    suspend fun deleteFilesByType(fileType: String)

    @Query("DELETE FROM file_history")
    suspend fun deleteAllFiles()

    // Analytics queries
    @Query("SELECT COUNT(*) FROM file_history WHERE operation_type = :operationType")
    suspend fun getCountByOperation(operationType: String): Int

    @Query("SELECT COUNT(*) FROM file_history WHERE file_type = :fileType")
    suspend fun getCountByFileType(fileType: String): Int

    @Query("SELECT COUNT(*) FROM file_history WHERE created_at >= :timestamp")
    suspend fun getRecentFilesCount(timestamp: Long): Int

    @Query("SELECT AVG(file_size) FROM file_history WHERE file_type = :fileType")
    suspend fun getAverageFileSize(fileType: String): Double
}