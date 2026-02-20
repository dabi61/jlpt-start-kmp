package codes.jlpt.start.features.learning.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.learning.domain.model.LearningAnkiStats
import codes.jlpt.start.features.learning.domain.repository.LearningRepository

class GetUnitAnkiStatsUseCase(
    private val repository: LearningRepository,
) {
    suspend operator fun invoke(
        unitId: Long,
    ): DomainResult<LearningAnkiStats> {
        return repository.getUnitAnkiStats(unitId = unitId)
    }
}

