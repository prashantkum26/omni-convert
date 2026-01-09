package com.omniconvert.domain.repository

import com.omniconvert.domain.model.FileHistory
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for file history operations
 */
interface FileHistoryRepository {
    
    fun getAllFiles(): Flow<List<FileHistory>>
    
    suspend fun getFileById(id: String): FileHistory?
    
    suspend fun getFileByPath(filePath: String): FileHistory?
    
    fun getFilesByType(fileType: String): Flow<List<FileHistory>>
    
    fun getFavoriteFiles(): Flow<List<FileHistory>>
    
    fun searchFiles(query: String): Flow<List<FileHistory>>
    
    suspend fun insertFile(file: FileHistory)
    
    suspend fun updateFile(file: FileHistory)
    
    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean)
    
    suspend fun deleteFile(file: FileHistory)
    
    suspend fun deleteFileById(id: String)
    
    suspend fun getFilesCount(): Int
    
    suspend fun getTotalFileSize(): Long
}