package codes.jlpt.start.features.learning.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.learning.domain.model.LearningUnitType
import codes.jlpt.start.features.learning.domain.model.UnitDetail
import codes.jlpt.start.features.learning.domain.repository.LearningRepository

class GetUnitDetailUseCase(
    private val repository: LearningRepository,
) {
    suspend operator fun invoke(
        unitId: Long,
        unitType: LearningUnitType? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<UnitDetail> {
        return repository.getUnitDetail(
            unitId = unitId,
            unitType = unitType,
            page = page,
            pageSize = pageSize.coerceIn(1, 100),
        )
    }
}
