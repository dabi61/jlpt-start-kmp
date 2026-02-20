package codes.jlpt.start.core.network

import kotlinx.serialization.Serializable

@Serializable
data class PagedResult<T>(
    val count: Int,
    val next: String? = null,
    val previous: String? = null,
    val results: List<T> = emptyList(),
)
