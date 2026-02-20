package codes.jlpt.start.features.auth.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.auth.domain.repository.AuthRepository

class LogoutUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(): DomainResult<Unit> {
        return repository.logoutLocal()
    }
}
