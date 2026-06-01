package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationHistoryDao {
    @Query("SELECT * FROM calculation_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<CalculationHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: CalculationHistory)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteHistory(id: Long)

    @Query("DELETE FROM calculation_history")
    suspend fun clearHistory()
}

@Dao
interface SavedRScriptDao {
    @Query("SELECT * FROM saved_r_scripts ORDER BY timestamp DESC")
    fun getAllScripts(): Flow<List<SavedRScript>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScript(item: SavedRScript)

    @Query("DELETE FROM saved_r_scripts WHERE id = :id")
    suspend fun deleteScript(id: Long)
}

@Dao
interface SavedAiAnswerDao {
    @Query("SELECT * FROM saved_ai_answers ORDER BY timestamp DESC")
    fun getAllAnswers(): Flow<List<SavedAiAnswer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswer(item: SavedAiAnswer)

    @Query("DELETE FROM saved_ai_answers WHERE id = :id")
    suspend fun deleteAnswer(id: Long)
}

@Dao
interface SavedDatasetDao {
    @Query("SELECT * FROM saved_datasets ORDER BY timestamp DESC")
    fun getAllDatasets(): Flow<List<SavedDataset>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDataset(item: SavedDataset)

    @Query("DELETE FROM saved_datasets WHERE id = :id")
    suspend fun deleteDataset(id: Long)
}
