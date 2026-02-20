package codes.jlpt.start.app.session

import codes.jlpt.start.core.analytics.AnalyticsEvent
import codes.jlpt.start.core.analytics.AnalyticsTracker
import codes.jlpt.start.core.domain.error.DomainError
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.testing.FakeTokenStore
import codes.jlpt.start.features.auth.domain.model.AuthTokens
import codes.jlpt.start.features.auth.domain.model.AuthUser
import codes.jlpt.start.features.auth.domain.model.LoginResult
import codes.jlpt.start.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class DefaultSessionManagerTest {
    @Test
    fun bootstrap_withoutTokens_returnsUnauthenticated_andEmitsLoggedOut() = runBlocking {
        val tokenStore = FakeTokenStore()
        val authRepository = FakeAuthRepository(meResult = DomainResult.Failure(DomainError.Unauthorized("expired")))
        val tracker = FakeAnalyticsTracker()
        val manager = DefaultSessionManager(tokenStore, authRepository, tracker)

        val eventDeferred = async { manager.events.first() }
        val state = manager.bootstrap()

        assertIs<SessionState.Unauthenticated>(state)
        assertEquals(SessionEvent.LoggedOut(LogoutReason.NoSession), eventDeferred.await())
    }

    @Test
    fun bootstrap_withValidTokensAndUser_returnsAuthenticated() = runBlocking {
        val tokenStore = FakeTokenStore().apply {
            save(access = "a", accessExp = 1000, refresh = "r", refreshExp = 2000)
        }
        val expectedUser = AuthUser(
            id = 1,
            email = "learner@example.com",
            displayName = "Learner",
            level = "N4",
            streak = 4,
        )
        val authRepository = FakeAuthRepository(meResult = DomainResult.Success(expectedUser))
        val tracker = FakeAnalyticsTracker()
        val manager = DefaultSessionManager(tokenStore, authRepository, tracker)

        val eventDeferred = async { manager.events.first() }
        val state = manager.bootstrap()

        val authenticated = assertIs<SessionState.Authenticated>(state)
        assertEquals(expectedUser, authenticated.user)
        assertEquals(SessionEvent.LoggedIn(expectedUser), eventDeferred.await())
    }

    @Test
    fun bootstrap_withUnauthorized_clearsTokens_andEmitsSessionExpired() = runBlocking {
        val tokenStore = FakeTokenStore().apply {
            save(access = "a", accessExp = 1000, refresh = "r", refreshExp = 2000)
        }
        val authRepository = FakeAuthRepository(meResult = DomainResult.Failure(DomainError.Unauthorized("expired")))
        val tracker = FakeAnalyticsTracker()
        val manager = DefaultSessionManager(tokenStore, authRepository, tracker)

        val eventDeferred = async { manager.events.first() }
        val state = manager.bootstrap()

        assertIs<SessionState.Unauthenticated>(state)
        assertEquals(SessionEvent.SessionExpired, eventDeferred.await())
        assertNull(tokenStore.getAccessToken())
        assertNull(tokenStore.getRefreshToken())
        assertEquals("auth_refresh_failed", tracker.events.last().name)
    }

    @Test
    fun logoutLocal_clearsToken_andEmitsLoggedOut() = runBlocking {
        val tokenStore = FakeTokenStore().apply {
            save(access = "a", accessExp = 1000, refresh = "r", refreshExp = 2000)
        }
        val authRepository = FakeAuthRepository(meResult = DomainResult.Failure(DomainError.Network("n/a")))
        val tracker = FakeAnalyticsTracker()
        val manager = DefaultSessionManager(tokenStore, authRepository, tracker)

        val eventDeferred = async { manager.events.first() }
        manager.logoutLocal(LogoutReason.UserInitiated)

        assertEquals(SessionEvent.LoggedOut(LogoutReason.UserInitiated), eventDeferred.await())
        assertNull(tokenStore.getAccessToken())
        assertNull(tokenStore.getRefreshToken())
        assertEquals("auth_logout_success", tracker.events.last().name)
    }
}

private class FakeAuthRepository(
    private val meResult: DomainResult<AuthUser>,
) : AuthRepository {
    override suspend fun register(email: String, password: String, displayName: String): DomainResult<String> {
        return DomainResult.Success(email)
    }

    override suspend fun verifyOtp(email: String, otp: String): DomainResult<Unit> {
        return DomainResult.Success(Unit)
    }

    override suspend fun resendOtp(email: String): DomainResult<Unit> {
        return DomainResult.Success(Unit)
    }

    override suspend fun login(email: String, password: String): DomainResult<LoginResult> {
        return DomainResult.Success(
            LoginResult(
                user = AuthUser(
                    id = 1,
                    email = email,
                    displayName = "Test",
                    level = "N5",
                    streak = 0,
                ),
                tokens = AuthTokens(
                    accessToken = "access",
                    accessExpiresAtEpochSec = 1000,
                    refreshToken = "refresh",
                    refreshExpiresAtEpochSec = 2000,
                ),
            )
        )
    }

    override suspend fun me(): DomainResult<AuthUser> = meResult

    override suspend fun logoutLocal(): DomainResult<Unit> {
        return DomainResult.Success(Unit)
    }
}

private class FakeAnalyticsTracker : AnalyticsTracker {
    val events = mutableListOf<AnalyticsEvent>()

    override fun track(event: AnalyticsEvent) {
        events.add(event)
    }
}
