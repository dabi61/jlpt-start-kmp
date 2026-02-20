package codes.jlpt.start.features.practice.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.practice.domain.repository.PracticeRepository

class AbandonPracticeAttemptUseCase(
    private val repository: PracticeRepository,
) {
    suspend operator fun invoke(
        attemptId: Long,
    ): DomainResult<Unit> {
        return repository.abandonAttempt(attemptId = attemptId)
    }
}

