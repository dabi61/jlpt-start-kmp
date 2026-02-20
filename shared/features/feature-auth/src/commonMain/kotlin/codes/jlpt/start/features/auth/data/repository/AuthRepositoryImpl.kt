package codes.jlpt.start.features.auth.data.repository

import codes.jlpt.start.core.domain.error.DomainError
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.core.storage.TokenStore
import codes.jlpt.start.features.auth.data.dto.LoginRequest
import codes.jlpt.start.features.auth.data.dto.RegisterRequest
import codes.jlpt.start.features.auth.data.dto.ResendOtpRequest
import codes.jlpt.start.features.auth.data.dto.VerifyOtpRequest
import codes.jlpt.start.features.auth.data.mapper.toDomain
import codes.jlpt.start.features.auth.data.remote.AuthApi
import codes.jlpt.start.features.auth.domain.model.AuthUser
import codes.jlpt.start.features.auth.domain.model.LoginResult
import codes.jlpt.start.features.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val tokenStore: TokenStore,
) : AuthRepository {

    override suspend fun register(email: String, password: String, displayName: String): DomainResult<String> {
        val result = api.register(
            RegisterRequest(
                email = email,
                password1 = password,
                password2 = password,
                displayName = displayName,
            )
        )

        return when (result) {
            is ApiResult.Success -> DomainResult.Success(result.value.email)
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun verifyOtp(email: String, otp: String): DomainResult<Unit> {
        val result = api.verifyOtp(VerifyOtpRequest(email = email, otp = otp))
        return when (result) {
            is ApiResult.Success -> DomainResult.Success(Unit)
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun resendOtp(email: String): DomainResult<Unit> {
        val result = api.resendOtp(ResendOtpRequest(email = email))
        return when (result) {
            is ApiResult.Success -> DomainResult.Success(Unit)
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun login(email: String, password: String): DomainResult<LoginResult> {
        val result = api.login(LoginRequest(email = email, password = password))

        return when (result) {
            is ApiResult.Success -> {
                val login = result.value.toDomain()
                tokenStore.save(
                    access = login.tokens.accessToken,
                    accessExp = login.tokens.accessExpiresAtEpochSec,
                    refresh = login.tokens.refreshToken,
                    refreshExp = login.tokens.refreshExpiresAtEpochSec,
                )
                DomainResult.Success(login)
            }

            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun me(): DomainResult<AuthUser> {
        val result = api.me()
        return when (result) {
            is ApiResult.Success -> DomainResult.Success(result.value.toDomain())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun logoutLocal(): DomainResult<Unit> {
        tokenStore.clear()
        return DomainResult.Success(Unit)
    }

    private fun ApiResult.Failure.toDomainError(): DomainError {
        return when (code) {
            400, 422 -> DomainError.Validation(message)
            401 -> DomainError.Unauthorized(message)
            403 -> DomainError.Forbidden(message)
            404 -> DomainError.NotFound(message)
            409 -> DomainError.Conflict(message)
            in 500..599 -> DomainError.Server(message)
            null -> DomainError.Network(message)
            else -> DomainError.Unknown(message)
        }
    }
}
