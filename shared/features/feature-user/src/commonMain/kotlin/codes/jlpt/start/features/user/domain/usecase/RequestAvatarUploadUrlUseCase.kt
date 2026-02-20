package codes.jlpt.start.features.user.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.user.domain.model.AvatarUploadRequest
import codes.jlpt.start.features.user.domain.model.AvatarUploadSession
import codes.jlpt.start.features.user.domain.repository.UserRepository

class RequestAvatarUploadUrlUseCase(
    private val repository: UserRepository,
) {
    suspend operator fun invoke(
        contentType: String? = null,
        filename: String? = null,
    ): DomainResult<AvatarUploadSession> {
        return repository.requestAvatarUploadUrl(
            AvatarUploadRequest(
                contentType = contentType,
                filename = filename,
            )
        )
    }
}
