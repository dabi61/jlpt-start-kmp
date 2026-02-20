package codes.jlpt.start.features.learning.data.repository

import codes.jlpt.start.core.domain.error.DomainError
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.features.learning.data.dto.AnkiReviewRequest
import codes.jlpt.start.features.learning.data.dto.ProgressUpsertRequest
import codes.jlpt.start.features.learning.data.mapper.AnkiRatingMapper
import codes.jlpt.start.features.learning.data.mapper.ProgressStatusMapper
import codes.jlpt.start.features.learning.data.mapper.UnitTypeMapper
import codes.jlpt.start.features.learning.data.mapper.toLearningAnkiNext
import codes.jlpt.start.features.learning.data.mapper.toLearningAnkiReviewResult
import codes.jlpt.start.features.learning.data.mapper.toLearningAnkiStatsPayload
import codes.jlpt.start.features.learning.data.mapper.toLearningProgressEntry
import codes.jlpt.start.features.learning.data.mapper.toDomain
import codes.jlpt.start.features.learning.data.remote.LearningApi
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
import codes.jlpt.start.features.learning.domain.repository.LearningRepository

class LearningRepositoryImpl(
    private val api: LearningApi,
) : LearningRepository {

    override suspend fun getLessons(
        level: String?,
        search: String?,
        page: Int,
        pageSize: Int,
    ): DomainResult<List<LessonSummary>> {
        return when (val result = api.getLessons(level, search, page, pageSize)) {
            is ApiResult.Success -> DomainResult.Success(result.value.results.map { it.toDomain() })
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getUnits(
        lessonId: Long?,
        unitType: LearningUnitType?,
        page: Int,
        pageSize: Int,
    ): DomainResult<List<UnitSummary>> {
        return when (
            val result = api.getUnits(
                lessonId = lessonId,
                unitType = UnitTypeMapper.toQuery(unitType),
                page = page,
                pageSize = pageSize,
            )
        ) {
            is ApiResult.Success -> DomainResult.Success(result.value.results.map { it.toDomain() })
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getProgress(
        page: Int,
        pageSize: Int,
    ): DomainResult<List<LearningProgressEntry>> {
        return when (val result = api.getProgress(page = page, pageSize = pageSize)) {
            is ApiResult.Success -> DomainResult.Success(result.value.results.map { it.toLearningProgressEntry() })
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getUnitDetail(
        unitId: Long,
        unitType: LearningUnitType?,
        page: Int,
        pageSize: Int,
    ): DomainResult<UnitDetail> {
        return when (
            val result = api.getUnitDetail(
                unitId = unitId,
                unitType = UnitTypeMapper.toQuery(unitType),
                page = page,
                pageSize = pageSize,
            )
        ) {
            is ApiResult.Success -> {
                val items = result.value.results.map { it.toDomain() }
                val first = result.value.results.firstOrNull()
                DomainResult.Success(
                    UnitDetail(
                        unitId = unitId,
                        title = first?.title?.ifBlank { "Unit #$unitId" } ?: "Unit #$unitId",
                        type = UnitTypeMapper.fromRaw(first?.unitType),
                        items = items,
                    )
                )
            }

            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun upsertProgress(
        unitId: Long,
        status: LearningProgressStatus,
        score: Int?,
    ): DomainResult<ProgressUpsertResult> {
        val request = ProgressUpsertRequest(
            unitId = unitId,
            status = ProgressStatusMapper.toApiValue(status),
            score = score,
        )

        return when (val result = api.upsertProgress(request)) {
            is ApiResult.Success -> DomainResult.Success(result.value.toDomain())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getUnitAnkiNext(
        unitId: Long,
        includeFuture: Boolean,
    ): DomainResult<LearningAnkiNext> {
        return when (
            val result = api.getUnitAnkiNext(
                unitId = unitId,
                includeFuture = includeFuture,
            )
        ) {
            is ApiResult.Success -> DomainResult.Success(result.value.toLearningAnkiNext(defaultUnitId = unitId))
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun reviewUnitAnki(
        unitId: Long,
        cardId: Long,
        rating: LearningAnkiRating,
        responseTimeMs: Long?,
    ): DomainResult<LearningAnkiReviewResult> {
        val request = AnkiReviewRequest(
            cardId = cardId,
            rating = AnkiRatingMapper.toApiValue(rating),
            responseTimeMs = responseTimeMs,
        )

        return when (
            val result = api.reviewUnitAnki(
                unitId = unitId,
                request = request,
            )
        ) {
            is ApiResult.Success -> DomainResult.Success(result.value.toLearningAnkiReviewResult())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getUnitAnkiStats(
        unitId: Long,
    ): DomainResult<LearningAnkiStats> {
        return when (val result = api.getUnitAnkiStats(unitId = unitId)) {
            is ApiResult.Success -> DomainResult.Success(result.value.toLearningAnkiStatsPayload())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    private fun ApiResult.Failure.toDomainError(): DomainError {
        return when (code) {
            400, 422 -> DomainError.Validation(message)
            401 -> DomainError.Unauthorized(message)
            403 -> DomainError.Forbidden(message)
            404 -> DomainError.NotFound(message)
            409 -> DomainError.Conflict(message)
            in 500..599 -> DomainError.Server(message)
            null -> DomainError.Network(message)
            else -> DomainError.Unknown(message)
        }
    }
}
