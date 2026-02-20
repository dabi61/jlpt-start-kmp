package codes.jlpt.start.core.network

data class ParsedNetworkError(
    val code: Int?,
    val message: String,
    val category: NetworkErrorCategory,
)

enum class NetworkErrorCategory {
    Validation,
    Unauthorized,
    Forbidden,
    NotFound,
    Conflict,
    Server,
    Network,
    Unknown,
}

object NetworkErrorParser {
    fun parse(failure: ApiResult.Failure): ParsedNetworkError {
        val category = when (failure.code) {
            400, 422 -> NetworkErrorCategory.Validation
            401 -> NetworkErrorCategory.Unauthorized
            403 -> NetworkErrorCategory.Forbidden
            404 -> NetworkErrorCategory.NotFound
            409 -> NetworkErrorCategory.Conflict
            in 500..599 -> NetworkErrorCategory.Server
            null -> NetworkErrorCategory.Network
            else -> NetworkErrorCategory.Unknown
        }

        return ParsedNetworkError(
            code = failure.code,
            message = failure.message,
            category = category,
        )
    }
}
