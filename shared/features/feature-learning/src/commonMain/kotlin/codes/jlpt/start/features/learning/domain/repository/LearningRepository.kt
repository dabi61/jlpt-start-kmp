package codes.jlpt.start.features.learning.domain.repository

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.learning.domain.model.LearningAnkiNext
import codes.jlpt.start.features.learning.domain.model.LearningAnkiRating
import codes.jlpt.start.features.learning.domain.model.LearningAnkiReviewResult
import codes.jlpt.start.features.learning.domain.model.LearningAnkiStats
import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import codes.jlpt.start.features.learning.domain.model.LearningProgressEntry
import codes.jlpt.start.features.learning.domain.model.LearningUnitType
import codes.jlpt.start.features.learning.domain.model.LessonSummary
import codes.jlpt.start.features.learning.domain.model.ProgressUpsertResult
import codes.jlpt.start.features.learning.domain.model.UnitDetail
import codes.jlpt.start.features.learning.domain.model.UnitSummary

interface LearningRepository {
    suspend fun getLessons(
        level: String?,
        search: String?,
        page: Int,
        pageSize: Int,
    ): DomainResult<List<LessonSummary>>

    suspend fun getUnits(
        lessonId: Long?,
        unitType: LearningUnitType?,
        page: Int,
        pageSize: Int,
    ): DomainResult<List<UnitSummary>>

    suspend fun getProgress(
        page: Int,
        pageSize: Int,
    ): DomainResult<List<LearningProgressEntry>>

    suspend fun getUnitDetail(
        unitId: Long,
        unitType: LearningUnitType?,
        page: Int,
        pageSize: Int,
    ): DomainResult<UnitDetail>

    suspend fun upsertProgress(
        unitId: Long,
        status: LearningProgressStatus,
        score: Int?,
    ): DomainResult<ProgressUpsertResult>

    suspend fun getUnitAnkiNext(
        unitId: Long,
        includeFuture: Boolean = true,
    ): DomainResult<LearningAnkiNext>

    suspend fun reviewUnitAnki(
        unitId: Long,
        cardId: Long,
        rating: LearningAnkiRating,
        responseTimeMs: Long? = null,
    ): DomainResult<LearningAnkiReviewResult>

    suspend fun getUnitAnkiStats(
        unitId: Long,
    ): DomainResult<LearningAnkiStats>
}
