package codes.jlpt.start.core.storage

interface SecureStore {
    suspend fun getString(key: String): String?
    suspend fun getLong(key: String): Long?
    suspend fun putString(key: String, value: String)
    suspend fun putLong(key: String, value: Long)
    suspend fun remove(key: String)
    suspend fun clear()
}
