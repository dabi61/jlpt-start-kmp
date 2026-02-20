package codes.jlpt.start.features.auth.presentation.reducer

import codes.jlpt.start.core.domain.error.UiError
import codes.jlpt.start.features.auth.domain.model.AuthUser
import codes.jlpt.start.features.auth.presentation.contract.AuthResult
import codes.jlpt.start.features.auth.presentation.contract.AuthState
import codes.jlpt.start.features.auth.presentation.contract.AuthStep
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class AuthReducerTest {
    private val reducer = AuthReducer()

    @Test
    fun loading_setsLoadingTrue_andClearsError() {
        val state = AuthState(
            loading = false,
            error = UiError("old-error"),
        )

        val reduced = reducer.reduce(state, AuthResult.Loading)

        assertEquals(true, reduced.loading)
        assertNull(reduced.error)
    }

    @Test
    fun registered_movesToVerifyOtp_andPersistsEmail() {
        val reduced = reducer.reduce(AuthState(), AuthResult.Registered(email = "register@example.com"))

        assertEquals(AuthStep.VerifyOtp, reduced.step)
        assertEquals("register@example.com", reduced.email)
        assertFalse(reduced.loading)
    }

    @Test
    fun loggedIn_movesToAuthenticated_andStoresUser() {
        val user = AuthUser(
            id = 7L,
            email = "login@example.com",
            displayName = "Login User",
            level = "N3",
            streak = 9,
        )

        val reduced = reducer.reduce(AuthState(), AuthResult.LoggedIn(user))

        assertEquals(AuthStep.Authenticated, reduced.step)
        assertEquals("login@example.com", reduced.user?.email)
        assertFalse(reduced.loading)
    }

    @Test
    fun loggedOut_movesBackToLogin_andClearsUser() {
        val state = AuthState(
            step = AuthStep.Authenticated,
            user = AuthUser(
                id = 7L,
                email = "login@example.com",
                displayName = "Login User",
                level = "N3",
                streak = 9,
            ),
        )

        val reduced = reducer.reduce(state, AuthResult.LoggedOut)

        assertEquals(AuthStep.Login, reduced.step)
        assertNull(reduced.user)
        assertFalse(reduced.loading)
    }
}
