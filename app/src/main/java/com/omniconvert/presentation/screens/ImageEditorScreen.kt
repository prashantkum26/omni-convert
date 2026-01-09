package com.omniconvert.presentation.screens

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.omniconvert.presentation.viewmodel.OmniConvertViewModel

enum class EditMode {
    CROP, BRIGHTNESS, CONTRAST, SATURATION, FILTERS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageEditorScreen(
    imageUri: Uri,
    onSaveAndContinue: (Uri) -> Unit,
    onCancel: () -> Unit,
    viewModel: OmniConvertViewModel = hiltViewModel()
) {
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var cropRect by remember { mutableStateOf(Rect.Zero) }
    var currentMode by remember { mutableStateOf(EditMode.BRIGHTNESS) }
    var isProcessing by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Document") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
                    // Reset button
                    IconButton(
                        onClick = {
                            brightness = 0f
                            contrast = 1f
                            saturation = 1f
                            cropRect = Rect.Zero
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset")
                    }
                    
                    // Save button
                    TextButton(
                        onClick = {
                            isProcessing = true
                            viewModel.saveEditedImage(
                                imageUri = imageUri,
                                brightness = brightness,
                                contrast = contrast,
                                saturation = saturation,
                                cropRect = if (currentMode == EditMode.CROP) cropRect else null
                            ) { savedUri ->
                                isProcessing = false
                                savedUri?.let { onSaveAndContinue(it) }
                            }
                        },
                        enabled = !isProcessing
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Save")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Image preview with live effects
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Document to edit",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (currentMode == EditMode.CROP) {
                                    Modifier.pointerInput(Unit) {
                                        detectDragGestures { change, _ ->
                                            // Handle crop rectangle adjustment
                                            val newRect = Rect(
                                                left = (change.position.x / size.width).coerceIn(0f, 1f),
                                                top = (change.position.y / size.height).coerceIn(0f, 1f),
                                                right = ((change.position.x + 200) / size.width).coerceIn(0f, 1f),
                                                bottom = ((change.position.y + 200) / size.height).coerceIn(0f, 1f)
                                            )
                                            cropRect = newRect
                                        }
                                    }
                                } else Modifier
                            ),
                        contentScale = ContentScale.Fit,
                        colorFilter = createLiveColorFilter(brightness, contrast, saturation)
                    )
                    
                    // Crop overlay
                    if (currentMode == EditMode.CROP) {
                        Canvas(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            drawCropOverlay(this, cropRect)
                        }
                    }
                }
            }
            
            // Mode selection chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(EditMode.entries.size) { index ->
                    val mode = EditMode.entries[index]
                    val isSelected = currentMode == mode
                    
                    FilterChip(
                        onClick = { currentMode = mode },
                        label = {
                            Text(
                                text = when (mode) {
                                    EditMode.CROP -> "✂️ Crop"
                                    EditMode.BRIGHTNESS -> "☀️ Brightness"
                                    EditMode.CONTRAST -> "🎯 Contrast"
                                    EditMode.SATURATION -> "🌈 Saturation"
                                    EditMode.FILTERS -> "🎨 Filters"
                                },
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        selected = isSelected,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
            
            // Controls panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    when (currentMode) {
                        EditMode.CROP -> CropControls(
                            cropRect = cropRect,
                            onCropRectChange = { cropRect = it }
                        )
                        
                        EditMode.BRIGHTNESS -> BrightnessControls(
                            brightness = brightness,
                            onBrightnessChange = { brightness = it }
                        )
                        
                        EditMode.CONTRAST -> ContrastControls(
                            contrast = contrast,
                            onContrastChange = { contrast = it }
                        )
                        
                        EditMode.SATURATION -> SaturationControls(
                            saturation = saturation,
                            onSaturationChange = { saturation = it }
                        )
                        
                        EditMode.FILTERS -> FilterControls(
                            onApplyFilter = { filterBrightness, filterContrast, filterSaturation ->
                                brightness = filterBrightness
                                contrast = filterContrast
                                saturation = filterSaturation
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CropControls(
    cropRect: Rect,
    onCropRectChange: (Rect) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "✂️ Crop Document",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Crop Instructions",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "• Drag on the image to set crop area\n• Use preset ratios below for quick setup",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        Text(
            text = "Quick Presets",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onCropRectChange(Rect(0.1f, 0.1f, 0.9f, 0.9f))
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("A4 Document")
            }
            
            OutlinedButton(
                onClick = {
                    onCropRectChange(Rect(0.05f, 0.2f, 0.95f, 0.8f))
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Business Card")
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onCropRectChange(Rect(0f, 0f, 1f, 1f))
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Full Image")
            }
            
            OutlinedButton(
                onClick = {
                    onCropRectChange(Rect(0.2f, 0.2f, 0.8f, 0.8f))
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Center Crop")
            }
        }
    }
}

@Composable
fun BrightnessControls(
    brightness: Float,
    onBrightnessChange: (Float) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "☀️ Brightness",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Decrease",
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        CircleShape
                    )
                    .padding(4.dp)
            )
            
            Slider(
                value = brightness,
                onValueChange = onBrightnessChange,
                valueRange = -100f..100f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                )
            )
            
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase",
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        CircleShape
                    )
                    .padding(4.dp)
            )
        }
        
        Text(
            text = "Value: ${brightness.toInt()}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ContrastControls(
    contrast: Float,
    onContrastChange: (Float) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "🎯 Contrast",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Decrease",
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        CircleShape
                    )
                    .padding(4.dp)
            )
            
            Slider(
                value = contrast,
                onValueChange = onContrastChange,
                valueRange = 0f..3f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                )
            )
            
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase",
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        CircleShape
                    )
                    .padding(4.dp)
            )
        }
        
        Text(
            text = "Value: ${(contrast * 100).toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SaturationControls(
    saturation: Float,
    onSaturationChange: (Float) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "🌈 Saturation",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Decrease",
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        MaterialTheme.colorScheme.surface,
                        CircleShape
                    )
                    .padding(4.dp)
            )
            
            Slider(
                value = saturation,
                onValueChange = onSaturationChange,
                valueRange = 0f..2f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                )
            )
            
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase",
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                        CircleShape
                    )
                    .padding(4.dp)
            )
        }
        
        Text(
            text = "Value: ${(saturation * 100).toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FilterControls(
    onApplyFilter: (Float, Float, Float) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "🎨 Document Filters",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        // Filter presets
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ElevatedButton(
                onClick = { onApplyFilter(15f, 1.3f, 0.8f) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.elevatedButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Icon(Icons.Default.Star, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("📄 Document Enhance")
            }
            
            ElevatedButton(
                onClick = { onApplyFilter(25f, 1.8f, 0.2f) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Settings, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("⚫ Black & White")
            }
            
            ElevatedButton(
                onClick = { onApplyFilter(10f, 1.5f, 1.2f) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Settings, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("✨ High Definition")
            }
            
            ElevatedButton(
                onClick = { onApplyFilter(-10f, 1.1f, 0.9f) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Settings, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("🌙 Low Light")
            }
            
            OutlinedButton(
                onClick = { onApplyFilter(0f, 1f, 1f) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("↺ Reset to Original")
            }
        }
    }
}

private fun createLiveColorFilter(
    brightness: Float,
    contrast: Float,
    saturation: Float
): ColorFilter {
    // Create a combined matrix for brightness, contrast, and saturation
    val brightnessValue = brightness / 255f
    val contrastFactor = contrast
    val translation = (1f - contrastFactor) / 2f * 255f
    
    // Create saturation matrix manually
    val satFactor = saturation
    val invSat = 1f - satFactor
    val R = 0.213f * invSat
    val G = 0.715f * invSat  
    val B = 0.072f * invSat
    
    val colorMatrix = ColorMatrix(floatArrayOf(
        // Red row
        R + satFactor, G, B, 0f, brightnessValue * 255f + translation,
        // Green row  
        R, G + satFactor, B, 0f, brightnessValue * 255f + translation,
        // Blue row
        R, G, B + satFactor, 0f, brightnessValue * 255f + translation,
        // Alpha row
        0f, 0f, 0f, 1f, 0f
    ))
    
    return ColorFilter.colorMatrix(colorMatrix)
}

private fun drawCropOverlay(drawScope: DrawScope, cropRect: Rect) {
    with(drawScope) {
        if (cropRect != Rect.Zero) {
            // Semi-transparent overlay
            drawRect(
                color = Color.Black.copy(alpha = 0.5f),
                size = size
            )
            
            // Clear crop area
            val cropLeft = cropRect.left * size.width
            val cropTop = cropRect.top * size.height
            val cropWidth = cropRect.width * size.width
            val cropHeight = cropRect.height * size.height
            
            // Crop rectangle border
            drawRect(
                color = Color.White,
                topLeft = Offset(cropLeft, cropTop),
                size = androidx.compose.ui.geometry.Size(cropWidth, cropHeight),
                style = Stroke(width = 3.dp.toPx())
            )
            
            // Corner handles
            val handleSize = 20.dp.toPx()
            val corners = listOf(
                Offset(cropLeft, cropTop),
                Offset(cropLeft + cropWidth, cropTop),
                Offset(cropLeft, cropTop + cropHeight),
                Offset(cropLeft + cropWidth, cropTop + cropHeight)
            )
            
            corners.forEach { corner ->
                drawRect(
                    color = Color.White,
                    topLeft = corner - Offset(handleSize/2, handleSize/2),
                    size = androidx.compose.ui.geometry.Size(handleSize, handleSize)
                )
                drawRect(
                    color = Color.Blue,
                    topLeft = corner - Offset(handleSize/2 - 2.dp.toPx(), handleSize/2 - 2.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(handleSize - 4.dp.toPx(), handleSize - 4.dp.toPx())
                )
            }
        }
    }
}
