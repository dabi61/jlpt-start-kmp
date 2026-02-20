package codes.jlpt.start.features.content.data.remote

import codes.jlpt.start.core.network.ApiEnvelope
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.core.network.EndpointRegistry
import codes.jlpt.start.core.network.PagedResult
import codes.jlpt.start.core.network.QueryKeys
import codes.jlpt.start.core.network.UrlFactory
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.json.JsonObject

class ContentApi(
    private val client: HttpClient,
) : ContentRemoteDataSource {

    override suspend fun getVocabulary(
        level: String?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<JsonObject>> {
        val path = UrlFactory.addQuery(
            path = EndpointRegistry.vocabulary,
            query = listQuery(
                level = level,
                search = search,
                ordering = ordering,
                page = page,
                pageSize = pageSize,
            ),
        )
        return getPaged(path)
    }

    override suspend fun getGrammar(
        level: String?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<JsonObject>> {
        val path = UrlFactory.addQuery(
            path = EndpointRegistry.grammar,
            query = listQuery(
                level = level,
                search = search,
                ordering = ordering,
                page = page,
                pageSize = pageSize,
            ),
        )
        return getPaged(path)
    }

    override suspend fun getKanjis(
        level: String?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<JsonObject>> {
        val path = UrlFactory.addQuery(
            path = EndpointRegistry.kanjis,
            query = listQuery(
                level = level,
                search = search,
                ordering = ordering,
                page = page,
                pageSize = pageSize,
            ),
        )
        return getPaged(path)
    }

    override suspend fun getExamples(
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<JsonObject>> {
        val path = UrlFactory.addQuery(
            path = EndpointRegistry.examples,
            query = listQuery(
                level = null,
                search = search,
                ordering = ordering,
                page = page,
                pageSize = pageSize,
            ),
        )
        return getPaged(path)
    }

    override suspend fun getCoursesStatus(): ApiResult<JsonObject> {
        return getObject(EndpointRegistry.courses)
    }

    private fun listQuery(
        level: String?,
        search: String?,
        ordering: String?,
        page: Int,
        pageSize: Int,
    ): Map<String, String?> {
        return mapOf(
            QueryKeys.level to level,
            QueryKeys.search to search,
            QueryKeys.ordering to ordering,
            QueryKeys.page to page.toString(),
            QueryKeys.pageSize to pageSize.coerceIn(1, 100).toString(),
        )
    }

    private suspend inline fun <reified T> getEnvelope(path: String): ApiResult<T> {
        return try {
            val envelope = client.get(path).body<ApiEnvelope<T>>()
            val payload = envelope.data
            if (envelope.meta.code in 200..299 && payload != null) {
                ApiResult.Success(payload, envelope.meta.message)
            } else {
                ApiResult.Failure(envelope.meta.code, envelope.meta.message)
            }
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }

    private suspend fun getPaged(path: String): ApiResult<PagedResult<JsonObject>> {
        return getEnvelope(path)
    }

    private suspend fun getObject(path: String): ApiResult<JsonObject> {
        return try {
            val envelope = client.get(path).body<ApiEnvelope<JsonObject>>()
            if (envelope.meta.code in 200..299) {
                ApiResult.Success(
                    value = envelope.data ?: JsonObject(emptyMap()),
                    message = envelope.meta.message,
                )
            } else {
                ApiResult.Failure(envelope.meta.code, envelope.meta.message)
            }
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }
}
