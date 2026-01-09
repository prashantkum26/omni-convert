package com.omniconvert.domain.repository

import com.omniconvert.data.database.entities.VaultFileEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for secure vault operations
 */
interface VaultRepository {
    
    fun getAllVaultFiles(): Flow<List<VaultFileEntity>>
    
    suspend fun getVaultFileById(id: String): VaultFileEntity?
    
    suspend fun encryptAndStoreFile(filePath: String, originalName: String): Result<String>
    
    suspend fun decryptFile(encryptedPath: String): Result<String>
    
    suspend fun deleteVaultFile(file: VaultFileEntity)
    
    suspend fun isVaultUnlocked(): Boolean
    
    suspend fun unlockVault(): Result<Boolean>
    
    suspend fun lockVault()
}