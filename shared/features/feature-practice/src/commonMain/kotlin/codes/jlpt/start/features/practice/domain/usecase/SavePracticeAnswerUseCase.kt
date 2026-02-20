package codes.jlpt.start.features.practice.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.practice.domain.model.PracticeAnswer
import codes.jlpt.start.features.practice.domain.model.PracticeAnswerInput
import codes.jlpt.start.features.practice.domain.repository.PracticeRepository

class SavePracticeAnswerUseCase(
    private val repository: PracticeRepository,
) {
    suspend operator fun invoke(
        attemptId: Long,
        answer: PracticeAnswerInput,
    ): DomainResult<List<PracticeAnswer>> {
        return repository.saveAnswer(
            attemptId = attemptId,
            answer = answer,
        )
    }
}

