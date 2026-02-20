package codes.jlpt.start.core.network

import kotlinx.serialization.Serializable

@Serializable
data class ApiMeta(
    val code: Int,
    val type: String,
    val message: String,
)
