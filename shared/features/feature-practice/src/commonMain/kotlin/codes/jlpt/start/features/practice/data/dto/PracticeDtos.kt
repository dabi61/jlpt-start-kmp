package codes.jlpt.start.features.practice.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class CreatePracticeAttemptRequest(
    val level: String,
    @SerialName("exam_id") val examId: Long,
    val resume: Boolean = true,
    val metadata: JsonObject? = null,
)

@Serializable
data class SavePracticeAnswerRequest(
    @SerialName("question_item_id") val questionItemId: Long,
    @SerialName("selected_answer") val selectedAnswer: Int,
    @SerialName("response_time_ms") val responseTimeMs: Long? = null,
    val metadata: JsonObject? = null,
)

@Serializable
data class SavePracticeAnswersRequest(
    val answers: List<SavePracticeAnswerRequest>,
)

