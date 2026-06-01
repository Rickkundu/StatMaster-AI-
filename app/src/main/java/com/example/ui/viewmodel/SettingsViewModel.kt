package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.settings.SettingsDataStore
import com.example.data.settings.SettingsRepository
import com.example.data.settings.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SettingsRepository

    init {
        val dataStore = SettingsDataStore(application.applicationContext)
        repository = SettingsRepository(dataStore)
    }

    val userSettings: StateFlow<UserSettings> = repository.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    fun updateThemeMode(value: String) = viewModelScope.launch { repository.updateThemeMode(value) }
    fun updateAccentColor(value: String) = viewModelScope.launch { repository.updateAccentColor(value) }
    fun updateFontSize(value: String) = viewModelScope.launch { repository.updateFontSize(value) }
    fun updateEquationSize(value: String) = viewModelScope.launch { repository.updateEquationSize(value) }
    fun updateCardStyle(value: String) = viewModelScope.launch { repository.updateCardStyle(value) }
    fun updateReduceAnimations(value: Boolean) = viewModelScope.launch { repository.updateReduceAnimations(value) }

    fun updateAiAnswerStyle(value: String) = viewModelScope.launch { repository.updateAiAnswerStyle(value) }
    fun updateAiAlwaysShowEquations(value: Boolean) = viewModelScope.launch { repository.updateAiAlwaysShowEquations(value) }
    fun updateAiAlwaysShowSymbols(value: Boolean) = viewModelScope.launch { repository.updateAiAlwaysShowSymbols(value) }
    fun updateAiShowReferences(value: Boolean) = viewModelScope.launch { repository.updateAiShowReferences(value) }
    fun updateAiSaveChatHistory(value: Boolean) = viewModelScope.launch { repository.updateAiSaveChatHistory(value) }

    fun updateRDefaultTemplate(value: String) = viewModelScope.launch { repository.updateRDefaultTemplate(value) }
    fun updateRShowWarnings(value: Boolean) = viewModelScope.launch { repository.updateRShowWarnings(value) }
    fun updateRShowPlotsAutomatically(value: Boolean) = viewModelScope.launch { repository.updateRShowPlotsAutomatically(value) }
    fun updateRDeveloperErrorLogs(value: Boolean) = viewModelScope.launch { repository.updateRDeveloperErrorLogs(value) }

    fun updateTablesDefaultView(value: String) = viewModelScope.launch { repository.updateTablesDefaultView(value) }
    fun updateTablesDecimalPrecision(value: Int) = viewModelScope.launch { repository.updateTablesDecimalPrecision(value) }
    fun updateTablesHighlightSearched(value: Boolean) = viewModelScope.launch { repository.updateTablesHighlightSearched(value) }
    fun updateTablesEnableExport(value: Boolean) = viewModelScope.launch { repository.updateTablesEnableExport(value) }

    fun updateToolsDecimalPrecision(value: Int) = viewModelScope.launch { repository.updateToolsDecimalPrecision(value) }
    fun updateToolsShowFormulaAfter(value: Boolean) = viewModelScope.launch { repository.updateToolsShowFormulaAfter(value) }
    fun updateToolsShowStepByStep(value: Boolean) = viewModelScope.launch { repository.updateToolsShowStepByStep(value) }
    fun updateToolsShowInterpretation(value: Boolean) = viewModelScope.launch { repository.updateToolsShowInterpretation(value) }
    fun updateToolsSaveHistory(value: Boolean) = viewModelScope.launch { repository.updateToolsSaveHistory(value) }
    fun updateToolsInputStyle(value: String) = viewModelScope.launch { repository.updateToolsInputStyle(value) }

    fun updateEnableSwipeNavigation(value: Boolean) = viewModelScope.launch { repository.updateEnableSwipeNavigation(value) }
    fun updateSwipeSensitivity(value: String) = viewModelScope.launch { repository.updateSwipeSensitivity(value) }
    fun updateHapticFeedback(value: Boolean) = viewModelScope.launch { repository.updateHapticFeedback(value) }
    fun updateShowExitConfirmation(value: Boolean) = viewModelScope.launch { repository.updateShowExitConfirmation(value) }
    fun updateSmoothAnimations(value: Boolean) = viewModelScope.launch { repository.updateSmoothAnimations(value) }

    fun updateExportFormat(value: String) = viewModelScope.launch { repository.updateExportFormat(value) }
    fun updateAutoSaveResults(value: Boolean) = viewModelScope.launch { repository.updateAutoSaveResults(value) }

    fun updateAppLock(value: String) = viewModelScope.launch { repository.updateAppLock(value) }

    fun updateLearningReminders(value: Boolean) = viewModelScope.launch { repository.updateLearningReminders(value) }
    fun updateDailyStatTip(value: Boolean) = viewModelScope.launch { repository.updateDailyStatTip(value) }
    fun updateSavedTaskReminders(value: Boolean) = viewModelScope.launch { repository.updateSavedTaskReminders(value) }

    fun clearAllSettings() = viewModelScope.launch { repository.clearAllSettings() }
}
