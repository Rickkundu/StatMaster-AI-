package com.example.data.repository

import com.example.data.local.*
import kotlinx.coroutines.flow.Flow

class StatsRepository(private val db: AppDatabase) {

    private val historyDao = db.calculationHistoryDao()
    private val scriptDao = db.savedRScriptDao()
    private val answerDao = db.savedAiAnswerDao()
    private val datasetDao = db.savedDatasetDao()

    // 1. Calculation History
    val allHistory: Flow<List<CalculationHistory>> = historyDao.getAllHistory()

    suspend fun insertHistory(item: CalculationHistory) {
        historyDao.insertHistory(item)
    }

    suspend fun deleteHistory(id: Long) {
        historyDao.deleteHistory(id)
    }

    suspend fun clearHistory() {
        historyDao.clearHistory()
    }

    // 2. Saved R Scripts
    val allScripts: Flow<List<SavedRScript>> = scriptDao.getAllScripts()

    suspend fun insertScript(item: SavedRScript) {
        scriptDao.insertScript(item)
    }

    suspend fun deleteScript(id: Long) {
        scriptDao.deleteScript(id)
    }

    // 3. Saved AI Answers
    val allAnswers: Flow<List<SavedAiAnswer>> = answerDao.getAllAnswers()

    suspend fun insertAnswer(item: SavedAiAnswer) {
        answerDao.insertAnswer(item)
    }

    suspend fun deleteAnswer(id: Long) {
        answerDao.deleteAnswer(id)
    }

    // 4. Saved Datasets
    val allDatasets: Flow<List<SavedDataset>> = datasetDao.getAllDatasets()

    suspend fun insertDataset(item: SavedDataset) {
        datasetDao.insertDataset(item)
    }

    suspend fun deleteDataset(id: Long) {
        datasetDao.deleteDataset(id)
    }
}
