plugins {
    base
}

val sharedModules = listOf(
    ":shared:app",
    ":shared:app-shared:app-config",
    ":shared:app-shared:app-di",
    ":shared:app-shared:app-session",
    ":shared:app-shared:app-navigation",
    ":shared:core:core-model",
    ":shared:core:core-domain",
    ":shared:core:core-network",
    ":shared:core:core-storage",
    ":shared:core:core-design-token",
    ":shared:core:core-analytics",
    ":shared:core:core-testing",
    ":shared:features:feature-auth",
    ":shared:features:feature-user",
    ":shared:features:feature-learning",
    ":shared:features:feature-practice",
    ":shared:features:feature-content",
)

tasks.named("assemble") {
    dependsOn(sharedModules.map { "$it:assemble" })
}

tasks.register("test") {
    group = "verification"
    description = "Runs tests for all shared modules"
    dependsOn(sharedModules.map { "$it:allTests" })
}
