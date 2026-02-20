package codes.jlpt.start.core.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UrlFactoryTest {
    @Test
    fun ensureTrailingSlash_appendsSlashWhenMissing() {
        assertEquals("/api/auth/login/", UrlFactory.ensureTrailingSlash("/api/auth/login"))
    }

    @Test
    fun ensureTrailingSlash_keepsSlashWhenAlreadyPresent() {
        assertEquals("/api/auth/login/", UrlFactory.ensureTrailingSlash("/api/auth/login/"))
    }

    @Test
    fun addQuery_ignoresNullValues_andEncodes() {
        val path = UrlFactory.addQuery(
            path = "/api/users/stats/",
            query = mapOf(
                "page" to "1",
                "search" to "N5 JLPT",
                "ignored" to null,
            ),
        )

        assertTrue(path.startsWith("/api/users/stats/?"))
        assertTrue(path.contains("page=1"))
        assertTrue(path.contains("search="))
        assertFalse(path.contains("ignored="))
        assertFalse(path.contains("N5 JLPT"))
    }
}
