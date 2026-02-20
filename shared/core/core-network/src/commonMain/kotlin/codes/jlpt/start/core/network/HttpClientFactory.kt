package codes.jlpt.start.core.network

import codes.jlpt.start.core.storage.TokenStore
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class RefreshTokenPayload(
    val token: String,
    @SerialName("expires_at")
    val expiresAtEpochSec: Long,
)

@Serializable
data class RefreshTokenResult(
    val access: RefreshTokenPayload,
    val refresh: RefreshTokenPayload? = null,
)

@Serializable
private data class RefreshRequest(
    val refresh: String,
)

fun createHttpClient(
    baseHost: String,
    tokenStore: TokenStore,
    enableLogging: Boolean = false,
): HttpClient {
    val refreshMutex = Mutex()
    val apiHost = Url(baseHost).host
    val refreshClient = HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                },
            )
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = 30_000
            socketTimeoutMillis = 30_000
        }

        defaultRequest {
            url(baseHost)
            headers.append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            headers.append(HttpHeaders.Accept, ContentType.Application.Json.toString())
        }
    }

    return HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                },
            )
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = 30_000
            socketTimeoutMillis = 30_000
        }

        defaultRequest {
            url(baseHost)
            headers.append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            headers.append(HttpHeaders.Accept, ContentType.Application.Json.toString())
        }

        if (enableLogging) {
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        println(message)
                    }
                }
                level = LogLevel.INFO
            }
        }

        install(Auth) {
            bearer {
                loadTokens {
                    val access = tokenStore.getAccessToken()
                    val refresh = tokenStore.getRefreshToken()
                    if (access != null && refresh != null) BearerTokens(access, refresh) else null
                }

                refreshTokens {
                    refreshMutex.withLock {
                        val currentRefresh = tokenStore.getRefreshToken() ?: return@withLock null
                        val refreshEnvelope = runCatching {
                            refreshClient.post(EndpointRegistry.refresh) {
                                setBody(RefreshRequest(refresh = currentRefresh))
                            }.body<ApiEnvelope<RefreshTokenResult>>()
                        }.getOrNull()
                            ?: run {
                                tokenStore.clear()
                                return@withLock null
                            }

                        val payload = refreshEnvelope.data
                        if (refreshEnvelope.meta.code !in 200..299 || payload == null) {
                            tokenStore.clear()
                            return@withLock null
                        }

                        val newAccess = payload.access.token
                        val newRefresh = payload.refresh?.token ?: currentRefresh

                        tokenStore.save(
                            access = newAccess,
                            accessExp = payload.access.expiresAtEpochSec,
                            refresh = newRefresh,
                            refreshExp = payload.refresh?.expiresAtEpochSec,
                        )

                        BearerTokens(newAccess, newRefresh)
                    }
                }

                sendWithoutRequest { request -> request.url.host == apiHost }
            }
        }
    }
}
