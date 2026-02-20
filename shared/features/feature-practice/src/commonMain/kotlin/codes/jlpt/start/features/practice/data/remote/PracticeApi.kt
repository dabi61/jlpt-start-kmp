package codes.jlpt.start.features.practice.data.remote

import codes.jlpt.start.core.network.ApiEnvelope
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.core.network.EndpointRegistry
import codes.jlpt.start.core.network.QueryKeys
import codes.jlpt.start.core.network.UrlFactory
import codes.jlpt.start.features.practice.data.dto.CreatePracticeAttemptRequest
import codes.jlpt.start.features.practice.data.dto.SavePracticeAnswerRequest
import codes.jlpt.start.features.practice.data.dto.SavePracticeAnswersRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

class PracticeApi(
    private val client: HttpClient,
) {
    suspend fun createOrResumeAttempt(
        request: CreatePracticeAttemptRequest,
    ): ApiResult<JsonObject> {
        return postObject(EndpointRegistry.practiceAttempts, request)
    }

    suspend fun saveAnswer(
        attemptId: Long,
        request: SavePracticeAnswerRequest,
    ): ApiResult<JsonObject> {
        return postObject(EndpointRegistry.practiceAnswers(attemptId), request)
    }

    suspend fun saveAnswers(
        attemptId: Long,
        request: SavePracticeAnswersRequest,
    ): ApiResult<JsonObject> {
        return postObject(EndpointRegistry.practiceAnswers(attemptId), request)
    }

    suspend fun submitAttempt(attemptId: Long): ApiResult<JsonObject> {
        return postObject(
            path = EndpointRegistry.practiceSubmit(attemptId),
            body = JsonObject(emptyMap()),
        )
    }

    suspend fun abandonAttempt(attemptId: Long): ApiResult<JsonObject> {
        return postObject(
            path = EndpointRegistry.practiceAbandon(attemptId),
            body = JsonObject(emptyMap()),
        )
    }

    suspend fun getProgress(
        level: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<JsonElement> {
        val path = UrlFactory.addQuery(
            path = EndpointRegistry.practiceProgress,
            query = mapOf(
                QueryKeys.level to level,
                QueryKeys.page to page.toString(),
                QueryKeys.pageSize to pageSize.coerceIn(1, 100).toString(),
            ),
        )

        return try {
            val envelope = client.get(path).body<ApiEnvelope<JsonElement>>()
            if (envelope.meta.code !in 200..299) {
                ApiResult.Failure(envelope.meta.code, envelope.meta.message)
            } else {
                ApiResult.Success(
                    value = envelope.data ?: JsonArray(emptyList()),
                    message = envelope.meta.message,
                )
            }
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }

    private suspend inline fun <reified B> postObject(
        path: String,
        body: B,
    ): ApiResult<JsonObject> {
        return try {
            val envelope = client.post(path) {
                setBody(body)
            }.body<ApiEnvelope<JsonObject>>()

            if (envelope.meta.code !in 200..299) {
                ApiResult.Failure(envelope.meta.code, envelope.meta.message)
            } else {
                ApiResult.Success(
                    value = envelope.data ?: JsonObject(emptyMap()),
                    message = envelope.meta.message,
                )
            }
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }
}

