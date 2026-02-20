package codes.jlpt.start.features.learning.data.remote

import codes.jlpt.start.core.network.ApiEnvelope
import codes.jlpt.start.core.network.ApiResult
import codes.jlpt.start.core.network.EndpointRegistry
import codes.jlpt.start.core.network.PagedResult
import codes.jlpt.start.core.network.QueryKeys
import codes.jlpt.start.core.network.UrlFactory
import codes.jlpt.start.features.learning.data.dto.AnkiReviewRequest
import codes.jlpt.start.features.learning.data.dto.LessonDto
import codes.jlpt.start.features.learning.data.dto.ProgressUpsertData
import codes.jlpt.start.features.learning.data.dto.ProgressUpsertPayload
import codes.jlpt.start.features.learning.data.dto.ProgressUpsertRequest
import codes.jlpt.start.features.learning.data.dto.UnitDetailItemDto
import codes.jlpt.start.features.learning.data.dto.UnitDto
import codes.jlpt.start.features.learning.data.mapper.ProgressOperationMapper
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.serialization.json.JsonObject

class LearningApi(
    private val client: HttpClient,
) {

    suspend fun getLessons(
        level: String?,
        search: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<LessonDto>> {
        val path = UrlFactory.addQuery(
            path = EndpointRegistry.lessons,
            query = mapOf(
                QueryKeys.level to level,
                QueryKeys.search to search,
                QueryKeys.page to page.toString(),
                QueryKeys.pageSize to pageSize.coerceIn(1, 100).toString(),
            ),
        )
        return getEnvelope(path)
    }

    suspend fun getUnits(
        lessonId: Long?,
        unitType: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<UnitDto>> {
        val path = UrlFactory.addQuery(
            path = EndpointRegistry.units,
            query = mapOf(
                QueryKeys.lessionId to lessonId?.toString(),
                QueryKeys.unitType to unitType,
                QueryKeys.page to page.toString(),
                QueryKeys.pageSize to pageSize.coerceIn(1, 100).toString(),
            ),
        )
        return getEnvelope(path)
    }

    suspend fun getProgress(
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<JsonObject>> {
        val path = UrlFactory.addQuery(
            path = EndpointRegistry.progress,
            query = mapOf(
                QueryKeys.page to page.toString(),
                QueryKeys.pageSize to pageSize.coerceIn(1, 100).toString(),
            ),
        )
        return getEnvelope(path)
    }

    suspend fun getUnitDetail(
        unitId: Long,
        unitType: String?,
        page: Int,
        pageSize: Int,
    ): ApiResult<PagedResult<UnitDetailItemDto>> {
        val path = UrlFactory.addQuery(
            path = EndpointRegistry.unitDetail(unitId),
            query = mapOf(
                QueryKeys.unitType to unitType,
                QueryKeys.page to page.toString(),
                QueryKeys.pageSize to pageSize.coerceIn(1, 100).toString(),
            ),
        )
        return getEnvelope(path)
    }

    suspend fun getUnitAnkiNext(
        unitId: Long,
        includeFuture: Boolean,
    ): ApiResult<JsonObject> {
        val path = UrlFactory.addQuery(
            path = EndpointRegistry.unitAnkiNext(unitId),
            query = mapOf(
                QueryKeys.includeFuture to includeFuture.toString(),
            ),
        )
        return getEnvelope(path)
    }

    suspend fun reviewUnitAnki(
        unitId: Long,
        request: AnkiReviewRequest,
    ): ApiResult<JsonObject> {
        return postObjectEnvelope(
            path = EndpointRegistry.unitAnkiReview(unitId),
            body = request,
        )
    }

    suspend fun getUnitAnkiStats(
        unitId: Long,
    ): ApiResult<JsonObject> {
        return getEnvelope(EndpointRegistry.unitAnkiStats(unitId))
    }

    suspend fun upsertProgress(request: ProgressUpsertRequest): ApiResult<ProgressUpsertPayload> {
        return try {
            val envelope = client.post(EndpointRegistry.progress) {
                setBody(request)
            }.body<ApiEnvelope<ProgressUpsertData>>()

            if (envelope.meta.code !in 200..299) {
                return ApiResult.Failure(envelope.meta.code, envelope.meta.message)
            }

            val payload = envelope.data ?: ProgressUpsertData(
                unitId = request.unitId,
                status = request.status,
                score = request.score,
            )

            ApiResult.Success(
                value = ProgressUpsertPayload(
                    unitId = payload.unitId,
                    status = payload.status,
                    score = payload.score,
                    created = ProgressOperationMapper.createdFromMetaCode(envelope.meta.code),
                    message = envelope.meta.message,
                ),
                message = envelope.meta.message,
            )
        } catch (t: Throwable) {
            ApiResult.Failure(code = null, message = t.message ?: "Unknown network error")
        }
    }

    private suspend inline fun <reified B> postObjectEnvelope(
        path: String,
        body: B,
    ): ApiResult<JsonObject> {
        return try {
            val envelope = client.post(path) { setBody(body) }.body<ApiEnvelope<JsonObject>>()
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
}
