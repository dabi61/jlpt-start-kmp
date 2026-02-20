package codes.jlpt.start.core.analytics

data class AnalyticsEvent(
    val name: String,
    val params: Map<String, String> = emptyMap(),
)

object AnalyticsPayloadKeys {
    const val TimestampEpochMs = "timestamp_epoch_ms"
    const val Platform = "platform"
    const val AppVersion = "app_version"
    const val NetworkType = "network_type"
    const val Endpoint = "endpoint"
    const val ErrorCode = "error_code"
}
