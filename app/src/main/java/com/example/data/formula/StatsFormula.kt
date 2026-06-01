package com.example.data.formula

data class StatsFormula(
    val id: String,
    val name: String,
    val equation: String,
    val latex: String,
    val category: String,
    val difficulty: Int, // 1 to 5
    val variables: String,
    val whenToUse: String,
    val rSnippet: String
)
