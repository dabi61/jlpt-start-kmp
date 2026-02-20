package codes.jlpt.start.features.auth.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.auth.domain.model.LoginResult
import codes.jlpt.start.features.auth.domain.repository.AuthRepository

class LoginUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): DomainResult<LoginResult> {
        return repository.login(email = email, password = password)
    }
}
