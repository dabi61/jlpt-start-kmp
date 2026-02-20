package codes.jlpt.start.features.learning.data.mapper

import codes.jlpt.start.features.learning.domain.model.LearningUnitType

object UnitTypeMapper {
    fun fromRaw(raw: String?): LearningUnitType {
        return when (raw?.trim()?.lowercase()) {
            "vocabulary", "vocab" -> LearningUnitType.Vocabulary
            "grammar" -> LearningUnitType.Grammar
            "kanji" -> LearningUnitType.Kanji
            "reading" -> LearningUnitType.Reading
            "listening" -> LearningUnitType.Listening
            else -> LearningUnitType.Unknown
        }
    }

    fun toQuery(type: LearningUnitType?): String? {
        return when (type) {
            LearningUnitType.Vocabulary -> "vocabulary"
            LearningUnitType.Grammar -> "grammar"
            LearningUnitType.Kanji -> "kanji"
            LearningUnitType.Reading -> "reading"
            LearningUnitType.Listening -> "listening"
            LearningUnitType.Unknown, null -> null
        }
    }
}
