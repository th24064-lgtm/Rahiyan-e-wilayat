package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class QuizViewModel(private val repository: QuizRepository) : ViewModel() {

    // Automatically trigger seed on launch
    init {
        viewModelScope.launch {
            repository.seedIfNeeded()
        }
    }

    // Database Flows
    val categories: StateFlow<List<Category>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuestions: StateFlow<List<Question>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attempts: StateFlow<List<QuizAttempt>> = repository.attempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<UserProfile?> = repository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Current quiz state
    private val _currentQuizState = MutableStateFlow<QuizState>(QuizState.Idle)
    val currentQuizState: StateFlow<QuizState> = _currentQuizState.asStateFlow()

    // Add category function
    fun addCategory(name: String, description: String, iconName: String) {
        viewModelScope.launch {
            repository.insertCategory(Category(name = name, description = description, iconName = iconName))
        }
    }

    // Delete category
    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            repository.deleteCategory(id)
        }
    }

    // Add custom question
    fun addQuestion(categoryId: Int, text: String, a: String, b: String, c: String, d: String, correct: Int, explanation: String) {
        viewModelScope.launch {
            repository.insertQuestion(
                Question(
                    categoryId = categoryId,
                    questionText = text,
                    optionA = a,
                    optionB = b,
                    optionC = c,
                    optionD = d,
                    correctOption = correct,
                    explanation = explanation,
                    isCustom = true
                )
            )
        }
    }

    // Delete question
    fun deleteQuestion(id: Int) {
        viewModelScope.launch {
            repository.deleteQuestion(id)
        }
    }

    // Update Profile
    fun updateProfile(name: String, avatarSeed: String) {
        viewModelScope.launch {
            val cur = profile.value ?: UserProfile(id = 1, name = name, avatarSeed = avatarSeed)
            repository.saveProfile(cur.copy(name = name, avatarSeed = avatarSeed))
        }
    }

    // Start a quiz
    fun startQuiz(category: Category) {
        viewModelScope.launch {
            val allQuestionsList = allQuestions.value
            val filtered = allQuestionsList.filter { it.categoryId == category.id }
            if (filtered.isNotEmpty()) {
                // Shuffle questions for variety, pick up to 10
                val selected = filtered.shuffled().take(10)
                _currentQuizState.value = QuizState.Active(
                    category = category,
                    questions = selected,
                    currentIndex = 0,
                    correctAnswers = 0,
                    selectedAnswers = emptyMap()
                )
            } else {
                _currentQuizState.value = QuizState.Empty(category)
            }
        }
    }

    // Select option for current active question
    fun selectAnswer(optionIndex: Int) {
        val state = _currentQuizState.value
        if (state is QuizState.Active) {
            val updatedSelection = state.selectedAnswers.toMutableMap()
            updatedSelection[state.currentIndex] = optionIndex
            _currentQuizState.value = state.copy(selectedAnswers = updatedSelection)
        }
    }

    // Next question or finish quiz
    fun nextQuestion() {
        val state = _currentQuizState.value
        if (state is QuizState.Active) {
            if (state.currentIndex < state.questions.size - 1) {
                _currentQuizState.value = state.copy(currentIndex = state.currentIndex + 1)
            } else {
                completeQuiz(state)
            }
        }
    }

    // Previous question and navigation back
    fun prevQuestion() {
        val state = _currentQuizState.value
        if (state is QuizState.Active && state.currentIndex > 0) {
            _currentQuizState.value = state.copy(currentIndex = state.currentIndex - 1)
        }
    }

    private fun completeQuiz(state: QuizState.Active) {
        viewModelScope.launch {
            var correctCount = 0
            state.questions.forEachIndexed { idx, question ->
                val selected = state.selectedAnswers[idx]
                if (selected == question.correctOption) {
                    correctCount++
                }
            }
            val percentage = (correctCount.toFloat() / state.questions.size) * 100f
            
            val attempt = QuizAttempt(
                categoryName = state.category.name,
                correctCount = correctCount,
                totalQuestions = state.questions.size,
                percentage = percentage
            )
            repository.insertAttempt(attempt)
            
            _currentQuizState.value = QuizState.Finished(
                category = state.category,
                questions = state.questions,
                correctCount = correctCount,
                totalQuestions = state.questions.size,
                percentage = percentage,
                selectedAnswers = state.selectedAnswers
            )
        }
    }

    // Reset current quiz back to idle
    fun resetQuiz() {
        _currentQuizState.value = QuizState.Idle
    }

    // Clear score history
    fun clearScores() {
        viewModelScope.launch {
            repository.clearAttempts()
        }
    }
}

sealed class QuizState {
    object Idle : QuizState()
    data class Empty(val category: Category) : QuizState()
    data class Active(
        val category: Category,
        val questions: List<Question>,
        val currentIndex: Int,
        val correctAnswers: Int,
        val selectedAnswers: Map<Int, Int> // Map of index to chosen option 0..3
    ) : QuizState()
    data class Finished(
        val category: Category,
        val questions: List<Question>,
        val correctCount: Int,
        val totalQuestions: Int,
        val percentage: Float,
        val selectedAnswers: Map<Int, Int>
    ) : QuizState()
}

// ViewModel Factory
class QuizViewModelFactory(private val repository: QuizRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuizViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
