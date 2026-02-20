package codes.jlpt.start.app.di

import codes.jlpt.start.features.auth.data.remote.AuthApi
import codes.jlpt.start.features.auth.data.repository.AuthRepositoryImpl
import codes.jlpt.start.features.auth.domain.repository.AuthRepository
import codes.jlpt.start.features.auth.domain.usecase.LoginUseCase
import codes.jlpt.start.features.auth.domain.usecase.LogoutUseCase
import codes.jlpt.start.features.auth.domain.usecase.RegisterUseCase
import codes.jlpt.start.features.auth.domain.usecase.ResendOtpUseCase
import codes.jlpt.start.features.auth.domain.usecase.VerifyOtpUseCase
import codes.jlpt.start.features.auth.presentation.processor.AuthProcessor
import codes.jlpt.start.features.auth.presentation.reducer.AuthReducer
import codes.jlpt.start.features.auth.presentation.store.AuthStore
import codes.jlpt.start.features.content.data.remote.ContentApi
import codes.jlpt.start.features.content.data.remote.ContentRemoteDataSource
import codes.jlpt.start.features.content.data.repository.ContentRepositoryImpl
import codes.jlpt.start.features.content.domain.repository.ContentRepository
import codes.jlpt.start.features.content.domain.usecase.GetCoursesAvailabilityUseCase
import codes.jlpt.start.features.content.domain.usecase.GetExamplesUseCase
import codes.jlpt.start.features.content.domain.usecase.GetGrammarUseCase
import codes.jlpt.start.features.content.domain.usecase.GetKanjisUseCase
import codes.jlpt.start.features.content.domain.usecase.GetVocabularyUseCase
import codes.jlpt.start.features.learning.data.remote.LearningApi
import codes.jlpt.start.features.learning.data.repository.LearningRepositoryImpl
import codes.jlpt.start.features.learning.domain.repository.LearningRepository
import codes.jlpt.start.features.learning.domain.usecase.GetLessonUnitsUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetLessonsUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetLearningProgressUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetUnitAnkiNextUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetUnitAnkiStatsUseCase
import codes.jlpt.start.features.learning.domain.usecase.GetUnitDetailUseCase
import codes.jlpt.start.features.learning.domain.usecase.ReviewUnitAnkiUseCase
import codes.jlpt.start.features.learning.domain.usecase.UpsertProgressUseCase
import codes.jlpt.start.features.learning.presentation.processor.LearningProcessor
import codes.jlpt.start.features.learning.presentation.reducer.LearningReducer
import codes.jlpt.start.features.learning.presentation.store.LearningStore
import codes.jlpt.start.features.practice.data.remote.PracticeApi
import codes.jlpt.start.features.practice.data.repository.PracticeRepositoryImpl
import codes.jlpt.start.features.practice.domain.repository.PracticeRepository
import codes.jlpt.start.features.practice.domain.usecase.AbandonPracticeAttemptUseCase
import codes.jlpt.start.features.practice.domain.usecase.CreateOrResumePracticeAttemptUseCase
import codes.jlpt.start.features.practice.domain.usecase.GetPracticeProgressUseCase
import codes.jlpt.start.features.practice.domain.usecase.SavePracticeAnswerUseCase
import codes.jlpt.start.features.practice.domain.usecase.SavePracticeAnswersUseCase
import codes.jlpt.start.features.practice.domain.usecase.SubmitPracticeAttemptUseCase
import codes.jlpt.start.features.practice.presentation.processor.PracticeProcessor
import codes.jlpt.start.features.practice.presentation.reducer.PracticeReducer
import codes.jlpt.start.features.practice.presentation.store.PracticeStore
import codes.jlpt.start.features.user.data.remote.UserApi
import codes.jlpt.start.features.user.data.repository.UserRepositoryImpl
import codes.jlpt.start.features.user.domain.repository.UserRepository
import codes.jlpt.start.features.user.domain.usecase.ConfirmAvatarUploadUseCase
import codes.jlpt.start.features.user.domain.usecase.DeleteAvatarUseCase
import codes.jlpt.start.features.user.domain.usecase.GetUserProfileUseCase
import codes.jlpt.start.features.user.domain.usecase.GetUserStatsUseCase
import codes.jlpt.start.features.user.domain.usecase.RequestAvatarUploadUrlUseCase
import codes.jlpt.start.features.user.domain.usecase.UpdateUserProfileUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

fun authFeatureModule(): Module = module {
    single { AuthApi(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }

    factory { RegisterUseCase(get()) }
    factory { VerifyOtpUseCase(get()) }
    factory { ResendOtpUseCase(get()) }
    factory { LoginUseCase(get()) }
    factory { LogoutUseCase(get()) }

    factory { AuthReducer() }
    factory { AuthProcessor(get(), get(), get(), get(), get()) }
    factory { AuthStore(get(), get(), get()) }
}

fun userFeatureModule(): Module = module {
    single { UserApi(get()) }
    single<UserRepository> { UserRepositoryImpl(get()) }
    factory { GetUserStatsUseCase(get()) }
    factory { GetUserProfileUseCase(get()) }
    factory { UpdateUserProfileUseCase(get()) }
    factory { RequestAvatarUploadUrlUseCase(get()) }
    factory { ConfirmAvatarUploadUseCase(get()) }
    factory { DeleteAvatarUseCase(get()) }
}

fun learningFeatureModule(): Module = module {
    single { LearningApi(get()) }
    single<LearningRepository> { LearningRepositoryImpl(get()) }

    factory { GetLessonsUseCase(get()) }
    factory { GetLearningProgressUseCase(get()) }
    factory { GetLessonUnitsUseCase(get()) }
    factory { GetUnitDetailUseCase(get()) }
    factory { GetUnitAnkiNextUseCase(get()) }
    factory { GetUnitAnkiStatsUseCase(get()) }
    factory { ReviewUnitAnkiUseCase(get()) }
    factory { UpsertProgressUseCase(get()) }

    factory { LearningReducer() }
    factory { LearningProcessor(get(), get(), get(), get(), get()) }
    factory { LearningStore(get(), get(), get()) }
}

fun practiceFeatureModule(): Module = module {
    single { PracticeApi(get()) }
    single<PracticeRepository> { PracticeRepositoryImpl(get()) }

    factory { CreateOrResumePracticeAttemptUseCase(get()) }
    factory { SavePracticeAnswerUseCase(get()) }
    factory { SavePracticeAnswersUseCase(get()) }
    factory { SubmitPracticeAttemptUseCase(get()) }
    factory { AbandonPracticeAttemptUseCase(get()) }
    factory { GetPracticeProgressUseCase(get()) }

    factory { PracticeReducer() }
    factory { PracticeProcessor(get(), get(), get()) }
    factory { PracticeStore(get(), get(), get()) }
}

fun contentFeatureModule(): Module = module {
    single<ContentRemoteDataSource> { ContentApi(get()) }
    single<ContentRepository> { ContentRepositoryImpl(get()) }

    factory { GetVocabularyUseCase(get()) }
    factory { GetGrammarUseCase(get()) }
    factory { GetKanjisUseCase(get()) }
    factory { GetExamplesUseCase(get()) }
    factory { GetCoursesAvailabilityUseCase(get()) }
}
