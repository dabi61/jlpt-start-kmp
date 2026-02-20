package codes.jlpt.start.features.practice.data.mapper

import codes.jlpt.start.features.practice.domain.model.PracticeAnswer
import codes.jlpt.start.features.practice.domain.model.PracticeAttempt
import codes.jlpt.start.features.practice.domain.model.PracticeAttemptStatus
import codes.jlpt.start.features.practice.domain.model.PracticeProgressSummary
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

object PracticeStatusMapper {
    fun fromRaw(raw: String?): PracticeAttemptStatus {
        return when (raw?.trim()?.uppercase()) {
            "IN_PROGRESS" -> PracticeAttemptStatus.InProgress
            "SUBMITTED" -> PracticeAttemptStatus.Submitted
            "ABANDONED" -> PracticeAttemptStatus.Abandoned
            else -> PracticeAttemptStatus.Unknown
        }
    }
}

fun JsonObject.toPracticeAttempt(
    defaultAttemptId: Long = 0L,
    defaultLevel: String = "",
    defaultExamId: Long = 0L,
): PracticeAttempt {
    return PracticeAttempt(
        id = longValue("id", "attempt_id") ?: defaultAttemptId,
        level = stringValue("level") ?: defaultLevel,
        examId = longValue("exam_id", "exam") ?: defaultExamId,
        status = PracticeStatusMapper.fromRaw(stringValue("status")),
        totalItems = intValue("total_items", "total_questions", "total") ?: 0,
        answeredItems = intValue("answered_items", "answered") ?: 0,
        correctItems = intValue("correct_items", "correct") ?: 0,
        score = intValue("score"),
        durationMs = longValue("duration_ms"),
        startedAt = stringValue("started_at", "created_at"),
        submittedAt = stringValue("submitted_at"),
    )
}

fun JsonObject.toPracticeAnswerList(): List<PracticeAnswer> {
    arrayValue("answers", "results")?.let { array ->
        return array.mapNotNull { (it as? JsonObject)?.toPracticeAnswerOrNull() }
    }

    objectValue("data")?.let { nested ->
        nested.arrayValue("answers", "results")?.let { array ->
            return array.mapNotNull { (it as? JsonObject)?.toPracticeAnswerOrNull() }
        }
        nested.toPracticeAnswerOrNull()?.let { return listOf(it) }
    }

    return toPracticeAnswerOrNull()?.let { listOf(it) }.orEmpty()
}

fun JsonElement.toPracticeProgressSummaries(): List<PracticeProgressSummary> {
    return when (this) {
        is JsonArray -> mapNotNull { (it as? JsonObject)?.toPracticeProgressSummary() }

        is JsonObject -> {
            val fromArray = arrayValue("results", "levels", "items")
                ?.mapNotNull { (it as? JsonObject)?.toPracticeProgressSummary() }
                .orEmpty()
            if (fromArray.isNotEmpty()) {
                fromArray
            } else {
                val keyed = entries.mapNotNull { (key, value) ->
                    val item = value as? JsonObject ?: return@mapNotNull null
                    item.toPracticeProgressSummary(defaultLevel = key)
                }
                if (keyed.isNotEmpty()) {
                    keyed
                } else {
                    listOf(toPracticeProgressSummary())
                }
            }
        }

        else -> emptyList()
    }
}

fun JsonObject.toPracticeProgressSummary(defaultLevel: String? = null): PracticeProgressSummary {
    return PracticeProgressSummary(
        level = stringValue("level") ?: defaultLevel,
        examId = longValue("exam_id", "exam"),
        totalAttempts = intValue("total_attempts", "attempt_count", "total") ?: 0,
        submittedAttempts = intValue("submitted_attempts", "submitted_count", "completed") ?: 0,
        averageScore = intValue("average_score", "avg_score", "score_avg"),
        bestScore = intValue("best_score", "max_score", "score_max"),
    )
}

private fun JsonObject.toPracticeAnswerOrNull(): PracticeAnswer? {
    val questionItemId = longValue("question_item_id", "question_item", "id") ?: return null
    val selectedAnswer = intValue("selected_answer", "answer") ?: return null
    return PracticeAnswer(
        questionItemId = questionItemId,
        selectedAnswer = selectedAnswer,
        correctAnswer = intValue("correct_answer"),
        isCorrect = boolValue("is_correct"),
    )
}

private fun JsonObject.longValue(vararg keys: String): Long? {
    return primitiveValue(*keys)?.contentOrNull?.toLongOrNull()
}

private fun JsonObject.intValue(vararg keys: String): Int? {
    return primitiveValue(*keys)?.contentOrNull?.toIntOrNull()
}

private fun JsonObject.boolValue(vararg keys: String): Boolean? {
    val primitive = primitiveValue(*keys) ?: return null
    return primitive.booleanOrNull
        ?: when (primitive.contentOrNull?.trim()?.lowercase()) {
            "true" -> true
            "false" -> false
            else -> null
        }
}

private fun JsonObject.stringValue(vararg keys: String): String? {
    return primitiveValue(*keys)?.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }
}

private fun JsonObject.arrayValue(vararg keys: String): JsonArray? {
    keys.forEach { key ->
        val value = this[key] as? JsonArray
        if (value != null) return value
    }
    return null
}

private fun JsonObject.objectValue(vararg keys: String): JsonObject? {
    keys.forEach { key ->
        val value = this[key] as? JsonObject
        if (value != null) return value
    }
    return null
}

private fun JsonObject.primitiveValue(vararg keys: String): JsonPrimitive? {
    keys.forEach { key ->
        val value = this[key] as? JsonPrimitive
        if (value != null) return value
    }
    return null
}
