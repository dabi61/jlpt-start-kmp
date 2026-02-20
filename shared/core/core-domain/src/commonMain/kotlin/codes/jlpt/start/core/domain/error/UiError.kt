package codes.jlpt.start.core.domain.error

data class UiError(
    val message: String,
    val recoverable: Boolean = true,
)
