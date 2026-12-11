package com.example.codebloom.ui.quiz

import androidx.lifecycle.ViewModel
import com.example.codebloom.data.model.QuestionModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class QuizStatus { PLAYING, VICTORY, FAILED }

data class QuizUiState(
    val chapterNumber: Int = 1,
    val questions: List<QuestionModel> = emptyList(),
    val currentIndex: Int = 0,
    val currentStage: Int = 1,
    val lives: Int = 3,
    val earnedXp: Int = 0,
    val correctCount: Int = 0,
    val lastSelectedIndex: Int? = null,
    val isLastCorrect: Boolean? = null,
    val isAnswering: Boolean = false,
    val resultSaved: Boolean = false,
    val status: QuizStatus = QuizStatus.PLAYING
) {
    val currentQuestion: QuestionModel? get() = questions.getOrNull(currentIndex)
}

class QuizViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    fun startChapter(chapterNumber: Int, questions: List<QuestionModel>) {
        if (chapterNumber !in 1..3 || questions.isEmpty()) return
        _uiState.value = QuizUiState(chapterNumber = chapterNumber, questions = questions)
    }

    /** Returns null when the tap is invalid or another answer is still being shown. */
    fun submitAnswer(selectedIndex: Int): Boolean? {
        val state = _uiState.value
        val question = state.currentQuestion ?: return null
        if (state.status != QuizStatus.PLAYING || state.isAnswering) return null
        if (selectedIndex !in question.options.indices || question.correctIndex !in question.options.indices) return null

        val correct = selectedIndex == question.correctIndex
        _uiState.update {
            if (correct) {
                val count = it.correctCount + 1
                it.copy(
                    earnedXp = it.earnedXp + 100,
                    correctCount = count,
                    currentStage = (count + 1).coerceIn(1, 5),
                    lastSelectedIndex = selectedIndex,
                    isLastCorrect = true,
                    isAnswering = true
                )
            } else {
                val lives = (it.lives - 1).coerceAtLeast(0)
                it.copy(
                    lives = lives,
                    lastSelectedIndex = selectedIndex,
                    isLastCorrect = false,
                    isAnswering = true,
                    status = if (lives == 0) QuizStatus.FAILED else QuizStatus.PLAYING
                )
            }
        }
        return correct
    }

    /** Advances after the correct-answer animation; the completion bonus is granted once. */
    fun proceedAfterCorrect() {
        _uiState.update { state ->
            if (!state.isAnswering || state.isLastCorrect != true) return@update state
            val nextIndex = state.currentIndex + 1
            if (nextIndex >= state.questions.size) {
                state.copy(
                    earnedXp = state.earnedXp + 100,
                    currentStage = 5,
                    isAnswering = false,
                    status = QuizStatus.VICTORY
                )
            } else {
                state.copy(
                    currentIndex = nextIndex,
                    currentStage = (state.correctCount + 1).coerceIn(1, 4),
                    lastSelectedIndex = null,
                    isLastCorrect = null,
                    isAnswering = false
                )
            }
        }
    }

    fun clearWrongFeedback() {
        _uiState.update { state ->
            if (state.status != QuizStatus.PLAYING || state.isLastCorrect != false) state
            else state.copy(lastSelectedIndex = null, isLastCorrect = null, isAnswering = false)
        }
    }

    fun markResultSaved(): Boolean {
        if (_uiState.value.resultSaved) return false
        _uiState.update { it.copy(resultSaved = true) }
        return true
    }

    fun resetResultSaved() {
        _uiState.update { it.copy(resultSaved = false) }
    }
}
