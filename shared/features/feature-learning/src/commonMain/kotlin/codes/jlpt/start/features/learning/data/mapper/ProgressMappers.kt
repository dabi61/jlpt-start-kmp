package codes.jlpt.start.features.learning.data.mapper

import codes.jlpt.start.features.learning.domain.model.LearningProgressStatus
import codes.jlpt.start.features.learning.domain.model.LearningProgressEntry
import codes.jlpt.start.features.learning.domain.model.LearningProgressSummary
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.math.roundToInt

object ProgressOperationMapper {
    fun createdFromMetaCode(code: Int): Boolean = code == 201
}

object ProgressStatusMapper {
    fun fromRaw(raw: String?): LearningProgressStatus {
        return when (raw?.trim()?.lowercase()) {
            "not_started", "new" -> LearningProgressStatus.NotStarted
            "in_progress", "learning" -> LearningProgressStatus.InProgress
            "completed", "done" -> LearningProgressStatus.Completed
            else -> LearningProgressStatus.Unknown
        }
    }

    fun toApiValue(status: LearningProgressStatus): String {
        return when (status) {
            LearningProgressStatus.NotStarted -> "not_started"
            LearningProgressStatus.InProgress -> "in_progress"
            LearningProgressStatus.Completed -> "completed"
            LearningProgressStatus.Unknown -> "in_progress"
        }
    }
}

fun JsonObject.toLearningProgressEntry(): LearningProgressEntry {
    val id = longValue("id") ?: 0L
    val unitId = longValue("unit_id", "unit") ?: 0L
    val lessonId = longValue("lession_id", "lesson_id")

    val rawPercent = intValue("progress_percent", "progress")
    val rawStatus = stringValue("status", "progress_status")
    val statusFromRaw = ProgressStatusMapper.fromRaw(rawStatus)

    val progressPercent = (rawPercent ?: percentFromStatus(statusFromRaw)).coerceIn(0, 100)
    val status = if (statusFromRaw == LearningProgressStatus.Unknown) {
        statusFromPercent(progressPercent)
    } else {
        statusFromRaw
    }

    return LearningProgressEntry(
        id = id,
        unitId = unitId,
        lessonId = lessonId,
        progressPercent = progressPercent,
        status = status,
        score = intValue("score"),
    )
}

fun List<LearningProgressEntry>.toProgressSummary(): LearningProgressSummary {
    if (isEmpty()) return LearningProgressSummary()

    val completedCount = count { it.status == LearningProgressStatus.Completed || it.progressPercent >= 100 }
    val inProgressCount = count {
        it.status == LearningProgressStatus.InProgress || it.progressPercent in 1..99
    }
    val average = (sumOf { it.progressPercent }.toDouble() / size.toDouble()).roundToInt().coerceIn(0, 100)

    return LearningProgressSummary(
        totalTrackedUnits = size,
        completedUnits = completedCount,
        inProgressUnits = inProgressCount,
        averagePercent = average,
    )
}

private fun JsonObject.longValue(vararg keys: String): Long? {
    return primitiveValue(*keys)?.content?.toLongOrNull()
}

private fun JsonObject.intValue(vararg keys: String): Int? {
    return primitiveValue(*keys)?.content?.toIntOrNull()
}

private fun JsonObject.stringValue(vararg keys: String): String? {
    return primitiveValue(*keys)?.content?.takeIf { it.isNotBlank() }
}

private fun JsonObject.primitiveValue(vararg keys: String): JsonPrimitive? {
    keys.forEach { key ->
        val element = this[key] ?: return@forEach
        val primitive = element.asPrimitiveOrNull()
        if (primitive != null && !primitive.isStringOrNullValue()) {
            return primitive
        }
        if (primitive != null) {
            return primitive
        }
    }
    return null
}

private fun JsonElement.asPrimitiveOrNull(): JsonPrimitive? = this as? JsonPrimitive

private fun JsonPrimitive.isStringOrNullValue(): Boolean {
    return isString && content == "null"
}

private fun percentFromStatus(status: LearningProgressStatus): Int {
    return when (status) {
        LearningProgressStatus.NotStarted -> 0
        LearningProgressStatus.InProgress -> 50
        LearningProgressStatus.Completed -> 100
        LearningProgressStatus.Unknown -> 0
    }
}

private fun statusFromPercent(percent: Int): LearningProgressStatus {
    return when {
        percent >= 100 -> LearningProgressStatus.Completed
        percent > 0 -> LearningProgressStatus.InProgress
        else -> LearningProgressStatus.NotStarted
    }
}
