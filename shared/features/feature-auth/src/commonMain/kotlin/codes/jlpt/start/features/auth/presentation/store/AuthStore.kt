package codes.jlpt.start.features.auth.presentation.store

import codes.jlpt.start.core.domain.coroutine.DispatcherProvider
import codes.jlpt.start.core.domain.mvi.BaseMviStore
import codes.jlpt.start.features.auth.presentation.contract.AuthEffect
import codes.jlpt.start.features.auth.presentation.contract.AuthIntent
import codes.jlpt.start.features.auth.presentation.contract.AuthResult
import codes.jlpt.start.features.auth.presentation.contract.AuthState
import codes.jlpt.start.features.auth.presentation.processor.AuthProcessor
import codes.jlpt.start.features.auth.presentation.reducer.AuthReducer

class AuthStore(
    reducer: AuthReducer,
    processor: AuthProcessor,
    dispatcherProvider: DispatcherProvider,
) : BaseMviStore<AuthIntent, AuthState, AuthResult, AuthEffect>(
    initialState = AuthState(),
    reducer = reducer,
    processor = processor,
    dispatcherProvider = dispatcherProvider,
)
