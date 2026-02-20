package codes.jlpt.start.features.content.data.repository

import codes.jlpt.start.core.domain.error.DomainError
import codes.jlpt.start.core.domain.level.JlptLevel
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.features.content.data.mapper.ContentLevelMapper
import codes.jlpt.start.features.content.data.mapper.toExamplePage
import codes.jlpt.start.features.content.data.mapper.toGrammarPage
import codes.jlpt.start.features.content.data.mapper.toKanjiPage
import codes.jlpt.start.features.content.data.mapper.toVocabularyPage
import codes.jlpt.start.features.content.data.remote.ContentRemoteDataSource
import codes.jlpt.start.features.content.domain.model.ContentPage
import codes.jlpt.start.features.content.domain.model.CoursesAvailability
import codes.jlpt.start.features.content.domain.model.CoursesAvailabilityStatus
import codes.jlpt.start.features.content.domain.model.ExampleContent
import codes.jlpt.start.features.content.domain.model.GrammarContent
import codes.jlpt.start.features.content.domain.model.KanjiContent
import codes.jlpt.start.features.content.domain.model.VocabularyContent
import codes.jlpt.start.features.content.domain.repository.ContentRepository

class ContentRepositoryImpl(
    private val remote: ContentRemoteDataSource,
) : ContentRepository {

    override suspend fun getVocabulary(
        level: JlptLevel?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): DomainResult<ContentPage<VocabularyContent>> {
        return when (
            val result = remote.getVocabulary(
                level = ContentLevelMapper.toVocabularyQuery(level),
                search = search,
                ordering = ordering,
                page = page,
                pageSize = pageSize,
            )
        ) {
            is ApiResult.Success -> DomainResult.Success(result.value.toVocabularyPage())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getGrammar(
        level: JlptLevel?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): DomainResult<ContentPage<GrammarContent>> {
        return when (
            val result = remote.getGrammar(
                level = ContentLevelMapper.toNumericQuery(level),
                search = search,
                ordering = ordering,
                page = page,
                pageSize = pageSize,
            )
        ) {
            is ApiResult.Success -> DomainResult.Success(result.value.toGrammarPage())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getKanjis(
        level: JlptLevel?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): DomainResult<ContentPage<KanjiContent>> {
        return when (
            val result = remote.getKanjis(
                level = ContentLevelMapper.toNumericQuery(level),
                search = search,
                ordering = ordering,
                page = page,
                pageSize = pageSize,
            )
        ) {
            is ApiResult.Success -> DomainResult.Success(result.value.toKanjiPage())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getExamples(
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): DomainResult<ContentPage<ExampleContent>> {
        return when (
            val result = remote.getExamples(
                search = search,
                ordering = ordering,
                page = page,
                pageSize = pageSize,
            )
        ) {
            is ApiResult.Success -> DomainResult.Success(result.value.toExamplePage())
            is ApiResult.Failure -> DomainResult.Failure(result.toDomainError())
        }
    }

    override suspend fun getCoursesAvailability(): DomainResult<CoursesAvailability> {
        return when (val result = remote.getCoursesStatus()) {
            is ApiResult.Success -> DomainResult.Success(
                CoursesAvailability(
                    status = CoursesAvailabilityStatus.Available,
                    message = result.message,
                    code = 200,
                )
            )

            is ApiResult.Failure -> {
                if (result.code == 501) {
                    DomainResult.Success(
                        CoursesAvailability(
                            status = CoursesAvailabilityStatus.NotImplemented,
                            message = result.message,
                            code = result.code,
                        )
                    )
                } else {
                    DomainResult.Failure(result.toDomainError())
                }
            }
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
