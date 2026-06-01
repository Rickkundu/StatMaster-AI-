package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CalculationHistory::class,
        SavedRScript::class,
        SavedAiAnswer::class,
        SavedDataset::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun calculationHistoryDao(): CalculationHistoryDao
    abstract fun savedRScriptDao(): SavedRScriptDao
    abstract fun savedAiAnswerDao(): SavedAiAnswerDao
    abstract fun savedDatasetDao(): SavedDatasetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "statmaster_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
