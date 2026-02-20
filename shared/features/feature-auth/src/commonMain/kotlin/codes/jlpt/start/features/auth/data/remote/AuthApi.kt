package codes.jlpt.start.features.auth.data.remote

import codes.jlpt.start.core.network.ApiEnvelope
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.core.network.EndpointRegistry
import codes.jlpt.start.features.auth.data.dto.LoginData
import codes.jlpt.start.features.auth.data.dto.LoginRequest
import codes.jlpt.start.features.auth.data.dto.RegisterData
import codes.jlpt.start.features.auth.data.dto.RegisterRequest
import codes.jlpt.start.features.auth.data.dto.ResendOtpRequest
import codes.jlpt.start.features.auth.data.dto.UserDto
import codes.jlpt.start.features.auth.data.dto.VerifyOtpRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.serialization.json.JsonObject

class AuthApi(
    private val client: HttpClient,
) {
    suspend fun register(request: RegisterRequest): ApiResult<RegisterData> {
        return postEnvelope(EndpointRegistry.register, request)
    }

    suspend fun verifyOtp(request: VerifyOtpRequest): ApiResult<Unit> {
        return when (val result = postEnvelope<JsonObject, VerifyOtpRequest>(EndpointRegistry.verifyOtp, request)) {
            is ApiResult.Success -> ApiResult.Success(Unit, result.message)
            is ApiResult.Failure -> result
        }
    }

    suspend fun resendOtp(request: ResendOtpRequest): ApiResult<Unit> {
        return when (val result = postEnvelope<JsonObject, ResendOtpRequest>(EndpointRegistry.resendOtp, request)) {
            is ApiResult.Success -> ApiResult.Success(Unit, result.message)
            is ApiResult.Failure -> result
        }
    }

    suspend fun login(request: LoginRequest): ApiResult<LoginData> {
        return postEnvelope(EndpointRegistry.login, request)
    }

    suspend fun me(): ApiResult<UserDto> {
        return try {
            val envelope = client.get(EndpointRegistry.me).body<ApiEnvelope<UserDto>>()
            envelope.toApiResult()
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }

    private suspend inline fun <reified T, reified B> postEnvelope(path: String, body: B): ApiResult<T> {
        return try {
            val envelope = client.post(path) { setBody(body) }.body<ApiEnvelope<T>>()
            envelope.toApiResult()
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }

    private fun <T> ApiEnvelope<T>.toApiResult(): ApiResult<T> {
        val payload = data
        return if (meta.code in 200..299 && payload != null) {
            ApiResult.Success(payload, meta.message)
        } else {
            ApiResult.Failure(meta.code, meta.message)
        }
    }
}
