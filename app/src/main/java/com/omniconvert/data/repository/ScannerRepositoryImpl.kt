package com.omniconvert.data.repository

import android.net.Uri
import com.omniconvert.domain.repository.ScannerRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ScannerRepository
 */
@Singleton
class ScannerRepositoryImpl @Inject constructor() : ScannerRepository {

    override suspend fun startDocumentScan(): Result<List<Uri>> {
        // TODO: Implement ML Kit Document Scanner
        return Result.failure(NotImplementedError("Scanner not implemented yet"))
    }

    override suspend fun processScannedImages(images: List<Uri>): Result<String> {
        // TODO: Implement image processing
        return Result.failure(NotImplementedError("Image processing not implemented yet"))
    }

    override suspend fun saveScannedDocument(filePath: String): Result<String> {
        // TODO: Implement document saving
        return Result.failure(NotImplementedError("Document saving not implemented yet"))
    }
}