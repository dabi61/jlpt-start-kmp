package codes.jlpt.start.features.learning.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.learning.domain.model.LearningAnkiNext
import codes.jlpt.start.features.learning.domain.repository.LearningRepository

class GetUnitAnkiNextUseCase(
    private val repository: LearningRepository,
) {
    suspend operator fun invoke(
        unitId: Long,
        includeFuture: Boolean = true,
    ): DomainResult<LearningAnkiNext> {
        return repository.getUnitAnkiNext(
            unitId = unitId,
            includeFuture = includeFuture,
        )
    }
}

