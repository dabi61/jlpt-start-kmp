package codes.jlpt.start.features.practice.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.practice.domain.model.PracticeAttempt
import codes.jlpt.start.features.practice.domain.repository.PracticeRepository

class SubmitPracticeAttemptUseCase(
    private val repository: PracticeRepository,
) {
    suspend operator fun invoke(
        attemptId: Long,
    ): DomainResult<PracticeAttempt> {
        return repository.submitAttempt(attemptId = attemptId)
    }
}

