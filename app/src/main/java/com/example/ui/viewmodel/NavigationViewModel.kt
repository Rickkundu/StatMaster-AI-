package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow

class NavigationViewModel : ViewModel() {
    private val _currentTab = MutableStateFlow(0) // 0 = Home, 1 = Tables, 2 = Tools, 3 = AI, 4 = More
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    fun selectTab(index: Int) {
        _currentTab.value = index
    }

    private val _showExitDialog = MutableStateFlow(false)
    val showExitDialog: StateFlow<Boolean> = _showExitDialog.asStateFlow()

    fun setShowExitDialog(show: Boolean) {
        _showExitDialog.value = show
    }

    private val _isSwipeEnabled = MutableStateFlow(true)
    val isSwipeEnabled: StateFlow<Boolean> = _isSwipeEnabled.asStateFlow()

    fun setSwipeEnabled(enabled: Boolean) {
        _isSwipeEnabled.value = enabled
    }
}
