package codes.jlpt.start.features.practice.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.practice.domain.model.PracticeAnswer
import codes.jlpt.start.features.practice.domain.model.PracticeAnswerInput
import codes.jlpt.start.features.practice.domain.repository.PracticeRepository

class SavePracticeAnswersUseCase(
    private val repository: PracticeRepository,
) {
    suspend operator fun invoke(
        attemptId: Long,
        answers: List<PracticeAnswerInput>,
    ): DomainResult<List<PracticeAnswer>> {
        return repository.saveAnswers(
            attemptId = attemptId,
            answers = answers,
        )
    }
}

