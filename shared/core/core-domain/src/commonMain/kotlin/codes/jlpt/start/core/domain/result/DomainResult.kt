package codes.jlpt.start.core.domain.result

sealed class DomainResult<out T> {
    data class Success<T>(val value: T) : DomainResult<T>()
    data class Failure(val error: codes.jlpt.start.core.domain.error.DomainError) : DomainResult<Nothing>()
}
