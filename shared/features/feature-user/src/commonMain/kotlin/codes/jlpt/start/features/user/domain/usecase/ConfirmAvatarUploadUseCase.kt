package codes.jlpt.start.features.user.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.user.domain.model.AvatarInfo
import codes.jlpt.start.features.user.domain.repository.UserRepository

class ConfirmAvatarUploadUseCase(
    private val repository: UserRepository,
) {
    suspend operator fun invoke(imageId: String): DomainResult<AvatarInfo> {
        return repository.confirmAvatar(imageId)
    }
}
