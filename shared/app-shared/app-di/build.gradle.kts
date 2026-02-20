plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
}

kotlin {
    jvmToolchain(17)
    androidTarget()
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.appShared.appConfig)
            implementation(projects.shared.appShared.appNavigation)
            implementation(projects.shared.appShared.appSession)
            implementation(projects.shared.core.coreAnalytics)
            implementation(projects.shared.core.coreDomain)
            implementation(projects.shared.core.coreNetwork)
            implementation(projects.shared.core.coreStorage)
            implementation(projects.shared.core.coreDesignToken)
            implementation(projects.shared.features.featureAuth)
            implementation(projects.shared.features.featureLearning)
            implementation(projects.shared.features.featurePractice)
            implementation(projects.shared.features.featureContent)
            implementation(projects.shared.features.featureUser)
            implementation(libs.ktor.client.core)
            implementation(libs.koin.core)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.koin.test)
        }
    }
}

android {
    namespace = "codes.jlpt.start.app.di"
    compileSdk = 34

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
