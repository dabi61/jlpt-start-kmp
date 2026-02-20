package codes.jlpt.start.features.learning.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.learning.domain.model.LearningUnitType
import codes.jlpt.start.features.learning.domain.model.UnitSummary
import codes.jlpt.start.features.learning.domain.repository.LearningRepository

class GetLessonUnitsUseCase(
    private val repository: LearningRepository,
) {
    suspend operator fun invoke(
        lessonId: Long?,
        unitType: LearningUnitType? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<List<UnitSummary>> {
        return repository.getUnits(
            lessonId = lessonId,
            unitType = unitType,
            page = page,
            pageSize = pageSize.coerceIn(1, 100),
        )
    }
}
