package codes.jlpt.start.core.domain.level

object LevelNormalizer {
    fun fromString(raw: String?): JlptLevel {
        val normalized = raw?.trim()?.uppercase() ?: return JlptLevel.Unknown
        return when (normalized) {
            "N1", "1" -> JlptLevel.N1
            "N2", "2" -> JlptLevel.N2
            "N3", "3" -> JlptLevel.N3
            "N4", "4" -> JlptLevel.N4
            "N5", "5" -> JlptLevel.N5
            "N6", "6" -> JlptLevel.N6
            else -> JlptLevel.Unknown
        }
    }
}
