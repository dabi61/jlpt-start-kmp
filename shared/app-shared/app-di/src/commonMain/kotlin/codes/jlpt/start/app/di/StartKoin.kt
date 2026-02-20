package codes.jlpt.start.app.di

import codes.jlpt.start.app.config.AppConfig
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.Module

private var currentKoinApplication: KoinApplication? = null

fun startKoinForShared(
    config: AppConfig,
    extraModules: List<Module> = emptyList(),
): KoinApplication {
    currentKoinApplication?.close()
    currentKoinApplication = null
    // Koin keeps a global context internally; explicitly stop it before restarting.
    runCatching { stopKoin() }

    val app = startKoin {
        modules(appModules(config) + extraModules)
    }
    currentKoinApplication = app
    return app
}

fun stopKoinForShared() {
    currentKoinApplication?.close()
    currentKoinApplication = null
    runCatching { stopKoin() }
}

fun getKoinApplication(): KoinApplication {
    return currentKoinApplication
        ?: error("Koin is not started. Call SharedApp.start() before resolving dependencies.")
}
