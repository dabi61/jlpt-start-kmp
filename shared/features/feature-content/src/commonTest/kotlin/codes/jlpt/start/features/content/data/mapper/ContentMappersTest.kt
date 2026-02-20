package codes.jlpt.start.features.content.data.mapper

import codes.jlpt.start.core.domain.level.JlptLevel
import codes.jlpt.start.core.network.PagedResult
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

class ContentMappersTest {
    @Test
    fun vocabularyMapper_handlesFlexibleMeaningAndLevelFormats() {
        val payload = PagedResult(
            count = 1,
            next = null,
            previous = null,
            results = listOf(
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(42),
                        "j_word" to JsonPrimitive("私"),
                        "phonetic" to JsonPrimitive("わたし"),
                        "mean" to JsonArray(
                            listOf(
                                JsonObject(
                                    mapOf("mean" to JsonPrimitive("toi"))
                                )
                            )
                        ),
                        "level" to JsonPrimitive("N5"),
                        "examples" to JsonArray(listOf(JsonPrimitive(1), JsonPrimitive(2))),
                    )
                )
            ),
        )

        val mapped = payload.toVocabularyPage()

        assertEquals(1, mapped.total)
        assertEquals(42L, mapped.items.first().id)
        assertEquals("私", mapped.items.first().word)
        assertEquals("toi", mapped.items.first().meaning)
        assertEquals(2, mapped.items.first().exampleCount)
        assertEquals(JlptLevel.N5, mapped.items.first().level)
    }

    @Test
    fun grammarMapper_acceptsIntegerLevel() {
        val payload = PagedResult(
            count = 1,
            next = null,
            previous = null,
            results = listOf(
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(12),
                        "title" to JsonPrimitive("A は B です"),
                        "mean" to JsonPrimitive("A la B"),
                        "structure" to JsonPrimitive("A は B です"),
                        "level" to JsonPrimitive(5),
                        "example_count" to JsonPrimitive(3),
                    )
                )
            ),
        )

        val mapped = payload.toGrammarPage().items.first()

        assertEquals(12L, mapped.id)
        assertEquals("A は B です", mapped.title)
        assertEquals("A la B", mapped.meaning)
        assertEquals(JlptLevel.N5, mapped.level)
        assertEquals(3, mapped.exampleCount)
    }

    @Test
    fun kanjiMapper_mapsFallbackFields() {
        val payload = PagedResult(
            count = 1,
            next = null,
            previous = null,
            results = listOf(
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(7),
                        "kanji" to JsonPrimitive("日"),
                        "meaning" to JsonPrimitive("ngay"),
                        "on" to JsonPrimitive("ニチ"),
                        "kun" to JsonPrimitive("ひ"),
                        "stroke_count" to JsonPrimitive(4),
                        "level_display" to JsonPrimitive("N5"),
                        "examples" to JsonArray(emptyList()),
                    )
                )
            ),
        )

        val mapped = payload.toKanjiPage().items.first()

        assertEquals("日", mapped.symbol)
        assertEquals("ngay", mapped.meaning)
        assertEquals(4, mapped.strokeCount)
        assertEquals(JlptLevel.N5, mapped.level)
    }

    @Test
    fun exampleMapper_handlesNullTranslation() {
        val payload = PagedResult(
            count = 1,
            next = null,
            previous = null,
            results = listOf(
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(18909),
                        "content" to JsonPrimitive("私あてに電話してください。"),
                        "mean" to JsonPrimitive("Lam on goi dien cho toi"),
                        "trans" to JsonNull,
                    )
                )
            ),
        )

        val mapped = payload.toExamplePage().items.first()

        assertEquals(18909L, mapped.id)
        assertEquals("私あてに電話してください。", mapped.content)
        assertEquals("Lam on goi dien cho toi", mapped.meaning)
        assertEquals(null, mapped.translation)
    }
}
