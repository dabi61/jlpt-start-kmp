package codes.jlpt.start.features.practice.presentation.reducer

import codes.jlpt.start.core.domain.mvi.Reducer
import codes.jlpt.start.features.practice.presentation.contract.PracticeResult
import codes.jlpt.start.features.practice.presentation.contract.PracticeState

class PracticeReducer : Reducer<PracticeState, PracticeResult> {
    override fun reduce(previous: PracticeState, result: PracticeResult): PracticeState {
        return when (result) {
            PracticeResult.ClearError -> previous.copy(error = null)

            PracticeResult.LoadingAttempt -> previous.copy(
                isLoadingAttempt = true,
                error = null,
            )

            is PracticeResult.AttemptReady -> previous.copy(
                isLoadingAttempt = false,
                attemptId = result.attempt.id,
                submittedAttempt = null,
                error = null,
            )

            is PracticeResult.QuestionsSet -> previous.copy(
                questions = result.questions,
                currentIndex = previous.currentIndex.coerceIn(0, (result.questions.lastIndex).coerceAtLeast(0)),
                remainingMs = result.initialRemainingMs.coerceAtLeast(0L),
                error = null,
            )

            PracticeResult.SavingAnswer -> previous.copy(
                isSavingAnswer = true,
                error = null,
            )

            is PracticeResult.AnswerSelected -> previous.copy(
                selectedAnswers = previous.selectedAnswers + (result.questionItemId to result.selectedAnswer),
                error = null,
            )

            is PracticeResult.AnswerSaved -> previous.copy(
                isSavingAnswer = false,
                selectedAnswers = previous.selectedAnswers + result.answers.associate {
                    it.questionItemId to it.selectedAnswer
                },
                error = null,
            )

            PracticeResult.MoveNext -> previous.copy(
                currentIndex = if (previous.questions.isEmpty()) {
                    0
                } else {
                    (previous.currentIndex + 1).coerceAtMost(previous.questions.lastIndex)
                },
            )

            PracticeResult.MovePrevious -> previous.copy(
                currentIndex = if (previous.questions.isEmpty()) {
                    0
                } else {
                    (previous.currentIndex - 1).coerceAtLeast(0)
                },
            )

            is PracticeResult.TimeTicked -> previous.copy(
                remainingMs = (previous.remainingMs - result.deltaMs).coerceAtLeast(0L),
            )

            PracticeResult.SubmissionInProgress -> previous.copy(
                isSubmitting = true,
                error = null,
            )

            is PracticeResult.Submitted -> previous.copy(
                attemptId = result.attempt.id,
                isSubmitting = false,
                submittedAttempt = result.attempt,
                error = null,
            )

            is PracticeResult.Error -> previous.copy(
                isLoadingAttempt = false,
                isSavingAnswer = false,
                isSubmitting = false,
                error = result.error,
            )
        }
    }
}

