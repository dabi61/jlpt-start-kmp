package codes.jlpt.start.features.user.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.user.domain.model.UserStats
import codes.jlpt.start.features.user.domain.repository.UserRepository

class GetUserStatsUseCase(
    private val repository: UserRepository,
) {
    suspend operator fun invoke(): DomainResult<UserStats> {
        return repository.getStats()
    }
}
