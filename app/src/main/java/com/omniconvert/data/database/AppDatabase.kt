package com.omniconvert.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.omniconvert.data.database.entities.FileHistoryEntity
import com.omniconvert.data.database.entities.VaultFileEntity
import com.omniconvert.data.database.dao.FileHistoryDao
import com.omniconvert.data.database.dao.VaultFileDao

/**
 * Room Database for OmniConvert
 * 
 * This database manages file history and vault file metadata.
 * The actual file content is stored in the file system, while
 * metadata is stored in this database.
 */
@Database(
    entities = [
        FileHistoryEntity::class,
        VaultFileEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun fileHistoryDao(): FileHistoryDao
    abstract fun vaultFileDao(): VaultFileDao

    companion object {
        const val DATABASE_NAME = "omniconvert_database"
        
        // Migration from version 1 to 2 (for future use)
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add migration logic here when needed
                // Example: database.execSQL("ALTER TABLE file_history ADD COLUMN new_column TEXT")
            }
        }
    }
}

/**
 * Type converters for Room database
 */
class DatabaseConverters {
    // Add type converters here if needed for complex data types
    // For example, if we need to store lists or custom objects
    
    // Example converter for List<String> (currently using JSON strings instead)
    /*
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return Gson().fromJson(value, object : TypeToken<List<String>>() {}.type)
    }
    */
}
