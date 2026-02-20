package codes.jlpt.start.features.practice.presentation.reducer

import codes.jlpt.start.core.domain.error.UiError
import codes.jlpt.start.features.practice.domain.model.PracticeAttempt
import codes.jlpt.start.features.practice.domain.model.PracticeAttemptStatus
import codes.jlpt.start.features.practice.domain.model.PracticeQuestion
import codes.jlpt.start.features.practice.presentation.contract.PracticeResult
import codes.jlpt.start.features.practice.presentation.contract.PracticeState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class PracticeReducerTest {
    private val reducer = PracticeReducer()

    @Test
    fun loadingAttempt_setsLoadingAndClearsError() {
        val reduced = reducer.reduce(
            PracticeState(error = UiError("old")),
            PracticeResult.LoadingAttempt,
        )

        assertEquals(true, reduced.isLoadingAttempt)
        assertNull(reduced.error)
    }

    @Test
    fun attemptReady_setsAttemptIdAndStopsLoading() {
        val attempt = PracticeAttempt(
            id = 77L,
            level = "N3",
            examId = 5L,
            status = PracticeAttemptStatus.InProgress,
            totalItems = 30,
            answeredItems = 0,
            correctItems = 0,
            score = null,
            durationMs = null,
            startedAt = null,
            submittedAt = null,
        )

        val reduced = reducer.reduce(
            PracticeState(isLoadingAttempt = true),
            PracticeResult.AttemptReady(attempt),
        )

        assertFalse(reduced.isLoadingAttempt)
        assertEquals(77L, reduced.attemptId)
    }

    @Test
    fun answerSelected_updatesSelectedAnswers() {
        val reduced = reducer.reduce(
            PracticeState(),
            PracticeResult.AnswerSelected(questionItemId = 101L, selectedAnswer = 3),
        )

        assertEquals(3, reduced.selectedAnswers[101L])
    }

    @Test
    fun moveNextAndPrevious_clampWithinQuestionBounds() {
        val state = PracticeState(
            questions = listOf(
                PracticeQuestion(questionItemId = 1),
                PracticeQuestion(questionItemId = 2),
            ),
            currentIndex = 1,
        )

        val movedNext = reducer.reduce(state, PracticeResult.MoveNext)
        val movedPrevious = reducer.reduce(movedNext, PracticeResult.MovePrevious)
        val movedPreviousAgain = reducer.reduce(movedPrevious, PracticeResult.MovePrevious)

        assertEquals(1, movedNext.currentIndex)
        assertEquals(0, movedPrevious.currentIndex)
        assertEquals(0, movedPreviousAgain.currentIndex)
    }

    @Test
    fun timeTicked_neverGoesBelowZero() {
        val reduced = reducer.reduce(
            PracticeState(remainingMs = 1_000L),
            PracticeResult.TimeTicked(deltaMs = 2_000L),
        )

        assertEquals(0L, reduced.remainingMs)
    }
}

