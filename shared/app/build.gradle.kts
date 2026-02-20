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

    targets.withType<org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "SharedApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.shared.appShared.appConfig)
            implementation(projects.shared.appShared.appDi)
            implementation(projects.shared.appShared.appNavigation)
            implementation(projects.shared.appShared.appSession)
            implementation(projects.shared.core.coreDomain)
            implementation(projects.shared.core.coreDesignToken)
            implementation(projects.shared.features.featureAuth)
            implementation(projects.shared.features.featureLearning)
            implementation(projects.shared.features.featurePractice)
            implementation(projects.shared.features.featureContent)
            implementation(projects.shared.features.featureUser)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.koin.core)
        }
    }
}

android {
    namespace = "codes.jlpt.start.shared.app"
    compileSdk = 34

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
