package codes.jlpt.start.features.practice.presentation.contract

import codes.jlpt.start.core.domain.error.UiError
import codes.jlpt.start.core.domain.mvi.MviEffect
import codes.jlpt.start.core.domain.mvi.MviIntent
import codes.jlpt.start.core.domain.mvi.MviResult
import codes.jlpt.start.core.domain.mvi.MviState
import codes.jlpt.start.features.practice.domain.model.PracticeAnswer
import codes.jlpt.start.features.practice.domain.model.PracticeAttempt
import codes.jlpt.start.features.practice.domain.model.PracticeQuestion

sealed interface PracticeIntent : MviIntent {
    data class CreateOrResumeAttempt(
        val level: String,
        val examId: Long,
        val resume: Boolean = true,
    ) : PracticeIntent

    data class SetQuestions(
        val questions: List<PracticeQuestion>,
        val initialRemainingMs: Long = 0L,
    ) : PracticeIntent

    data class SaveAnswer(
        val attemptId: Long,
        val questionItemId: Long,
        val selectedAnswer: Int,
        val responseTimeMs: Long? = null,
    ) : PracticeIntent

    data object NextQuestion : PracticeIntent
    data object PreviousQuestion : PracticeIntent

    data object RequestSubmit : PracticeIntent
    data class ConfirmSubmit(val attemptId: Long) : PracticeIntent

    data class TickTimer(val deltaMs: Long) : PracticeIntent
    data object ClearError : PracticeIntent
}

data class PracticeState(
    val attemptId: Long? = null,
    val questions: List<PracticeQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Long, Int> = emptyMap(),
    val remainingMs: Long = 0L,
    val isLoadingAttempt: Boolean = false,
    val isSavingAnswer: Boolean = false,
    val isSubmitting: Boolean = false,
    val submittedAttempt: PracticeAttempt? = null,
    val error: UiError? = null,
) : MviState

sealed interface PracticeEffect : MviEffect {
    data class NavigateToResult(val attemptId: Long) : PracticeEffect
    data object ShowSubmitConfirm : PracticeEffect
    data class ShowError(val message: String) : PracticeEffect
}

sealed interface PracticeResult : MviResult {
    data object LoadingAttempt : PracticeResult
    data class AttemptReady(val attempt: PracticeAttempt) : PracticeResult

    data class QuestionsSet(
        val questions: List<PracticeQuestion>,
        val initialRemainingMs: Long,
    ) : PracticeResult

    data object SavingAnswer : PracticeResult
    data class AnswerSelected(
        val questionItemId: Long,
        val selectedAnswer: Int,
    ) : PracticeResult
    data class AnswerSaved(val answers: List<PracticeAnswer>) : PracticeResult

    data object MoveNext : PracticeResult
    data object MovePrevious : PracticeResult
    data class TimeTicked(val deltaMs: Long) : PracticeResult

    data object SubmissionInProgress : PracticeResult
    data class Submitted(val attempt: PracticeAttempt) : PracticeResult

    data class Error(val error: UiError) : PracticeResult
    data object ClearError : PracticeResult
}

