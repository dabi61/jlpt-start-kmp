package codes.jlpt.start.core.domain.mvi

import codes.jlpt.start.core.domain.coroutine.DispatcherProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

abstract class BaseMviStore<I : MviIntent, S : MviState, R : MviResult, E : MviEffect>(
    initialState: S,
    private val reducer: Reducer<S, R>,
    private val processor: Processor<I, R, E>,
    dispatcherProvider: DispatcherProvider,
) : MviStore<I, S, E> {

    private val job = SupervisorJob()
    protected val scope = CoroutineScope(job + dispatcherProvider.main)

    private val intents = Channel<I>(Channel.UNLIMITED)
    private val _effects = Channel<E>(Channel.BUFFERED)
    private val _state = MutableStateFlow(initialState)

    final override val state: StateFlow<S> = _state.asStateFlow()
    final override val effects: Flow<E> = _effects.receiveAsFlow()

    init {
        scope.launch {
            for (intent in intents) {
                processor.process(
                    intent = intent,
                    emitResult = { result ->
                        _state.value = reducer.reduce(_state.value, result)
                    },
                    emitEffect = { effect ->
                        _effects.send(effect)
                    },
                )
            }
        }
    }

    final override fun dispatch(intent: I) {
        scope.launch {
            intents.send(intent)
        }
    }

    final override fun clear() {
        job.cancel()
    }
}
