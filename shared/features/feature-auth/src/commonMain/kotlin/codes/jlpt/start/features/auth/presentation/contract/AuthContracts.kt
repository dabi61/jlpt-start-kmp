package codes.jlpt.start.features.auth.presentation.contract

import codes.jlpt.start.core.domain.error.UiError
import codes.jlpt.start.core.domain.mvi.MviEffect
import codes.jlpt.start.core.domain.mvi.MviIntent
import codes.jlpt.start.core.domain.mvi.MviResult
import codes.jlpt.start.core.domain.mvi.MviState
import codes.jlpt.start.features.auth.domain.model.AuthUser

enum class AuthStep {
    Register,
    VerifyOtp,
    Login,
    Authenticated,
}

sealed interface AuthIntent : MviIntent {
    data class Register(val email: String, val password: String, val displayName: String) : AuthIntent
    data class VerifyOtp(val email: String, val otp: String) : AuthIntent
    data class ResendOtp(val email: String) : AuthIntent
    data class Login(val email: String, val password: String) : AuthIntent
    data object Logout : AuthIntent
    data object ClearError : AuthIntent
}

data class AuthState(
    val step: AuthStep = AuthStep.Login,
    val loading: Boolean = false,
    val email: String = "",
    val user: AuthUser? = null,
    val error: UiError? = null,
) : MviState

sealed interface AuthEffect : MviEffect {
    data class ShowMessage(val text: String) : AuthEffect
    data object NavigateHome : AuthEffect
    data object NavigateLogin : AuthEffect
}

sealed interface AuthResult : MviResult {
    data object Loading : AuthResult
    data class Registered(val email: String) : AuthResult
    data class OtpVerified(val email: String) : AuthResult
    data class LoggedIn(val user: AuthUser) : AuthResult
    data object LoggedOut : AuthResult
    data class Error(val error: UiError) : AuthResult
    data object ClearError : AuthResult
}
