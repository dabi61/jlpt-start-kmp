package codes.jlpt.start.features.auth.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.auth.domain.repository.AuthRepository

class ResendOtpUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String): DomainResult<Unit> {
        return repository.resendOtp(email)
    }
}
