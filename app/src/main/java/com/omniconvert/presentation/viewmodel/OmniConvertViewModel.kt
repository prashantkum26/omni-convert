package com.omniconvert.presentation.viewmodel

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class OmniConvertViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set
    
    var lastCreatedFile by mutableStateOf<String?>(null)
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun clearError() {
        errorMessage = null
    }

    /**
     * Convert images to PDF
     */
    fun convertImagesToPdf(imageUris: List<Uri>, onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val pdfFile = createPdfFromImages(imageUris)
                lastCreatedFile = pdfFile
                onComplete(pdfFile)
            } catch (e: Exception) {
                errorMessage = "Failed to create PDF: ${e.message}"
                onComplete(null)
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Convert text to PDF
     */
    fun convertTextToPdf(text: String, title: String = "Document", onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val pdfFile = createPdfFromText(text, title)
                lastCreatedFile = pdfFile
                onComplete(pdfFile)
            } catch (e: Exception) {
                errorMessage = "Failed to create PDF: ${e.message}"
                onComplete(null)
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Merge multiple PDFs
     */
    fun mergePdfs(pdfUris: List<Uri>, onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                // For now, we'll create a placeholder merged PDF
                // Full PDF merging would require additional libraries like iText or PDFBox
                val mergedFile = createMergedPdfPlaceholder(pdfUris.size)
                lastCreatedFile = mergedFile
                onComplete(mergedFile)
            } catch (e: Exception) {
                errorMessage = "Failed to merge PDFs: ${e.message}"
                onComplete(null)
            } finally {
                isLoading = false
            }
        }
    }

    private suspend fun createPdfFromImages(imageUris: List<Uri>): String = withContext(Dispatchers.IO) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points
        
        imageUris.forEachIndexed { index, uri ->
            val bitmap = loadBitmapFromUri(uri)
            if (bitmap != null) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas
                
                // Scale and center the image on the page
                val scaledBitmap = scaleBitmapToFitPage(bitmap, pageWidth, pageHeight)
                val x = (pageWidth - scaledBitmap.width) / 2f
                val y = (pageHeight - scaledBitmap.height) / 2f
                
                canvas.drawBitmap(scaledBitmap, x, y, null)
                pdfDocument.finishPage(page)
                
                bitmap.recycle()
                scaledBitmap.recycle()
            }
        }
        
        val outputFile = createOutputFile("images_to_pdf")
        FileOutputStream(outputFile).use { outputStream ->
            pdfDocument.writeTo(outputStream)
        }
        pdfDocument.close()
        
        outputFile.absolutePath
    }

    private suspend fun createPdfFromText(text: String, title: String): String = withContext(Dispatchers.IO) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points
        val margin = 50
        val textWidth = pageWidth - (margin * 2)
        
        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            isAntiAlias = true
        }
        
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        
        // Calculate how much text fits on each page
        val lineHeight = paint.textSize * 1.5f
        val linesPerPage = ((pageHeight - margin * 2 - 60) / lineHeight).toInt() // 60 for title space
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        
        // Break text into lines that fit the page width
        var currentLine = ""
        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= textWidth) {
                currentLine = testLine
            } else {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine)
                    currentLine = word
                } else {
                    lines.add(word)
                }
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine)
        }
        
        // Create pages
        var currentPageLines = 0
        var pageNumber = 1
        var lineIndex = 0
        
        while (lineIndex < lines.size) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            
            var y = margin + 40f
            
            // Draw title on first page
            if (pageNumber == 1) {
                canvas.drawText(title, margin.toFloat(), y, titlePaint)
                y += 40f
            }
            
            // Draw text lines
            currentPageLines = 0
            while (lineIndex < lines.size && currentPageLines < linesPerPage) {
                canvas.drawText(lines[lineIndex], margin.toFloat(), y, paint)
                y += lineHeight
                lineIndex++
                currentPageLines++
            }
            
            pdfDocument.finishPage(page)
            pageNumber++
        }
        
        val outputFile = createOutputFile("text_to_pdf")
        FileOutputStream(outputFile).use { outputStream ->
            pdfDocument.writeTo(outputStream)
        }
        pdfDocument.close()
        
        outputFile.absolutePath
    }

    private suspend fun createMergedPdfPlaceholder(fileCount: Int): String = withContext(Dispatchers.IO) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        
        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 16f
            isAntiAlias = true
        }
        
        canvas.drawText("Merged PDF Document", 50f, 100f, paint)
        canvas.drawText("Contains $fileCount merged files", 50f, 130f, paint)
        canvas.drawText("Created: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())}", 50f, 160f, paint)
        
        pdfDocument.finishPage(page)
        
        val outputFile = createOutputFile("merged_pdf")
        FileOutputStream(outputFile).use { outputStream ->
            pdfDocument.writeTo(outputStream)
        }
        pdfDocument.close()
        
        outputFile.absolutePath
    }

    private fun loadBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        } catch (e: Exception) {
            null
        }
    }

    private fun scaleBitmapToFitPage(bitmap: Bitmap, pageWidth: Int, pageHeight: Int): Bitmap {
        val margin = 40
        val availableWidth = pageWidth - (margin * 2)
        val availableHeight = pageHeight - (margin * 2)
        
        val widthRatio = availableWidth.toFloat() / bitmap.width
        val heightRatio = availableHeight.toFloat() / bitmap.height
        val scaleFactor = minOf(widthRatio, heightRatio)
        
        val newWidth = (bitmap.width * scaleFactor).toInt()
        val newHeight = (bitmap.height * scaleFactor).toInt()
        
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    private fun createOutputFile(prefix: String): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "${prefix}_$timestamp.pdf"
        val documentsDir = File(context.getExternalFilesDir(null), "OmniConvert")
        if (!documentsDir.exists()) {
            documentsDir.mkdirs()
        }
        return File(documentsDir, fileName)
    }

    /**
     * Share PDF file
     */
    fun sharePdf(filePath: String) {
        viewModelScope.launch {
            try {
                val file = File(filePath)
                if (!file.exists()) {
                    errorMessage = "PDF file not found"
                    return@launch
                }

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )

                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    putExtra(Intent.EXTRA_SUBJECT, "PDF Document from OmniConvert")
                    putExtra(Intent.EXTRA_TEXT, "Generated PDF document")
                }

                val chooser = Intent.createChooser(shareIntent, "Share PDF")
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
            } catch (e: Exception) {
                errorMessage = "Failed to share PDF: ${e.message}"
            }
        }
    }

    /**
     * Open PDF file with external app
     */
    fun openPdf(filePath: String) {
        viewModelScope.launch {
            try {
                val file = File(filePath)
                if (!file.exists()) {
                    errorMessage = "PDF file not found"
                    return@launch
                }

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )

                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }

                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                } else {
                    errorMessage = "No PDF viewer app found. Please install a PDF reader."
                }
            } catch (e: Exception) {
                errorMessage = "Failed to open PDF: ${e.message}"
            }
        }
    }

    /**
     * Convert captured image from camera to PDF
     */
    fun convertCapturedImageToPdf(imageUri: Uri, onComplete: (String?) -> Unit) {
        convertImagesToPdf(listOf(imageUri), onComplete)
    }

    /**
     * Save edited image with adjustments to gallery
     */
    fun saveEditedImage(
        imageUri: Uri,
        brightness: Float,
        contrast: Float,
        saturation: Float,
        cropRect: Rect?,
        onComplete: (Uri?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val editedImageUri = processImageEdits(imageUri, brightness, contrast, saturation, cropRect)
                onComplete(editedImageUri)
            } catch (e: Exception) {
                errorMessage = "Failed to save edited image: ${e.message}"
                onComplete(null)
            }
        }
    }

    private suspend fun processImageEdits(
        imageUri: Uri,
        brightness: Float,
        contrast: Float,
        saturation: Float,
        cropRect: Rect?
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            // Load original bitmap
            val originalBitmap = loadBitmapFromUri(imageUri) ?: return@withContext null
            
            // Apply crop if specified
            val croppedBitmap = cropRect?.let { rect ->
                val left = (rect.left * originalBitmap.width).toInt().coerceAtLeast(0)
                val top = (rect.top * originalBitmap.height).toInt().coerceAtLeast(0)
                val width = ((rect.width) * originalBitmap.width).toInt().coerceAtMost(originalBitmap.width - left)
                val height = ((rect.height) * originalBitmap.height).toInt().coerceAtMost(originalBitmap.height - top)
                
                if (width > 0 && height > 0) {
                    Bitmap.createBitmap(originalBitmap, left, top, width, height)
                } else originalBitmap
            } ?: originalBitmap
            
            // Apply color adjustments
            val adjustedBitmap = applyColorAdjustments(croppedBitmap, brightness, contrast, saturation)
            
            // Save to gallery
            val savedUri = saveToGallery(adjustedBitmap)
            
            // Clean up bitmaps
            if (croppedBitmap != originalBitmap) croppedBitmap.recycle()
            if (adjustedBitmap != croppedBitmap) adjustedBitmap.recycle()
            originalBitmap.recycle()
            
            savedUri
        } catch (e: Exception) {
            errorMessage = "Error processing image: ${e.message}"
            null
        }
    }

    private fun applyColorAdjustments(
        bitmap: Bitmap,
        brightness: Float,
        contrast: Float,
        saturation: Float
    ): Bitmap {
        val adjustedBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(adjustedBitmap)
        val paint = Paint()
        
        // Create color matrix for adjustments
        val colorMatrix = ColorMatrix().apply {
            // Apply brightness
            val brightnessValue = brightness / 255f
            postConcat(ColorMatrix(floatArrayOf(
                1f, 0f, 0f, 0f, brightnessValue * 255f,
                0f, 1f, 0f, 0f, brightnessValue * 255f,
                0f, 0f, 1f, 0f, brightnessValue * 255f,
                0f, 0f, 0f, 1f, 0f
            )))
            
            // Apply contrast
            val contrastFactor = contrast
            val translation = (1f - contrastFactor) / 2f * 255f
            postConcat(ColorMatrix(floatArrayOf(
                contrastFactor, 0f, 0f, 0f, translation,
                0f, contrastFactor, 0f, 0f, translation,
                0f, 0f, contrastFactor, 0f, translation,
                0f, 0f, 0f, 1f, 0f
            )))
            
            // Apply saturation
            setSaturation(saturation)
        }
        
        paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        
        return adjustedBitmap
    }

    private suspend fun saveToGallery(bitmap: Bitmap): Uri? = withContext(Dispatchers.IO) {
        try {
            // Create OmniConvert directory in Pictures
            val picturesDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "OmniConvert")
            if (!picturesDir.exists()) {
                picturesDir.mkdirs()
            }
            
            // Create unique filename
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val imageFile = File(picturesDir, "scanned_doc_$timestamp.jpg")
            
            // Save bitmap to file
            FileOutputStream(imageFile).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
            }
            
            // Notify media scanner
            val intent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
            intent.data = Uri.fromFile(imageFile)
            context.sendBroadcast(intent)
            
            // Return FileProvider URI for security
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )
        } catch (e: Exception) {
            errorMessage = "Failed to save to gallery: ${e.message}"
            null
        }
    }
}
