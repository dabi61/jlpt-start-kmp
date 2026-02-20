package codes.jlpt.start.core.storage

interface TokenStore {
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun getAccessExpiryEpochSec(): Long?
    suspend fun getRefreshExpiryEpochSec(): Long?
    suspend fun save(access: String, accessExp: Long, refresh: String, refreshExp: Long?)
    suspend fun clear()
}
