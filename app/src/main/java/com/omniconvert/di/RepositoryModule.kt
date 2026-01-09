package com.omniconvert.di

import com.omniconvert.data.repository.FileHistoryRepositoryImpl
import com.omniconvert.data.repository.PdfOperationsRepositoryImpl
import com.omniconvert.data.repository.ScannerRepositoryImpl
import com.omniconvert.data.repository.VaultRepositoryImpl
import com.omniconvert.domain.repository.FileHistoryRepository
import com.omniconvert.domain.repository.PdfOperationsRepository
import com.omniconvert.domain.repository.ScannerRepository
import com.omniconvert.domain.repository.VaultRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for repository dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFileHistoryRepository(
        fileHistoryRepositoryImpl: FileHistoryRepositoryImpl
    ): FileHistoryRepository

    @Binds
    @Singleton
    abstract fun bindScannerRepository(
        scannerRepositoryImpl: ScannerRepositoryImpl
    ): ScannerRepository

    @Binds
    @Singleton
    abstract fun bindPdfOperationsRepository(
        pdfOperationsRepositoryImpl: PdfOperationsRepositoryImpl
    ): PdfOperationsRepository

    @Binds
    @Singleton
    abstract fun bindVaultRepository(
        vaultRepositoryImpl: VaultRepositoryImpl
    ): VaultRepository
}