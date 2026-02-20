package codes.jlpt.start.features.user.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfileDto(
    val id: Long = 0,
    val email: String = "",
    @SerialName("display_name") val displayName: String = "",
    val avatar: String? = null,
    @SerialName("avatar_image_id") val avatarImageId: String? = null,
    @SerialName("first_name") val firstName: String = "",
    @SerialName("last_name") val lastName: String = "",
    val role: String = "",
    @SerialName("login_method") val loginMethod: String = "",
    val status: String = "",
    val level: String = "",
    val streak: Int = 0,
    @SerialName("last_study_date") val lastStudyDate: String? = null,
    @SerialName("date_joined") val dateJoined: String? = null,
)

@Serializable
data class AvatarUploadUrlDto(
    @SerialName("image_id") val imageId: String = "",
    @SerialName("upload_url") val uploadUrl: String = "",
    val method: String = "PUT",
    val headers: Map<String, String> = emptyMap(),
    @SerialName("public_url") val publicUrl: String? = null,
    @SerialName("expires_in") val expiresIn: Int? = null,
    @SerialName("max_bytes") val maxBytes: Long? = null,
)

@Serializable
data class AvatarInfoDto(
    val avatar: String? = null,
    @SerialName("avatar_image_id") val avatarImageId: String? = null,
)
