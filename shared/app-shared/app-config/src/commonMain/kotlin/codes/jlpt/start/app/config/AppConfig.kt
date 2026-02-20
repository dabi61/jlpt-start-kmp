package codes.jlpt.start.app.config

data class AppConfig(
    val baseHost: String,
    val isDebug: Boolean,
    val connectTimeoutMs: Long = 15_000,
    val requestTimeoutMs: Long = 30_000,
) {
    companion object {
        fun production(isDebug: Boolean = false): AppConfig {
            return AppConfig(
                baseHost = "https://jlpt.codes",
                isDebug = isDebug,
            )
        }

        fun local(isDebug: Boolean = true): AppConfig {
            return AppConfig(
                baseHost = "http://localhost:8000",
                isDebug = isDebug,
            )
        }
    }
}
