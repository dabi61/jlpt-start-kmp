package codes.jlpt.start.core.domain.mvi

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface MviIntent
interface MviState
interface MviResult
interface MviEffect

fun interface Reducer<S : MviState, R : MviResult> {
    fun reduce(previous: S, result: R): S
}

interface Processor<I : MviIntent, R : MviResult, E : MviEffect> {
    suspend fun process(
        intent: I,
        emitResult: suspend (R) -> Unit,
        emitEffect: suspend (E) -> Unit,
    )
}

interface MviStore<I : MviIntent, S : MviState, E : MviEffect> {
    val state: StateFlow<S>
    val effects: Flow<E>
    fun dispatch(intent: I)
    fun clear()
}
