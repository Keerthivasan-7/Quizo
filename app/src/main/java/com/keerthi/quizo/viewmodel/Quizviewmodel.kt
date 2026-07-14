package com.keerthi.quizo.viewmodel

import kotlin.collections.getOrNull
import kotlin.collections.lastIndex
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.keerthi.quizo.data.CategoryCatalog
import com.keerthi.quizo.data.QuestionRepository
import com.keerthi.quizo.data.UserPreferencesRepository
import com.keerthi.quizo.model.Category
import com.keerthi.quizo.model.Question
import com.keerthi.quizo.model.QuizAttemptResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Per-question countdown, in seconds. */
private const val QUESTION_TIME_LIMIT = 20

data class QuizUiState(
    val category: Category? = null,
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isAnswered: Boolean = false,
    val score: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val secondsLeft: Int = QUESTION_TIME_LIMIT,
    val elapsedSeconds: Int = 0,
    val isLoading: Boolean = true,
    val isFinished: Boolean = false,
    val result: QuizAttemptResult? = null,
) {
    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)
    val progressFraction: Float get() = if (questions.isEmpty()) 0f else (currentIndex + 1f) / questions.size
    val isLastQuestion: Boolean get() = currentIndex == questions.lastIndex
}

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val questionRepository: QuestionRepository,
    private val prefsRepository: UserPreferencesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        val categoryId: String? = savedStateHandle["categoryId"]
        categoryId?.let { loadCategory(it) }
    }

    private fun loadCategory(categoryId: String) {
        val category = CategoryCatalog.byId(categoryId) ?: return
        _uiState.value = QuizUiState(category = category, isLoading = true)
        viewModelScope.launch {
            val questions = questionRepository.getQuestions(category)
            _uiState.value = _uiState.value.copy(questions = questions, isLoading = false)
            prefsRepository.setContinueCategory(categoryId)
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val state = _uiState.value
                if (state.isAnswered || state.isFinished) continue
                if (state.secondsLeft <= 1) {
                    // Time's up -> treat as wrong answer, auto reveal.
                    _uiState.value = state.copy(secondsLeft = 0)
                    selectAnswer(-1)
                } else {
                    _uiState.value = state.copy(
                        secondsLeft = state.secondsLeft - 1,
                        elapsedSeconds = state.elapsedSeconds + 1,
                    )
                }
            }
        }
    }

    fun selectAnswer(optionIndex: Int) {
        val state = _uiState.value
        if (state.isAnswered) return
        val question = state.currentQuestion ?: return
        val isCorrect = optionIndex == question.correctIndex
        _uiState.value = state.copy(
            selectedOptionIndex = optionIndex,
            isAnswered = true,
            score = state.score + if (isCorrect) 10 else 0,
            correctCount = state.correctCount + if (isCorrect) 1 else 0,
            wrongCount = state.wrongCount + if (isCorrect) 0 else 1,
        )
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (!state.isAnswered) return
        if (state.isLastQuestion) {
            finishQuiz()
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                selectedOptionIndex = null,
                isAnswered = false,
                secondsLeft = QUESTION_TIME_LIMIT,
            )
        }
    }

    private fun finishQuiz() {
        timerJob?.cancel()
        val state = _uiState.value
        val category = state.category ?: return
        val result = QuizAttemptResult(
            categoryId = category.id,
            correctCount = state.correctCount,
            wrongCount = state.wrongCount,
            totalQuestions = state.questions.size,
            pointsEarned = state.score,
            timeTakenSeconds = state.elapsedSeconds,
            completedAtEpochMillis = System.currentTimeMillis(),
        )
        _uiState.value = state.copy(isFinished = true, result = result)
        viewModelScope.launch {
            prefsRepository.recordAttempt(result)
        }
    }

    fun replayQuiz() {
        val category = _uiState.value.category ?: return
        loadCategory(category.id)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}