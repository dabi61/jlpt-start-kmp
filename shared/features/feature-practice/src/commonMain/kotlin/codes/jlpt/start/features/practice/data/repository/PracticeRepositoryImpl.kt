package codes.jlpt.start.features.practice.data.repository

import codes.jlpt.start.core.domain.error.DomainError
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.features.practice.data.dto.CreatePracticeAttemptRequest
import codes.jlpt.start.features.practice.data.dto.SavePracticeAnswerRequest
import codes.jlpt.start.features.practice.data.dto.SavePracticeAnswersRequest
import codes.jlpt.start.features.practice.data.mapper.toPracticeAnswerList
import codes.jlpt.start.features.practice.data.mapper.toPracticeAttempt
import codes.jlpt.start.features.practice.data.mapper.toPracticeProgressSummaries
import codes.jlpt.start.features.practice.data.remote.PracticeApi
import codes.jlpt.start.features.practice.domain.model.PracticeAnswer
import codes.jlpt.start.features.practice.domain.model.PracticeAnswerInput
import codes.jlpt.start.features.practice.domain.model.PracticeAttempt
import codes.jlpt.start.features.practice.domain.model.PracticeProgressSummary
import codes.jlpt.start.features.practice.domain.repository.PracticeRepository
import kotlinx.serialization.json.JsonObject

class PracticeRepositoryImpl(
    private val api: PracticeApi,
) : PracticeRepository {
    override suspend fun createOrResumeAttempt(
        level: String,
        examId: Long,
        resume: Boolean,
        metadata: JsonObject?,
    ): DomainResult<PracticeAttempt> {
        val request = CreatePracticeAttemptRequest(
            level = level,
            examId = examId,
            resume = resume,
            metadata = metadata,
        )

        return when (val result = api.createOrResumeAttempt(request)) {
            is ApiResult.Success -> DomainResult.Success(
                result.value.toPracticeAttempt(
                    defaultAttemptId = 0L,
                    defaultLevel = level,
                    defaultExamId = examId,
                )
            )

            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun saveAnswer(
        attemptId: Long,
        answer: PracticeAnswerInput,
    ): DomainResult<List<PracticeAnswer>> {
        val request = SavePracticeAnswerRequest(
            questionItemId = answer.questionItemId,
            selectedAnswer = answer.selectedAnswer,
            responseTimeMs = answer.responseTimeMs,
        )

        return when (val result = api.saveAnswer(attemptId, request)) {
            is ApiResult.Success -> DomainResult.Success(result.value.toPracticeAnswerList())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun saveAnswers(
        attemptId: Long,
        answers: List<PracticeAnswerInput>,
    ): DomainResult<List<PracticeAnswer>> {
        val request = SavePracticeAnswersRequest(
            answers = answers.map {
                SavePracticeAnswerRequest(
                    questionItemId = it.questionItemId,
                    selectedAnswer = it.selectedAnswer,
                    responseTimeMs = it.responseTimeMs,
                )
            }
        )

        return when (val result = api.saveAnswers(attemptId, request)) {
            is ApiResult.Success -> DomainResult.Success(result.value.toPracticeAnswerList())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun submitAttempt(
        attemptId: Long,
    ): DomainResult<PracticeAttempt> {
        return when (val result = api.submitAttempt(attemptId)) {
            is ApiResult.Success -> DomainResult.Success(
                result.value.toPracticeAttempt(
                    defaultAttemptId = attemptId,
                    defaultExamId = 0L,
                )
            )

            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun abandonAttempt(
        attemptId: Long,
    ): DomainResult<Unit> {
        return when (val result = api.abandonAttempt(attemptId)) {
            is ApiResult.Success -> DomainResult.Success(Unit)
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getProgress(
        level: String?,
        page: Int,
        pageSize: Int,
    ): DomainResult<List<PracticeProgressSummary>> {
        return when (
            val result = api.getProgress(
                level = level,
                page = page,
                pageSize = pageSize,
            )
        ) {
            is ApiResult.Success -> DomainResult.Success(result.value.toPracticeProgressSummaries())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    private fun ApiResult.Failure.toDomainError(): DomainError {
        return when (code) {
            400, 422 -> DomainError.Validation(message)
            401 -> DomainError.Unauthorized(message)
            403 -> DomainError.Forbidden(message)
            404 -> DomainError.NotFound(message)
            409 -> DomainError.Conflict(message)
            in 500..599 -> DomainError.Server(message)
            null -> DomainError.Network(message)
            else -> DomainError.Unknown(message)
        }
    }
}
