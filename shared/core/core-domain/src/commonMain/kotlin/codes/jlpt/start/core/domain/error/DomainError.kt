package codes.jlpt.start.core.domain.error

sealed interface DomainError {
    data class Validation(val message: String) : DomainError
    data class Unauthorized(val message: String) : DomainError
    data class Forbidden(val message: String) : DomainError
    data class NotFound(val message: String) : DomainError
    data class Conflict(val message: String) : DomainError
    data class Server(val message: String) : DomainError
    data class Network(val message: String) : DomainError
    data class Unknown(val message: String) : DomainError
}
