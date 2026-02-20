package codes.jlpt.start.features.user.data.remote

import codes.jlpt.start.core.network.ApiEnvelope
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.core.network.EndpointRegistry
import codes.jlpt.start.features.user.data.dto.AvatarInfoDto
import codes.jlpt.start.features.user.data.dto.AvatarUploadUrlDto
import codes.jlpt.start.features.user.data.dto.UserProfileDto
import codes.jlpt.start.features.user.data.dto.UserStatsDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.serialization.json.JsonObject

class UserApi(
    private val client: HttpClient,
) {
    suspend fun getStats(): ApiResult<UserStatsDto> {
        return getEnvelope(EndpointRegistry.userStats)
    }

    suspend fun getProfile(): ApiResult<UserProfileDto> {
        return getEnvelope(EndpointRegistry.userProfile)
    }

    suspend fun patchProfile(payload: JsonObject): ApiResult<UserProfileDto> {
        return patchEnvelope(
            path = EndpointRegistry.userProfile,
            body = payload,
        )
    }

    suspend fun requestAvatarUploadUrl(payload: JsonObject): ApiResult<AvatarUploadUrlDto> {
        return postEnvelope(
            path = EndpointRegistry.avatarUploadUrl,
            body = payload,
        )
    }

    suspend fun confirmAvatar(payload: JsonObject): ApiResult<AvatarInfoDto> {
        return postEnvelope(
            path = EndpointRegistry.avatarConfirm,
            body = payload,
        )
    }

    suspend fun deleteAvatar(): ApiResult<Unit> {
        return try {
            val envelope = client.delete(EndpointRegistry.avatar).body<ApiEnvelope<JsonObject>>()
            if (envelope.meta.code in 200..299) {
                ApiResult.Success(Unit, envelope.meta.message)
            } else {
                ApiResult.Failure(envelope.meta.code, envelope.meta.message)
            }
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }

    private suspend inline fun <reified T> getEnvelope(path: String): ApiResult<T> {
        return try {
            val envelope = client.get(path).body<ApiEnvelope<T>>()
            val payload = envelope.data
            if (envelope.meta.code in 200..299 && payload != null) {
                ApiResult.Success(payload, envelope.meta.message)
            } else {
                ApiResult.Failure(envelope.meta.code, envelope.meta.message)
            }
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }

    private suspend inline fun <reified B, reified T> postEnvelope(
        path: String,
        body: B,
    ): ApiResult<T> {
        return try {
            val envelope = client.post(path) {
                setBody(body)
            }.body<ApiEnvelope<T>>()
            val payload = envelope.data
            if (envelope.meta.code in 200..299 && payload != null) {
                ApiResult.Success(payload, envelope.meta.message)
            } else {
                ApiResult.Failure(envelope.meta.code, envelope.meta.message)
            }
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }

    private suspend inline fun <reified B, reified T> patchEnvelope(
        path: String,
        body: B,
    ): ApiResult<T> {
        return try {
            val envelope = client.patch(path) {
                setBody(body)
            }.body<ApiEnvelope<T>>()
            val payload = envelope.data
            if (envelope.meta.code in 200..299 && payload != null) {
                ApiResult.Success(payload, envelope.meta.message)
            } else {
                ApiResult.Failure(envelope.meta.code, envelope.meta.message)
            }
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }
}
