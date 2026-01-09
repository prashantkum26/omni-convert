package com.omniconvert

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * OmniConvert Application class
 * 
 * This class serves as the entry point for the application and sets up
 * dependency injection with Hilt. It also initializes global configurations
 * and provides application-wide resources.
 */
@HiltAndroidApp
class OmniConvertApplication : Application() {

    companion object {
        private const val TAG = "OmniConvertApp"
        
        // Application-wide coroutine scope
        val applicationScope = CoroutineScope(SupervisorJob())
        
        // Application instance for global access
        lateinit var instance: OmniConvertApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        
        instance = this
        
        Log.d(TAG, "OmniConvert Application initialized")
        
        // Initialize any global configurations here
        initializeApplication()
    }

    private fun initializeApplication() {
        Log.d(TAG, "Initializing application components...")
        
        // Set up crash reporting if needed
        setupCrashReporting()
        
        // Initialize ML Kit components
        initializeMLKit()
        
        // Set up file directories
        createAppDirectories()
        
        Log.d(TAG, "Application initialization complete")
    }

    private fun setupCrashReporting() {
        // Set up crash reporting here if using Firebase Crashlytics
        // This would be added in a future version
        Log.d(TAG, "Crash reporting setup complete")
    }

    private fun initializeMLKit() {
        try {
            // ML Kit components are automatically initialized
            // when they're first used, but we can pre-warm them here if needed
            Log.d(TAG, "ML Kit initialization complete")
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing ML Kit", e)
        }
    }

    private fun createAppDirectories() {
        try {
            val documentsDir = getExternalFilesDir("Documents")
            val pdfsDir = getExternalFilesDir("Documents/PDFs")
            val imagesDir = getExternalFilesDir("Documents/Images")
            val scansDir = getExternalFilesDir("Documents/Scans")
            val vaultDir = getExternalFilesDir("Documents/Vault")
            
            // Create directories if they don't exist
            documentsDir?.mkdirs()
            pdfsDir?.mkdirs()
            imagesDir?.mkdirs()
            scansDir?.mkdirs()
            vaultDir?.mkdirs()
            
            Log.d(TAG, "App directories created successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error creating app directories", e)
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        Log.d(TAG, "Application terminated")
    }

    override fun onLowMemory() {
        super.onLowMemory()
        Log.w(TAG, "Low memory warning received")
        
        // Handle low memory situations
        // Clear caches, release non-essential resources
        System.gc()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        Log.w(TAG, "Memory trim requested with level: $level")
        
        // Handle memory trim based on level
        when (level) {
            TRIM_MEMORY_RUNNING_MODERATE,
            TRIM_MEMORY_RUNNING_LOW,
            TRIM_MEMORY_RUNNING_CRITICAL -> {
                // Release non-essential resources
                Log.d(TAG, "Trimming memory for running app")
            }
            TRIM_MEMORY_UI_HIDDEN -> {
                // Release resources when UI is hidden
                Log.d(TAG, "Trimming memory for hidden UI")
            }
            TRIM_MEMORY_BACKGROUND,
            TRIM_MEMORY_MODERATE,
            TRIM_MEMORY_COMPLETE -> {
                // Release as much as possible
                Log.d(TAG, "Trimming memory for background app")
            }
        }
    }
}