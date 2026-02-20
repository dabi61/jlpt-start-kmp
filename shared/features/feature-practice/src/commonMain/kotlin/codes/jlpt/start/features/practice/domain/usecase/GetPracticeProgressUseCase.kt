package codes.jlpt.start.features.practice.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.practice.domain.model.PracticeProgressSummary
import codes.jlpt.start.features.practice.domain.repository.PracticeRepository

class GetPracticeProgressUseCase(
    private val repository: PracticeRepository,
) {
    suspend operator fun invoke(
        level: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<List<PracticeProgressSummary>> {
        return repository.getProgress(
            level = level,
            page = page,
            pageSize = pageSize.coerceIn(1, 100),
        )
    }
}

