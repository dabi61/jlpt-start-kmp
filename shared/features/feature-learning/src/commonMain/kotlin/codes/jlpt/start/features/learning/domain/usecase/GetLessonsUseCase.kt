package codes.jlpt.start.features.learning.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.learning.domain.model.LessonSummary
import codes.jlpt.start.features.learning.domain.repository.LearningRepository

class GetLessonsUseCase(
    private val repository: LearningRepository,
) {
    suspend operator fun invoke(
        level: String? = null,
        search: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<List<LessonSummary>> {
        return repository.getLessons(
            level = level,
            search = search,
            page = page,
            pageSize = pageSize.coerceIn(1, 100),
        )
    }
}
