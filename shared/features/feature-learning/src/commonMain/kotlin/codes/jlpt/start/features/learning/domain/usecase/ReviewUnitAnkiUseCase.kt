package codes.jlpt.start.features.learning.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.learning.domain.model.LearningAnkiRating
import codes.jlpt.start.features.learning.domain.model.LearningAnkiReviewResult
import codes.jlpt.start.features.learning.domain.repository.LearningRepository

class ReviewUnitAnkiUseCase(
    private val repository: LearningRepository,
) {
    suspend operator fun invoke(
        unitId: Long,
        cardId: Long,
        rating: LearningAnkiRating,
        responseTimeMs: Long? = null,
    ): DomainResult<LearningAnkiReviewResult> {
        return repository.reviewUnitAnki(
            unitId = unitId,
            cardId = cardId,
            rating = rating,
            responseTimeMs = responseTimeMs,
        )
    }
}

