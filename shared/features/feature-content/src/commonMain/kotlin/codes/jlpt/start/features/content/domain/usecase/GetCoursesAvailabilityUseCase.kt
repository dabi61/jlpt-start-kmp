package codes.jlpt.start.features.content.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.content.domain.model.CoursesAvailability
import codes.jlpt.start.features.content.domain.repository.ContentRepository

class GetCoursesAvailabilityUseCase(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(): DomainResult<CoursesAvailability> {
        return repository.getCoursesAvailability()
    }
}
