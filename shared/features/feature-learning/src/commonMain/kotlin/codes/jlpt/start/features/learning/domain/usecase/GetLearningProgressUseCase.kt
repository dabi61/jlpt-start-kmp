package codes.jlpt.start.features.learning.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.learning.domain.model.LearningProgressEntry
import codes.jlpt.start.features.learning.domain.repository.LearningRepository

class GetLearningProgressUseCase(
    private val repository: LearningRepository,
) {
    suspend operator fun invoke(
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<List<LearningProgressEntry>> {
        return repository.getProgress(
            page = page,
            pageSize = pageSize.coerceIn(1, 100),
        )
    }
}
