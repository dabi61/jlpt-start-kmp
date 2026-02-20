package codes.jlpt.start.core.network

sealed class ApiResult<out T> {
    data class Success<T>(val value: T, val message: String) : ApiResult<T>()
    data class Failure(val code: Int?, val message: String) : ApiResult<Nothing>()
}
