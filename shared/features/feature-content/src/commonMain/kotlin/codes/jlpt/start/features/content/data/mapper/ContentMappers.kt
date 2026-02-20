package codes.jlpt.start.features.content.data.mapper

import codes.jlpt.start.core.domain.level.LevelNormalizer
import codes.jlpt.start.core.network.PagedResult
import codes.jlpt.start.features.content.domain.model.ContentPage
import codes.jlpt.start.features.content.domain.model.ExampleContent
import codes.jlpt.start.features.content.domain.model.GrammarContent
import codes.jlpt.start.features.content.domain.model.KanjiContent
import codes.jlpt.start.features.content.domain.model.VocabularyContent
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

fun PagedResult<JsonObject>.toVocabularyPage(): ContentPage<VocabularyContent> {
    return ContentPage(
        total = count,
        next = next,
        previous = previous,
        items = results.map { it.toVocabularyContent() },
    )
}

fun PagedResult<JsonObject>.toGrammarPage(): ContentPage<GrammarContent> {
    return ContentPage(
        total = count,
        next = next,
        previous = previous,
        items = results.map { it.toGrammarContent() },
    )
}

fun PagedResult<JsonObject>.toKanjiPage(): ContentPage<KanjiContent> {
    return ContentPage(
        total = count,
        next = next,
        previous = previous,
        items = results.map { it.toKanjiContent() },
    )
}

fun PagedResult<JsonObject>.toExamplePage(): ContentPage<ExampleContent> {
    return ContentPage(
        total = count,
        next = next,
        previous = previous,
        items = results.map { it.toExampleContent() },
    )
}

fun JsonObject.toVocabularyContent(): VocabularyContent {
    val id = longValue("id") ?: 0L
    val levelRaw = levelValue("level", "level_display")

    return VocabularyContent(
        id = id,
        word = stringValue("j_word", "word", "title") ?: "Word #$id",
        phonetic = stringValue("phonetic", "reading", "kana"),
        meaning = stringValue("short_mean", "mean", "meaning") ?: firstMeaningFromArray("mean", "meanings"),
        level = LevelNormalizer.fromString(levelRaw),
        levelRaw = levelRaw,
        exampleCount = intValue("example_count") ?: arraySize("examples") ?: 0,
    )
}

fun JsonObject.toGrammarContent(): GrammarContent {
    val id = longValue("id") ?: 0L
    val levelRaw = levelValue("level", "level_display")

    return GrammarContent(
        id = id,
        title = stringValue("title", "grammar", "name") ?: "Grammar #$id",
        meaning = stringValue("mean", "meaning", "note"),
        structure = stringValue("structure", "pattern"),
        level = LevelNormalizer.fromString(levelRaw),
        levelRaw = levelRaw,
        exampleCount = intValue("example_count") ?: arraySize("examples") ?: 0,
    )
}

fun JsonObject.toKanjiContent(): KanjiContent {
    val id = longValue("id") ?: 0L
    val levelRaw = levelValue("level", "level_display")

    return KanjiContent(
        id = id,
        symbol = stringValue("kanji", "character", "title") ?: "Kanji #$id",
        meaning = stringValue("mean", "meaning"),
        onReading = stringValue("on", "onyomi"),
        kunReading = stringValue("kun", "kunyomi"),
        strokeCount = intValue("stroke_count", "strokes"),
        level = LevelNormalizer.fromString(levelRaw),
        levelRaw = levelRaw,
        exampleCount = intValue("example_count") ?: arraySize("examples") ?: 0,
    )
}

fun JsonObject.toExampleContent(): ExampleContent {
    val id = longValue("id") ?: 0L
    return ExampleContent(
        id = id,
        content = stringValue("content", "sentence") ?: "",
        meaning = stringValue("mean", "meaning"),
        translation = stringValue("trans", "translation", "phonetic"),
    )
}

private fun JsonObject.longValue(vararg keys: String): Long? {
    return primitiveValue(*keys)?.contentOrNull?.toLongOrNull()
}

private fun JsonObject.intValue(vararg keys: String): Int? {
    return primitiveValue(*keys)?.contentOrNull?.toIntOrNull()
}

private fun JsonObject.stringValue(vararg keys: String): String? {
    return primitiveValue(*keys)
        ?.contentOrNull
        ?.trim()
        ?.takeIf { it.isNotBlank() && it.lowercase() != "null" }
}

private fun JsonObject.levelValue(vararg keys: String): String? {
    return primitiveValue(*keys)
        ?.contentOrNull
        ?.trim()
        ?.takeIf { it.isNotBlank() && it.lowercase() != "null" }
}

private fun JsonObject.arraySize(vararg keys: String): Int? {
    keys.forEach { key ->
        val value = this[key] as? JsonArray
        if (value != null) return value.size
    }
    return null
}

private fun JsonObject.firstMeaningFromArray(vararg keys: String): String? {
    keys.forEach { key ->
        val array = this[key] as? JsonArray ?: return@forEach
        array.forEach { element ->
            when (element) {
                is JsonPrimitive -> {
                    val value = element.contentOrNull?.trim().orEmpty()
                    if (value.isNotBlank() && value.lowercase() != "null") {
                        return value
                    }
                }

                is JsonObject -> {
                    val value = element["mean"]
                        ?.let { it as? JsonPrimitive }
                        ?.contentOrNull
                        ?.trim()
                        .orEmpty()
                    if (value.isNotBlank() && value.lowercase() != "null") {
                        return value
                    }
                }

                else -> Unit
            }
        }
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
