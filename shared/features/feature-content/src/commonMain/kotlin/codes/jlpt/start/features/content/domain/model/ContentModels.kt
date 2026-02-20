package codes.jlpt.start.features.content.domain.model

import codes.jlpt.start.core.domain.level.JlptLevel

data class ContentPage<T>(
    val total: Int,
    val next: String?,
    val previous: String?,
    val items: List<T>,
)

data class VocabularyContent(
    val id: Long,
    val word: String,
    val phonetic: String?,
    val meaning: String?,
    val level: JlptLevel,
    val levelRaw: String?,
    val exampleCount: Int,
)

data class GrammarContent(
    val id: Long,
    val title: String,
    val meaning: String?,
    val structure: String?,
    val level: JlptLevel,
    val levelRaw: String?,
    val exampleCount: Int,
)

data class KanjiContent(
    val id: Long,
    val symbol: String,
    val meaning: String?,
    val onReading: String?,
    val kunReading: String?,
    val strokeCount: Int?,
    val level: JlptLevel,
    val levelRaw: String?,
    val exampleCount: Int,
)

data class ExampleContent(
    val id: Long,
    val content: String,
    val meaning: String?,
    val translation: String?,
)

enum class CoursesAvailabilityStatus {
    Available,
    NotImplemented,
}

data class CoursesAvailability(
    val status: CoursesAvailabilityStatus,
    val message: String,
    val code: Int?,
)
