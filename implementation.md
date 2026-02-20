# JLPT Start KMP - Base Implementation Specification

Updated: 2026-02-20
Status: Normative baseline for Android + iOS implementation
Audience: Mobile engineers, tech leads, QA, designers
Source documents:
- `mobile-kmp-integration.md`
- `landing-style-guide.md`

## 0. How to use this document

This file is a technical contract, not a high-level plan.
Every new feature must inherit this base exactly unless an ADR changes it.

Rule set:
1. If code conflicts with this spec, this spec wins.
2. If backend runtime conflicts with this spec, backend runtime wins and this spec must be updated in the same PR.
3. Every feature PR must link to section IDs from this file.

## 1. Product scope and non-scope

## 1.1 Scope V1

1. Auth onboarding: register, OTP verify, login, token refresh.
2. Home: user stats, lesson list, progress summary.
3. Learning unit: unit detail, progress upsert.
4. Anki unit review: next/review/stats.
5. Practice attempts: create/resume, save answers, submit, progress summary.
6. Profile: get/patch profile, avatar upload/delete.

## 1.2 Non-scope V1

1. Courses module write/read completeness (`/api/courses/` currently returns 501).
2. Admin write APIs for content/dataset.
3. Offline-first full sync (only short-lived cache in V1).

## 1.3 Quality targets

1. Crash-free sessions >= 99.5% before public release.
2. P95 API latency displayed to user < 1.5s on stable network.
3. Cold start target:
   - Android <= 2.5s median.
   - iOS <= 2.2s median.
4. Token refresh race condition count = 0.
5. Critical user flows with automated tests >= 90%.

## 2. Backend runtime invariants (must not break)

| ID | Rule | Enforcement |
|---|---|---|
| API-001 | All API paths use trailing slash (`/`) | Endpoint builder + contract tests |
| API-002 | Base host is `https://jlpt.codes`, requests always call `/api/...` | Build config validation |
| API-003 | Parse all responses via envelope (`meta`, `data`) | Generic envelope parser |
| API-004 | `expires_at` is epoch seconds (`Long`) | Auth DTO tests |
| API-005 | Use `lession_id` key where backend expects it | Query key constants + tests |
| API-006 | `page_size <= 100` | Paging helper guard |
| API-007 | Mobile logout is local token clear | Session manager policy |
| API-008 | Parser must tolerate unknown/null fields | Json config + parser tests |

## 3. Repository and module baseline

## 3.1 Required directory tree

```text
root/
  gradle/
  build-logic/
  shared/
    core/
      core-model/
      core-network/
      core-storage/
      core-domain/
      core-analytics/
      core-design-token/
      core-testing/
    features/
      feature-auth/
      feature-user/
      feature-learning/
      feature-practice/
      feature-content/
    app-shared/
      app-config/
      app-di/
      app-session/
      app-navigation/
  androidApp/
  iosApp/
  docs/
```

## 3.2 Module responsibilities

| Module | Owns | Allowed dependencies | Forbidden dependencies |
|---|---|---|---|
| `core-model` | Shared DTO and primitives | none | any feature module |
| `core-network` | Http client, endpoint builder, envelope parsing | `core-model`, `core-domain` | feature UI modules |
| `core-storage` | Secure token store, local settings | `core-domain`, `core-model` | feature UI modules |
| `core-domain` | Domain models, errors, usecase contracts | none | network/storage impl details |
| `core-analytics` | Event tracking contracts + adapters | `core-domain` | feature data source internals |
| `core-design-token` | Color/typography/spacing tokens | none | network/storage |
| `feature-*` | Repositories, usecases, reducers, processors, UI contracts | core modules only | direct cross-feature implementation imports |
| `app-di` | DI bootstrap and scope wiring | all shared modules | platform UI logic |

## 3.3 Package and naming rules

1. Package base: `codes.jlpt.start`.
2. Layer suffixes:
   - `.data`
   - `.domain`
   - `.presentation`
3. DTO suffix: `Dto`.
4. Domain model suffix: none.
5. Request payload suffix: `Request`.
6. Response payload suffix: `Data` or `Payload`.
7. Mapper naming: `XxxMapper` and function `toDomain()`.
8. Repository interface naming: `XxxRepository`.
9. Repository implementation naming: `XxxRepositoryImpl`.
10. Usecase naming: verb-first (`LoginUseCase`, `LoadLessonsUseCase`).
11. MVI contracts naming: `FeatureIntent`, `FeatureState`, `FeatureEffect`, `FeatureResult`, `FeatureReducer`.

## 3.4 Dependency rules

1. UI -> UseCase -> Repository -> DataSource.
2. DTO never reaches UI directly.
3. Mapping lives in data layer.
4. Platform code must not call API directly.
5. No circular dependencies.
6. Feature A cannot import Feature B implementation.
7. Shared contracts in `core-domain` when cross-feature communication is needed.

## 3.5 Mandatory file set for each feature

```text
feature-xxx/
  src/commonMain/kotlin/.../domain/
    model/
    repository/
    usecase/
  src/commonMain/kotlin/.../data/
    remote/
    dto/
    mapper/
    repository/
  src/commonMain/kotlin/.../presentation/
    contract/
    reducer/
    processor/
    store/
```

## 4. Build and environment baseline

## 4.1 Toolchain lock policy

Use locked versions via version catalog. No dynamic version ranges.

| Tool | Policy |
|---|---|
| Kotlin | pin exact version |
| KMP plugin | pin exact version |
| Ktor | pin exact version |
| Coroutines | pin exact version |
| Serialization | pin exact version |
| Compose Multiplatform/Android Compose | pin exact version |
| Xcode | minimum supported version documented in README |

## 4.2 Version catalog naming standard

1. Library aliases use `.` namespaces, example: `ktor.client.core`.
2. Plugin aliases use `plugin.` prefix, example: `plugin.kotlin.multiplatform`.
3. Bundle aliases use `bundle.` prefix.

## 4.3 Build flavors and runtime environments

Environments:
1. `local` -> `http://localhost:8000`
2. `staging` -> staging host (to be defined)
3. `production` -> `https://jlpt.codes`

Runtime config fields:
1. `baseHost`
2. `isDebugLoggingEnabled`
3. `connectTimeoutMs`
4. `requestTimeoutMs`
5. `enableNetworkInspector`

Rule:
- Do not hardcode host in feature module.
- All runtime values come from `app-config` module.

## 4.4 Gradle quality gates

1. `./gradlew :shared:assemble` must pass.
2. `./gradlew :shared:test` must pass.
3. `./gradlew :androidApp:lint` must pass.
4. iOS build command must pass on CI mac runner.

## 5. Core network base specification

## 5.1 Required files

```text
core-network/src/commonMain/kotlin/.../
  ApiEnvelope.kt
  ApiMeta.kt
  PagedResult.kt
  ApiResult.kt
  EndpointRegistry.kt
  UrlFactory.kt
  NetworkErrorParser.kt
  HttpClientFactory.kt
  SafeCall.kt
  RequestContext.kt
```

## 5.2 Envelope and base models

```kotlin
@Serializable
data class ApiMeta(
    val code: Int,
    val type: String,
    val message: String
)

@Serializable
data class ApiEnvelope<T>(
    val meta: ApiMeta,
    val data: T? = null
)

@Serializable
data class PagedResult<T>(
    val count: Int,
    val next: String? = null,
    val previous: String? = null,
    val results: List<T> = emptyList()
)

@Serializable
data class TokenPayload(
    val token: String,
    @SerialName("expires_at") val expiresAtEpochSec: Long
)
```

## 5.3 Endpoint registry policy

All endpoints must be constants with trailing slash.

```kotlin
object EndpointRegistry {
    const val Register = "/api/auth/registration/"
    const val Login = "/api/auth/login/"
    const val Refresh = "/api/auth/token/refresh/"
    const val Me = "/api/auth/user/"
    const val VerifyOtp = "/api/users/verify-otp/"
    const val ResendOtp = "/api/users/resend-otp/"

    const val UserProfile = "/api/users/profile/"
    const val UserStats = "/api/users/stats/"
    const val AvatarUploadUrl = "/api/users/avatar/upload-url/"
    const val AvatarConfirm = "/api/users/avatar/confirm/"
    const val Avatar = "/api/users/avatar/"

    const val Lessons = "/api/learning/lessons/"
    const val Units = "/api/learning/units/"
    const val Progress = "/api/learning/progress/"

    fun UnitDetail(id: Long): String = "/api/learning/units/$id/detail/"
    fun UnitAnkiNext(id: Long): String = "/api/learning/units/$id/anki/next/"
    fun UnitAnkiReview(id: Long): String = "/api/learning/units/$id/anki/review/"
    fun UnitAnkiStats(id: Long): String = "/api/learning/units/$id/anki/stats/"

    const val PracticeAttempts = "/api/practice/attempts/"
    fun PracticeAnswers(id: Long): String = "/api/practice/attempts/$id/answers/"
    fun PracticeSubmit(id: Long): String = "/api/practice/attempts/$id/submit/"
    fun PracticeAbandon(id: Long): String = "/api/practice/attempts/$id/abandon/"
    const val PracticeProgress = "/api/practice/attempts/progress/"
}
```

## 5.4 Http client configuration

```kotlin
fun createHttpClient(
    baseHost: String,
    tokenStore: TokenStore,
    authApi: AuthApi,
    dispatcherProvider: DispatcherProvider,
    logger: NetworkLogger,
    isDebug: Boolean,
): HttpClient {
    val refreshMutex = Mutex()
    val apiHost = Url(baseHost).host

    return HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    explicitNulls = false
                    isLenient = true
                }
            )
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = 30_000
            socketTimeoutMillis = 30_000
        }

        defaultRequest {
            url(baseHost)
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
        }

        if (isDebug) {
            install(Logging) {
                logger = logger.asKtorLogger()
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
                        val refreshed = runCatching { authApi.refresh(currentRefresh) }.getOrNull()
                            ?: run {
                                tokenStore.clear()
                                return@withLock null
                            }

                        val newAccess = refreshed.access.token
                        val newRefresh = refreshed.refresh?.token ?: currentRefresh

                        tokenStore.save(
                            access = newAccess,
                            accessExp = refreshed.access.expiresAtEpochSec,
                            refresh = newRefresh,
                            refreshExp = refreshed.refresh?.expiresAtEpochSec,
                        )

                        BearerTokens(newAccess, newRefresh)
                    }
                }

                sendWithoutRequest { request ->
                    request.url.host == apiHost
                }
            }
        }
    }
}
```

## 5.5 Request policies

1. All requests use endpoint constants.
2. Query keys are constants to avoid typos.
3. `page_size` default = 20, max = 100.
4. `lession_id` key must be preserved exactly.
5. All write endpoints must include idempotency guard in processor where needed.

## 5.6 Safe call policy

```kotlin
suspend inline fun <reified T> HttpClient.getEnvelope(path: String): ApiResult<T> {
    return try {
        val envelope = get(path).body<ApiEnvelope<T>>()
        if (envelope.meta.code in 200..299 && envelope.data != null) {
            ApiResult.Success(envelope.data, envelope.meta.message)
        } else {
            ApiResult.Failure(envelope.meta.code, envelope.meta.message)
        }
    } catch (t: Throwable) {
        ApiResult.Failure(null, t.message ?: "Unknown network error")
    }
}
```

## 5.7 Error code to domain error mapping

| Backend code | Domain error | UI action |
|---|---|---|
| 400 | `ValidationError` | show inline field errors |
| 401 | `Unauthorized` | attempt refresh, else go login |
| 403 | `Forbidden` | show no-permission state |
| 404 | `NotFound` | show empty/retry |
| 409 | `Conflict` | show conflict message |
| 422 | `ValidationError` | show input issue |
| 500-599 | `ServerError` | show retry and support action |
| null/network | `NetworkError` | offline/retry UI |

## 5.8 Refresh token sequence

1. Protected call fails with 401.
2. Auth plugin tries refresh with mutex lock.
3. If refresh success:
   - save new access token.
   - if refresh token present in response, save it.
4. Retry original request once.
5. If refresh fails:
   - clear token store.
   - emit session-expired event.
   - app navigates to login.

## 5.9 Retry policy

1. Do not retry 4xx.
2. Retry max 1 time for:
   - network timeout
   - temporary connection errors
3. Backoff strategy: 250ms then fail.
4. Write actions (submit/review) should not auto retry unless idempotency is guaranteed.

## 6. Core storage and session baseline

## 6.1 Required files

```text
core-storage/src/commonMain/kotlin/.../
  TokenStore.kt
  SessionStore.kt
  UserCache.kt
  SettingsStore.kt
  SecureStore.kt
```

## 6.2 TokenStore contract

```kotlin
interface TokenStore {
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun getAccessExpiryEpochSec(): Long?
    suspend fun getRefreshExpiryEpochSec(): Long?
    suspend fun save(access: String, accessExp: Long, refresh: String, refreshExp: Long?)
    suspend fun clear()
}
```

## 6.3 Platform implementations

Android requirements:
1. Store encrypted values via Keystore-backed solution.
2. If keystore fails, fallback strategy must fail closed (no plain token storage).
3. Data wipe on logout must delete all auth keys.

iOS requirements:
1. Use Keychain with `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`.
2. Delete all keychain items on logout.
3. Handle keychain migration errors explicitly.

## 6.4 Session manager contract

```kotlin
interface SessionManager {
    suspend fun bootstrap(): SessionState
    suspend fun onLoginSuccess(data: LoginData)
    suspend fun logoutLocal(reason: LogoutReason)
    val events: Flow<SessionEvent>
}
```

Session events:
1. `LoggedIn`
2. `LoggedOut`
3. `SessionExpired`
4. `ProfileUpdated`

## 6.5 Cache policy

1. User profile cache TTL: 15 minutes.
2. Lessons and content list cache TTL: 10 minutes.
3. Practice attempt draft cache TTL: until submit/abandon.
4. Clear all user-bound cache on logout.

## 7. Dependency Injection baseline

## 7.1 DI framework and structure

Use Koin in shared module.

Required DI files:

```text
app-di/src/commonMain/kotlin/.../
  AppModules.kt
  ScopeRegistry.kt
  StartKoin.kt
  FeatureModules.kt
  TestModules.kt
```

## 7.2 Scope model

| Scope | Created | Destroyed | Content |
|---|---|---|---|
| `AppScope` | app launch | app process death | HttpClient, Json, analytics, endpoint registry |
| `SessionScope` | login success or valid bootstrap | logout/session-expired | user repositories, session cache, user stores |
| `ScreenScope` | screen enter | screen dispose | store/viewmodel, formatters |

## 7.3 DI module sample

```kotlin
val coreNetworkModule = module {
    single { Json { ignoreUnknownKeys = true; explicitNulls = false; isLenient = true } }
    single<TokenStore> { get<SecureTokenStore>() }
    single { AuthApi(get()) }
    single { createHttpClient(get<AppConfig>().baseHost, get(), get(), get(), get(), get<AppConfig>().isDebug) }
}

val authFeatureModule = module {
    factory<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    factory { LoginUseCase(get()) }
    factory { RegisterUseCase(get()) }
    factory { AuthReducer() }
    factory { AuthProcessor(get(), get(), get()) }
    factory { AuthStore(get(), get(), get()) }
}
```

## 7.4 DI rules

1. Constructor injection only.
2. No direct `get()` calls inside business methods.
3. No mutable singleton state unless explicitly session-scoped.
4. `DispatcherProvider` and `Clock` always injected.
5. Feature modules expose only contracts to other modules.

## 7.5 Session scope lifecycle protocol

1. App starts in `AppScope` only.
2. Bootstrap validates token.
3. If authenticated, open `SessionScope`.
4. On logout or session expiry:
   - close `SessionScope`
   - clear token and user caches
   - reopen clean unauthenticated app state

## 7.6 DI testing

Required tests:
1. Graph creation test for production modules.
2. Graph creation test for test modules.
3. SessionScope open/close behavior test.
4. Resolution test for each feature store.

## 8. MVI baseline (mandatory)

## 8.1 Core contract definitions

```kotlin
interface MviIntent
interface MviState
interface MviResult
interface MviEffect

fun interface Reducer<S : MviState, R : MviResult> {
    fun reduce(previous: S, result: R): S
}

interface Processor<I : MviIntent, R : MviResult, E : MviEffect> {
    suspend fun process(intent: I, emitResult: suspend (R) -> Unit, emitEffect: suspend (E) -> Unit)
}
```

## 8.2 Base store contract

```kotlin
interface MviStore<I : MviIntent, S : MviState, E : MviEffect> {
    val state: StateFlow<S>
    val effects: Flow<E>
    fun dispatch(intent: I)
    fun clear()
}
```

## 8.3 Store implementation requirements

1. Single serialized intent stream.
2. Reducer pure function only.
3. Processor handles side effects and usecases.
4. One-shot effects in buffered channel.
5. Cancel all coroutines in `clear()`.

## 8.4 Concurrency policy matrix

| Intent type | Policy | Example |
|---|---|---|
| Initial load | latest-wins | pull-to-refresh |
| Search/filter | latest-wins + debounce | text query |
| Save draft | queue serial | save answer |
| Critical submit | mutex single-flight | submit practice |
| Navigation trigger | immediate effect | open result |

## 8.5 Auth MVI contract (full baseline)

```kotlin
sealed interface AuthIntent : MviIntent {
    data class Register(val email: String, val password1: String, val password2: String, val displayName: String) : AuthIntent
    data class VerifyOtp(val email: String, val otp: String) : AuthIntent
    data class Login(val email: String, val password: String) : AuthIntent
    data object ResendOtp : AuthIntent
    data object ClearError : AuthIntent
}

data class AuthState(
    val loading: Boolean = false,
    val email: String? = null,
    val step: AuthStep = AuthStep.Register,
    val canSubmit: Boolean = true,
    val error: UiError? = null,
) : MviState

sealed interface AuthEffect : MviEffect {
    data class ShowMessage(val text: String) : AuthEffect
    data object NavigateToHome : AuthEffect
}
```

Reducer minimum rules for auth:
1. Loading true only while active request.
2. Error reset when new request starts.
3. OTP success moves state step to `Login`.
4. Login success emits `NavigateToHome` effect.

## 8.6 Practice MVI contract (full baseline)

Required state fields:
1. `attemptId`
2. `questions`
3. `currentIndex`
4. `selectedAnswers`
5. `remainingMs`
6. `isSubmitting`
7. `error`

Required effects:
1. `NavigateToResult`
2. `ShowSubmitConfirm`
3. `ShowError`

Required processors:
1. `CreateOrResumeAttemptProcessor`
2. `SaveAnswerProcessor`
3. `SubmitAttemptProcessor`
4. `TickTimerProcessor`

## 8.7 MVI anti-patterns

1. Calling API in reducer.
2. Updating state from UI directly.
3. Emitting persistent data in effects.
4. Duplicate boolean flags for same state meaning.
5. Navigation in repository layer.

## 8.8 MVI test requirements

1. Reducer tests are table-driven.
2. Processor tests use fake repositories.
3. Store tests verify:
   - state sequence
   - effect sequence
   - cancellation behavior
4. Regression tests for double-submit prevention.

## 9. Feature inheritance blueprint

Every new feature must copy this blueprint.

## 9.1 Template folder

```text
feature-template/
  domain/
    model/
      TemplateModel.kt
    repository/
      TemplateRepository.kt
    usecase/
      LoadTemplateUseCase.kt
  data/
    dto/
      TemplateDto.kt
    mapper/
      TemplateMapper.kt
    remote/
      TemplateApi.kt
    repository/
      TemplateRepositoryImpl.kt
  presentation/
    contract/
      TemplateIntent.kt
      TemplateState.kt
      TemplateEffect.kt
      TemplateResult.kt
    reducer/
      TemplateReducer.kt
    processor/
      TemplateProcessor.kt
    store/
      TemplateStore.kt
```

## 9.2 Implementation order for any feature

1. Define domain model and repository contract.
2. Define API DTO and mapper.
3. Implement repository and usecases.
4. Implement MVI contracts.
5. Implement reducer and processor.
6. Register DI.
7. Add tests.
8. Integrate UI.

## 9.3 Minimum acceptance per feature

1. At least one happy-path integration test.
2. At least one backend-error test.
3. At least one offline test.
4. MVI reducer test coverage for key transitions.
5. UI loaded state + error state + empty state.

## 10. API integration contract detail

## 10.1 Auth endpoints

| Endpoint | Method | Public/Auth | Notes |
|---|---|---|---|
| `/api/auth/registration/` | POST | Public | creates inactive user |
| `/api/users/verify-otp/` | POST | Public | OTP expires in 5 mins |
| `/api/users/resend-otp/` | POST | Public | resend verification code |
| `/api/auth/login/` | POST | Public | returns user + access + refresh |
| `/api/auth/token/refresh/` | POST | Public | returns new access and optional refresh |
| `/api/auth/user/` | GET | Auth | current user profile |

Auth field notes:
1. Token expiry is epoch seconds.
2. `role`, `status`, `level` are strings.
3. `avatar` may be null.

## 10.2 User endpoints

| Endpoint | Method | Notes |
|---|---|---|
| `/api/users/profile/` | GET | full profile |
| `/api/users/profile/` | PATCH/PUT | editable fields only |
| `/api/users/stats/` | GET | display name may fallback from email prefix |
| `/api/users/avatar/upload-url/` | POST | presigned flow step 1 |
| `/api/users/avatar/confirm/` | POST | presigned flow step 2 |
| `/api/users/avatar/` | PUT/POST | direct upload fallback |
| `/api/users/avatar/` | DELETE | clear avatar |

## 10.3 Learning endpoints

| Endpoint | Method | Notes |
|---|---|---|
| `/api/learning/lessons/` | GET | filters: level, search, ordering |
| `/api/learning/lessons/{id}/` | GET | lesson detail |
| `/api/learning/lessons/{id}/units/` | GET | filter: unit_type |
| `/api/learning/units/` | GET | filters include `lession_id` |
| `/api/learning/units/{id}/` | GET | unit detail |
| `/api/learning/units/{id}/detail/` | GET | paged items by unit_type |
| `/api/learning/progress/` | POST | upsert by `(user_id, unit_id)` |
| `/api/learning/units/{id}/anki/next/` | GET | next card |
| `/api/learning/units/{id}/anki/review/` | POST | ratings: again/hard/good/easy |
| `/api/learning/units/{id}/anki/stats/` | GET | review stats |

## 10.4 Practice endpoints

| Endpoint | Method | Notes |
|---|---|---|
| `/api/practice/attempts/` | POST | create or resume |
| `/api/practice/attempts/{id}/answers/` | POST | single or batch answers |
| `/api/practice/attempts/{id}/submit/` | POST | finalize attempt |
| `/api/practice/attempts/{id}/abandon/` | POST | abandon attempt |
| `/api/practice/attempts/progress/` | GET | summary by level or exam |

## 10.5 Dataset endpoints

Rule:
- Use generic dataset client by level prefix: `/api/n1` to `/api/n5`.

Supported collections:
1. sections
2. subcategories
3. exams
4. questions
5. question-items
6. media-assets

## 10.6 Content endpoints

| Endpoint | Method | Notes |
|---|---|---|
| `/api/vocabulary/` | GET | read list/detail |
| `/api/grammar/` | GET | `level` filter uses integer 1..5 |
| `/api/kanjis/` | GET | `level` filter uses integer 1..5 |
| `/api/examples/` | GET | authenticated read |

## 10.7 Inconsistent data normalization

1. User/Vocabulary level is string (`N1..N6` or empty legacy).
2. Grammar/Kanji level is integer (1..5).
3. Normalize with `LevelNormalizer` into internal enum.

## 11. Domain model and error model baseline

## 11.1 Domain error hierarchy

```kotlin
sealed interface DomainError {
    data class Validation(val message: String) : DomainError
    data class Unauthorized(val message: String) : DomainError
    data class Forbidden(val message: String) : DomainError
    data class NotFound(val message: String) : DomainError
    data class Conflict(val message: String) : DomainError
    data class Server(val message: String) : DomainError
    data class Network(val message: String) : DomainError
    data class Unknown(val message: String) : DomainError
}
```

## 11.2 UI error mapping policy

1. Domain error maps to localized, user-safe message.
2. Never show raw backend stack traces.
3. `Unauthorized` always includes recover action: relogin.
4. `Validation` maps to field-level errors when possible.

## 11.3 ApiResult baseline

```kotlin
sealed class ApiResult<out T> {
    data class Success<T>(val value: T, val message: String) : ApiResult<T>()
    data class Failure(val code: Int?, val message: String) : ApiResult<Nothing>()
}
```

## 12. Navigation baseline

## 12.1 Navigation graph

Auth graph:
1. Welcome
2. Register
3. VerifyOtp
4. Login

Main graph:
1. Home
2. LessonDetail
3. UnitDetail
4. AnkiReview
5. PracticeIntro
6. PracticeQuestion
7. PracticeResult
8. Profile

## 12.2 Navigation rules

1. Navigation can be triggered only from MVI effects.
2. Deep links must pass through auth guard.
3. Back-stack policy:
   - On login success, remove auth graph stack.
   - On logout, clear main graph stack.

## 13. Unified design system baseline

## 13.1 Token source of truth

Single source: `core-design-token`.
Both Android and iOS consume same semantic tokens.

Required files:

```text
core-design-token/src/commonMain/kotlin/.../
  ColorTokens.kt
  TypographyTokens.kt
  SpacingTokens.kt
  RadiusTokens.kt
  ShadowTokens.kt
  SemanticTokens.kt
```

## 13.2 Color tokens

| Token | Value |
|---|---|
| `bg` | `#FFFDF7` |
| `surface` | `#FFFFFF` |
| `ink` | `#1C1D23` |
| `muted` | `#5F6571` |
| `line` | `#E8E0CF` |
| `accent` | `#F59D1A` |
| `accentStrong` | `#EE7F1A` |

## 13.3 Semantic mapping

| Semantic token | Base token |
|---|---|
| `textPrimary` | `ink` |
| `textSecondary` | `muted` |
| `bgPrimary` | `bg` |
| `bgCard` | `surface` |
| `borderDefault` | `line` |
| `actionPrimaryStart` | `accent` |
| `actionPrimaryEnd` | `accentStrong` |
| `stateSuccess` | `#1D8F4E` |
| `stateWarning` | `#B7791F` |
| `stateError` | `#C53030` |

## 13.4 Typography scale

| Style | Font | Size/Line |
|---|---|---|
| Display | Sora SemiBold | 36/44 |
| H1 | Sora SemiBold | 30/38 |
| H2 | Sora SemiBold | 24/32 |
| H3 | Sora SemiBold | 20/28 |
| BodyL | Manrope Regular | 16/24 |
| BodyM | Manrope Regular | 14/22 |
| BodyS | Manrope Regular | 12/18 |
| Label | Manrope Medium | 13/18 |
| Button | Manrope SemiBold | 15/20 |

## 13.5 Spacing and radius

Spacing scale: `4, 8, 12, 16, 20, 24, 32, 40`.

Radius:
1. Hero card: 30
2. Standard card: 16
3. Pills/chips/buttons: 999

Shadow:
1. `0 16px 40px rgba(17,20,28,0.08)`

## 13.6 Component contracts

## 13.6.1 Primary button

1. Height 48.
2. Horizontal padding 20.
3. Gradient from `accent` to `accentStrong`.
4. Radius 999.
5. Disabled opacity 0.45.
6. Loading state reserved width to prevent text jump.

## 13.6.2 Secondary button

1. Surface background.
2. Border color `line`.
3. Text color `ink`.
4. Radius 999.

## 13.6.3 Card

1. Background `surface`.
2. Radius 16 default, 30 hero.
3. Border 1 px `line`.
4. Shadow token applied only in elevated sections.

## 13.6.4 Input

1. Height min 48.
2. Border `line` default.
3. Focus border `accent`.
4. Error border `stateError`.
5. Supporting error text below input.

## 13.6.5 Level chip

1. Pill shape.
2. Active state uses accent gradient and white text.
3. Inactive state uses surface, line border, ink text.

## 13.7 Icon and illustration policy

1. Use line icons with black strokes.
2. Stroke width fixed range 1.75 to 2.0.
3. Keep illustration palette aligned with base tokens.
4. Avoid random colorful stock photos.

## 13.8 Motion policy

| Motion | Spec |
|---|---|
| Scroll reveal | opacity 0->1, y +18 -> 0, 280-360ms, ease-out |
| Hero float | 6s loop, y shift 6-10px, ease-in-out |
| Press feedback | scale to 0.98 in 80ms |
| Page transition | slide + fade, 220ms |

## 13.9 Screen blueprint

Onboarding:
1. Light background.
2. Line-art hero.
3. Accent on one phrase only in headline.
4. Primary CTA gradient.

Home:
1. Greeting hero card.
2. Level strip N5 -> N1.
3. Lesson/progress blocks with clear hierarchy.

Unit detail:
1. Unit header card.
2. Item cards with readable spacing.
3. Progress bar with accent fill.

Anki:
1. Card centered layout.
2. Four rating buttons with unified style.

Practice:
1. Sticky timer/progress top area.
2. Answer list cards with clear selected state.
3. Sticky submit action.

Profile:
1. Avatar centered section.
2. Form fields with 16 spacing.

## 13.10 Accessibility requirements

1. Contrast >= 4.5:1 for body text.
2. Minimum touch target 44x44.
3. Dynamic type support up to at least 1.3x.
4. Screen reader labels for all primary actions.
5. Focus order must match reading order.

## 14. Platform mapping details

## 14.1 Android Compose mapping

Required:
1. `MaterialTheme` wrapped with custom token layer.
2. `@Stable` token objects.
3. Component wrappers:
   - `JlptPrimaryButton`
   - `JlptCard`
   - `JlptTextField`
   - `JlptLevelChip`

## 14.2 iOS SwiftUI mapping

Required:
1. `DesignTokens` struct mirrors common token values.
2. `ViewModifier` wrappers for typography and cards.
3. Reusable components:
   - `PrimaryButtonStyle`
   - `CardContainer`
   - `TokenTextField`
   - `LevelChipView`

## 14.3 Cross-platform visual parity checklist

1. Compare screenshots of same screen on Android and iOS.
2. Validate color, spacing, font hierarchy.
3. Validate interaction states: pressed, loading, disabled, error.
4. Validate dark mode policy if introduced later.

## 15. Observability and analytics baseline

## 15.1 Event naming convention

Pattern: `<feature>_<action>_<result>`.

Examples:
1. `auth_login_success`
2. `auth_login_failed`
3. `auth_refresh_failed`
4. `learning_progress_upsert_success`
5. `practice_submit_success`
6. `avatar_upload_failed`

## 15.2 Required event payload fields

1. `timestamp_epoch_ms`
2. `platform` (`android` or `ios`)
3. `app_version`
4. `network_type`
5. `endpoint` (for network failures)
6. `error_code` if available

## 15.3 Logging policy

1. Redact all tokens.
2. Redact full email and OTP.
3. Keep correlation id per request.
4. Disable verbose logs in release.

## 16. Testing baseline

## 16.1 Test stack

1. Unit tests in commonMain with fakes.
2. Contract tests with JSON fixtures from backend sample responses.
3. Integration tests with mock server and token refresh simulation.
4. Android UI tests for critical screens.
5. iOS UI smoke scripts for critical paths.

## 16.2 Mandatory test matrix by area

| Area | Unit | Contract | Integration | UI |
|---|---|---|---|---|
| Auth | required | required | required | required |
| User/Profile | required | required | optional | required |
| Learning | required | required | required | required |
| Practice | required | required | required | required |
| Design system | required | n/a | n/a | required |
| DI | required | n/a | required | n/a |
| MVI reducers | required | n/a | optional | n/a |

## 16.3 Critical scenarios (must automate)

1. Login wrong password shows backend message.
2. Access token expired triggers successful refresh.
3. Refresh failure clears session and routes to login.
4. Progress upsert returns 201 first and 200 next.
5. Practice resume returns existing in-progress attempt.
6. Practice submit changes status to submitted.
7. Avatar presigned flow success path.
8. Parser resilience to unknown fields and nulls.

## 16.4 Performance and reliability checks

1. Cold launch performance sampling.
2. Memory leak check on major screens.
3. Large list scroll smoothness test.
4. Retry storms prevention test.

## 17. CI/CD and release governance

## 17.1 Branch policy

1. `main` is protected.
2. Feature branches: `feature/<id>-<short-name>`.
3. Release branches: `release/<version>`.
4. Hotfix branches: `hotfix/<version>`.

## 17.2 PR gate checklist

1. Linked task id.
2. Updated docs section reference.
3. Test evidence attached.
4. Android + iOS build green.
5. Lint + static checks green.
6. Reviewer checklist confirms DI/MVI/style compliance.

## 17.3 Release pipeline

1. Build shared and platform artifacts.
2. Run full test suite.
3. Generate release notes from merged tasks.
4. Smoke test release candidate on both platforms.
5. Tag and promote.

## 17.4 Rollback strategy

1. Keep last stable app release tags.
2. Server-driven feature flags for risky features.
3. On critical auth issue: disable affected flow and hotfix.

## 18. Detailed implementation roadmap

## 18.1 Phase 0 - Foundation

Tasks:
1. Create module tree and build logic.
2. Implement core network base.
3. Implement storage and session base.
4. Implement DI bootstrap and scope registry.
5. Implement MVI base store and contracts.
6. Implement design token module.

Deliverables:
1. Shared modules compile.
2. DI graph tests pass.
3. Base MVI tests pass.
4. Token parity proof between Android and iOS.

## 18.2 Phase 1 - Auth and session

Tasks:
1. DTOs and APIs for register/verify/login/refresh/me.
2. Auth repository + usecases.
3. Auth MVI and UI.
4. Session bootstrap and logout protocol.

Deliverables:
1. Register -> OTP -> login full flow works.
2. Refresh and session-expired handling works.
3. Auth analytics events available.

## 18.3 Phase 2 - Home and learning

Tasks:
1. Stats + lessons + progress APIs.
2. Unit detail and unit-type mapper.
3. Progress upsert logic.
4. Home and unit MVI + UI.

Deliverables:
1. Home fully data-driven.
2. Upsert behavior validated for 201/200.

## 18.4 Phase 3 - Anki and practice

Tasks:
1. Anki next/review/stats.
2. Attempt create/resume.
3. Save answer single/batch.
4. Submit and progress summary.
5. Practice MVI + UI.

Deliverables:
1. End-to-end practice flow stable.
2. Double-submit prevention proven by tests.

## 18.5 Phase 4 - Profile and content

Tasks:
1. Profile patch and stats.
2. Avatar upload URL flow.
3. Content read APIs.
4. Courses 501 fallback state.

Deliverables:
1. Profile and avatar stable on both platforms.
2. Content parsers resilient.

## 18.6 Phase 5 - Hardening and release

Tasks:
1. Full matrix testing.
2. Performance tuning.
3. Release candidate and rollout monitoring.

Deliverables:
1. Quality targets met.
2. Release report published.

## 19. Templates for inheritance

## 19.1 Task template

```text
Task ID:
Feature:
Scope:
Dependencies:
Implementation sections in implementation.md:
Acceptance criteria:
Test cases:
Risks:
Owner:
ETA:
```

## 19.2 PR template

```text
Summary:
Sections followed from implementation.md:
Architecture impact:
DI scope impact:
MVI contract impact:
API endpoints touched:
Screens touched:
Tests added:
Manual test evidence:
Rollback notes:
```

## 19.3 ADR template

```text
ADR ID:
Title:
Status:
Context:
Decision:
Consequences:
Migration plan:
Related sections:
```

## 20. Definition of done (global)

A task is done only when all conditions below are true.

1. Code follows module dependency rules.
2. DI graph still resolves in tests.
3. MVI reducers/processors have tests for new transitions.
4. API contract tests updated for changed payloads.
5. Android and iOS build pass.
6. UI uses design tokens and component contracts.
7. Accessibility checks pass for touched screens.
8. Analytics events added for critical user actions.
9. Documentation updates merged in same PR.

## 21. Immediate next implementation actions

1. Generate module skeleton exactly from section 3.1.
2. Implement files listed in section 5.1, 6.1, 7.1, 8.1.
3. Add first contract tests for auth and progress upsert.
4. Add design-token wrappers on Android and iOS.
5. Start Phase 1 auth flow using this baseline.
