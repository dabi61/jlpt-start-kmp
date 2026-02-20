package codes.jlpt.start.app.session

import codes.jlpt.start.features.auth.domain.model.AuthUser
import codes.jlpt.start.features.auth.domain.model.LoginResult
import kotlinx.coroutines.flow.Flow

enum class LogoutReason {
    UserInitiated,
    SessionExpired,
    TokenRefreshFailed,
    NoSession,
}

sealed interface SessionState {
    data class Authenticated(val user: AuthUser?) : SessionState
    data object Unauthenticated : SessionState
}

sealed interface SessionEvent {
    data class LoggedIn(val user: AuthUser?) : SessionEvent
    data class LoggedOut(val reason: LogoutReason) : SessionEvent
    data object SessionExpired : SessionEvent
    data class ProfileUpdated(val user: AuthUser) : SessionEvent
}

interface SessionManager {
    suspend fun bootstrap(): SessionState
    suspend fun onLoginSuccess(data: LoginResult)
    suspend fun logoutLocal(reason: LogoutReason)
    val events: Flow<SessionEvent>
}
