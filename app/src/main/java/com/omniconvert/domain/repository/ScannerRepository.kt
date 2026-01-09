package com.omniconvert.domain.repository

import android.net.Uri

/**
 * Repository interface for document scanning operations
 */
interface ScannerRepository {
    
    suspend fun startDocumentScan(): Result<List<Uri>>
    
    suspend fun processScannedImages(images: List<Uri>): Result<String>
    
    suspend fun saveScannedDocument(filePath: String): Result<String>
}