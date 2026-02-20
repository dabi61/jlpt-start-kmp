package codes.jlpt.start.features.learning.domain.model

enum class LearningUnitType {
    Vocabulary,
    Grammar,
    Kanji,
    Reading,
    Listening,
    Unknown,
}

enum class LearningProgressStatus {
    NotStarted,
    InProgress,
    Completed,
    Unknown,
}

enum class LearningAnkiRating {
    Again,
    Hard,
    Good,
    Easy,
}

enum class LearningAnkiCardState {
    New,
    Learning,
    Relearning,
    Review,
    Unknown,
}

data class LessonSummary(
    val id: Long,
    val title: String,
    val description: String,
    val level: String,
    val totalUnits: Int,
    val completedUnits: Int,
    val progressPercent: Int,
)

data class UnitSummary(
    val id: Long,
    val title: String,
    val type: LearningUnitType,
    val status: LearningProgressStatus,
)

data class UnitDetailItem(
    val id: Long,
    val title: String,
    val prompt: String,
    val answer: String?,
    val meaning: String?,
)

data class UnitDetail(
    val unitId: Long,
    val title: String,
    val type: LearningUnitType,
    val items: List<UnitDetailItem>,
)

data class LearningProgressEntry(
    val id: Long,
    val unitId: Long,
    val lessonId: Long?,
    val progressPercent: Int,
    val status: LearningProgressStatus,
    val score: Int?,
)

data class LearningProgressSummary(
    val totalTrackedUnits: Int = 0,
    val completedUnits: Int = 0,
    val inProgressUnits: Int = 0,
    val averagePercent: Int = 0,
)

data class ProgressUpsertResult(
    val unitId: Long,
    val status: LearningProgressStatus,
    val score: Int?,
    val created: Boolean,
    val message: String,
)

data class LearningAnkiCard(
    val id: Long,
    val itemType: LearningUnitType,
    val itemId: Long?,
    val state: LearningAnkiCardState,
    val dueAt: String?,
    val front: String?,
    val back: String?,
)

data class LearningAnkiSync(
    val totalItems: Int,
    val createdCards: Int,
)

data class LearningAnkiStats(
    val totalCards: Int = 0,
    val dueNow: Int = 0,
    val newCards: Int = 0,
    val learningCards: Int = 0,
    val relearningCards: Int = 0,
    val reviewCards: Int = 0,
    val nextDueAt: String? = null,
)

data class LearningAnkiNext(
    val unitId: Long,
    val unitTitle: String,
    val sync: LearningAnkiSync?,
    val card: LearningAnkiCard?,
    val cardIsDue: Boolean,
    val stats: LearningAnkiStats,
)

data class LearningAnkiReviewResult(
    val reviewedCard: LearningAnkiCard?,
    val nextCard: LearningAnkiCard?,
    val nextCardIsDue: Boolean,
    val stats: LearningAnkiStats,
)
