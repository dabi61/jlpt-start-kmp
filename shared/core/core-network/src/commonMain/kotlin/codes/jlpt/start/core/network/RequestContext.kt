package codes.jlpt.start.core.network

import io.ktor.http.HttpMethod

data class RequestContext(
    val endpoint: String,
    val method: HttpMethod,
    val requiresAuth: Boolean = true,
    val query: Map<String, String?> = emptyMap(),
)
