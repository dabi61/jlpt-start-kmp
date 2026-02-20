package codes.jlpt.start.android.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

object AppAnalytics {
    private var analytics: FirebaseAnalytics? = null

    fun initialize(context: Context) {
        analytics = runCatching { FirebaseAnalytics.getInstance(context) }.getOrNull()
    }

    fun trackEvent(name: String, params: Map<String, String> = emptyMap()) {
        val tracker = analytics ?: return
        val bundle = Bundle().apply {
            params.forEach { (key, value) ->
                putString(key, value)
            }
        }
        tracker.logEvent(name, bundle)
    }
}
