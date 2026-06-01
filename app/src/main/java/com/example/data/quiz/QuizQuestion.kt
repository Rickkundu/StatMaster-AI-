package com.example.data.quiz

data class QuizQuestion(
    val id: String,
    val type: String, // "A" (Formula ID), "B" (Concept Def), "C" (When to use), "D" (Calculation), "E" (True/False)
    val category: String, // "Descriptive", "Probability", "Hypothesis", "Regression", "Correlation", "Nonparametric", "ML", "Advanced", "Neural Networks"
    val difficulty: String, // "Basic", "Intermediate", "Advanced"
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)
