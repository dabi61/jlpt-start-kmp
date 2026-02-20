package codes.jlpt.start.features.learning.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LessonDto(
    val id: Long = 0,
    val title: String = "",
    val description: String = "",
    val level: String = "",
    @SerialName("unit_count") val unitCount: Int = 0,
    @SerialName("completed_unit_count") val completedUnitCount: Int = 0,
    @SerialName("progress_percent") val progressPercent: Int? = null,
)

@Serializable
data class UnitDto(
    val id: Long = 0,
    val title: String = "",
    val name: String? = null,
    @SerialName("unit_type") val unitType: String? = null,
    val status: String? = null,
)

@Serializable
data class UnitDetailItemDto(
    val id: Long = 0,
    val title: String = "",
    val prompt: String? = null,
    val question: String? = null,
    val answer: String? = null,
    val meaning: String? = null,
    @SerialName("unit_type") val unitType: String? = null,
)

@Serializable
data class ProgressUpsertRequest(
    @SerialName("unit_id") val unitId: Long,
    val status: String,
    val score: Int? = null,
)

@Serializable
data class ProgressUpsertData(
    @SerialName("unit_id") val unitId: Long = 0,
    val status: String = "",
    val score: Int? = null,
)

@Serializable
data class AnkiReviewRequest(
    @SerialName("card_id") val cardId: Long,
    val rating: String,
    @SerialName("response_time_ms") val responseTimeMs: Long? = null,
)

data class ProgressUpsertPayload(
    val unitId: Long,
    val status: String,
    val score: Int?,
    val created: Boolean,
    val message: String,
)
