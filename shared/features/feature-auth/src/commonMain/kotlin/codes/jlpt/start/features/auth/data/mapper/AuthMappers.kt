package codes.jlpt.start.features.auth.data.mapper

import codes.jlpt.start.features.auth.data.dto.LoginData
import codes.jlpt.start.features.auth.data.dto.UserDto
import codes.jlpt.start.features.auth.domain.model.AuthTokens
import codes.jlpt.start.features.auth.domain.model.AuthUser
import codes.jlpt.start.features.auth.domain.model.LoginResult

fun UserDto.toDomain(): AuthUser {
    return AuthUser(
        id = id,
        email = email,
        displayName = displayName,
        level = level,
        streak = streak,
    )
}

fun LoginData.toDomain(): LoginResult {
    return LoginResult(
        user = user.toDomain(),
        tokens = AuthTokens(
            accessToken = access.token,
            accessExpiresAtEpochSec = access.expiresAtEpochSec,
            refreshToken = refresh.token,
            refreshExpiresAtEpochSec = refresh.expiresAtEpochSec,
        ),
    )
}
