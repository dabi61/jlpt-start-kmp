package codes.jlpt.start.features.practice.domain.repository

import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.practice.domain.model.PracticeAnswer
import codes.jlpt.start.features.practice.domain.model.PracticeAnswerInput
import codes.jlpt.start.features.practice.domain.model.PracticeAttempt
import codes.jlpt.start.features.practice.domain.model.PracticeProgressSummary
import kotlinx.serialization.json.JsonObject

interface PracticeRepository {
    suspend fun createOrResumeAttempt(
        level: String,
        examId: Long,
        resume: Boolean,
        metadata: JsonObject? = null,
    ): DomainResult<PracticeAttempt>

    suspend fun saveAnswer(
        attemptId: Long,
        answer: PracticeAnswerInput,
    ): DomainResult<List<PracticeAnswer>>

    suspend fun saveAnswers(
        attemptId: Long,
        answers: List<PracticeAnswerInput>,
    ): DomainResult<List<PracticeAnswer>>

    suspend fun submitAttempt(
        attemptId: Long,
    ): DomainResult<PracticeAttempt>

    suspend fun abandonAttempt(
        attemptId: Long,
    ): DomainResult<Unit>

    suspend fun getProgress(
        level: String?,
        page: Int,
        pageSize: Int,
    ): DomainResult<List<PracticeProgressSummary>>
}

