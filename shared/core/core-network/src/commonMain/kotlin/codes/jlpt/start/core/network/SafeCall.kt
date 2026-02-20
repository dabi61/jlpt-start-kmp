package codes.jlpt.start.core.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

suspend inline fun <reified T> HttpClient.getEnvelope(path: String): ApiResult<T> {
    return try {
        val envelope = get(path).body<ApiEnvelope<T>>()
        if (envelope.meta.code in 200..299 && envelope.data != null) {
            ApiResult.Success(envelope.data, envelope.meta.message)
        } else {
            ApiResult.Failure(envelope.meta.code, envelope.meta.message)
        }
    } catch (t: Throwable) {
        ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
    }
}
