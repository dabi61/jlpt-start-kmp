package codes.jlpt.start.features.learning.data.mapper

import codes.jlpt.start.features.learning.domain.model.LearningAnkiCardState
import codes.jlpt.start.features.learning.domain.model.LearningAnkiRating
import codes.jlpt.start.features.learning.domain.model.LearningUnitType
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class AnkiMappersTest {
    @Test
    fun ankiRatingMapper_outputsExpectedApiValues() {
        assertEquals("again", AnkiRatingMapper.toApiValue(LearningAnkiRating.Again))
        assertEquals("hard", AnkiRatingMapper.toApiValue(LearningAnkiRating.Hard))
        assertEquals("good", AnkiRatingMapper.toApiValue(LearningAnkiRating.Good))
        assertEquals("easy", AnkiRatingMapper.toApiValue(LearningAnkiRating.Easy))
    }

    @Test
    fun ankiNextMapper_parsesCardSyncAndStats() {
        val payload = JsonObject(
            mapOf(
                "unit" to JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(44),
                        "title" to JsonPrimitive("Core N4 Grammar"),
                    )
                ),
                "sync" to JsonObject(
                    mapOf(
                        "total_items" to JsonPrimitive(120),
                        "created_cards" to JsonPrimitive(8),
                    )
                ),
                "card" to JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(901),
                        "item_type" to JsonPrimitive("grammar"),
                        "item_id" to JsonPrimitive(3001),
                        "state" to JsonPrimitive("learning"),
                        "due_at" to JsonPrimitive("2026-02-20T09:00:00Z"),
                        "front" to JsonPrimitive("〜ている"),
                        "back" to JsonPrimitive("ongoing action"),
                    )
                ),
                "card_is_due" to JsonPrimitive(true),
                "stats" to JsonObject(
                    mapOf(
                        "total_cards" to JsonPrimitive(120),
                        "due_now" to JsonPrimitive(10),
                        "new_cards" to JsonPrimitive(6),
                        "learning_cards" to JsonPrimitive(4),
                        "relearning_cards" to JsonPrimitive(1),
                        "review_cards" to JsonPrimitive(109),
                        "next_due_at" to JsonPrimitive("2026-02-20T09:05:00Z"),
                    )
                ),
            )
        )

        val domain = payload.toLearningAnkiNext(defaultUnitId = 44)

        assertEquals(44L, domain.unitId)
        assertEquals("Core N4 Grammar", domain.unitTitle)
        assertEquals(true, domain.cardIsDue)
        assertEquals(120, domain.sync?.totalItems)
        assertEquals(8, domain.sync?.createdCards)
        assertEquals(120, domain.stats.totalCards)
        assertEquals(10, domain.stats.dueNow)

        val card = domain.card
        assertNotNull(card)
        assertEquals(901L, card.id)
        assertEquals(LearningUnitType.Grammar, card.itemType)
        assertEquals(3001L, card.itemId)
        assertEquals(LearningAnkiCardState.Learning, card.state)
        assertEquals("〜ている", card.front)
        assertEquals("ongoing action", card.back)
    }

    @Test
    fun ankiReviewMapper_parsesReviewedAndNextCard() {
        val payload = JsonObject(
            mapOf(
                "reviewed_card" to JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(100),
                        "item_type" to JsonPrimitive("vocabulary"),
                        "state" to JsonPrimitive("review"),
                    )
                ),
                "next_card" to JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(101),
                        "item_type" to JsonPrimitive("kanji"),
                        "state" to JsonPrimitive("new"),
                    )
                ),
                "next_card_is_due" to JsonPrimitive(false),
                "stats" to JsonObject(
                    mapOf(
                        "total_cards" to JsonPrimitive(20),
                        "due_now" to JsonPrimitive(1),
                    )
                ),
            )
        )

        val domain = payload.toLearningAnkiReviewResult()

        assertEquals(false, domain.nextCardIsDue)
        assertEquals(20, domain.stats.totalCards)
        assertEquals(1, domain.stats.dueNow)
        assertEquals(100L, domain.reviewedCard?.id)
        assertEquals(LearningUnitType.Vocabulary, domain.reviewedCard?.itemType)
        assertEquals(LearningAnkiCardState.Review, domain.reviewedCard?.state)
        assertEquals(101L, domain.nextCard?.id)
        assertEquals(LearningUnitType.Kanji, domain.nextCard?.itemType)
        assertEquals(LearningAnkiCardState.New, domain.nextCard?.state)
        assertNull(domain.nextCard?.front)
    }
}

