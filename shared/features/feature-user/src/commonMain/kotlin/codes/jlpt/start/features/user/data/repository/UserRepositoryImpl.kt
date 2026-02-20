package codes.jlpt.start.features.user.data.repository

import codes.jlpt.start.core.domain.error.DomainError
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.features.user.data.mapper.imageIdPayload
import codes.jlpt.start.features.user.data.mapper.toDomain
import codes.jlpt.start.features.user.data.mapper.toPatchPayload
import codes.jlpt.start.features.user.data.mapper.toUploadUrlPayload
import codes.jlpt.start.features.user.data.remote.UserApi
import codes.jlpt.start.features.user.domain.model.AvatarInfo
import codes.jlpt.start.features.user.domain.model.AvatarUploadRequest
import codes.jlpt.start.features.user.domain.model.AvatarUploadSession
import codes.jlpt.start.features.user.domain.model.UserProfile
import codes.jlpt.start.features.user.domain.model.UserProfileUpdate
import codes.jlpt.start.features.user.domain.model.UserStats
import codes.jlpt.start.features.user.domain.repository.UserRepository

class UserRepositoryImpl(
    private val api: UserApi,
) : UserRepository {

    override suspend fun getStats(): DomainResult<UserStats> {
        return when (val result = api.getStats()) {
            is ApiResult.Success -> DomainResult.Success(result.value.toDomain())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getProfile(): DomainResult<UserProfile> {
        return when (val result = api.getProfile()) {
            is ApiResult.Success -> DomainResult.Success(result.value.toDomain())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun updateProfile(update: UserProfileUpdate): DomainResult<UserProfile> {
        return when (val result = api.patchProfile(update.toPatchPayload())) {
            is ApiResult.Success -> DomainResult.Success(result.value.toDomain())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun requestAvatarUploadUrl(
        request: AvatarUploadRequest,
    ): DomainResult<AvatarUploadSession> {
        return when (val result = api.requestAvatarUploadUrl(request.toUploadUrlPayload())) {
            is ApiResult.Success -> DomainResult.Success(result.value.toDomain())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun confirmAvatar(imageId: String): DomainResult<AvatarInfo> {
        return when (val result = api.confirmAvatar(imageIdPayload(imageId))) {
            is ApiResult.Success -> DomainResult.Success(result.value.toDomain())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun deleteAvatar(): DomainResult<Unit> {
        return when (val result = api.deleteAvatar()) {
            is ApiResult.Success -> DomainResult.Success(Unit)
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    private fun ApiResult.Failure.toDomainError(): DomainError {
        return when (code) {
            400, 422 -> DomainError.Validation(message)
            401 -> DomainError.Unauthorized(message)
            403 -> DomainError.Forbidden(message)
            404 -> DomainError.NotFound(message)
            409 -> DomainError.Conflict(message)
            in 500..599 -> DomainError.Server(message)
            null -> DomainError.Network(message)
            else -> DomainError.Unknown(message)
        }
    }
}
