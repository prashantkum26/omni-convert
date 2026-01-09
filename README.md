# OmniConvert - Daily Life Utility App

A comprehensive document management and conversion app built with modern Android development practices, featuring AI-powered OCR, document scanning, PDF operations, and secure file management.

## 🚀 Features

### 📱 Core Features
- **Document Scanner**: ML Kit-powered document scanning with auto-crop and filters
- **File Conversion Suite**: 
  - Images to PDF (single/multi-selection with drag-and-drop reordering)
  - Text to PDF (rich text editor)
  - Web to PDF (URL-based webpage conversion)
- **PDF Management**: Merge, split, and password protection
- **AI Integration**: On-device OCR and Gemini Nano summarization
- **Secure Vault**: Biometric-protected file storage with encryption

### 🛠 Technical Features
- **Clean Architecture** with MVVM pattern
- **Modern UI** with Jetpack Compose and Material 3
- **Edge-to-Edge Display** support
- **Dynamic Color Theming** (Android 12+)
- **Room Database** for file history and metadata
- **Hilt Dependency Injection**
- **Comprehensive Error Handling**

## 🏗️ Architecture

```
OmniConvert/
├── app/
│   ├── src/main/
│   │   ├── java/com/omniconvert/
│   │   │   ├── data/                    # Data Layer
│   │   │   │   ├── database/            # Room Database
│   │   │   │   │   ├── entities/        # Database Entities
│   │   │   │   │   ├── dao/             # Data Access Objects
│   │   │   │   │   └── AppDatabase.kt   # Database Configuration
│   │   │   │   ├── repository/          # Repository Implementations
│   │   │   │   └── remote/              # Network/API Layer
│   │   │   ├── domain/                  # Domain Layer
│   │   │   │   ├── model/               # Domain Models
│   │   │   │   ├── repository/          # Repository Interfaces
│   │   │   │   └── usecase/             # Business Logic
│   │   │   ├── presentation/            # Presentation Layer
│   │   │   │   ├── ui/                  # Compose UI Components
│   │   │   │   │   ├── theme/           # Material 3 Theming
│   │   │   │   │   ├── common/          # Shared Components
│   │   │   │   │   ├── home/            # Home Screen
│   │   │   │   │   ├── scanner/         # Document Scanner
│   │   │   │   │   ├── converter/       # File Conversion
│   │   │   │   │   ├── pdftools/        # PDF Operations
│   │   │   │   │   ├── vault/           # Secure Storage
│   │   │   │   │   └── navigation/      # Navigation Setup
│   │   │   │   └── viewmodel/           # ViewModels
│   │   │   ├── util/                    # Utilities and Extensions
│   │   │   ├── di/                      # Hilt Dependency Injection
│   │   │   ├── OmniConvertApplication.kt # Application Class
│   │   │   └── MainActivity.kt          # Single Activity
│   │   ├── res/                         # Android Resources
│   │   └── AndroidManifest.xml         # App Manifest
│   └── build.gradle.kts                # App Build Configuration
├── gradle/                             # Gradle Configuration
│   └── libs.versions.toml              # Version Catalog
├── build.gradle.kts                    # Project Build Configuration
├── settings.gradle.kts                 # Project Settings
├── gradle.properties                   # Gradle Properties
├── project_plan.md                     # Detailed Project Plan
└── README.md                           # This File
```

## 📋 Current Implementation Status

### ✅ Completed (Phase 1: Infrastructure)
- [x] **Project Setup**: Complete Gradle configuration with version catalog
- [x] **Build System**: Multi-module setup with proper dependency management
- [x] **Architecture Foundation**: Clean Architecture with MVVM pattern
- [x] **Database Layer**: Room database with entities and DAOs for file history and vault
- [x] **Dependency Injection**: Hilt modules for database and repository dependencies
- [x] **UI Foundation**: Material 3 theming with dynamic colors and edge-to-edge support
- [x] **Domain Models**: Complete data models for file operations and metadata
- [x] **Application Class**: Proper initialization and global configuration
- [x] **Main Activity**: Compose-based single activity with basic scaffold

### 🚧 Next Steps (Phase 2: Core Features)
- [ ] **Repository Layer**: Implement repository interfaces and concrete implementations
- [ ] **Navigation**: Bottom navigation with Compose Navigation component
- [ ] **Home Screen**: Dashboard with quick actions and recent files
- [ ] **Document Scanner**: ML Kit Document Scanner integration
- [ ] **File Conversion**: Image/Text/Web to PDF conversion functionality
- [ ] **PDF Operations**: Merge, split, and security features

## 🛠️ Tech Stack

### Core Technologies
- **Language**: Kotlin 1.9.21
- **UI Framework**: Jetpack Compose with Material 3
- **Architecture**: Clean Architecture + MVVM
- **Database**: Room 2.6.1
- **Dependency Injection**: Hilt 2.48.1
- **Navigation**: Compose Navigation 2.7.6

### AI & ML
- **Document Scanning**: ML Kit Document Scanner API
- **OCR**: ML Kit Text Recognition
- **AI Summarization**: Google Generative AI (Gemini Nano)

### PDF & Security
- **PDF Processing**: iText7 8.0.2 + Android PdfDocument
- **PDF Viewing**: Android PDF Viewer 3.2.0-beta.1
- **Security**: Android Biometric API + Android Keystore

### Development Tools
- **Build System**: Gradle with Version Catalog
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)
- **Compile SDK**: 34

## 🚀 Getting Started

### Prerequisites
- Android Studio Koala (2024.1.1) or later
- JDK 8 or higher
- Android SDK 34
- Git

### Installation
1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd OmniConvert
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Choose "Open an existing project"
   - Navigate to the OmniConvert folder
   - Wait for Gradle sync to complete

3. **Build the project**
   ```bash
   ./gradlew assembleDebug
   ```

4. **Run the app**
   - Connect an Android device or start an emulator
   - Click the "Run" button in Android Studio

### Development Setup
1. **Enable USB Debugging** on your Android device
2. **Grant necessary permissions** when prompted:
   - Camera (for document scanning)
   - Storage (for file operations)
   - Biometric (for vault security)

## 📁 File Structure Details

### Database Schema
- **FileHistoryEntity**: Stores metadata for all processed files
- **VaultFileEntity**: Manages encrypted files in the secure vault

### Key Components
- **OmniConvertApplication**: Application-level initialization and configuration
- **MainActivity**: Single activity hosting all Compose screens
- **Theme System**: Material 3 with dynamic colors and dark mode support
- **Hilt Modules**: Dependency injection for database and repositories

## 🔒 Security Features

### File Encryption
- **Android Keystore**: Hardware-backed key storage
- **AES Encryption**: Industry-standard file encryption
- **Biometric Authentication**: Fingerprint and face recognition

### Privacy
- **Local Processing**: All AI operations happen on-device
- **No Cloud Storage**: Files remain on your device
- **Secure Deletion**: Proper file cleanup and memory management

## 📱 Supported Android Versions

- **Minimum**: Android 8.0 (API 26)
- **Target**: Android 14 (API 34)
- **Recommended**: Android 12+ for dynamic colors and enhanced features

## 🧪 Testing

### Build Variants
- **Debug**: Development build with debugging enabled
- **Release**: Production build with optimizations

### Testing Strategy
- **Unit Tests**: Business logic and data layer testing
- **UI Tests**: Compose UI testing
- **Integration Tests**: End-to-end workflow testing

## 📄 License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📞 Support

For questions, issues, or feature requests, please open an issue on the GitHub repository.

## 🚀 Roadmap

### Phase 1: Foundation ✅
- Project setup and architecture
- Database and dependency injection
- Basic UI framework

### Phase 2: Core Features 🚧
- Document scanning and conversion
- PDF operations and management
- Navigation and user interface

### Phase 3: Advanced Features 📅
- AI integration (OCR + summarization)
- Secure vault with biometric authentication
- Performance optimization

### Phase 4: Polish & Release 📅
- Comprehensive testing
- UI/UX improvements
- App store preparation

---

**OmniConvert** - Transform, organize, and secure your documents with the power of AI.#   o m n i - c o n v e r t  
 