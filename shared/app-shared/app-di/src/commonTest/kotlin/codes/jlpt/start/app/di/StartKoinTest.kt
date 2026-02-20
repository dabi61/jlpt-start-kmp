package codes.jlpt.start.app.di

import codes.jlpt.start.app.config.AppConfig
import codes.jlpt.start.app.navigation.AppNavigator
import codes.jlpt.start.app.session.SessionManager
import codes.jlpt.start.core.storage.TokenStore
import codes.jlpt.start.features.auth.domain.usecase.LoginUseCase
import codes.jlpt.start.features.content.domain.usecase.GetCoursesAvailabilityUseCase
import codes.jlpt.start.features.content.domain.usecase.GetVocabularyUseCase
import codes.jlpt.start.features.auth.presentation.store.AuthStore
import codes.jlpt.start.features.learning.domain.usecase.GetLessonsUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetUnitAnkiNextUseCase
import codes.jlpt.start.features.learning.presentation.store.LearningStore
import codes.jlpt.start.features.practice.domain.usecase.CreateOrResumePracticeAttemptUseCase
import codes.jlpt.start.features.practice.presentation.store.PracticeStore
import codes.jlpt.start.features.user.domain.usecase.GetUserProfileUseCase
import codes.jlpt.start.features.user.domain.usecase.GetUserStatsUseCase
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class StartKoinTest {
    @AfterTest
    fun teardown() {
        stopKoinForShared()
    }

    @Test
    fun startKoin_resolvesCoreAndFeatureGraph() {
        val app = startKoinForShared(
            config = AppConfig.production(isDebug = true),
            extraModules = testModules(),
        )

        val koin = app.koin
        val tokenStore: TokenStore = koin.get()
        val authStore: AuthStore = koin.get()
        val loginUseCase: LoginUseCase = koin.get()
        val userStatsUseCase: GetUserStatsUseCase = koin.get()
        val userProfileUseCase: GetUserProfileUseCase = koin.get()
        val learningStore: LearningStore = koin.get()
        val lessonsUseCase: GetLessonsUseCase = koin.get()
        val ankiNextUseCase: GetUnitAnkiNextUseCase = koin.get()
        val practiceStore: PracticeStore = koin.get()
        val createPracticeAttemptUseCase: CreateOrResumePracticeAttemptUseCase = koin.get()
        val vocabularyUseCase: GetVocabularyUseCase = koin.get()
        val coursesAvailabilityUseCase: GetCoursesAvailabilityUseCase = koin.get()
        val sessionManager: SessionManager = koin.get()
        val navigator: AppNavigator = koin.get()

        assertNotNull(tokenStore)
        assertNotNull(authStore)
        assertNotNull(loginUseCase)
        assertNotNull(userStatsUseCase)
        assertNotNull(userProfileUseCase)
        assertNotNull(learningStore)
        assertNotNull(lessonsUseCase)
        assertNotNull(ankiNextUseCase)
        assertNotNull(practiceStore)
        assertNotNull(createPracticeAttemptUseCase)
        assertNotNull(vocabularyUseCase)
        assertNotNull(coursesAvailabilityUseCase)
        assertNotNull(sessionManager)
        assertNotNull(navigator)
    }

    @Test
    fun stopKoin_clearsGlobalReference() {
        startKoinForShared(
            config = AppConfig.local(isDebug = true),
            extraModules = testModules(),
        )

        stopKoinForShared()

        assertFailsWith<IllegalStateException> {
            getKoinApplication()
        }
    }

    @Test
    fun startKoin_canRestartWithDifferentConfig() {
        startKoinForShared(
            config = AppConfig.production(isDebug = false),
            extraModules = testModules(),
        )

        val restarted = startKoinForShared(
            config = AppConfig.local(isDebug = true),
            extraModules = testModules(),
        )

        val authStore: AuthStore = restarted.koin.get()
        assertNotNull(authStore)
    }
}
