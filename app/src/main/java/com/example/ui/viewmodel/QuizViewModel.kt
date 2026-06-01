package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.quiz.QuizQuestion
import com.example.data.quiz.QuizQuestionBank
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizState(
    val selectedCategory: String = "All",
    val isTimerEnabled: Boolean = true,
    val activeQuestions: List<QuizQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isAnswerSubmitted: Boolean = false,
    val scoreValue: Int = 0,
    val isFinished: Boolean = false,
    val secondsRemaining: Int = 30,
    val wrongQuestions: List<Pair<QuizQuestion, Int>> = emptyList(), // Pair of question and user's selected answer
    val categoryBreakdown: Map<String, Pair<Int, Int>> = emptyMap(), // Category -> (Correct, Total)
    val sessionHistory: List<Int> = emptyList() // Scores of historical attempts
)

class QuizViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(QuizState())
    val uiState: StateFlow<QuizState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        // Start a default comprehensive exam
        startNewQuizSession()
    }

    fun setTimerEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isTimerEnabled = enabled) }
        if (enabled && !_uiState.value.isFinished && !_uiState.value.isAnswerSubmitted) {
            startTimer()
        } else {
            stopTimer()
        }
    }

    fun setCategoryFilter(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        startNewQuizSession()
    }

    fun startNewQuizSession() {
        stopTimer()
        val allBank = QuizQuestionBank.questions
        val filtered = if (_uiState.value.selectedCategory == "All") {
            allBank
        } else {
            allBank.filter { it.category.equals(_uiState.value.selectedCategory, ignoreCase = true) }
        }

        // Selected balanced 10 questions
        val selected = mutableListOf<QuizQuestion>()
        
        if (_uiState.value.selectedCategory == "All") {
            // Pick exact curriculum ratio: 4 A, 2 B, 2 C, 1 D, 1 E
            val typeA = filtered.filter { it.type == "A" }.shuffled()
            val typeB = filtered.filter { it.type == "B" }.shuffled()
            val typeC = filtered.filter { it.type == "C" }.shuffled()
            val typeD = filtered.filter { it.type == "D" }.shuffled()
            val typeE = filtered.filter { it.type == "E" }.shuffled()

            selected.addAll(typeA.take(4))
            selected.addAll(typeB.take(2))
            selected.addAll(typeC.take(2))
            selected.addAll(typeD.take(1))
            selected.addAll(typeE.take(1))

            // Fallback to fill up if something is short (should not be as we have 100 questions)
            if (selected.size < 10) {
                val remaining = filtered.minus(selected.toSet()).shuffled()
                selected.addAll(remaining.take(10 - selected.size))
            }
        } else {
            // For single-category exams, simply grab any 10 random questions
            selected.addAll(filtered.shuffled().take(10))
        }

        val finalizedQuestions = selected.shuffled().take(10)

        _uiState.update {
            it.copy(
                activeQuestions = finalizedQuestions,
                currentQuestionIndex = 0,
                selectedOptionIndex = null,
                isAnswerSubmitted = false,
                scoreValue = 0,
                isFinished = false,
                secondsRemaining = 30,
                wrongQuestions = emptyList(),
                categoryBreakdown = emptyMap()
            )
        }

        if (_uiState.value.isTimerEnabled) {
            startTimer()
        }
    }

    fun selectOption(index: Int) {
        if (_uiState.value.isAnswerSubmitted || _uiState.value.isFinished) return
        _uiState.update { it.copy(selectedOptionIndex = index) }
    }

    fun submitAnswer() {
        if (_uiState.value.isAnswerSubmitted || _uiState.value.selectedOptionIndex == null) return
        stopTimer()

        val state = _uiState.value
        val currentQ = state.activeQuestions[state.currentQuestionIndex]
        val userChoice = state.selectedOptionIndex ?: -1
        val isCorrect = userChoice == currentQ.correctIndex

        val newScore = if (isCorrect) state.scoreValue + 1 else state.scoreValue
        val newWrongs = if (!isCorrect) {
            state.wrongQuestions + Pair(currentQ, userChoice)
        } else {
            state.wrongQuestions
        }

        _uiState.update {
            it.copy(
                isAnswerSubmitted = true,
                scoreValue = newScore,
                wrongQuestions = newWrongs
            )
        }
    }

    fun advanceToNextQuestion() {
        val state = _uiState.value
        val nextIdx = state.currentQuestionIndex + 1

        if (nextIdx < state.activeQuestions.size) {
            _uiState.update {
                it.copy(
                    currentQuestionIndex = nextIdx,
                    selectedOptionIndex = null,
                    isAnswerSubmitted = false,
                    secondsRemaining = 30
                )
            }
            if (state.isTimerEnabled) {
                startTimer()
            }
        } else {
            // Finalize quiz Session
            calculateCategoryBreakdown()
            val history = state.sessionHistory + _uiState.value.scoreValue
            _uiState.update {
                it.copy(
                    isFinished = true,
                    sessionHistory = history
                )
            }
        }
    }

    private fun calculateCategoryBreakdown() {
        val state = _uiState.value
        val breakdown = mutableMapOf<String, Pair<Int, Int>>() // Category -> (Correct, Total)
        
        state.activeQuestions.forEachIndexed { index, question ->
            val wasCorrect = !state.wrongQuestions.any { it.first.id == question.id }
            val existing = breakdown[question.category] ?: Pair(0, 0)
            val correctAdd = if (wasCorrect) 1 else 0
            breakdown[question.category] = Pair(existing.first + correctAdd, existing.second + 1)
        }

        _uiState.update { it.copy(categoryBreakdown = breakdown) }
    }

    private fun startTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(secondsRemaining = 20) } // 20s fast pace
        timerJob = viewModelScope.launch {
            while (_uiState.value.secondsRemaining > 0) {
                delay(1000)
                _uiState.update { it.copy(secondsRemaining = it.secondsRemaining - 1) }
            }
            // Auto timeout submit if nothing selected or auto advance
            if (_uiState.value.selectedOptionIndex == null) {
                _uiState.update { it.copy(selectedOptionIndex = 0) } // default fail choice
            }
            submitAnswer()
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}
