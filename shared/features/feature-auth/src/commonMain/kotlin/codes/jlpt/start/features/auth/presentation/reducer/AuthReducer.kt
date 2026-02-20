package codes.jlpt.start.features.auth.presentation.reducer

import codes.jlpt.start.core.domain.mvi.Reducer
import codes.jlpt.start.features.auth.presentation.contract.AuthResult
import codes.jlpt.start.features.auth.presentation.contract.AuthState
import codes.jlpt.start.features.auth.presentation.contract.AuthStep

class AuthReducer : Reducer<AuthState, AuthResult> {
    override fun reduce(previous: AuthState, result: AuthResult): AuthState {
        return when (result) {
            AuthResult.ClearError -> previous.copy(error = null)
            AuthResult.Loading -> previous.copy(loading = true, error = null)
            is AuthResult.Registered -> previous.copy(
                step = AuthStep.VerifyOtp,
                loading = false,
                email = result.email,
                error = null,
            )

            is AuthResult.OtpVerified -> previous.copy(
                step = AuthStep.Login,
                loading = false,
                email = result.email,
                error = null,
            )

            is AuthResult.LoggedIn -> previous.copy(
                step = AuthStep.Authenticated,
                loading = false,
                user = result.user,
                error = null,
            )

            AuthResult.LoggedOut -> previous.copy(
                step = AuthStep.Login,
                loading = false,
                user = null,
                error = null,
            )

            is AuthResult.Error -> previous.copy(loading = false, error = result.error)
        }
    }
}
