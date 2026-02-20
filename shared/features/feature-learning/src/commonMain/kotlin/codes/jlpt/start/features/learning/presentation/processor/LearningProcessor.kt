package codes.jlpt.start.features.learning.presentation.processor

import codes.jlpt.start.core.domain.error.DomainErrorMapper
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.domain.mvi.Processor
import codes.jlpt.start.features.learning.domain.usecase.GetLessonUnitsUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetLessonsUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetLearningProgressUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetUnitDetailUseCase
import codes.jlpt.start.features.learning.domain.usecase.UpsertProgressUseCase
import codes.jlpt.start.features.learning.presentation.contract.LearningEffect
import codes.jlpt.start.features.learning.presentation.contract.LearningIntent
import codes.jlpt.start.features.learning.presentation.contract.LearningResult

class LearningProcessor(
    private val getLessonsUseCase: GetLessonsUseCase,
    private val getLearningProgressUseCase: GetLearningProgressUseCase,
    private val getLessonUnitsUseCase: GetLessonUnitsUseCase,
    private val getUnitDetailUseCase: GetUnitDetailUseCase,
    private val upsertProgressUseCase: UpsertProgressUseCase,
) : Processor<LearningIntent, LearningResult, LearningEffect> {

    override suspend fun process(
        intent: LearningIntent,
        emitResult: suspend (LearningResult) -> Unit,
        emitEffect: suspend (LearningEffect) -> Unit,
    ) {
        when (intent) {
            LearningIntent.ClearError -> emitResult(LearningResult.ClearError)

            LearningIntent.BackToHome -> {
                emitResult(LearningResult.NavigateHome)
                emitEffect(LearningEffect.NavigateToHome)
            }

            is LearningIntent.LoadHome -> {
                emitResult(LearningResult.LoadingHome)
                when (val result = getLessonsUseCase(level = intent.level, search = intent.search)) {
                    is DomainResult.Success -> {
                        val progress = when (val progressResult = getLearningProgressUseCase()) {
                            is DomainResult.Success -> progressResult.value
                            is DomainResult.Failure -> {
                                emitEffect(LearningEffect.ShowMessage(DomainErrorMapper.toUiError(progressResult.error).message))
                                emptyList()
                            }
                        }
                        emitResult(LearningResult.HomeLoaded(result.value, progress))
                    }
                    is DomainResult.Failure -> emitResult(LearningResult.Error(DomainErrorMapper.toUiError(result.error)))
                }
            }

            is LearningIntent.OpenLesson -> {
                emitResult(LearningResult.LoadingUnits(intent.lessonId))
                when (val result = getLessonUnitsUseCase(lessonId = intent.lessonId)) {
                    is DomainResult.Success -> {
                        emitResult(LearningResult.UnitsLoaded(intent.lessonId, result.value))
                        if (result.value.isEmpty()) {
                            emitEffect(LearningEffect.ShowMessage("No units found for this lesson."))
                        }
                    }

                    is DomainResult.Failure -> emitResult(LearningResult.Error(DomainErrorMapper.toUiError(result.error)))
                }
            }

            is LearningIntent.OpenUnit -> {
                emitResult(LearningResult.LoadingUnitDetail(intent.unitId))
                when (
                    val result = getUnitDetailUseCase(
                        unitId = intent.unitId,
                        unitType = intent.unitType,
                    )
                ) {
                    is DomainResult.Success -> {
                        emitResult(LearningResult.UnitDetailLoaded(result.value))
                        emitEffect(LearningEffect.NavigateToUnit(intent.unitId))
                    }

                    is DomainResult.Failure -> emitResult(LearningResult.Error(DomainErrorMapper.toUiError(result.error)))
                }
            }

            is LearningIntent.SaveProgress -> {
                emitResult(LearningResult.SavingProgress)
                when (
                    val result = upsertProgressUseCase(
                        unitId = intent.unitId,
                        status = intent.status,
                        score = intent.score,
                    )
                ) {
                    is DomainResult.Success -> {
                        emitResult(LearningResult.ProgressSaved(result.value))
                        emitEffect(
                            LearningEffect.ShowMessage(
                                if (result.value.created) {
                                    "Progress created successfully."
                                } else {
                                    "Progress updated successfully."
                                }
                            )
                        )
                    }

                    is DomainResult.Failure -> emitResult(LearningResult.Error(DomainErrorMapper.toUiError(result.error)))
                }
            }
        }
    }
}
