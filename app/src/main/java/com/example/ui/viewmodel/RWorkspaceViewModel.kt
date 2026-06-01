package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.SavedRScript
import com.example.data.remote.RExecutionResponse
import com.example.data.repository.RCompilerRepository
import com.example.data.repository.StatsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RWorkspaceViewModel(application: Application) : AndroidViewModel(application) {

    private val dbRepository: StatsRepository
    private val compilerRepository: RCompilerRepository = RCompilerRepository()

    init {
        val database = AppDatabase.getDatabase(application)
        dbRepository = StatsRepository(database)
    }

    private val _editorCode = MutableStateFlow(
        "x <- c(10, 12, 15, 18, 20)\nmean(x)\nsd(x)\nsummary(x)\n\n# To draw a plot, use plot() or hist():\n# plot(x)"
    )
    val editorCode: StateFlow<String> = _editorCode.asStateFlow()

    private val _compilerState = MutableStateFlow(
        RExecutionResponse(
            success = true,
            consoleOutput = "",
            errorOutput = "",
            warnings = emptyList(),
            plots = emptyList(),
            executionTimeMs = 0
        )
    )
    val compilerState: StateFlow<RExecutionResponse> = _compilerState.asStateFlow()

    private val _isEvaluating = MutableStateFlow(false)
    val isEvaluating: StateFlow<Boolean> = _isEvaluating.asStateFlow()

    // Access to saved scripts
    val savedScripts: StateFlow<List<SavedRScript>> = dbRepository.allScripts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateCode(newCode: String) {
        _editorCode.value = newCode
    }

    fun clearWorkspace() {
        _editorCode.value = ""
        _compilerState.value = RExecutionResponse(
            success = true,
            consoleOutput = "",
            errorOutput = "",
            warnings = emptyList(),
            plots = emptyList(),
            executionTimeMs = 0
        )
    }

    fun saveScript(title: String) {
        viewModelScope.launch {
            dbRepository.insertScript(SavedRScript(title = title, codeContent = _editorCode.value))
        }
    }

    fun deleteScript(id: Long) {
        viewModelScope.launch {
            dbRepository.deleteScript(id)
        }
    }

    fun runRCode(sharedNumbers: List<Double>) {
        val code = _editorCode.value
        if (code.isBlank()) return

        _isEvaluating.value = true
        _compilerState.value = _compilerState.value.copy(consoleOutput = "Compiling and evaluating on sandboxed R environment...")
        
        viewModelScope.launch {
            try {
                val response = compilerRepository.executeRCode(code, sharedNumbers)
                _compilerState.value = response
            } catch (e: Exception) {
                _compilerState.value = RExecutionResponse(
                    success = false,
                    consoleOutput = "",
                    errorOutput = "Compiler Error: ${e.localizedMessage ?: "Unknown runtime error occurred."}",
                    warnings = emptyList(),
                    plots = emptyList(),
                    executionTimeMs = 0
                )
            } finally {
                _isEvaluating.value = false
            }
        }
    }
}
