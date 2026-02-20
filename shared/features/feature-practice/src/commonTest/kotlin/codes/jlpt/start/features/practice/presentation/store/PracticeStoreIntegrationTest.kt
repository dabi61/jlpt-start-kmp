package codes.jlpt.start.features.practice.presentation.store

import codes.jlpt.start.core.domain.coroutine.DefaultDispatcherProvider
import codes.jlpt.start.core.domain.error.DomainError
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.practice.domain.model.PracticeAnswer
import codes.jlpt.start.features.practice.domain.model.PracticeAnswerInput
import codes.jlpt.start.features.practice.domain.model.PracticeAttempt
import codes.jlpt.start.features.practice.domain.model.PracticeAttemptStatus
import codes.jlpt.start.features.practice.domain.model.PracticeProgressSummary
import codes.jlpt.start.features.practice.domain.repository.PracticeRepository
import codes.jlpt.start.features.practice.domain.usecase.CreateOrResumePracticeAttemptUseCase
import codes.jlpt.start.features.practice.domain.usecase.SavePracticeAnswerUseCase
import codes.jlpt.start.features.practice.domain.usecase.SubmitPracticeAttemptUseCase
import codes.jlpt.start.features.practice.presentation.contract.PracticeEffect
import codes.jlpt.start.features.practice.presentation.contract.PracticeIntent
import codes.jlpt.start.features.practice.presentation.processor.PracticeProcessor
import codes.jlpt.start.features.practice.presentation.reducer.PracticeReducer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PracticeStoreIntegrationTest {
    @Test
    fun submitSequence_updatesStateAndEmitsEffects() = runBlocking {
        val inProgressAttempt = PracticeAttempt(
            id = 77L,
            level = "N5",
            examId = 1L,
            status = PracticeAttemptStatus.InProgress,
            totalItems = 20,
            answeredItems = 0,
            correctItems = 0,
            score = null,
            durationMs = null,
            startedAt = "2026-02-20T10:00:00Z",
            submittedAt = null,
        )
        val submittedAttempt = inProgressAttempt.copy(
            status = PracticeAttemptStatus.Submitted,
            answeredItems = 20,
            correctItems = 17,
            score = 85,
            submittedAt = "2026-02-20T10:30:00Z",
        )

        val repository = FakeStorePracticeRepository(
            createResult = DomainResult.Success(inProgressAttempt),
            saveResult = DomainResult.Success(
                listOf(
                    PracticeAnswer(
                        questionItemId = 1001L,
                        selectedAnswer = 2,
                        correctAnswer = 2,
                        isCorrect = true,
                    )
                )
            ),
            submitResult = DomainResult.Success(submittedAttempt),
        )

        val store = createStore(repository)
        val effects = mutableListOf<PracticeEffect>()
        val effectJob = collectEffects(store, effects)
        try {
            delay(20L)

            store.dispatch(PracticeIntent.CreateOrResumeAttempt(level = "N5", examId = 1L))
            waitUntil {
                val state = store.state.value
                state.attemptId == 77L && !state.isLoadingAttempt
            }

            store.dispatch(
                PracticeIntent.SaveAnswer(
                    attemptId = 77L,
                    questionItemId = 1001L,
                    selectedAnswer = 2,
                    responseTimeMs = 1_500L,
                )
            )
            waitUntil {
                val state = store.state.value
                state.selectedAnswers[1001L] == 2 && !state.isSavingAnswer
            }

            store.dispatch(PracticeIntent.RequestSubmit)
            waitUntil { effects.contains(PracticeEffect.ShowSubmitConfirm) }

            store.dispatch(PracticeIntent.ConfirmSubmit(attemptId = 77L))
            waitUntil {
                val state = store.state.value
                state.submittedAttempt?.id == 77L && !state.isSubmitting
            }
            waitUntil { effects.contains(PracticeEffect.NavigateToResult(77L)) }

            assertEquals(1, repository.submitCalls)
            assertTrue(effects.contains(PracticeEffect.NavigateToResult(77L)))
            assertEquals(85, store.state.value.submittedAttempt?.score)
            assertEquals(2, store.state.value.selectedAnswers[1001L])
        } finally {
            effectJob.cancel()
            store.clear()
        }
    }

    private fun createStore(repository: PracticeRepository): PracticeStore {
        return PracticeStore(
            reducer = PracticeReducer(),
            processor = PracticeProcessor(
                createOrResumeAttemptUseCase = CreateOrResumePracticeAttemptUseCase(repository),
                savePracticeAnswerUseCase = SavePracticeAnswerUseCase(repository),
                submitPracticeAttemptUseCase = SubmitPracticeAttemptUseCase(repository),
            ),
            dispatcherProvider = DefaultDispatcherProvider(),
        )
    }

    private fun CoroutineScope.collectEffects(
        store: PracticeStore,
        effects: MutableList<PracticeEffect>,
    ): Job {
        return launch {
            store.effects.collect { effect ->
                effects += effect
            }
        }
    }

    private suspend fun waitUntil(
        timeoutMs: Long = 5_000L,
        condition: () -> Boolean,
    ) {
        withTimeout(timeoutMs) {
            while (!condition()) {
                delay(10L)
            }
        }
    }
}

private class FakeStorePracticeRepository(
    private val createResult: DomainResult<PracticeAttempt>,
    private val saveResult: DomainResult<List<PracticeAnswer>>,
    private val submitResult: DomainResult<PracticeAttempt>,
) : PracticeRepository {
    var submitCalls: Int = 0

    override suspend fun createOrResumeAttempt(
        level: String,
        examId: Long,
        resume: Boolean,
        metadata: JsonObject?,
    ): DomainResult<PracticeAttempt> = createResult

    override suspend fun saveAnswer(
        attemptId: Long,
        answer: PracticeAnswerInput,
    ): DomainResult<List<PracticeAnswer>> = saveResult

    override suspend fun saveAnswers(
        attemptId: Long,
        answers: List<PracticeAnswerInput>,
    ): DomainResult<List<PracticeAnswer>> = saveResult

    override suspend fun submitAttempt(
        attemptId: Long,
    ): DomainResult<PracticeAttempt> {
        submitCalls += 1
        return submitResult
    }

    override suspend fun abandonAttempt(
        attemptId: Long,
    ): DomainResult<Unit> = DomainResult.Success(Unit)

    override suspend fun getProgress(
        level: String?,
        page: Int,
        pageSize: Int,
    ): DomainResult<List<PracticeProgressSummary>> {
        return DomainResult.Failure(DomainError.Unknown("not needed"))
    }
}
