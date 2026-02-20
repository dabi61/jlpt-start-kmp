package codes.jlpt.start.features.user.domain.model

data class UserProfile(
    val id: Long,
    val email: String,
    val displayName: String,
    val avatar: String?,
    val avatarImageId: String?,
    val firstName: String,
    val lastName: String,
    val role: String,
    val loginMethod: String,
    val status: String,
    val level: String,
    val streak: Int,
    val lastStudyDate: String?,
    val dateJoined: String?,
)

data class UserProfileUpdate(
    val displayName: String? = null,
    val avatar: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val level: String? = null,
)

data class AvatarUploadRequest(
    val contentType: String? = null,
    val filename: String? = null,
)

data class AvatarUploadSession(
    val imageId: String,
    val uploadUrl: String,
    val method: String,
    val headers: Map<String, String>,
    val publicUrl: String?,
    val expiresInSeconds: Int?,
    val maxBytes: Long?,
)

data class AvatarInfo(
    val avatar: String?,
    val avatarImageId: String?,
)
