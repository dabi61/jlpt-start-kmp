package codes.jlpt.start.features.practice.presentation.processor

import codes.jlpt.start.core.domain.error.DomainErrorMapper
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.domain.mvi.Processor
import codes.jlpt.start.features.practice.domain.model.PracticeAnswerInput
import codes.jlpt.start.features.practice.domain.usecase.CreateOrResumePracticeAttemptUseCase
import codes.jlpt.start.features.practice.domain.usecase.SavePracticeAnswerUseCase
import codes.jlpt.start.features.practice.domain.usecase.SubmitPracticeAttemptUseCase
import codes.jlpt.start.features.practice.presentation.contract.PracticeEffect
import codes.jlpt.start.features.practice.presentation.contract.PracticeIntent
import codes.jlpt.start.features.practice.presentation.contract.PracticeResult

class PracticeProcessor(
    private val createOrResumeAttemptUseCase: CreateOrResumePracticeAttemptUseCase,
    private val savePracticeAnswerUseCase: SavePracticeAnswerUseCase,
    private val submitPracticeAttemptUseCase: SubmitPracticeAttemptUseCase,
) : Processor<PracticeIntent, PracticeResult, PracticeEffect> {
    private val submitInFlightAttemptIds = mutableSetOf<Long>()
    private val submittedAttemptIds = mutableSetOf<Long>()

    override suspend fun process(
        intent: PracticeIntent,
        emitResult: suspend (PracticeResult) -> Unit,
        emitEffect: suspend (PracticeEffect) -> Unit,
    ) {
        when (intent) {
            PracticeIntent.ClearError -> emitResult(PracticeResult.ClearError)
            PracticeIntent.NextQuestion -> emitResult(PracticeResult.MoveNext)
            PracticeIntent.PreviousQuestion -> emitResult(PracticeResult.MovePrevious)
            PracticeIntent.RequestSubmit -> emitEffect(PracticeEffect.ShowSubmitConfirm)

            is PracticeIntent.TickTimer -> {
                if (intent.deltaMs > 0L) {
                    emitResult(PracticeResult.TimeTicked(intent.deltaMs))
                }
            }

            is PracticeIntent.SetQuestions -> {
                emitResult(
                    PracticeResult.QuestionsSet(
                        questions = intent.questions,
                        initialRemainingMs = intent.initialRemainingMs,
                    )
                )
            }

            is PracticeIntent.CreateOrResumeAttempt -> {
                emitResult(PracticeResult.LoadingAttempt)
                when (
                    val result = createOrResumeAttemptUseCase(
                        level = intent.level,
                        examId = intent.examId,
                        resume = intent.resume,
                    )
                ) {
                    is DomainResult.Success -> emitResult(PracticeResult.AttemptReady(result.value))
                    is DomainResult.Failure -> {
                        val uiError = DomainErrorMapper.toUiError(result.error)
                        emitResult(PracticeResult.Error(uiError))
                        emitEffect(PracticeEffect.ShowError(uiError.message))
                    }
                }
            }

            is PracticeIntent.SaveAnswer -> {
                emitResult(PracticeResult.SavingAnswer)
                emitResult(
                    PracticeResult.AnswerSelected(
                        questionItemId = intent.questionItemId,
                        selectedAnswer = intent.selectedAnswer,
                    )
                )

                when (
                    val result = savePracticeAnswerUseCase(
                        attemptId = intent.attemptId,
                        answer = PracticeAnswerInput(
                            questionItemId = intent.questionItemId,
                            selectedAnswer = intent.selectedAnswer,
                            responseTimeMs = intent.responseTimeMs,
                        ),
                    )
                ) {
                    is DomainResult.Success -> emitResult(PracticeResult.AnswerSaved(result.value))
                    is DomainResult.Failure -> {
                        val uiError = DomainErrorMapper.toUiError(result.error)
                        emitResult(PracticeResult.Error(uiError))
                        emitEffect(PracticeEffect.ShowError(uiError.message))
                    }
                }
            }

            is PracticeIntent.ConfirmSubmit -> {
                val attemptId = intent.attemptId
                when {
                    attemptId in submittedAttemptIds -> {
                        emitEffect(PracticeEffect.ShowError("Attempt already submitted."))
                        return
                    }

                    !submitInFlightAttemptIds.add(attemptId) -> {
                        emitEffect(PracticeEffect.ShowError("Submission is already in progress."))
                        return
                    }
                }

                emitResult(PracticeResult.SubmissionInProgress)
                try {
                    when (val result = submitPracticeAttemptUseCase(attemptId)) {
                        is DomainResult.Success -> {
                            submittedAttemptIds += attemptId
                            emitResult(PracticeResult.Submitted(result.value))
                            emitEffect(PracticeEffect.NavigateToResult(attemptId))
                        }

                        is DomainResult.Failure -> {
                            val uiError = DomainErrorMapper.toUiError(result.error)
                            emitResult(PracticeResult.Error(uiError))
                            emitEffect(PracticeEffect.ShowError(uiError.message))
                        }
                    }
                } finally {
                    submitInFlightAttemptIds.remove(attemptId)
                }
            }
        }
    }
}

