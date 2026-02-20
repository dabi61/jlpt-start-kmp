package codes.jlpt.start.features.content.data.remote

import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.core.network.PagedResult
import kotlinx.serialization.json.JsonObject

interface ContentRemoteDataSource {
    suspend fun getVocabulary(
        level: String?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<JsonObject>>

    suspend fun getGrammar(
        level: String?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<JsonObject>>

    suspend fun getKanjis(
        level: String?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<JsonObject>>

    suspend fun getExamples(
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<JsonObject>>

    suspend fun getCoursesStatus(): ApiResult<JsonObject>
}
