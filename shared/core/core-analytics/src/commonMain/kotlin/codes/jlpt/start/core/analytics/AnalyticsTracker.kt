package codes.jlpt.start.core.analytics

fun interface AnalyticsTracker {
    fun track(event: AnalyticsEvent)
}
