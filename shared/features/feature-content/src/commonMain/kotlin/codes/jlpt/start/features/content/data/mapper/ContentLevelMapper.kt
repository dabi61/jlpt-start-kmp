package codes.jlpt.start.features.content.data.mapper

import codes.jlpt.start.core.domain.level.JlptLevel

object ContentLevelMapper {
    fun toVocabularyQuery(level: JlptLevel?): String? {
        return when (level) {
            JlptLevel.N1 -> "N1"
            JlptLevel.N2 -> "N2"
            JlptLevel.N3 -> "N3"
            JlptLevel.N4 -> "N4"
            JlptLevel.N5 -> "N5"
            JlptLevel.N6 -> "N6"
            JlptLevel.Unknown, null -> null
        }
    }

    fun toNumericQuery(level: JlptLevel?): String? {
        return when (level) {
            JlptLevel.N1 -> "1"
            JlptLevel.N2 -> "2"
            JlptLevel.N3 -> "3"
            JlptLevel.N4 -> "4"
            JlptLevel.N5 -> "5"
            JlptLevel.N6, JlptLevel.Unknown, null -> null
        }
    }
}
