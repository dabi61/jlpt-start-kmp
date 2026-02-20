package codes.jlpt.start.features.learning.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import codes.jlpt.start.features.learning.domain.model.ProgressUpsertResult
import codes.jlpt.start.features.learning.domain.repository.LearningRepository

class UpsertProgressUseCase(
    private val repository: LearningRepository,
) {
    suspend operator fun invoke(
        unitId: Long,
        status: LearningProgressStatus,
        score: Int? = null,
    ): DomainResult<ProgressUpsertResult> {
        return repository.upsertProgress(unitId = unitId, status = status, score = score)
    }
}
