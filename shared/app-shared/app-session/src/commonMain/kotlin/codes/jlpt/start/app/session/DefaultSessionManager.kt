package codes.jlpt.start.app.session

import codes.jlpt.start.core.analytics.AnalyticsEvent
import codes.jlpt.start.core.analytics.AnalyticsTracker
import codes.jlpt.start.core.domain.error.DomainError
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.storage.TokenStore
import codes.jlpt.start.features.auth.domain.model.AuthUser
import codes.jlpt.start.features.auth.domain.model.LoginResult
import codes.jlpt.start.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class DefaultSessionManager(
    private val tokenStore: TokenStore,
    private val authRepository: AuthRepository,
    private val analyticsTracker: AnalyticsTracker,
) : SessionManager {

    private val eventStream = MutableSharedFlow<SessionEvent>(
        replay = 1,
        extraBufferCapacity = 8,
    )

    override val events: Flow<SessionEvent> = eventStream.asSharedFlow()

    override suspend fun bootstrap(): SessionState {
        val access = tokenStore.getAccessToken()
        val refresh = tokenStore.getRefreshToken()

        if (access.isNullOrBlank() || refresh.isNullOrBlank()) {
            eventStream.emit(SessionEvent.LoggedOut(LogoutReason.NoSession))
            return SessionState.Unauthenticated
        }

        return when (val meResult = authRepository.me()) {
            is DomainResult.Success -> {
                eventStream.emit(SessionEvent.LoggedIn(meResult.value))
                SessionState.Authenticated(meResult.value)
            }

            is DomainResult.Failure -> {
                val error = meResult.error
                when (error) {
                    is DomainError.Unauthorized -> {
                        tokenStore.clear()
                        eventStream.emit(SessionEvent.SessionExpired)
                        track("auth_refresh_failed", error.message)
                        SessionState.Unauthenticated
                    }

                    else -> {
                        // Keep local session while offline/server errors happen during bootstrap.
                        track("session_bootstrap_soft_failed", error.toString())
                        SessionState.Authenticated(user = null)
                    }
                }
            }
        }
    }

    override suspend fun onLoginSuccess(data: LoginResult) {
        eventStream.emit(SessionEvent.LoggedIn(data.user))
        track("auth_login_success", null)
    }

    override suspend fun logoutLocal(reason: LogoutReason) {
        tokenStore.clear()
        authRepository.logoutLocal()

        eventStream.emit(SessionEvent.LoggedOut(reason))
        if (reason == LogoutReason.SessionExpired || reason == LogoutReason.TokenRefreshFailed) {
            eventStream.emit(SessionEvent.SessionExpired)
        }

        track("auth_logout_success", reason.name)
    }

    suspend fun onProfileUpdated(user: AuthUser) {
        eventStream.emit(SessionEvent.ProfileUpdated(user))
    }

    private fun track(name: String, reason: String?) {
        val params = buildMap {
            if (reason != null) {
                put("reason", reason)
            }
        }
        analyticsTracker.track(AnalyticsEvent(name = name, params = params))
    }
}
