package codes.jlpt.start.app

import codes.jlpt.start.app.config.AppConfig
import codes.jlpt.start.app.di.getKoinApplication
import codes.jlpt.start.app.di.startKoinForShared
import codes.jlpt.start.app.di.stopKoinForShared
import codes.jlpt.start.app.navigation.AppNavigator
import codes.jlpt.start.app.session.LogoutReason
import codes.jlpt.start.app.session.SessionManager
import codes.jlpt.start.app.session.SessionState
import codes.jlpt.start.core.domain.level.JlptLevel
import codes.jlpt.start.core.domain.result.DomainResult
import codes.jlpt.start.features.auth.presentation.store.AuthStore
import codes.jlpt.start.features.content.domain.model.ContentPage
import codes.jlpt.start.features.content.domain.model.CoursesAvailability
import codes.jlpt.start.features.content.domain.model.ExampleContent
import codes.jlpt.start.features.content.domain.model.GrammarContent
import codes.jlpt.start.features.content.domain.model.KanjiContent
import codes.jlpt.start.features.content.domain.model.VocabularyContent
import codes.jlpt.start.features.content.domain.usecase.GetCoursesAvailabilityUseCase
import codes.jlpt.start.features.content.domain.usecase.GetExamplesUseCase
import codes.jlpt.start.features.content.domain.usecase.GetGrammarUseCase
import codes.jlpt.start.features.content.domain.usecase.GetKanjisUseCase
import codes.jlpt.start.features.content.domain.usecase.GetVocabularyUseCase
import codes.jlpt.start.features.learning.presentation.store.LearningStore
import codes.jlpt.start.features.practice.presentation.store.PracticeStore
import codes.jlpt.start.features.user.domain.model.AvatarInfo
import codes.jlpt.start.features.user.domain.model.AvatarUploadSession
import codes.jlpt.start.features.user.domain.model.UserProfile
import codes.jlpt.start.features.user.domain.model.UserProfileUpdate
import codes.jlpt.start.features.user.domain.model.UserStats
import codes.jlpt.start.features.user.domain.usecase.ConfirmAvatarUploadUseCase
import codes.jlpt.start.features.user.domain.usecase.DeleteAvatarUseCase
import codes.jlpt.start.features.user.domain.usecase.GetUserProfileUseCase
import codes.jlpt.start.features.user.domain.usecase.GetUserStatsUseCase
import codes.jlpt.start.features.user.domain.usecase.RequestAvatarUploadUrlUseCase
import codes.jlpt.start.features.user.domain.usecase.UpdateUserProfileUseCase

object SharedApp {
    fun start(config: AppConfig = AppConfig.production()) {
        startKoinForShared(config)
    }

    fun stop() {
        stopKoinForShared()
    }

    fun authStore(): AuthStore {
        return getKoinApplication().koin.get()
    }

    fun learningStore(): LearningStore {
        return getKoinApplication().koin.get()
    }

    fun practiceStore(): PracticeStore {
        return getKoinApplication().koin.get()
    }

    fun sessionManager(): SessionManager {
        return getKoinApplication().koin.get()
    }

    fun navigator(): AppNavigator {
        return getKoinApplication().koin.get()
    }

    suspend fun bootstrapSession(): SessionState {
        return sessionManager().bootstrap()
    }

    suspend fun logoutSession(reason: LogoutReason = LogoutReason.UserInitiated) {
        sessionManager().logoutLocal(reason)
    }

    suspend fun fetchUserStats(): DomainResult<UserStats> {
        val useCase: GetUserStatsUseCase = getKoinApplication().koin.get()
        return useCase()
    }

    suspend fun fetchUserProfile(): DomainResult<UserProfile> {
        val useCase: GetUserProfileUseCase = getKoinApplication().koin.get()
        return useCase()
    }

    suspend fun updateUserProfile(update: UserProfileUpdate): DomainResult<UserProfile> {
        val useCase: UpdateUserProfileUseCase = getKoinApplication().koin.get()
        return useCase(update)
    }

    suspend fun requestAvatarUploadUrl(
        contentType: String? = null,
        filename: String? = null,
    ): DomainResult<AvatarUploadSession> {
        val useCase: RequestAvatarUploadUrlUseCase = getKoinApplication().koin.get()
        return useCase(contentType = contentType, filename = filename)
    }

    suspend fun confirmAvatarUpload(imageId: String): DomainResult<AvatarInfo> {
        val useCase: ConfirmAvatarUploadUseCase = getKoinApplication().koin.get()
        return useCase(imageId)
    }

    suspend fun clearAvatar(): DomainResult<Unit> {
        val useCase: DeleteAvatarUseCase = getKoinApplication().koin.get()
        return useCase()
    }

    suspend fun fetchVocabulary(
        level: JlptLevel? = null,
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<VocabularyContent>> {
        val useCase: GetVocabularyUseCase = getKoinApplication().koin.get()
        return useCase(
            level = level,
            search = search,
            ordering = ordering,
            page = page,
            pageSize = pageSize,
        )
    }

    suspend fun fetchGrammar(
        level: JlptLevel? = null,
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<GrammarContent>> {
        val useCase: GetGrammarUseCase = getKoinApplication().koin.get()
        return useCase(
            level = level,
            search = search,
            ordering = ordering,
            page = page,
            pageSize = pageSize,
        )
    }

    suspend fun fetchKanjis(
        level: JlptLevel? = null,
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<KanjiContent>> {
        val useCase: GetKanjisUseCase = getKoinApplication().koin.get()
        return useCase(
            level = level,
            search = search,
            ordering = ordering,
            page = page,
            pageSize = pageSize,
        )
    }

    suspend fun fetchExamples(
        search: String? = null,
        ordering: String? = null,
        page: Int = 1,
        pageSize: Int = 20,
    ): DomainResult<ContentPage<ExampleContent>> {
        val useCase: GetExamplesUseCase = getKoinApplication().koin.get()
        return useCase(
            search = search,
            ordering = ordering,
            page = page,
            pageSize = pageSize,
        )
    }

    suspend fun fetchCoursesAvailability(): DomainResult<CoursesAvailability> {
        val useCase: GetCoursesAvailabilityUseCase = getKoinApplication().koin.get()
        return useCase()
    }
}
