package codes.jlpt.start.features.learning.data.mapper

import codes.jlpt.start.features.learning.domain.model.LearningProgressEntry
import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

class LearningProgressMappersTest {
    @Test
    fun progressEntryMapper_parsesFlexibleFieldShapes() {
        val json = JsonObject(
            mapOf(
                "id" to JsonPrimitive("7"),
                "unit_id" to JsonPrimitive(42),
                "lession_id" to JsonPrimitive("9"),
                "progress" to JsonPrimitive("80"),
                "status" to JsonPrimitive("in_progress"),
                "score" to JsonPrimitive(88),
            )
        )

        val entry = json.toLearningProgressEntry()

        assertEquals(7L, entry.id)
        assertEquals(42L, entry.unitId)
        assertEquals(9L, entry.lessonId)
        assertEquals(80, entry.progressPercent)
        assertEquals(LearningProgressStatus.InProgress, entry.status)
        assertEquals(88, entry.score)
    }

    @Test
    fun progressSummaryMapper_computesCountsAndAverage() {
        val entries = listOf(
            LearningProgressEntry(
                id = 1,
                unitId = 1,
                lessonId = 1,
                progressPercent = 100,
                status = LearningProgressStatus.Completed,
                score = 100,
            ),
            LearningProgressEntry(
                id = 2,
                unitId = 2,
                lessonId = 1,
                progressPercent = 50,
                status = LearningProgressStatus.InProgress,
                score = 70,
            ),
            LearningProgressEntry(
                id = 3,
                unitId = 3,
                lessonId = 2,
                progressPercent = 0,
                status = LearningProgressStatus.NotStarted,
                score = null,
            ),
        )

        val summary = entries.toProgressSummary()

        assertEquals(3, summary.totalTrackedUnits)
        assertEquals(1, summary.completedUnits)
        assertEquals(1, summary.inProgressUnits)
        assertEquals(50, summary.averagePercent)
    }
}
