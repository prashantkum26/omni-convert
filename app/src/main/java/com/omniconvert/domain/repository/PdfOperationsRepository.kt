package com.omniconvert.domain.repository

import android.net.Uri

/**
 * Repository interface for PDF operations
 */
interface PdfOperationsRepository {
    
    suspend fun mergePdfs(pdfPaths: List<String>, outputPath: String): Result<String>
    
    suspend fun splitPdf(pdfPath: String, outputDir: String): Result<List<String>>
    
    suspend fun addPasswordToPdf(pdfPath: String, password: String, outputPath: String): Result<String>
    
    suspend fun removePasswordFromPdf(pdfPath: String, password: String, outputPath: String): Result<String>
    
    suspend fun convertImagesToPdf(imageUris: List<Uri>, outputPath: String): Result<String>
    
    suspend fun convertTextToPdf(text: String, outputPath: String): Result<String>
    
    suspend fun convertWebToPdf(url: String, outputPath: String): Result<String>
}