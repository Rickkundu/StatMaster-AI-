package com.example.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val EQUATION_SIZE = stringPreferencesKey("equation_size")
        val CARD_STYLE = stringPreferencesKey("card_style")
        val REDUCE_ANIMATIONS = booleanPreferencesKey("reduce_animations")

        val AI_ANSWER_STYLE = stringPreferencesKey("ai_answer_style")
        val AI_ALWAYS_SHOW_EQUATIONS = booleanPreferencesKey("ai_always_show_equations")
        val AI_ALWAYS_SHOW_SYMBOLS = booleanPreferencesKey("ai_always_show_symbols")
        val AI_SHOW_REFERENCES = booleanPreferencesKey("ai_show_references")
        val AI_SAVE_CHAT_HISTORY = booleanPreferencesKey("ai_save_chat_history")

        val R_DEFAULT_TEMPLATE = stringPreferencesKey("r_default_template")
        val R_SHOW_WARNINGS = booleanPreferencesKey("r_show_warnings")
        val R_SHOW_PLOTS_AUTOMATICALLY = booleanPreferencesKey("r_show_plots_automatically")
        val R_DEVELOPER_ERROR_LOGS = booleanPreferencesKey("r_developer_error_logs")

        val TABLES_DEFAULT_VIEW = stringPreferencesKey("tables_default_view")
        val TABLES_DECIMAL_PRECISION = intPreferencesKey("tables_decimal_precision")
        val TABLES_HIGHLIGHT_SEARCHED = booleanPreferencesKey("tables_highlight_searched")
        val TABLES_ENABLE_EXPORT = booleanPreferencesKey("tables_enable_export")

        val TOOLS_DECIMAL_PRECISION = intPreferencesKey("tools_decimal_precision")
        val TOOLS_SHOW_FORMULA_AFTER = booleanPreferencesKey("tools_show_formula_after")
        val TOOLS_SHOW_STEP_BY_SPEED = booleanPreferencesKey("tools_show_step_by_step")
        val TOOLS_SHOW_INTERPRETATION = booleanPreferencesKey("tools_show_interpretation")
        val TOOLS_SAVE_HISTORY = booleanPreferencesKey("tools_save_history")
        val TOOLS_INPUT_STYLE = stringPreferencesKey("tools_input_style")

        val ENABLE_SWIPE_NAVIGATION = booleanPreferencesKey("enable_swipe_navigation")
        val SWIPE_SENSITIVITY = stringPreferencesKey("swipe_sensitivity")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val SHOW_EXIT_CONFIRMATION = booleanPreferencesKey("show_exit_confirmation")
        val SMOOTH_ANIMATIONS = booleanPreferencesKey("smooth_animations")

        val EXPORT_FORMAT = stringPreferencesKey("export_format")
        val AUTO_SAVE_RESULTS = booleanPreferencesKey("auto_save_results")

        val APP_LOCK = stringPreferencesKey("app_lock")

        val LEARNING_REMINDERS = booleanPreferencesKey("learning_reminders")
        val DAILY_STAT_TIP = booleanPreferencesKey("daily_stat_tip")
        val SAVED_TASK_REMINDERS = booleanPreferencesKey("saved_task_reminders")
    }

    val userSettingsFlow: Flow<UserSettings> = context.dataStore.data
        .map { preferences ->
            UserSettings(
                themeMode = preferences[THEME_MODE] ?: "Follow System",
                accentColor = preferences[ACCENT_COLOR] ?: "Blue",
                fontSize = preferences[FONT_SIZE] ?: "Default",
                equationSize = preferences[EQUATION_SIZE] ?: "Standard",
                cardStyle = preferences[CARD_STYLE] ?: "Soft Elevated",
                reduceAnimations = preferences[REDUCE_ANIMATIONS] ?: false,

                aiAnswerStyle = preferences[AI_ANSWER_STYLE] ?: "Detailed",
                aiAlwaysShowEquations = preferences[AI_ALWAYS_SHOW_EQUATIONS] ?: true,
                aiAlwaysShowSymbols = preferences[AI_ALWAYS_SHOW_SYMBOLS] ?: true,
                aiShowReferences = preferences[AI_SHOW_REFERENCES] ?: true,
                aiSaveChatHistory = preferences[AI_SAVE_CHAT_HISTORY] ?: true,

                rDefaultTemplate = preferences[R_DEFAULT_TEMPLATE] ?: "Descriptive statistics",
                rShowWarnings = preferences[R_SHOW_WARNINGS] ?: true,
                rShowPlotsAutomatically = preferences[R_SHOW_PLOTS_AUTOMATICALLY] ?: true,
                rDeveloperErrorLogs = preferences[R_DEVELOPER_ERROR_LOGS] ?: false,

                tablesDefaultView = preferences[TABLES_DEFAULT_VIEW] ?: "Lookup",
                tablesDecimalPrecision = preferences[TABLES_DECIMAL_PRECISION] ?: 4,
                tablesHighlightSearched = preferences[TABLES_HIGHLIGHT_SEARCHED] ?: true,
                tablesEnableExport = preferences[TABLES_ENABLE_EXPORT] ?: true,

                toolsDecimalPrecision = preferences[TOOLS_DECIMAL_PRECISION] ?: 3,
                toolsShowFormulaAfter = preferences[TOOLS_SHOW_FORMULA_AFTER] ?: true,
                toolsShowStepByStep = preferences[TOOLS_SHOW_STEP_BY_SPEED] ?: true,
                toolsShowInterpretation = preferences[TOOLS_SHOW_INTERPRETATION] ?: true,
                toolsSaveHistory = preferences[TOOLS_SAVE_HISTORY] ?: true,
                toolsInputStyle = preferences[TOOLS_INPUT_STYLE] ?: "Guided",

                enableSwipeNavigation = preferences[ENABLE_SWIPE_NAVIGATION] ?: true,
                swipeSensitivity = preferences[SWIPE_SENSITIVITY] ?: "Medium",
                hapticFeedback = preferences[HAPTIC_FEEDBACK] ?: true,
                showExitConfirmation = preferences[SHOW_EXIT_CONFIRMATION] ?: true,
                smoothAnimations = preferences[SMOOTH_ANIMATIONS] ?: true,

                exportFormat = preferences[EXPORT_FORMAT] ?: "PDF",
                autoSaveResults = preferences[AUTO_SAVE_RESULTS] ?: true,

                appLock = preferences[APP_LOCK] ?: "Off",

                learningReminders = preferences[LEARNING_REMINDERS] ?: false,
                dailyStatTip = preferences[DAILY_STAT_TIP] ?: true,
                savedTaskReminders = preferences[SAVED_TASK_REMINDERS] ?: false
            )
        }

    suspend fun updateThemeMode(value: String) = updateString(THEME_MODE, value)
    suspend fun updateAccentColor(value: String) = updateString(ACCENT_COLOR, value)
    suspend fun updateFontSize(value: String) = updateString(FONT_SIZE, value)
    suspend fun updateEquationSize(value: String) = updateString(EQUATION_SIZE, value)
    suspend fun updateCardStyle(value: String) = updateString(CARD_STYLE, value)
    suspend fun updateReduceAnimations(value: Boolean) = updateBoolean(REDUCE_ANIMATIONS, value)

    suspend fun updateAiAnswerStyle(value: String) = updateString(AI_ANSWER_STYLE, value)
    suspend fun updateAiAlwaysShowEquations(value: Boolean) = updateBoolean(AI_ALWAYS_SHOW_EQUATIONS, value)
    suspend fun updateAiAlwaysShowSymbols(value: Boolean) = updateBoolean(AI_ALWAYS_SHOW_SYMBOLS, value)
    suspend fun updateAiShowReferences(value: Boolean) = updateBoolean(AI_SHOW_REFERENCES, value)
    suspend fun updateAiSaveChatHistory(value: Boolean) = updateBoolean(AI_SAVE_CHAT_HISTORY, value)

    suspend fun updateRDefaultTemplate(value: String) = updateString(R_DEFAULT_TEMPLATE, value)
    suspend fun updateRShowWarnings(value: Boolean) = updateBoolean(R_SHOW_WARNINGS, value)
    suspend fun updateRShowPlotsAutomatically(value: Boolean) = updateBoolean(R_SHOW_PLOTS_AUTOMATICALLY, value)
    suspend fun updateRDeveloperErrorLogs(value: Boolean) = updateBoolean(R_DEVELOPER_ERROR_LOGS, value)

    suspend fun updateTablesDefaultView(value: String) = updateString(TABLES_DEFAULT_VIEW, value)
    suspend fun updateTablesDecimalPrecision(value: Int) = updateInt(TABLES_DECIMAL_PRECISION, value)
    suspend fun updateTablesHighlightSearched(value: Boolean) = updateBoolean(TABLES_HIGHLIGHT_SEARCHED, value)
    suspend fun updateTablesEnableExport(value: Boolean) = updateBoolean(TABLES_ENABLE_EXPORT, value)

    suspend fun updateToolsDecimalPrecision(value: Int) = updateInt(TOOLS_DECIMAL_PRECISION, value)
    suspend fun updateToolsShowFormulaAfter(value: Boolean) = updateBoolean(TOOLS_SHOW_FORMULA_AFTER, value)
    suspend fun updateToolsShowStepByStep(value: Boolean) = updateBoolean(TOOLS_SHOW_STEP_BY_SPEED, value)
    suspend fun updateToolsShowInterpretation(value: Boolean) = updateBoolean(TOOLS_SHOW_INTERPRETATION, value)
    suspend fun updateToolsSaveHistory(value: Boolean) = updateBoolean(TOOLS_SAVE_HISTORY, value)
    suspend fun updateToolsInputStyle(value: String) = updateString(TOOLS_INPUT_STYLE, value)

    suspend fun updateEnableSwipeNavigation(value: Boolean) = updateBoolean(ENABLE_SWIPE_NAVIGATION, value)
    suspend fun updateSwipeSensitivity(value: String) = updateString(SWIPE_SENSITIVITY, value)
    suspend fun updateHapticFeedback(value: Boolean) = updateBoolean(HAPTIC_FEEDBACK, value)
    suspend fun updateShowExitConfirmation(value: Boolean) = updateBoolean(SHOW_EXIT_CONFIRMATION, value)
    suspend fun updateSmoothAnimations(value: Boolean) = updateBoolean(SMOOTH_ANIMATIONS, value)

    suspend fun updateExportFormat(value: String) = updateString(EXPORT_FORMAT, value)
    suspend fun updateAutoSaveResults(value: Boolean) = updateBoolean(AUTO_SAVE_RESULTS, value)

    suspend fun updateAppLock(value: String) = updateString(APP_LOCK, value)

    suspend fun updateLearningReminders(value: Boolean) = updateBoolean(LEARNING_REMINDERS, value)
    suspend fun updateDailyStatTip(value: Boolean) = updateBoolean(DAILY_STAT_TIP, value)
    suspend fun updateSavedTaskReminders(value: Boolean) = updateBoolean(SAVED_TASK_REMINDERS, value)

    suspend fun clearAllSettings() {
        context.dataStore.edit { it.clear() }
    }

    private suspend fun updateString(key: Preferences.Key<String>, value: String) {
        context.dataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    private suspend fun updateBoolean(key: Preferences.Key<Boolean>, value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    private suspend fun updateInt(key: Preferences.Key<Int>, value: Int) {
        context.dataStore.edit { preferences ->
            preferences[key] = value
        }
    }
}
