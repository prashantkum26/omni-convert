# OmniConvert - Daily Life Utility App

## Project Overview
A comprehensive document management and conversion app built with Kotlin and Jetpack Compose, featuring AI-powered OCR, document scanning, PDF operations, and secure file management.

## Technical Stack (2026)
- **Language**: Kotlin 1.9.x
- **UI Framework**: Jetpack Compose with Material 3 (version 1.2.x)
- **Architecture**: Clean Architecture + MVVM pattern
- **Database**: Room 2.6.x for file history and metadata
- **AI Integration**: 
  - ML Kit Document Scanner API (free on-device)
  - Gemini Nano (on-device summarization)
- **PDF Processing**: Android PdfDocument + iText7
- **Navigation**: Compose Navigation 2.7.x
- **Dependency Injection**: Hilt 2.48.x
- **Security**: Biometric authentication + Android Keystore

## Project Structure
```
OmniConvert/
├── app/
│   ├── src/main/
│   │   ├── java/com/omniconvert/
│   │   │   ├── data/
│   │   │   │   ├── database/
│   │   │   │   │   ├── entities/ (Room entities)
│   │   │   │   │   ├── dao/ (Data Access Objects)
│   │   │   │   │   └── AppDatabase.kt
│   │   │   │   ├── repository/ (Repository implementations)
│   │   │   │   └── remote/ (API services)
│   │   │   ├── domain/
│   │   │   │   ├── model/ (Domain models)
│   │   │   │   ├── repository/ (Repository interfaces)
│   │   │   │   └── usecase/ (Business logic)
│   │   │   ├── presentation/
│   │   │   │   ├── ui/
│   │   │   │   │   ├── theme/ (Material 3 theming)
│   │   │   │   │   ├── common/ (Shared UI components)
│   │   │   │   │   ├── home/ (Dashboard screen)
│   │   │   │   │   ├── scanner/ (Document scanner)
│   │   │   │   │   ├── converter/ (Conversion features)
│   │   │   │   │   ├── pdftools/ (PDF operations)
│   │   │   │   │   ├── vault/ (Secure storage)
│   │   │   │   │   └── navigation/ (Navigation setup)
│   │   │   │   └── viewmodel/ (ViewModels)
│   │   │   ├── util/ (Extensions, helpers, constants)
│   │   │   ├── di/ (Hilt modules)
│   │   │   └── MainActivity.kt
│   │   ├── res/
│   │   │   ├── values/ (strings, colors, themes)
│   │   │   ├── drawable/ (icons, images)
│   │   │   └── xml/ (security config, network config)
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts (project level)
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Key Features

### 1. Scanner Hub
- ML Kit Document Scanner API integration
- Auto-crop and image filters
- Multi-page document scanning
- Preview and confirmation screens

### 2. Conversion Suite
- **Image to PDF**: Single/multi-selection from gallery
- **Text to PDF**: Rich text editor with formatting
- **Web to PDF**: URL-based webpage conversion
- Drag-and-drop reordering for multi-page documents

### 3. PDF Management
- **Merge**: Combine multiple PDFs
- **Split**: Extract specific pages
- **Security**: Password protection
- Built-in PDF viewer

### 4. AI Features (On-Device)
- **OCR**: Text extraction using ML Kit
- **Summarization**: Gemini Nano integration
- Text export to .txt format
- AI-powered document analysis

### 5. Security & Vault
- Biometric authentication (Fingerprint/Face)
- Encrypted file storage using Android Keystore
- File history with search functionality
- Secure vault for sensitive documents

## Dependencies (build.gradle.kts)

### Core Android
```kotlin
implementation("androidx.core:core-ktx:1.12.0")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
implementation("androidx.activity:activity-compose:1.8.2")
```

### Compose
```kotlin
implementation(platform("androidx.compose:compose-bom:2026.01.00"))
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.ui:ui-graphics")
implementation("androidx.compose.ui:ui-tooling-preview")
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.material3:material3-window-size-class")
```

### Architecture & Navigation
```kotlin
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
implementation("androidx.navigation:navigation-compose:2.7.6")
implementation("androidx.hilt:hilt-navigation-compose:1.1.0")
```

### Database
```kotlin
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
kapt("androidx.room:room-compiler:2.6.1")
```

### ML Kit & AI
```kotlin
implementation("com.google.mlkit:document-scanner:16.0.0-beta1")
implementation("com.google.android.gms:play-services-mlkit-text-recognition:19.0.0")
implementation("com.google.ai.client.generativeai:generativeai:0.2.2")
```

### PDF Processing
```kotlin
implementation("com.itextpdf:itext7-core:8.0.2")
implementation("com.github.barteksc:android-pdf-viewer:3.2.0-beta.1")
```

### Security & Biometrics
```kotlin
implementation("androidx.biometric:biometric:1.2.0-alpha05")
```

### Dependency Injection
```kotlin
implementation("com.google.dagger:hilt-android:2.48.1")
kapt("com.google.dagger:hilt-android-compiler:2.48.1")
```

### Utilities
```kotlin
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
implementation("androidx.work:work-runtime-ktx:2.9.0")
implementation("com.google.code.gson:gson:2.10.1")
```

## Implementation Phases

### Phase 1: Infrastructure (Week 1)
1. ✅ Project setup and architecture planning
2. ⏳ Android Studio project scaffolding
3. ⏳ Clean Architecture folder structure
4. ⏳ Room database setup
5. ⏳ Hilt dependency injection
6. ⏳ Basic navigation structure
7. ⏳ Material 3 theming (Light/Dark/Dynamic)

### Phase 2: Core UI & Navigation (Week 1-2)
1. ⏳ Bottom navigation setup
2. ⏳ Home dashboard screen
3. ⏳ Common UI components
4. ⏳ Theme switching functionality
5. ⏳ Edge-to-edge display support

### Phase 3: Document Scanner (Week 2)
1. ⏳ ML Kit Document Scanner integration
2. ⏳ Image capture and processing
3. ⏳ Auto-crop and filter functionality
4. ⏳ Preview and confirmation screens
5. ⏳ Multi-page scanning support

### Phase 4: Conversion Features (Week 3)
1. ⏳ Image to PDF converter
2. ⏳ Gallery integration with multi-selection
3. ⏳ Drag-and-drop reordering
4. ⏳ Text to PDF with rich editor
5. ⏳ Web to PDF converter

### Phase 5: PDF Operations (Week 4)
1. ⏳ PDF merge functionality
2. ⏳ PDF split/extract pages
3. ⏳ Password protection
4. ⏳ PDF viewer integration

### Phase 6: AI Features (Week 5)
1. ⏳ OCR text extraction
2. ⏳ Gemini Nano integration
3. ⏳ Text summarization
4. ⏳ Export functionality

### Phase 7: Security & Vault (Week 6)
1. ⏳ Biometric authentication
2. ⏳ Encrypted file storage
3. ⏳ File history management
4. ⏳ Search functionality

### Phase 8: Polish & Testing (Week 7-8)
1. ⏳ Error handling and edge cases
2. ⏳ Performance optimization
3. ⏳ Memory management
4. ⏳ Comprehensive testing
5. ⏳ UI/UX refinements

## Technical Considerations

### Memory Management
- Implement proper bitmap recycling for large images
- Use WeakReference for image caching
- Implement pagination for large file lists
- Background processing for heavy operations

### File Storage
- Use scoped storage (Android 11+)
- Implement proper file permissions
- Cache management for temporary files
- Secure deletion of sensitive data

### Performance
- Lazy loading for file lists
- Efficient PDF rendering
- Background thread processing
- Image compression for optimal storage

### Security
- Android Keystore for encryption
- Biometric authentication
- Secure file deletion
- Protection against screenshot/recording

### Error Handling
- Comprehensive try-catch blocks
- User-friendly error messages
- Network connectivity handling
- File corruption recovery

## Development Timeline
- **Total Duration**: 7-8 weeks
- **Team Size**: 1 developer
- **Testing Phase**: Integrated throughout development
- **Release Target**: Production-ready Android app

## Success Metrics
1. All core features implemented and functional
2. Smooth performance on mid-range devices (4GB RAM+)
3. Support for Android 8.0+ (API 26+)
4. Material You design compliance
5. Zero critical security vulnerabilities
6. Comprehensive error handling and logging