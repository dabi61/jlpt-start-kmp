package codes.jlpt.start.features.auth.domain.repository

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.auth.domain.model.AuthUser
import codes.jlpt.start.features.auth.domain.model.LoginResult

interface AuthRepository {
    suspend fun register(email: String, password: String, displayName: String): DomainResult<String>
    suspend fun verifyOtp(email: String, otp: String): DomainResult<Unit>
    suspend fun resendOtp(email: String): DomainResult<Unit>
    suspend fun login(email: String, password: String): DomainResult<LoginResult>
    suspend fun me(): DomainResult<AuthUser>
    suspend fun logoutLocal(): DomainResult<Unit>
}
