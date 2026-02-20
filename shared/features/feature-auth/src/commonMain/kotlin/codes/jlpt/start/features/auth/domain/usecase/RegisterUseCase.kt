package codes.jlpt.start.features.auth.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.auth.domain.repository.AuthRepository

class RegisterUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String, displayName: String): DomainResult<String> {
        return repository.register(email = email, password = password, displayName = displayName)
    }
}
