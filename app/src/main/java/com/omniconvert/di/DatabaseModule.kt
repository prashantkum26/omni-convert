package com.omniconvert.di

import android.content.Context
import androidx.room.Room
import com.omniconvert.data.database.AppDatabase
import com.omniconvert.data.database.dao.FileHistoryDao
import com.omniconvert.data.database.dao.VaultFileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for database dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "omniconvert_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideFileHistoryDao(
        database: AppDatabase
    ): FileHistoryDao = database.fileHistoryDao()

    @Provides
    fun provideVaultFileDao(
        database: AppDatabase
    ): VaultFileDao = database.vaultFileDao()
}