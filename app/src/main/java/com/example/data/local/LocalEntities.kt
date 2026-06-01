package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val calculatorType: String,
    val inputValues: String, // Stringified numbers/JSON
    val resultValues: String, // Calculated results/JSON
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_r_scripts")
data class SavedRScript(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val codeContent: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_ai_answers")
data class SavedAiAnswer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val query: String,
    val markdownAnswer: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_datasets")
data class SavedDataset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dataContent: String, // Comma or space separated numbers
    val timestamp: Long = System.currentTimeMillis()
)
