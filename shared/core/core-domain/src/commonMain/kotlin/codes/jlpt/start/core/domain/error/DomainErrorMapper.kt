package codes.jlpt.start.core.domain.error

object DomainErrorMapper {
    fun toUiError(error: DomainError): UiError {
        val message = when (error) {
            is DomainError.Validation -> error.message
            is DomainError.Unauthorized -> "Session expired. Please log in again."
            is DomainError.Forbidden -> "You do not have permission to perform this action."
            is DomainError.NotFound -> "Requested data was not found."
            is DomainError.Conflict -> error.message
            is DomainError.Server -> "Server is busy. Please try again."
            is DomainError.Network -> "Network error. Check your connection and retry."
            is DomainError.Unknown -> "Unexpected error. Please try again."
        }

        val recoverable = error !is DomainError.Forbidden
        return UiError(message = message, recoverable = recoverable)
    }
}
