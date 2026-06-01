package com.example.data.settings

data class UserSettings(
    // Appearance
    val themeMode: String = "Follow System", // Follow System, Light Mode, Dark Mode, Auto by Time
    val accentColor: String = "Blue", // Blue, Indigo, Teal, Green, Purple, Orange, Pink
    val fontSize: String = "Default", // Small, Default, Large
    val equationSize: String = "Standard", // Compact, Standard, Large
    val cardStyle: String = "Soft Elevated", // Flat, Soft Elevated, Premium
    val reduceAnimations: Boolean = false,

    // AI Assistant
    val aiAnswerStyle: String = "Detailed", // Simple, Detailed, Academic
    val aiAlwaysShowEquations: Boolean = true,
    val aiAlwaysShowSymbols: Boolean = true,
    val aiShowReferences: Boolean = true,
    val aiSaveChatHistory: Boolean = true,

    // R Workspace
    val rDefaultTemplate: String = "Descriptive statistics", // Blank, Descriptive statistics, Plot example, Regression example
    val rShowWarnings: Boolean = true,
    val rShowPlotsAutomatically: Boolean = true,
    val rDeveloperErrorLogs: Boolean = false,

    // Tables
    val tablesDefaultView: String = "Lookup", // Lookup, Full Table
    val tablesDecimalPrecision: Int = 4,
    val tablesHighlightSearched: Boolean = true,
    val tablesEnableExport: Boolean = true,

    // Tools & Calculators
    val toolsDecimalPrecision: Int = 3,
    val toolsShowFormulaAfter: Boolean = true,
    val toolsShowStepByStep: Boolean = true,
    val toolsShowInterpretation: Boolean = true,
    val toolsSaveHistory: Boolean = true,
    val toolsInputStyle: String = "Guided", // Simple, Guided, Advanced

    // Navigation
    val enableSwipeNavigation: Boolean = true,
    val swipeSensitivity: String = "Medium", // Low, Medium, High
    val hapticFeedback: Boolean = true,
    val showExitConfirmation: Boolean = true,
    val smoothAnimations: Boolean = true,

    // Data & Storage
    val exportFormat: String = "PDF", // PDF, CSV, PNG
    val autoSaveResults: Boolean = true,

    // Privacy & Security
    val appLock: String = "Off", // Off, PIN, Biometric

    // Notifications
    val learningReminders: Boolean = false,
    val dailyStatTip: Boolean = true,
    val savedTaskReminders: Boolean = false
)

enum class ThemeMode { FOLLOW_SYSTEM, LIGHT, DARK, AUTO_BY_TIME }
enum class AccentColor { BLUE, INDIGO, TEAL, GREEN, PURPLE, ORANGE, PINK }
enum class FontSize { SMALL, DEFAULT, LARGE }
enum class EquationSize { COMPACT, STANDARD, LARGE }
enum class CardStyle { FLAT, SOFT_ELEVATED, PREMIUM }
enum class AiAnswerStyle { SIMPLE, DETAILED, ACADEMIC }
enum class RTemplate { BLANK, DESCRIPTIVE, PLOT, REGRESSION }
enum class TableView { LOOKUP, FULL_TABLE }
enum class InputStyle { SIMPLE, GUIDED, ADVANCED }
enum class SwipeSensitivity { LOW, MEDIUM, HIGH }
enum class ExportFormat { PDF, CSV, PNG }
enum class AppLock { OFF, PIN, BIOMETRIC }
