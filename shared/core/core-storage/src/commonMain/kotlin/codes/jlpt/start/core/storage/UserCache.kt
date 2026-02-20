package codes.jlpt.start.core.storage

interface UserCache {
    suspend fun save(key: String, value: String, cachedAtEpochMs: Long)
    suspend fun get(key: String, maxAgeMs: Long, nowEpochMs: Long): String?
    suspend fun clear()
}
