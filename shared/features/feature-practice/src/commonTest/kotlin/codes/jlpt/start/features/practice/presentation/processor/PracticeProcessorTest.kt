package codes.jlpt.start.features.practice.presentation.processor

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
import codes.jlpt.start.features.practice.presentation.contract.PracticeResult
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PracticeProcessorTest {
    @Test
    fun createOrResume_success_emitsLoadingThenAttemptReady() = runBlocking {
        val attempt = PracticeAttempt(
            id = 10L,
            level = "N4",
            examId = 8L,
            status = PracticeAttemptStatus.InProgress,
            totalItems = 20,
            answeredItems = 0,
            correctItems = 0,
            score = null,
            durationMs = null,
            startedAt = null,
            submittedAt = null,
        )

        val processor = createProcessor(
            FakePracticeRepository(createResult = DomainResult.Success(attempt))
        )

        val results = mutableListOf<PracticeResult>()
        val effects = mutableListOf<PracticeEffect>()

        processor.process(
            intent = PracticeIntent.CreateOrResumeAttempt(level = "N4", examId = 8L),
            emitResult = { results += it },
            emitEffect = { effects += it },
        )

        assertEquals(PracticeResult.LoadingAttempt, results.first())
        assertEquals(PracticeResult.AttemptReady(attempt), results[1])
        assertTrue(effects.isEmpty())
    }

    @Test
    fun requestSubmit_emitsConfirmationEffect() = runBlocking {
        val processor = createProcessor(FakePracticeRepository())

        val effects = mutableListOf<PracticeEffect>()
        processor.process(
            intent = PracticeIntent.RequestSubmit,
            emitResult = {},
            emitEffect = { effects += it },
        )

        assertEquals(PracticeEffect.ShowSubmitConfirm, effects.single())
    }

    @Test
    fun confirmSubmit_preventsDuplicateSubmit() = runBlocking {
        val submittedAttempt = PracticeAttempt(
            id = 55L,
            level = "N5",
            examId = 2L,
            status = PracticeAttemptStatus.Submitted,
            totalItems = 40,
            answeredItems = 40,
            correctItems = 35,
            score = 87,
            durationMs = 90_000L,
            startedAt = null,
            submittedAt = "2026-02-20T12:00:00Z",
        )

        val fakeRepository = FakePracticeRepository(
            submitResult = DomainResult.Success(submittedAttempt),
        )
        val processor = createProcessor(fakeRepository)

        val effects = mutableListOf<PracticeEffect>()
        val results = mutableListOf<PracticeResult>()

        processor.process(
            intent = PracticeIntent.ConfirmSubmit(attemptId = 55L),
            emitResult = { results += it },
            emitEffect = { effects += it },
        )
        processor.process(
            intent = PracticeIntent.ConfirmSubmit(attemptId = 55L),
            emitResult = { results += it },
            emitEffect = { effects += it },
        )

        assertEquals(1, fakeRepository.submitCalls)
        assertTrue(results.contains(PracticeResult.SubmissionInProgress))
        assertTrue(results.contains(PracticeResult.Submitted(submittedAttempt)))
        assertTrue(effects.contains(PracticeEffect.NavigateToResult(55L)))
        assertTrue(effects.contains(PracticeEffect.ShowError("Attempt already submitted.")))
    }

    @Test
    fun saveAnswer_failure_emitsErrorAndEffect() = runBlocking {
        val processor = createProcessor(
            FakePracticeRepository(
                saveResult = DomainResult.Failure(DomainError.Network("offline")),
            )
        )

        val effects = mutableListOf<PracticeEffect>()
        val results = mutableListOf<PracticeResult>()

        processor.process(
            intent = PracticeIntent.SaveAnswer(
                attemptId = 9L,
                questionItemId = 99L,
                selectedAnswer = 1,
            ),
            emitResult = { results += it },
            emitEffect = { effects += it },
        )

        assertEquals(PracticeResult.SavingAnswer, results.first())
        assertTrue(results.any { it is PracticeResult.Error })
        assertTrue(effects.any { it == PracticeEffect.ShowError("Network error. Check your connection and retry.") })
    }

    private fun createProcessor(repository: PracticeRepository): PracticeProcessor {
        return PracticeProcessor(
            createOrResumeAttemptUseCase = CreateOrResumePracticeAttemptUseCase(repository),
            savePracticeAnswerUseCase = SavePracticeAnswerUseCase(repository),
            submitPracticeAttemptUseCase = SubmitPracticeAttemptUseCase(repository),
        )
    }
}

private class FakePracticeRepository(
    private val createResult: DomainResult<PracticeAttempt> = DomainResult.Failure(DomainError.Validation("missing")),
    private val saveResult: DomainResult<List<PracticeAnswer>> = DomainResult.Success(emptyList()),
    private val submitResult: DomainResult<PracticeAttempt> = DomainResult.Failure(DomainError.Validation("missing")),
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
    ): DomainResult<List<PracticeProgressSummary>> = DomainResult.Success(emptyList())
}
