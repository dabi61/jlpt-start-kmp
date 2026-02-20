package codes.jlpt.start.features.learning.presentation.store

import codes.jlpt.start.core.domain.coroutine.DispatcherProvider
import codes.jlpt.start.core.domain.mvi.BaseMviStore
import codes.jlpt.start.features.learning.presentation.contract.LearningEffect
import codes.jlpt.start.features.learning.presentation.contract.LearningIntent
import codes.jlpt.start.features.learning.presentation.contract.LearningResult
import codes.jlpt.start.features.learning.presentation.contract.LearningState
import codes.jlpt.start.features.learning.presentation.processor.LearningProcessor
import codes.jlpt.start.features.learning.presentation.reducer.LearningReducer

class LearningStore(
    reducer: LearningReducer,
    processor: LearningProcessor,
    dispatcherProvider: DispatcherProvider,
) : BaseMviStore<LearningIntent, LearningState, LearningResult, LearningEffect>(
    initialState = LearningState(),
    reducer = reducer,
    processor = processor,
    dispatcherProvider = dispatcherProvider,
)
