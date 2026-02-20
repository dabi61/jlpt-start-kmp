package codes.jlpt.start.features.auth.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val email: String,
    @SerialName("password1") val password1: String,
    @SerialName("password2") val password2: String,
    @SerialName("display_name") val displayName: String,
)

@Serializable
data class RegisterData(
    val email: String,
)

@Serializable
data class VerifyOtpRequest(
    val email: String,
    val otp: String,
)

@Serializable
data class ResendOtpRequest(
    val email: String,
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class TokenPayloadDto(
    val token: String,
    @SerialName("expires_at") val expiresAtEpochSec: Long,
)

@Serializable
data class UserDto(
    val id: Long,
    val email: String,
    @SerialName("display_name") val displayName: String = "",
    val level: String = "",
    val streak: Int = 0,
)

@Serializable
data class LoginData(
    val user: UserDto,
    val access: TokenPayloadDto,
    val refresh: TokenPayloadDto,
)
