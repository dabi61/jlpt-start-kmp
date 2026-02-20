package codes.jlpt.start.features.practice.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.practice.domain.model.PracticeAttempt
import codes.jlpt.start.features.practice.domain.repository.PracticeRepository
import kotlinx.serialization.json.JsonObject

class CreateOrResumePracticeAttemptUseCase(
    private val repository: PracticeRepository,
) {
    suspend operator fun invoke(
        level: String,
        examId: Long,
        resume: Boolean = true,
        metadata: JsonObject? = null,
    ): DomainResult<PracticeAttempt> {
        return repository.createOrResumeAttempt(
            level = level,
            examId = examId,
            resume = resume,
            metadata = metadata,
        )
    }
}

