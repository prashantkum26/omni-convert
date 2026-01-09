package com.omniconvert.data.repository

import com.omniconvert.data.database.dao.FileHistoryDao
import com.omniconvert.data.database.entities.FileHistoryEntity
import com.omniconvert.domain.model.FileHistory
import com.omniconvert.domain.repository.FileHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of FileHistoryRepository
 */
@Singleton
class FileHistoryRepositoryImpl @Inject constructor(
    private val fileHistoryDao: FileHistoryDao
) : FileHistoryRepository {

    override fun getAllFiles(): Flow<List<FileHistory>> {
        return fileHistoryDao.getAllFiles().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getFileById(id: String): FileHistory? {
        return fileHistoryDao.getFileById(id)?.toDomainModel()
    }

    override suspend fun getFileByPath(filePath: String): FileHistory? {
        return fileHistoryDao.getFileByPath(filePath)?.toDomainModel()
    }

    override fun getFilesByType(fileType: String): Flow<List<FileHistory>> {
        return fileHistoryDao.getFilesByType(fileType).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getFavoriteFiles(): Flow<List<FileHistory>> {
        return fileHistoryDao.getFavoriteFiles().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun searchFiles(query: String): Flow<List<FileHistory>> {
        return fileHistoryDao.searchFiles(query).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun insertFile(file: FileHistory) {
        fileHistoryDao.insertFile(file.toEntity())
    }

    override suspend fun updateFile(file: FileHistory) {
        fileHistoryDao.updateFile(file.toEntity())
    }

    override suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean) {
        fileHistoryDao.updateFavoriteStatus(id, isFavorite)
    }

    override suspend fun deleteFile(file: FileHistory) {
        fileHistoryDao.deleteFile(file.toEntity())
    }

    override suspend fun deleteFileById(id: String) {
        fileHistoryDao.deleteFileById(id)
    }

    override suspend fun getFilesCount(): Int {
        return fileHistoryDao.getFilesCount()
    }

    override suspend fun getTotalFileSize(): Long {
        return fileHistoryDao.getTotalFileSize()
    }
}

// Extension functions to convert between domain models and entities
private fun FileHistoryEntity.toDomainModel(): FileHistory {
    return FileHistory(
        id = id,
        fileName = fileName,
        filePath = filePath,
        fileType = com.omniconvert.domain.model.FileType.fromExtension(
            filePath.substringAfterLast(".", "pdf")
        ),
        fileSize = fileSize,
        createdAt = createdAt,
        modifiedAt = modifiedAt,
        operationType = com.omniconvert.domain.model.OperationType.fromString(operationType),
        sourceFiles = sourceFiles?.split(",") ?: emptyList(),
        tags = tags?.split(",") ?: emptyList(),
        isFavorite = isFavorite,
        isEncrypted = isEncrypted,
        thumbnailPath = thumbnailPath,
        ocrText = ocrText,
        aiSummary = aiSummary
    )
}

private fun FileHistory.toEntity(): FileHistoryEntity {
    return FileHistoryEntity(
        id = id,
        fileName = fileName,
        filePath = filePath,
        fileType = fileType.name,
        fileSize = fileSize,
        createdAt = createdAt,
        modifiedAt = modifiedAt,
        operationType = operationType.name,
        sourceFiles = sourceFiles.joinToString(","),
        tags = tags.joinToString(","),
        isFavorite = isFavorite,
        isEncrypted = isEncrypted,
        thumbnailPath = thumbnailPath,
        ocrText = ocrText,
        aiSummary = aiSummary
    )
}