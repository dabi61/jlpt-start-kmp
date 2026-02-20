# Task Board - Build While You Are Away

Updated: 2026-02-20

## Completed

### Task 0 - Project bootstrap
- [x] Created Gradle wrapper and root build files.
- [x] Added version catalog and plugin management.
- [x] Wired multi-module KMP structure.
- [x] Created Android `local.properties` sdk path binding.

### Task 1 - Foundation modules
- [x] Implemented core network contracts:
  - `ApiEnvelope`, `ApiMeta`, `ApiResult`, `PagedResult`
  - `EndpointRegistry`, `QueryKeys`, `UrlFactory`
  - `HttpClientFactory`, `SafeCall`, `NetworkErrorParser`
- [x] Implemented core domain contracts:
  - `DomainError`, `UiError`, `DomainResult`
  - `DispatcherProvider`
  - MVI contracts + `BaseMviStore`
  - `LevelNormalizer`
- [x] Implemented core storage baseline:
  - `TokenStore`
  - `InMemoryTokenStore` (initial baseline)
- [x] Implemented core design tokens:
  - colors, radius, spacing, typography tokens.

### Task 2 - Features (runtime)
- [x] Implemented feature auth:
  - DTO, API, mapper, repository, usecases.
  - MVI contracts/reducer/processor/store.
- [x] Implemented feature user stats:
  - DTO, API, mapper, repository, usecase.

### Task 3 - DI and app facade
- [x] Implemented Koin modules and app bootstrap.
- [x] Implemented `SharedApp` facade for Android/iOS call sites.
- [x] Removed non-portable `GlobalContext` dependency for iOS compilation.

### Task 4 - Android runnable app
- [x] Implemented Android app module with Compose UI.
- [x] Added auth flow screen (login/register/verify OTP).
- [x] Added home screen showing user stats and logout.
- [x] Applied style tokens from shared design token module.
- [x] Built APK successfully.

Build proof:
- `./gradlew :androidApp:assembleDebug` -> SUCCESS

APK output:
- `androidApp/build/outputs/apk/debug/androidApp-debug.apk`

### Task 5 - iOS framework build artifact
- [x] Built shared iOS framework target:
  - `:shared:app:linkDebugFrameworkIosSimulatorArm64` -> SUCCESS
  - `:shared:app:linkDebugFrameworkIosX64` -> SUCCESS

### Task 6 - iOS app shell (Xcode project wiring)
- [x] Generated native iOS SwiftUI app project with `xcodegen`:
  - `iosApp/project.yml`
  - `iosApp/StartJlptIOS.xcodeproj`
- [x] Added framework sync pre-build script:
  - `iosApp/scripts/sync_shared_framework.sh`
- [x] Wired real auth + stats + logout flow via `SharedAppBridge`.
- [x] Validated simulator build:
  - `xcodebuild -project iosApp/StartJlptIOS.xcodeproj -scheme StartJlptIOS -configuration Debug -sdk iphonesimulator -destination 'id=E36433E2-E9D6-4CAF-8545-BEDA22BEDFD7' build` -> SUCCESS

### Task 7 - Hardening from implementation.md
- [x] Replaced in-memory token store with secure storage (KVault).
- [x] Enabled automatic refresh token flow in `HttpClientFactory`.
- [x] Integrated typography assets (Sora + Manrope) on Android and iOS host.
- [x] Integrated Firebase Analytics runtime wrapper on Android.
- [x] Added conditional Google Services plugin activation (only when `google-services.json` exists).
- [x] Added tests (unit + contract) for auth, stats, app config, and DI bootstrap:
  - `AuthMappersTest`, `AuthReducerTest`
  - `UserStatsMapperTest`
  - `EndpointRegistryContractTest`, `UrlFactoryTest`
  - `AppConfigTest`, `StartKoinTest`
- [x] Hardened Koin restart lifecycle for Native test/runtime:
  - `startKoinForShared()` and `stopKoinForShared()` now reset global Koin context with `stopKoin()`.
- [x] Added CI workflow:
  - `.github/workflows/mobile-ci.yml`
  - Runs shared tests (including `app-config`, `app-di`) + Android lint/APK build + iOS shared framework build.
- [x] Executed full quality gate successfully:
  - `./gradlew :shared:app-shared:app-config:iosX64Test :shared:app-shared:app-di:iosX64Test :shared:core:core-network:iosX64Test :shared:features:feature-auth:iosX64Test :shared:features:feature-user:iosX64Test :androidApp:lint :androidApp:assembleDebug :shared:app:linkDebugFrameworkIosX64 --console=plain` -> SUCCESS

### Task 8 - Baseline expansion from implementation.md
- [x] Completed module tree alignment (section 3.1):
  - Added and wired Gradle modules:
    - `:shared:core:core-model`
    - `:shared:core:core-analytics`
    - `:shared:core:core-testing`
    - `:shared:features:feature-learning`
    - `:shared:features:feature-practice`
    - `:shared:features:feature-content`
    - `:shared:app-shared:app-session`
    - `:shared:app-shared:app-navigation`
- [x] Added root shared aggregator tasks:
  - `shared/build.gradle.kts`
  - Enabled `:shared:assemble` and `:shared:test` orchestration.
- [x] Completed storage/session baseline contracts (section 6.1 / 6.4 foundation):
  - Added `SecureStore`, `SessionStore`, `SettingsStore`, `UserCache` in `core-storage`.
  - Added in-memory baselines:
    - `InMemorySessionStore`
    - `InMemorySettingsStore`
    - `InMemoryUserCache`
  - Added app session contracts + implementation:
    - `SessionManager`, `SessionState`, `SessionEvent`, `LogoutReason`
    - `DefaultSessionManager`
- [x] Added core technical foundations for inheritance:
  - `core-model`: `AppPlatform`, `PageRequest`
  - `core-analytics`: `AnalyticsEvent`, `AnalyticsTracker`, `NoOpAnalyticsTracker`
  - `core-testing`: `FakeTokenStore`
  - `app-navigation`: `AppRoute`, `AppNavigator`, `InMemoryAppNavigator`
- [x] Wired new baselines into DI and shared facade:
  - Registered `SessionManager`, `AppNavigator`, `AnalyticsTracker` in `app-di`.
  - Exposed session/navigation accessors in `SharedApp`.
- [x] Added session lifecycle tests:
  - `DefaultSessionManagerTest` (bootstrap/login/logout/session-expired paths).
- [x] Added feature placeholder modules for next implementation phases:
  - `feature-learning`, `feature-practice`, `feature-content`.
- [x] Validation builds/tests executed successfully:
  - `./gradlew :shared:test --console=plain` -> SUCCESS
  - `./gradlew :shared:assemble -x :shared:app:linkReleaseFrameworkIosArm64 -x :shared:app:linkReleaseFrameworkIosX64 -x :shared:app:linkReleaseFrameworkIosSimulatorArm64 -x :shared:app:linkReleaseFrameworkIosFat --console=plain` -> SUCCESS
  - `./gradlew :androidApp:lint :androidApp:assembleDebug :shared:app:linkDebugFrameworkIosX64 :shared:app-shared:app-session:iosX64Test :shared:app-shared:app-di:iosX64Test --console=plain` -> SUCCESS

### Task 10 - Phase 2 continuation (Home + Learning hardening)
- [x] Expanded learning phase-2 data flow with progress summary support:
  - Added `GET /api/learning/progress/` client path in `feature-learning`.
  - Added resilient progress mapper from raw JSON -> domain (handles flexible field shapes).
  - Added domain models:
    - `LearningProgressEntry`
    - `LearningProgressSummary`
- [x] Upgraded learning MVI home loading:
  - `LoadHome` now loads lessons + progress summary data.
  - Progress fetch failure no longer blocks lesson rendering; UI gets non-blocking message effect.
- [x] Added/expanded tests for phase-2 behavior:
  - `LearningProgressMappersTest`
  - `LearningProcessorTest`
  - Updated `LearningReducerTest` for summary state.
- [x] Updated Android Home UI:
  - Added progress summary card (tracked/completed/in-progress/average).
  - Kept existing unit detail + progress upsert actions.
- [x] Validation commands passed:
  - `./gradlew :shared:features:feature-learning:iosX64Test :shared:features:feature-learning:testDebugUnitTest --console=plain` -> SUCCESS
  - `./gradlew :androidApp:compileDebugKotlin --console=plain` -> SUCCESS
  - `./gradlew :shared:features:feature-learning:iosX64Test :shared:app-shared:app-di:iosX64Test :androidApp:lint :androidApp:assembleDebug :shared:app:linkDebugFrameworkIosX64 --console=plain` -> SUCCESS

### Task 11 - iOS learning screen parity (follow-up)
- [x] Extended iOS host screen from auth+stats baseline to full learning interaction parity:
  - Added shared bridge APIs:
    - `fetchLearningHome(...)`
    - `fetchLessonUnits(...)`
    - `fetchUnitDetail(...)`
    - `markLearningProgressInProgress(...)`
    - `markLearningProgressCompleted(...)`
  - Added JSON serialization adapters in bridge for lesson/unit/detail payloads used by SwiftUI host.
  - Upgraded `iosApp/App/ContentView.swift`:
    - Learning summary card (tracked/completed/in-progress/average).
    - Lessons list + load units action.
    - Units list + open unit detail action.
    - Unit detail item preview + mark in-progress/completed actions.
  - Synced iOS framework build script to Xcode build sandbox:
    - `iosApp/scripts/sync_shared_framework.sh` now targets `${BUILT_PRODUCTS_DIR}` when available.
  - Regenerated Xcode project with `xcodegen` so pre-build script in project matches repository script.
- [x] Validation commands passed:
  - `./gradlew :shared:app:compileKotlinIosX64 :shared:app:compileDebugKotlinAndroid --console=plain` -> SUCCESS
  - `xcodebuild -project iosApp/StartJlptIOS.xcodeproj -scheme StartJlptIOS -configuration Debug -sdk iphonesimulator -destination 'id=E36433E2-E9D6-4CAF-8545-BEDA22BEDFD7' build` -> SUCCESS
  - `./gradlew :shared:features:feature-learning:iosX64Test :androidApp:lint :androidApp:assembleDebug --console=plain` -> SUCCESS

### Task 12 - Phase 3 foundation (Practice module core + MVI baseline)
- [x] Replaced `feature-practice` placeholder with full architecture layers:
  - `domain`: models, repository contract, usecases.
  - `data`: request DTOs, remote API, resilient JSON mappers, repository impl.
  - `presentation`: MVI contracts, reducer, processor, store.
- [x] Implemented practice flow APIs in shared layer:
  - create/resume attempt
  - save answer (single + batch contract path)
  - submit attempt
  - abandon attempt
  - progress summary
- [x] Added MVI behavior for practice baseline:
  - state fields required by spec (`attemptId`, `questions`, `currentIndex`, `selectedAnswers`, `remainingMs`, `isSubmitting`, `error`)
  - submit confirmation effect
  - duplicate submit guard in processor (`submittedAttemptIds` / in-flight protection)
- [x] Wired DI + shared facade:
  - Added `practiceFeatureModule()` in `app-di`.
  - Registered `PracticeStore` and practice usecases in Koin graph.
  - Exposed `SharedApp.practiceStore()`.
  - Added `feature-practice` dependency to `:shared:app` and `:shared:app-shared:app-di`.
- [x] Added tests:
  - `PracticeReducerTest`
  - `PracticeProcessorTest` (includes duplicate submit prevention assertion)
- [x] Validation commands passed:
  - `./gradlew :shared:features:feature-practice:iosX64Test :shared:features:feature-practice:testDebugUnitTest :shared:app-shared:app-di:iosX64Test :shared:app:compileKotlinIosX64 --console=plain` -> SUCCESS
  - `./gradlew :androidApp:lint :androidApp:assembleDebug :shared:app:linkDebugFrameworkIosX64 --console=plain` -> SUCCESS
  - `xcodebuild -project iosApp/StartJlptIOS.xcodeproj -scheme StartJlptIOS -configuration Debug -sdk iphonesimulator -destination 'id=E36433E2-E9D6-4CAF-8545-BEDA22BEDFD7' build` -> SUCCESS

## Pending (requires follow-up)

### Task 9 - Firebase production activation
- [ ] Add real `androidApp/google-services.json` from Firebase console.
- [ ] Verify event delivery in Firebase DebugView.

### Task 13 - Phase 3 follow-up (Anki + Practice UI integration)
- [x] Add learning Anki APIs (`next/review/stats`) into shared learning feature + usecases:
  - Extended learning domain for Anki models:
    - `LearningAnkiRating`, `LearningAnkiCardState`
    - `LearningAnkiCard`, `LearningAnkiSync`, `LearningAnkiStats`
    - `LearningAnkiNext`, `LearningAnkiReviewResult`
  - Added learning repository contracts:
    - `getUnitAnkiNext(...)`
    - `reviewUnitAnki(...)`
    - `getUnitAnkiStats(...)`
  - Added usecases:
    - `GetUnitAnkiNextUseCase`
    - `ReviewUnitAnkiUseCase`
    - `GetUnitAnkiStatsUseCase`
  - Added data layer support:
    - `AnkiReviewRequest` DTO
    - `LearningApi` methods for `/anki/next/`, `/anki/review/`, `/anki/stats/`
    - resilient JSON mappers in `AnkiMappers.kt` (tolerant to optional/variant payload fields)
    - repository implementation mapping in `LearningRepositoryImpl`
  - Wired DI registrations:
    - new learning Anki usecases registered in `learningFeatureModule()`
  - Added tests:
    - `AnkiMappersTest`
    - Updated `LearningProcessorTest` fake repository for new contract methods.
  - Validation commands passed:
    - `./gradlew :shared:features:feature-learning:iosX64Test :shared:features:feature-learning:testDebugUnitTest :shared:app-shared:app-di:iosX64Test :shared:app:compileKotlinIosX64 --console=plain` -> SUCCESS
    - `./gradlew :androidApp:assembleDebug :shared:app:linkDebugFrameworkIosX64 --console=plain` -> SUCCESS
- [x] Integrate practice attempt flow UI on Android (create/resume, answer save, submit confirm):
  - Added `practiceStore` wiring in `StartJlptApp` root and passed into authenticated home.
  - Added `PracticeAttemptSection` in `androidApp` with:
    - input validation (`level`, `examId`, `questionItemId`, `selectedAnswer`, optional `responseTimeMs`)
    - flow actions: `CreateOrResumeAttempt`, `SaveAnswer`, `RequestSubmit`, `ConfirmSubmit`
    - submit confirmation card and message/error rendering
  - Collected `PracticeStore` state/effects in `HomeScreen` and mapped effects to UI feedback + analytics events.
  - Added missing Android dependency to expose practice contracts to app UI:
    - `androidApp/build.gradle.kts` -> `implementation(projects.shared.features.featurePractice)`.
  - Validation commands passed:
    - `./gradlew :androidApp:compileDebugKotlin :androidApp:assembleDebug --console=plain` -> SUCCESS
- [x] Extend iOS bridge + host screen for practice flow parity:
  - Extended `SharedAppBridge` with practice bridge APIs:
    - `createOrResumePracticeAttempt(...)`
    - `savePracticeAnswer(...)`
    - `submitPracticeAttempt(...)`
  - Added practice JSON mappers in bridge:
    - `PracticeAttempt.toJson()`
    - `List<PracticeAnswer>.toJson()`
  - Added iOS host practice section in `iosApp/App/ContentView.swift`:
    - create/resume inputs + action
    - save answer inputs + action
    - submit request + explicit confirm/cancel UI
    - state snapshots (`PracticeAttemptSnapshot`, `PracticeAnswerSnapshot`) and decoders
  - Validation commands passed:
    - `./gradlew :shared:app:compileKotlinIosX64 :shared:app:linkDebugFrameworkIosX64 :androidApp:assembleDebug --console=plain` -> SUCCESS
    - `xcodebuild -project iosApp/StartJlptIOS.xcodeproj -scheme StartJlptIOS -configuration Debug -sdk iphonesimulator -destination 'id=E36433E2-E9D6-4CAF-8545-BEDA22BEDFD7' build` -> SUCCESS
- [x] Add integration tests for attempt submit sequence from store layer:
  - Added `PracticeStoreIntegrationTest`:
    - `shared/features/feature-practice/src/commonTest/kotlin/codes/jlpt/start/features/practice/presentation/store/PracticeStoreIntegrationTest.kt`
    - Covers store-level sequence:
      - create/resume -> save answer -> request submit -> confirm submit
      - verifies state transitions and effects (`ShowSubmitConfirm`, `NavigateToResult`)
      - verifies repository submit call count and selected answer persistence
  - Validation commands passed:
    - `./gradlew :shared:features:feature-practice:iosX64Test :shared:features:feature-practice:testDebugUnitTest --console=plain` -> SUCCESS

### Task 14 - Phase 4 shared foundation (Profile + Content + Courses fallback)
- [x] Replaced `feature-content` placeholder with full runtime architecture:
  - Added content domain models and paging contracts:
    - `VocabularyContent`, `GrammarContent`, `KanjiContent`, `ExampleContent`
    - `ContentPage`, `CoursesAvailability`, `CoursesAvailabilityStatus`
  - Added content data layer:
    - `ContentApi` + `ContentRemoteDataSource`
    - resilient JSON mappers for vocabulary/grammar/kanji/examples list payload variants
    - `ContentRepositoryImpl` with normalized domain mapping
  - Added content usecases:
    - `GetVocabularyUseCase`
    - `GetGrammarUseCase`
    - `GetKanjisUseCase`
    - `GetExamplesUseCase`
    - `GetCoursesAvailabilityUseCase`
  - Implemented courses `501` fallback behavior:
    - backend `501` now maps to domain success state `CoursesAvailabilityStatus.NotImplemented`.
- [x] Expanded `feature-user` for profile + avatar flow:
  - Added profile/avatar domain models:
    - `UserProfile`, `UserProfileUpdate`
    - `AvatarUploadRequest`, `AvatarUploadSession`, `AvatarInfo`
  - Added user data DTO + mapper support:
    - `UserProfileDto`, `AvatarUploadUrlDto`, `AvatarInfoDto`
    - patch payload + avatar upload-url payload mappers
  - Extended `UserApi`, `UserRepository`, `UserRepositoryImpl`:
    - `GET/PATCH /api/users/profile/`
    - `POST /api/users/avatar/upload-url/`
    - `POST /api/users/avatar/confirm/`
    - `DELETE /api/users/avatar/`
  - Added user usecases:
    - `GetUserProfileUseCase`
    - `UpdateUserProfileUseCase`
    - `RequestAvatarUploadUrlUseCase`
    - `ConfirmAvatarUploadUseCase`
    - `DeleteAvatarUseCase`
- [x] Wired DI + facade + iOS bridge:
  - Added `contentFeatureModule()` to Koin graph.
  - Registered new user profile/avatar usecases in `userFeatureModule()`.
  - Added `feature-content` dependency to:
    - `shared/app-shared/app-di/build.gradle.kts`
    - `shared/app/build.gradle.kts`
  - Expanded `SharedApp` with new profile/avatar/content methods.
  - Expanded `SharedAppBridge` with profile/avatar/content bridge APIs and JSON snapshots.
  - Extended DI graph test coverage (`StartKoinTest`) for new usecases.
- [x] Added tests:
  - `shared/features/feature-content/src/commonTest/.../ContentMappersTest.kt`
  - `shared/features/feature-content/src/commonTest/.../ContentRepositoryImplTest.kt`
  - `shared/features/feature-user/src/commonTest/.../UserProfileMapperTest.kt`
- [x] Validation commands passed:
  - `./gradlew :shared:features:feature-content:iosX64Test --console=plain` -> SUCCESS
  - `./gradlew :shared:features:feature-user:iosX64Test --console=plain` -> SUCCESS
  - `./gradlew :shared:app-shared:app-di:iosX64Test :shared:app:compileKotlinIosX64 :shared:app:compileDebugKotlinAndroid --console=plain` -> SUCCESS
  - `./gradlew :androidApp:assembleDebug :shared:app:linkDebugFrameworkIosX64 --console=plain` -> SUCCESS

### Task 14.1 - Phase 4 platform UI parity + iOS framework sync hardening
- [x] Integrated profile/avatar/content host UI on Android:
  - Extended `androidApp/src/main/java/codes/jlpt/start/android/ui/StartJlptApp.kt` with:
    - profile management actions (load/update/request upload URL/confirm/clear avatar)
    - content feed read actions (vocabulary/grammar/kanji/examples)
    - courses availability check flow
  - Added Android app dependency for content module:
    - `androidApp/build.gradle.kts` -> `implementation(projects.shared.features.featureContent)`.
- [x] Integrated profile/avatar/content host UI on iOS:
  - Extended `iosApp/App/ContentView.swift` with:
    - profile section + avatar upload URL flow
    - content feed section + courses availability status
    - decoding snapshots for profile/content payloads.
- [x] Hardened Xcode framework sync to prevent stale bridge API cache mismatch:
  - Updated `iosApp/scripts/sync_shared_framework.sh` to copy `SharedApp.framework` to both:
    - `iosApp/Frameworks/`
    - `${BUILT_PRODUCTS_DIR}` when available.
- [x] Validation commands passed:
  - `./gradlew :androidApp:compileDebugKotlin :shared:app:compileKotlinIosX64 --console=plain` -> SUCCESS
  - `xcodebuild -project iosApp/StartJlptIOS.xcodeproj -scheme StartJlptIOS -configuration Debug -sdk iphonesimulator -destination 'id=E36433E2-E9D6-4CAF-8545-BEDA22BEDFD7' clean build` -> SUCCESS
  - `xcodebuild -project iosApp/StartJlptIOS.xcodeproj -scheme StartJlptIOS -configuration Debug -sdk iphonesimulator -destination 'id=E36433E2-E9D6-4CAF-8545-BEDA22BEDFD7' build` -> SUCCESS

### Task 15 - Phase 5 hardening (part 1: full matrix + CI reinforcement)
- [x] Ran full local quality matrix for shared + Android + iOS shared artifact:
  - `./gradlew :shared:test :androidApp:lint :androidApp:assembleDebug :shared:app:linkDebugFrameworkIosX64 --console=plain` -> SUCCESS
- [x] Revalidated iOS host app build after parity integration:
  - `xcodebuild -project iosApp/StartJlptIOS.xcodeproj -scheme StartJlptIOS -configuration Debug -sdk iphonesimulator -destination 'id=A278738D-D2F0-45B9-91C2-2CB1F030686E' build` -> SUCCESS
- [x] Upgraded CI workflow to match phase-5 hardening target:
  - Updated `.github/workflows/mobile-ci.yml`:
    - run `./gradlew :shared:test` (full shared matrix)
    - keep Android lint + APK build
    - keep iOS shared framework build
    - add iOS host `xcodebuild` with auto-detected simulator ID.

### Task 15.2 - Phase 5 hardening (part 2: performance/reliability preflight automation)
- [x] Added one-command preflight executor:
  - `scripts/release/run_phase5_preflight.sh`
  - Runs shared tests, Android lint/APK, iOS shared framework build, and iOS host build on detected simulator.
  - Supports simulator override via `IOS_SIM_ID`.
- [x] Validated script end-to-end:
  - `./scripts/release/run_phase5_preflight.sh` -> SUCCESS

### Task 15.3 - Phase 5 hardening (part 3: release monitoring runbook)
- [x] Added release hardening runbook:
  - `docs/release/phase5-hardening-runbook.md`
  - Includes:
    - performance baseline checks (startup + latency)
    - release candidate checklist
    - rollout monitoring metrics
    - rollback criteria and execution flow.
