package com.omniconvert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import com.omniconvert.presentation.ui.theme.OmniConvertTheme
import com.omniconvert.presentation.screens.ImageToPdfScreen
import com.omniconvert.presentation.screens.TextToPdfScreen
import com.omniconvert.presentation.screens.DocumentScannerScreen
import kotlinx.coroutines.launch

/**
 * Main Activity for OmniConvert
 * 
 * This is the single activity that hosts all Compose screens.
 * Using a single activity architecture with Compose Navigation.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge display
        enableEdgeToEdge()
        
        setContent {
            OmniConvertTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    OmniConvertApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OmniConvertApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showDocumentScanner by remember { mutableStateOf(false) }
    var showImageToPdf by remember { mutableStateOf(false) }
    var showTextToPdf by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    
    val tabs = listOf(
        TabItem("Scanner", Icons.Default.Add),
        TabItem("Converter", Icons.Default.Settings),
        TabItem("Vault", Icons.Default.Lock),
        TabItem("History", Icons.Default.List)
    )
    
    // Determine if we're on any sub-page
    val isOnSubPage = showDocumentScanner || showImageToPdf || showTextToPdf
    
    Scaffold(
        topBar = {
            // Show TopAppBar only on sub-pages (not main screens)
            if (isOnSubPage) {
                TopAppBar(
                    title = { 
                        Text(when {
                            showDocumentScanner -> "Document Scanner"
                            showImageToPdf -> "Image to PDF"
                            showTextToPdf -> "Text to PDF"
                            else -> ""
                        })
                    },
                    navigationIcon = {
                        IconButton(onClick = { 
                            when {
                                showDocumentScanner -> showDocumentScanner = false
                                showImageToPdf -> showImageToPdf = false
                                showTextToPdf -> showTextToPdf = false
                            }
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!isOnSubPage) {
                NavigationBar {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title) },
                            selected = selectedTab == index,
                            onClick = { selectedTab = index }
                        )
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                showDocumentScanner -> {
                    DocumentScannerScreen(
                        onNavigateBack = { showDocumentScanner = false }
                    )
                }
                showImageToPdf -> {
                    ImageToPdfScreen(
                        onNavigateBack = { showImageToPdf = false }
                    )
                }
                showTextToPdf -> {
                    TextToPdfScreen(
                        onNavigateBack = { showTextToPdf = false }
                    )
                }
                else -> {
                    when (selectedTab) {
                        0 -> ScannerHubScreen(
                            snackbarHostState = snackbarHostState,
                            onShowDocumentScanner = { showDocumentScanner = true }
                        )
                        1 -> ConverterScreen(
                            snackbarHostState = snackbarHostState,
                            onShowImageToPdf = { showImageToPdf = true },
                            onShowTextToPdf = { showTextToPdf = true }
                        )
                        2 -> VaultScreen(snackbarHostState)
                        3 -> HistoryScreen(snackbarHostState)
                    }
                }
            }
        }
    }
}

data class TabItem(
    val title: String,
    val icon: ImageVector
)

@Composable
fun ScannerHubScreen(
    snackbarHostState: SnackbarHostState,
    onShowDocumentScanner: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "📸 Document Scanner",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
        
        item {
            FeatureCard(
                title = "Scan Document",
                description = "Capture documents with auto-crop and filters",
                icon = Icons.Default.Add
            ) {
                onShowDocumentScanner()
            }
        }
    }
}

@Composable
fun ConverterScreen(
    snackbarHostState: SnackbarHostState,
    onShowImageToPdf: () -> Unit,
    onShowTextToPdf: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "🔄 Conversion Suite",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
        
        item {
            FeatureCard(
                title = "Image to PDF",
                description = "Convert single or multiple images to PDF",
                icon = Icons.Default.Settings
            ) {
                onShowImageToPdf()
            }
        }
        
        item {
            FeatureCard(
                title = "Text to PDF",
                description = "Create PDF from rich text content",
                icon = Icons.Default.Settings
            ) {
                onShowTextToPdf()
            }
        }
        
        item {
            FeatureCard(
                title = "Web to PDF",
                description = "Convert web pages to static PDF",
                icon = Icons.Default.Settings
            ) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        message = "🌐➡️📄 Web to PDF - Coming Soon!",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
        
        item {
            FeatureCard(
                title = "Merge PDFs",
                description = "Combine multiple PDF files into one",
                icon = Icons.Default.Add
            ) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        message = "📄+📄 PDF Merge - Coming Soon!",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
        
        item {
            FeatureCard(
                title = "Split PDF",
                description = "Extract specific pages from PDF",
                icon = Icons.Default.Clear
            ) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        message = "📄✂️ PDF Split - Coming Soon!",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }
}


@Composable
fun VaultScreen(snackbarHostState: SnackbarHostState) {
    val coroutineScope = rememberCoroutineScope()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "🔒 Secure Vault",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Secure Vault",
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = "Your files are protected with biometric security",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Button(
            onClick = {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        message = "🔐 Biometric Authentication - Coming Soon!\nFingerprint & Face unlock integration in development",
                        duration = SnackbarDuration.Long
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Unlock with Biometric")
        }
        
        TextButton(
            onClick = {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        message = "📁 Vault Contents - Coming Soon!",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        ) {
            Text("View Vault Contents")
        }
    }
}

@Composable
fun HistoryScreen(snackbarHostState: SnackbarHostState) {
    val coroutineScope = rememberCoroutineScope()
    var searchText by remember { mutableStateOf("") }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "📁 File History",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
        
        item {
            OutlinedTextField(
                value = searchText,
                onValueChange = { newValue ->
                    searchText = newValue
                    if (newValue.isNotEmpty()) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                message = "🔍 Search functionality - Coming Soon!",
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                },
                label = { Text("Search files...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "No files",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No files yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Start converting files to see them here",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Open",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OmniConvertAppPreview() {
    OmniConvertTheme {
        OmniConvertApp()
    }
}
