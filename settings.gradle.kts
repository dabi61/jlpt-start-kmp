rootProject.name = "startjlpt_kmp"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        mavenCentral()
    }
}

include(":androidApp")
include(":shared:app")
include(":shared:core:core-model")
include(":shared:core:core-domain")
include(":shared:core:core-network")
include(":shared:core:core-storage")
include(":shared:core:core-analytics")
include(":shared:core:core-testing")
include(":shared:core:core-design-token")
include(":shared:features:feature-auth")
include(":shared:features:feature-user")
include(":shared:features:feature-learning")
include(":shared:features:feature-practice")
include(":shared:features:feature-content")
include(":shared:app-shared:app-config")
include(":shared:app-shared:app-di")
include(":shared:app-shared:app-session")
include(":shared:app-shared:app-navigation")
