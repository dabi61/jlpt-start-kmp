package codes.jlpt.start.features.user.domain.model

data class UserStats(
    val level: String,
    val streak: Int,
    val lastStudyDate: String?,
    val displayName: String,
)
