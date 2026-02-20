package codes.jlpt.start.features.content.data.repository

import codes.jlpt.start.core.domain.error.DomainError
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.core.network.PagedResult
import codes.jlpt.start.features.content.data.remote.ContentRemoteDataSource
import codes.jlpt.start.features.content.domain.model.CoursesAvailabilityStatus
import kotlinx.serialization.json.JsonObject
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ContentRepositoryImplTest {
    @Test
    fun getCoursesAvailability_returnsFallbackStateOn501() {
        runBlocking {
            val repository = ContentRepositoryImpl(
                remote = FakeRemote(
                    coursesResult = ApiResult.Failure(
                        code = 501,
                        message = "Courses module is not implemented yet.",
                    )
                )
            )

            val result = repository.getCoursesAvailability()

            assertIs<DomainResult.Success<*>>(result)
            val payload = (result as DomainResult.Success).value
            assertEquals(CoursesAvailabilityStatus.NotImplemented, payload.status)
            assertEquals(501, payload.code)
        }
    }

    @Test
    fun getCoursesAvailability_mapsUnexpectedFailureToDomainError() {
        runBlocking {
            val repository = ContentRepositoryImpl(
                remote = FakeRemote(
                    coursesResult = ApiResult.Failure(
                        code = 500,
                        message = "Server exploded",
                    )
                )
            )

            val result = repository.getCoursesAvailability()

            assertIs<DomainResult.Failure>(result)
            assertIs<DomainError.Server>(result.error)
        }
    }

    private class FakeRemote(
        private val coursesResult: ApiResult<JsonObject>,
    ) : ContentRemoteDataSource {

        override suspend fun getVocabulary(
            level: String?,
            search: String?,
            ordering: String?,
            page: Int,
            pageSize: Int,
        ): ApiResult<PagedResult<JsonObject>> = emptyPaged()

        override suspend fun getGrammar(
            level: String?,
            search: String?,
            ordering: String?,
            page: Int,
            pageSize: Int,
        ): ApiResult<PagedResult<JsonObject>> = emptyPaged()

        override suspend fun getKanjis(
            level: String?,
            search: String?,
            ordering: String?,
            page: Int,
            pageSize: Int,
        ): ApiResult<PagedResult<JsonObject>> = emptyPaged()

        override suspend fun getExamples(
            search: String?,
            ordering: String?,
            page: Int,
            pageSize: Int,
        ): ApiResult<PagedResult<JsonObject>> = emptyPaged()

        override suspend fun getCoursesStatus(): ApiResult<JsonObject> = coursesResult

        private fun emptyPaged(): ApiResult<PagedResult<JsonObject>> {
            return ApiResult.Success(
                value = PagedResult(
                    count = 0,
                    next = null,
                    previous = null,
                    results = emptyList(),
                ),
                message = "OK",
            )
        }
    }
}
