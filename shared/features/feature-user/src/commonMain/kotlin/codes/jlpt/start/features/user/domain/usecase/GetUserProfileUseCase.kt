package codes.jlpt.start.features.user.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.user.domain.model.UserProfile
import codes.jlpt.start.features.user.domain.repository.UserRepository

class GetUserProfileUseCase(
    private val repository: UserRepository,
) {
    suspend operator fun invoke(): DomainResult<UserProfile> {
        return repository.getProfile()
    }
}
