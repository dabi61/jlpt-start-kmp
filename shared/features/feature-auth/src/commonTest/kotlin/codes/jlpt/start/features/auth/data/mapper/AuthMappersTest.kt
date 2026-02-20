package codes.jlpt.start.features.auth.data.mapper

import codes.jlpt.start.features.auth.data.dto.LoginData
import codes.jlpt.start.features.auth.data.dto.TokenPayloadDto
import codes.jlpt.start.features.auth.data.dto.UserDto
import kotlin.test.Test
import kotlin.test.assertEquals

class AuthMappersTest {
    @Test
    fun userDtoToDomain_mapsAllFields() {
        val dto = UserDto(
            id = 10L,
            email = "learner@example.com",
            displayName = "Learner",
            level = "N4",
            streak = 5,
        )

        val domain = dto.toDomain()

        assertEquals(10L, domain.id)
        assertEquals("learner@example.com", domain.email)
        assertEquals("Learner", domain.displayName)
        assertEquals("N4", domain.level)
        assertEquals(5, domain.streak)
    }

    @Test
    fun loginDataToDomain_mapsUserAndTokens() {
        val dto = LoginData(
            user = UserDto(
                id = 1L,
                email = "user@example.com",
                displayName = "User",
                level = "N5",
                streak = 2,
            ),
            access = TokenPayloadDto(token = "access-token", expiresAtEpochSec = 1000L),
            refresh = TokenPayloadDto(token = "refresh-token", expiresAtEpochSec = 2000L),
        )

        val result = dto.toDomain()

        assertEquals("user@example.com", result.user.email)
        assertEquals("access-token", result.tokens.accessToken)
        assertEquals(1000L, result.tokens.accessExpiresAtEpochSec)
        assertEquals("refresh-token", result.tokens.refreshToken)
        assertEquals(2000L, result.tokens.refreshExpiresAtEpochSec)
    }
}
