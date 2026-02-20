package codes.jlpt.start.features.user.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserStatsDto(
    val level: String = "",
    val streak: Int = 0,
    @SerialName("last_study_date") val lastStudyDate: String? = null,
    @SerialName("display_name") val displayName: String = "",
)
