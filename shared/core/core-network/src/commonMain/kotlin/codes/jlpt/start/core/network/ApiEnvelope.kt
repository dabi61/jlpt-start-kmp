package codes.jlpt.start.core.network

import kotlinx.serialization.Serializable

@Serializable
data class ApiEnvelope<T>(
    val meta: ApiMeta,
    val data: T? = null,
)
