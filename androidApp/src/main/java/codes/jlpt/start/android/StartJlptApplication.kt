package codes.jlpt.start.android

import android.app.Application
import codes.jlpt.start.android.analytics.AppAnalytics
import codes.jlpt.start.app.SharedApp
import codes.jlpt.start.app.config.AppConfig
import codes.jlpt.start.core.storage.secure.initializeAndroidSecureStorage

class StartJlptApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initializeAndroidSecureStorage(this)
        AppAnalytics.initialize(this)

        SharedApp.start(
            config = AppConfig.production(isDebug = BuildConfig.DEBUG),
        )
    }
}
