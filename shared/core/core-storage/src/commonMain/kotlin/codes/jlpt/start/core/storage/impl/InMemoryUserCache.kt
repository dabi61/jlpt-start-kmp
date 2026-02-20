package codes.jlpt.start.core.storage.impl

import codes.jlpt.start.core.storage.UserCache
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private data class CacheEntry(
    val value: String,
    val cachedAtEpochMs: Long,
)

class InMemoryUserCache : UserCache {
    private val mutex = Mutex()
    private val values = mutableMapOf<String, CacheEntry>()

    override suspend fun save(key: String, value: String, cachedAtEpochMs: Long) {
        mutex.withLock {
            values[key] = CacheEntry(value = value, cachedAtEpochMs = cachedAtEpochMs)
        }
    }

    override suspend fun get(key: String, maxAgeMs: Long, nowEpochMs: Long): String? {
        return mutex.withLock {
            val entry = values[key] ?: return@withLock null
            if ((nowEpochMs - entry.cachedAtEpochMs) <= maxAgeMs) entry.value else null
        }
    }

    override suspend fun clear() {
        mutex.withLock {
            values.clear()
        }
    }
}
