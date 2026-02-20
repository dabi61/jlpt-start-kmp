package codes.jlpt.start.features.learning.data.mapper

import codes.jlpt.start.features.learning.domain.model.LearningAnkiCard
import codes.jlpt.start.features.learning.domain.model.LearningAnkiCardState
import codes.jlpt.start.features.learning.domain.model.LearningAnkiNext
import codes.jlpt.start.features.learning.domain.model.LearningAnkiRating
import codes.jlpt.start.features.learning.domain.model.LearningAnkiReviewResult
import codes.jlpt.start.features.learning.domain.model.LearningAnkiStats
import codes.jlpt.start.features.learning.domain.model.LearningAnkiSync
import codes.jlpt.start.features.learning.domain.model.LearningUnitType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

object AnkiRatingMapper {
    fun toApiValue(rating: LearningAnkiRating): String {
        return when (rating) {
            LearningAnkiRating.Again -> "again"
            LearningAnkiRating.Hard -> "hard"
            LearningAnkiRating.Good -> "good"
            LearningAnkiRating.Easy -> "easy"
        }
    }
}

private object AnkiCardStateMapper {
    fun fromRaw(raw: String?): LearningAnkiCardState {
        return when (raw?.trim()?.lowercase()) {
            "new" -> LearningAnkiCardState.New
            "learning" -> LearningAnkiCardState.Learning
            "relearning" -> LearningAnkiCardState.Relearning
            "review" -> LearningAnkiCardState.Review
            else -> LearningAnkiCardState.Unknown
        }
    }
}

fun JsonObject.toLearningAnkiNext(defaultUnitId: Long): LearningAnkiNext {
    val unitObject = objectValue("unit")
    val syncObject = objectValue("sync")
    val cardObject = objectValue("card")
    val statsObject = objectValue("stats")

    val unitId = unitObject?.longValue("id", "unit_id") ?: longValue("unit_id") ?: defaultUnitId
    val unitTitle = unitObject?.stringValue("title", "name").orEmpty()
    val cardIsDue = boolValue("card_is_due")
        ?: cardObject?.boolValue("is_due")
        ?: false

    return LearningAnkiNext(
        unitId = unitId,
        unitTitle = if (unitTitle.isBlank()) "Unit #$unitId" else unitTitle,
        sync = syncObject?.toLearningAnkiSync(),
        card = cardObject?.toLearningAnkiCard(),
        cardIsDue = cardIsDue,
        stats = (statsObject ?: JsonObject(emptyMap())).toLearningAnkiStats(),
    )
}

fun JsonObject.toLearningAnkiReviewResult(): LearningAnkiReviewResult {
    val reviewedCard = objectValue("reviewed_card")?.toLearningAnkiCard()
    val nextCard = objectValue("next_card")?.toLearningAnkiCard()
    val stats = (objectValue("stats") ?: JsonObject(emptyMap())).toLearningAnkiStats()

    return LearningAnkiReviewResult(
        reviewedCard = reviewedCard,
        nextCard = nextCard,
        nextCardIsDue = boolValue("next_card_is_due") ?: false,
        stats = stats,
    )
}

fun JsonObject.toLearningAnkiStatsPayload(): LearningAnkiStats {
    val statsObject = objectValue("stats") ?: this
    return statsObject.toLearningAnkiStats()
}

private fun JsonObject.toLearningAnkiSync(): LearningAnkiSync {
    return LearningAnkiSync(
        totalItems = intValue("total_items") ?: 0,
        createdCards = intValue("created_cards") ?: 0,
    )
}

private fun JsonObject.toLearningAnkiCard(): LearningAnkiCard {
    val content = objectValue("content")
    val unitTypeRaw = stringValue("item_type", "unit_type", "type")
    val front = stringValue("front", "prompt", "question")
        ?: content?.stringValue("front", "prompt", "question")
    val back = stringValue("back", "answer", "meaning")
        ?: content?.stringValue("back", "answer", "meaning")

    return LearningAnkiCard(
        id = longValue("id", "card_id") ?: 0L,
        itemType = UnitTypeMapper.fromRaw(unitTypeRaw),
        itemId = longValue("item_id", "detail_id", "source_item_id"),
        state = AnkiCardStateMapper.fromRaw(stringValue("state", "status")),
        dueAt = stringValue("due_at"),
        front = front,
        back = back,
    )
}

private fun JsonObject.toLearningAnkiStats(): LearningAnkiStats {
    return LearningAnkiStats(
        totalCards = intValue("total_cards") ?: 0,
        dueNow = intValue("due_now") ?: 0,
        newCards = intValue("new_cards") ?: 0,
        learningCards = intValue("learning_cards") ?: 0,
        relearningCards = intValue("relearning_cards") ?: 0,
        reviewCards = intValue("review_cards") ?: 0,
        nextDueAt = stringValue("next_due_at"),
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
    return primitive.booleanOrNull ?: when (primitive.contentOrNull?.trim()?.lowercase()) {
        "true" -> true
        "false" -> false
        else -> null
    }
}

private fun JsonObject.stringValue(vararg keys: String): String? {
    return primitiveValue(*keys)?.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }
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
