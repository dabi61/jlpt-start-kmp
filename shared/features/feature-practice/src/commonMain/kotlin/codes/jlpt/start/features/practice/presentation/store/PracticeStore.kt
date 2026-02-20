package codes.jlpt.start.features.practice.presentation.store

import codes.jlpt.start.core.domain.coroutine.DispatcherProvider
import codes.jlpt.start.core.domain.mvi.BaseMviStore
import codes.jlpt.start.features.practice.presentation.contract.PracticeEffect
import codes.jlpt.start.features.practice.presentation.contract.PracticeIntent
import codes.jlpt.start.features.practice.presentation.contract.PracticeResult
import codes.jlpt.start.features.practice.presentation.contract.PracticeState
import codes.jlpt.start.features.practice.presentation.processor.PracticeProcessor
import codes.jlpt.start.features.practice.presentation.reducer.PracticeReducer

class PracticeStore(
    reducer: PracticeReducer,
    processor: PracticeProcessor,
    dispatcherProvider: DispatcherProvider,
) : BaseMviStore<PracticeIntent, PracticeState, PracticeResult, PracticeEffect>(
    initialState = PracticeState(),
    reducer = reducer,
    processor = processor,
    dispatcherProvider = dispatcherProvider,
)

