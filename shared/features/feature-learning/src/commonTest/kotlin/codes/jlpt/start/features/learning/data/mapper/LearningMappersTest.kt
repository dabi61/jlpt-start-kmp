package codes.jlpt.start.features.learning.data.mapper

import codes.jlpt.start.features.learning.data.dto.LessonDto
import codes.jlpt.start.features.learning.data.dto.ProgressUpsertPayload
import codes.jlpt.start.features.learning.data.dto.UnitDto
import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import codes.jlpt.start.features.learning.domain.model.LearningUnitType
import kotlin.test.Test
import kotlin.test.assertEquals

class LearningMappersTest {
    @Test
    fun lessonMapper_computesProgressPercent_whenBackendValueMissing() {
        val dto = LessonDto(
            id = 8,
            title = "N4 Grammar Core",
            description = "Core grammar set",
            level = "N4",
            unitCount = 20,
            completedUnitCount = 5,
            progressPercent = null,
        )

        val domain = dto.toDomain()

        assertEquals(8, domain.id)
        assertEquals(25, domain.progressPercent)
        assertEquals(20, domain.totalUnits)
        assertEquals(5, domain.completedUnits)
    }

    @Test
    fun unitMapper_mapsTypeAndStatus() {
        val dto = UnitDto(
            id = 12,
            title = "Particles Basics",
            unitType = "grammar",
            status = "in_progress",
        )

        val domain = dto.toDomain()

        assertEquals(12, domain.id)
        assertEquals(LearningUnitType.Grammar, domain.type)
        assertEquals(LearningProgressStatus.InProgress, domain.status)
    }

    @Test
    fun progressPayloadMapper_mapsCreatedFlagAndStatus() {
        val payload = ProgressUpsertPayload(
            unitId = 55,
            status = "completed",
            score = 95,
            created = true,
            message = "Created",
        )

        val domain = payload.toDomain()

        assertEquals(55, domain.unitId)
        assertEquals(LearningProgressStatus.Completed, domain.status)
        assertEquals(95, domain.score)
        assertEquals(true, domain.created)
    }
}
