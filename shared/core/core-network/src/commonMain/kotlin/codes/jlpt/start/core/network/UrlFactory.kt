package codes.jlpt.start.core.network

import io.ktor.http.encodeURLParameter

object UrlFactory {
    fun ensureTrailingSlash(path: String): String {
        if (path.isBlank()) return "/"
        return if (path.endsWith('/')) path else "$path/"
    }

    fun buildPath(path: String): String = ensureTrailingSlash(path)

    fun addQuery(path: String, query: Map<String, String?>): String {
        if (query.isEmpty()) return path

        val filtered = query
            .filterValues { it != null }
            .map { (key, value) ->
                "${key.encodeURLParameter()}=${value.orEmpty().encodeURLParameter()}"
            }

        if (filtered.isEmpty()) return path
        return "$path?${filtered.joinToString("&")}"
    }
}
