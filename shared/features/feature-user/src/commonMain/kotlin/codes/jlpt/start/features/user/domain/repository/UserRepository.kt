package codes.jlpt.start.features.user.domain.repository

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.user.domain.model.AvatarInfo
import codes.jlpt.start.features.user.domain.model.AvatarUploadRequest
import codes.jlpt.start.features.user.domain.model.AvatarUploadSession
import codes.jlpt.start.features.user.domain.model.UserProfile
import codes.jlpt.start.features.user.domain.model.UserProfileUpdate
import codes.jlpt.start.features.user.domain.model.UserStats

interface UserRepository {
    suspend fun getStats(): DomainResult<UserStats>
    suspend fun getProfile(): DomainResult<UserProfile>
    suspend fun updateProfile(update: UserProfileUpdate): DomainResult<UserProfile>
    suspend fun requestAvatarUploadUrl(request: AvatarUploadRequest): DomainResult<AvatarUploadSession>
    suspend fun confirmAvatar(imageId: String): DomainResult<AvatarInfo>
    suspend fun deleteAvatar(): DomainResult<Unit>
}
