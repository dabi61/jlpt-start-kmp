package codes.jlpt.start.features.user.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.user.domain.model.UserProfile
import codes.jlpt.start.features.user.domain.model.UserProfileUpdate
import codes.jlpt.start.features.user.domain.repository.UserRepository

class UpdateUserProfileUseCase(
    private val repository: UserRepository,
) {
    suspend operator fun invoke(update: UserProfileUpdate): DomainResult<UserProfile> {
        return repository.updateProfile(update)
    }
}
