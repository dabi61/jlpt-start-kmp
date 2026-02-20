package codes.jlpt.start.features.practice.domain.model

enum class PracticeAttemptStatus {
    InProgress,
    Submitted,
    Abandoned,
    Unknown,
}

data class PracticeQuestion(
    val questionItemId: Long,
    val prompt: String = "",
    val options: List<String> = emptyList(),
)

data class PracticeAnswerInput(
    val questionItemId: Long,
    val selectedAnswer: Int,
    val responseTimeMs: Long? = null,
)

data class PracticeAnswer(
    val questionItemId: Long,
    val selectedAnswer: Int,
    val correctAnswer: Int?,
    val isCorrect: Boolean?,
)

data class PracticeAttempt(
    val id: Long,
    val level: String,
    val examId: Long,
    val status: PracticeAttemptStatus,
    val totalItems: Int,
    val answeredItems: Int,
    val correctItems: Int,
    val score: Int?,
    val durationMs: Long?,
    val startedAt: String?,
    val submittedAt: String?,
)

data class PracticeProgressSummary(
    val level: String?,
    val examId: Long?,
    val totalAttempts: Int,
    val submittedAttempts: Int,
    val averageScore: Int?,
    val bestScore: Int?,
)

