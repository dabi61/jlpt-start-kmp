package codes.jlpt.start.core.storage

interface SettingsStore {
    suspend fun getString(key: String): String?
    suspend fun putString(key: String, value: String)

    suspend fun getLong(key: String): Long?
    suspend fun putLong(key: String, value: Long)

    suspend fun getBoolean(key: String): Boolean?
    suspend fun putBoolean(key: String, value: Boolean)

    suspend fun remove(key: String)
    suspend fun clear()
}
