package codes.jlpt.start.app.di

import codes.jlpt.start.app.config.AppConfig
import codes.jlpt.start.app.navigation.AppNavigator
import codes.jlpt.start.app.navigation.InMemoryAppNavigator
import codes.jlpt.start.app.session.DefaultSessionManager
import codes.jlpt.start.app.session.SessionManager
import codes.jlpt.start.core.analytics.AnalyticsTracker
import codes.jlpt.start.core.analytics.NoOpAnalyticsTracker
import codes.jlpt.start.core.domain.coroutine.DefaultDispatcherProvider
import codes.jlpt.start.core.domain.coroutine.DispatcherProvider
import codes.jlpt.start.core.network.createHttpClient
import codes.jlpt.start.core.storage.TokenStore
import codes.jlpt.start.core.storage.secure.SecureTokenStore
import org.koin.core.module.Module
import org.koin.dsl.module

fun appModules(config: AppConfig): List<Module> {
    return listOf(
        configModule(config),
        coreModule(),
        sessionModule(),
        navigationModule(),
        authFeatureModule(),
        userFeatureModule(),
        learningFeatureModule(),
        practiceFeatureModule(),
        contentFeatureModule(),
    )
}

private fun configModule(config: AppConfig) = module {
    single { config }
}

private fun coreModule() = module {
    single<DispatcherProvider> { DefaultDispatcherProvider() }
    single<TokenStore> { SecureTokenStore() }
    single<AnalyticsTracker> { NoOpAnalyticsTracker }
    single {
        createHttpClient(
            baseHost = get<AppConfig>().baseHost,
            tokenStore = get(),
            enableLogging = get<AppConfig>().isDebug,
        )
    }
}

private fun sessionModule() = module {
    single<SessionManager> {
        DefaultSessionManager(
            tokenStore = get(),
            authRepository = get(),
            analyticsTracker = get(),
        )
    }
}

private fun navigationModule() = module {
    single<AppNavigator> { InMemoryAppNavigator() }
}
