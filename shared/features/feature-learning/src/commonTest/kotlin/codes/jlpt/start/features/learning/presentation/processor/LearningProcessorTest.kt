package codes.jlpt.start.features.learning.presentation.processor

import codes.jlpt.start.core.domain.error.DomainError
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.learning.domain.model.LearningAnkiNext
import codes.jlpt.start.features.learning.domain.model.LearningAnkiRating
import codes.jlpt.start.features.learning.domain.model.LearningAnkiReviewResult
import codes.jlpt.start.features.learning.domain.model.LearningAnkiStats
import codes.jlpt.start.features.learning.domain.model.LearningProgressEntry
import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import codes.jlpt.start.features.learning.domain.model.LearningUnitType
import codes.jlpt.start.features.learning.domain.model.LessonSummary
import codes.jlpt.start.features.learning.domain.model.ProgressUpsertResult
import codes.jlpt.start.features.learning.domain.model.UnitDetail
import codes.jlpt.start.features.learning.domain.model.UnitSummary
import codes.jlpt.start.features.learning.domain.repository.LearningRepository
import codes.jlpt.start.features.learning.domain.usecase.GetLessonUnitsUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetLearningProgressUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetLessonsUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetUnitDetailUseCase
import codes.jlpt.start.features.learning.domain.usecase.UpsertProgressUseCase
import codes.jlpt.start.features.learning.presentation.contract.LearningEffect
import codes.jlpt.start.features.learning.presentation.contract.LearningIntent
import codes.jlpt.start.features.learning.presentation.contract.LearningResult
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LearningProcessorTest {
    @Test
    fun loadHome_success_emitsHomeLoadedWithProgress() = runBlocking {
        val lessons = listOf(
            LessonSummary(
                id = 10,
                title = "Lesson 10",
                description = "desc",
                level = "N5",
                totalUnits = 8,
                completedUnits = 3,
                progressPercent = 38,
            )
        )
        val progress = listOf(
            LearningProgressEntry(
                id = 1,
                unitId = 101,
                lessonId = 10,
                progressPercent = 80,
                status = LearningProgressStatus.InProgress,
                score = 75,
            )
        )

        val processor = createProcessor(
            FakeLearningRepository(
                lessonsResult = DomainResult.Success(lessons),
                progressResult = DomainResult.Success(progress),
            )
        )

        val results = mutableListOf<LearningResult>()
        val effects = mutableListOf<LearningEffect>()

        processor.process(
            intent = LearningIntent.LoadHome(level = "N5"),
            emitResult = { results += it },
            emitEffect = { effects += it },
        )

        assertEquals(LearningResult.LoadingHome, results.first())
        assertEquals(LearningResult.HomeLoaded(lessons, progress), results[1])
        assertTrue(effects.isEmpty())
    }

    @Test
    fun loadHome_whenProgressFails_keepsLessonsAndShowsMessage() = runBlocking {
        val lessons = listOf(
            LessonSummary(
                id = 11,
                title = "Lesson 11",
                description = "",
                level = "N4",
                totalUnits = 5,
                completedUnits = 1,
                progressPercent = 20,
            )
        )

        val processor = createProcessor(
            FakeLearningRepository(
                lessonsResult = DomainResult.Success(lessons),
                progressResult = DomainResult.Failure(DomainError.Network("offline")),
            )
        )

        val results = mutableListOf<LearningResult>()
        val effects = mutableListOf<LearningEffect>()

        processor.process(
            intent = LearningIntent.LoadHome(),
            emitResult = { results += it },
            emitEffect = { effects += it },
        )

        assertEquals(LearningResult.LoadingHome, results.first())
        assertEquals(LearningResult.HomeLoaded(lessons, emptyList()), results[1])
        assertEquals(1, effects.size)
        assertEquals(
            LearningEffect.ShowMessage("Network error. Check your connection and retry."),
            effects.first(),
        )
    }

    @Test
    fun saveProgress_created_emitsCreatedMessage() = runBlocking {
        val saved = ProgressUpsertResult(
            unitId = 501,
            status = LearningProgressStatus.Completed,
            score = 100,
            created = true,
            message = "created",
        )

        val processor = createProcessor(
            FakeLearningRepository(
                upsertResult = DomainResult.Success(saved),
            )
        )

        val results = mutableListOf<LearningResult>()
        val effects = mutableListOf<LearningEffect>()

        processor.process(
            intent = LearningIntent.SaveProgress(
                unitId = 501,
                status = LearningProgressStatus.Completed,
                score = 100,
            ),
            emitResult = { results += it },
            emitEffect = { effects += it },
        )

        assertEquals(LearningResult.SavingProgress, results.first())
        assertEquals(LearningResult.ProgressSaved(saved), results[1])
        assertEquals(
            LearningEffect.ShowMessage("Progress created successfully."),
            effects.first(),
        )
    }

    private fun createProcessor(repository: LearningRepository): LearningProcessor {
        return LearningProcessor(
            getLessonsUseCase = GetLessonsUseCase(repository),
            getLearningProgressUseCase = GetLearningProgressUseCase(repository),
            getLessonUnitsUseCase = GetLessonUnitsUseCase(repository),
            getUnitDetailUseCase = GetUnitDetailUseCase(repository),
            upsertProgressUseCase = UpsertProgressUseCase(repository),
        )
    }
}

private class FakeLearningRepository(
    private val lessonsResult: DomainResult<List<LessonSummary>> = DomainResult.Success(emptyList()),
    private val unitsResult: DomainResult<List<UnitSummary>> = DomainResult.Success(emptyList()),
    private val progressResult: DomainResult<List<LearningProgressEntry>> = DomainResult.Success(emptyList()),
    private val unitDetailResult: DomainResult<UnitDetail> = DomainResult.Failure(DomainError.NotFound("not found")),
    private val upsertResult: DomainResult<ProgressUpsertResult> = DomainResult.Failure(DomainError.Validation("invalid")),
) : LearningRepository {
    override suspend fun getLessons(
        level: String?,
        search: String?,
        page: Int,
        pageSize: Int,
    ): DomainResult<List<LessonSummary>> = lessonsResult

    override suspend fun getUnits(
        lessonId: Long?,
        unitType: LearningUnitType?,
        page: Int,
        pageSize: Int,
    ): DomainResult<List<UnitSummary>> = unitsResult

    override suspend fun getProgress(
        page: Int,
        pageSize: Int,
    ): DomainResult<List<LearningProgressEntry>> = progressResult

    override suspend fun getUnitDetail(
        unitId: Long,
        unitType: LearningUnitType?,
        page: Int,
        pageSize: Int,
    ): DomainResult<UnitDetail> = unitDetailResult

    override suspend fun upsertProgress(
        unitId: Long,
        status: LearningProgressStatus,
        score: Int?,
    ): DomainResult<ProgressUpsertResult> = upsertResult

    override suspend fun getUnitAnkiNext(
        unitId: Long,
        includeFuture: Boolean,
    ): DomainResult<LearningAnkiNext> = DomainResult.Failure(DomainError.NotFound("not found"))

    override suspend fun reviewUnitAnki(
        unitId: Long,
        cardId: Long,
        rating: LearningAnkiRating,
        responseTimeMs: Long?,
    ): DomainResult<LearningAnkiReviewResult> = DomainResult.Failure(DomainError.NotFound("not found"))

    override suspend fun getUnitAnkiStats(unitId: Long): DomainResult<LearningAnkiStats> {
        return DomainResult.Failure(DomainError.NotFound("not found"))
    }
}
