package codes.jlpt.start.features.auth.domain.usecase

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.auth.domain.repository.AuthRepository

class VerifyOtpUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, otp: String): DomainResult<Unit> {
        return repository.verifyOtp(email = email, otp = otp)
    }
}
