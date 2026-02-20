package codes.jlpt.start.features.auth.presentation.processor

import codes.jlpt.start.core.domain.error.DomainErrorMapper
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.domain.mvi.Processor
import codes.jlpt.start.features.auth.domain.usecase.LoginUseCase
import codes.jlpt.start.features.auth.domain.usecase.LogoutUseCase
import codes.jlpt.start.features.auth.domain.usecase.RegisterUseCase
import codes.jlpt.start.features.auth.domain.usecase.ResendOtpUseCase
import codes.jlpt.start.features.auth.domain.usecase.VerifyOtpUseCase
import codes.jlpt.start.features.auth.presentation.contract.AuthEffect
import codes.jlpt.start.features.auth.presentation.contract.AuthIntent
import codes.jlpt.start.features.auth.presentation.contract.AuthResult

class AuthProcessor(
    private val registerUseCase: RegisterUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val resendOtpUseCase: ResendOtpUseCase,
    private val loginUseCase: LoginUseCase,
    private val logoutUseCase: LogoutUseCase,
) : Processor<AuthIntent, AuthResult, AuthEffect> {

    override suspend fun process(
        intent: AuthIntent,
        emitResult: suspend (AuthResult) -> Unit,
        emitEffect: suspend (AuthEffect) -> Unit,
    ) {
        when (intent) {
            AuthIntent.ClearError -> emitResult(AuthResult.ClearError)
            AuthIntent.Logout -> {
                emitResult(AuthResult.Loading)
                when (logoutUseCase()) {
                    is DomainResult.Success -> {
                        emitResult(AuthResult.LoggedOut)
                        emitEffect(AuthEffect.NavigateLogin)
                    }

                    is DomainResult.Failure -> {
                        // logout local should not fail hard; keep user signed out path
                        emitResult(AuthResult.LoggedOut)
                        emitEffect(AuthEffect.NavigateLogin)
                    }
                }
            }

            is AuthIntent.Register -> {
                emitResult(AuthResult.Loading)
                when (val result = registerUseCase(intent.email, intent.password, intent.displayName)) {
                    is DomainResult.Success -> {
                        emitResult(AuthResult.Registered(result.value))
                        emitEffect(AuthEffect.ShowMessage("Verification code sent to your email."))
                    }

                    is DomainResult.Failure -> emitResult(AuthResult.Error(DomainErrorMapper.toUiError(result.error)))
                }
            }

            is AuthIntent.ResendOtp -> {
                emitResult(AuthResult.Loading)
                when (val result = resendOtpUseCase(intent.email)) {
                    is DomainResult.Success -> {
                        emitResult(AuthResult.ClearError)
                        emitEffect(AuthEffect.ShowMessage("OTP sent successfully."))
                    }

                    is DomainResult.Failure -> emitResult(AuthResult.Error(DomainErrorMapper.toUiError(result.error)))
                }
            }

            is AuthIntent.VerifyOtp -> {
                emitResult(AuthResult.Loading)
                when (val result = verifyOtpUseCase(intent.email, intent.otp)) {
                    is DomainResult.Success -> {
                        emitResult(AuthResult.OtpVerified(intent.email))
                        emitEffect(AuthEffect.ShowMessage("Account verified successfully."))
                    }

                    is DomainResult.Failure -> emitResult(AuthResult.Error(DomainErrorMapper.toUiError(result.error)))
                }
            }

            is AuthIntent.Login -> {
                emitResult(AuthResult.Loading)
                when (val result = loginUseCase(intent.email, intent.password)) {
                    is DomainResult.Success -> {
                        emitResult(AuthResult.LoggedIn(result.value.user))
                        emitEffect(AuthEffect.NavigateHome)
                    }

                    is DomainResult.Failure -> emitResult(AuthResult.Error(DomainErrorMapper.toUiError(result.error)))
                }
            }
        }
    }
}
