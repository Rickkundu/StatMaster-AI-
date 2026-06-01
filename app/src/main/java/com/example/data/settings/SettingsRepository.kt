package com.example.data.settings

import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val settingsDataStore: SettingsDataStore) {

    val userSettings: Flow<UserSettings> = settingsDataStore.userSettingsFlow

    suspend fun updateThemeMode(value: String) = settingsDataStore.updateThemeMode(value)
    suspend fun updateAccentColor(value: String) = settingsDataStore.updateAccentColor(value)
    suspend fun updateFontSize(value: String) = settingsDataStore.updateFontSize(value)
    suspend fun updateEquationSize(value: String) = settingsDataStore.updateEquationSize(value)
    suspend fun updateCardStyle(value: String) = settingsDataStore.updateCardStyle(value)
    suspend fun updateReduceAnimations(value: Boolean) = settingsDataStore.updateReduceAnimations(value)

    suspend fun updateAiAnswerStyle(value: String) = settingsDataStore.updateAiAnswerStyle(value)
    suspend fun updateAiAlwaysShowEquations(value: Boolean) = settingsDataStore.updateAiAlwaysShowEquations(value)
    suspend fun updateAiAlwaysShowSymbols(value: Boolean) = settingsDataStore.updateAiAlwaysShowSymbols(value)
    suspend fun updateAiShowReferences(value: Boolean) = settingsDataStore.updateAiShowReferences(value)
    suspend fun updateAiSaveChatHistory(value: Boolean) = settingsDataStore.updateAiSaveChatHistory(value)

    suspend fun updateRDefaultTemplate(value: String) = settingsDataStore.updateRDefaultTemplate(value)
    suspend fun updateRShowWarnings(value: Boolean) = settingsDataStore.updateRShowWarnings(value)
    suspend fun updateRShowPlotsAutomatically(value: Boolean) = settingsDataStore.updateRShowPlotsAutomatically(value)
    suspend fun updateRDeveloperErrorLogs(value: Boolean) = settingsDataStore.updateRDeveloperErrorLogs(value)

    suspend fun updateTablesDefaultView(value: String) = settingsDataStore.updateTablesDefaultView(value)
    suspend fun updateTablesDecimalPrecision(value: Int) = settingsDataStore.updateTablesDecimalPrecision(value)
    suspend fun updateTablesHighlightSearched(value: Boolean) = settingsDataStore.updateTablesHighlightSearched(value)
    suspend fun updateTablesEnableExport(value: Boolean) = settingsDataStore.updateTablesEnableExport(value)

    suspend fun updateToolsDecimalPrecision(value: Int) = settingsDataStore.updateToolsDecimalPrecision(value)
    suspend fun updateToolsShowFormulaAfter(value: Boolean) = settingsDataStore.updateToolsShowFormulaAfter(value)
    suspend fun updateToolsShowStepByStep(value: Boolean) = settingsDataStore.updateToolsShowStepByStep(value)
    suspend fun updateToolsShowInterpretation(value: Boolean) = settingsDataStore.updateToolsShowInterpretation(value)
    suspend fun updateToolsSaveHistory(value: Boolean) = settingsDataStore.updateToolsSaveHistory(value)
    suspend fun updateToolsInputStyle(value: String) = settingsDataStore.updateToolsInputStyle(value)

    suspend fun updateEnableSwipeNavigation(value: Boolean) = settingsDataStore.updateEnableSwipeNavigation(value)
    suspend fun updateSwipeSensitivity(value: String) = settingsDataStore.updateSwipeSensitivity(value)
    suspend fun updateHapticFeedback(value: Boolean) = settingsDataStore.updateHapticFeedback(value)
    suspend fun updateShowExitConfirmation(value: Boolean) = settingsDataStore.updateShowExitConfirmation(value)
    suspend fun updateSmoothAnimations(value: Boolean) = settingsDataStore.updateSmoothAnimations(value)

    suspend fun updateExportFormat(value: String) = settingsDataStore.updateExportFormat(value)
    suspend fun updateAutoSaveResults(value: Boolean) = settingsDataStore.updateAutoSaveResults(value)

    suspend fun updateAppLock(value: String) = settingsDataStore.updateAppLock(value)

    suspend fun updateLearningReminders(value: Boolean) = settingsDataStore.updateLearningReminders(value)
    suspend fun updateDailyStatTip(value: Boolean) = settingsDataStore.updateDailyStatTip(value)
    suspend fun updateSavedTaskReminders(value: Boolean) = settingsDataStore.updateSavedTaskReminders(value)

    suspend fun clearAllSettings() = settingsDataStore.clearAllSettings()
}
