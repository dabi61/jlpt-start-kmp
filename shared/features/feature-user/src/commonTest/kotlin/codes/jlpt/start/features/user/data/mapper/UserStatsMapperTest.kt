package codes.jlpt.start.features.user.data.mapper

import codes.jlpt.start.features.user.data.dto.UserStatsDto
import kotlin.test.Test
import kotlin.test.assertEquals

class UserStatsMapperTest {
    @Test
    fun toDomain_mapsAllFields() {
        val dto = UserStatsDto(
            level = "N2",
            streak = 14,
            lastStudyDate = "2026-02-20",
            displayName = "JLPT Learner",
        )

        val domain = dto.toDomain()

        assertEquals("N2", domain.level)
        assertEquals(14, domain.streak)
        assertEquals("2026-02-20", domain.lastStudyDate)
        assertEquals("JLPT Learner", domain.displayName)
    }
}
