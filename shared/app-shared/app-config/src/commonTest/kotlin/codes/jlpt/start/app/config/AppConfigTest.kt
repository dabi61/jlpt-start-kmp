package codes.jlpt.start.app.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppConfigTest {
    @Test
    fun production_usesProductionHost() {
        val config = AppConfig.production(isDebug = false)

        assertEquals("https://jlpt.codes", config.baseHost)
        assertFalse(config.isDebug)
        assertEquals(15_000, config.connectTimeoutMs)
        assertEquals(30_000, config.requestTimeoutMs)
    }

    @Test
    fun local_usesLocalHostAndDebugEnabled() {
        val config = AppConfig.local(isDebug = true)

        assertEquals("http://localhost:8000", config.baseHost)
        assertTrue(config.isDebug)
    }
}
