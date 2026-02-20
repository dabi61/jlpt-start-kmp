package codes.jlpt.start.features.auth.domain.model

data class AuthUser(
    val id: Long,
    val email: String,
    val displayName: String,
    val level: String,
    val streak: Int,
)

data class AuthTokens(
    val accessToken: String,
    val accessExpiresAtEpochSec: Long,
    val refreshToken: String,
    val refreshExpiresAtEpochSec: Long?,
)

data class LoginResult(
    val user: AuthUser,
    val tokens: AuthTokens,
)
