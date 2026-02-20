package codes.jlpt.start.core.storage.impl

import codes.jlpt.start.core.storage.TokenStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryTokenStore : TokenStore {
    private val mutex = Mutex()

    private var accessToken: String? = null
    private var refreshToken: String? = null
    private var accessExpiry: Long? = null
    private var refreshExpiry: Long? = null

    override suspend fun getAccessToken(): String? = mutex.withLock { accessToken }

    override suspend fun getRefreshToken(): String? = mutex.withLock { refreshToken }

    override suspend fun getAccessExpiryEpochSec(): Long? = mutex.withLock { accessExpiry }

    override suspend fun getRefreshExpiryEpochSec(): Long? = mutex.withLock { refreshExpiry }

    override suspend fun save(access: String, accessExp: Long, refresh: String, refreshExp: Long?) {
        mutex.withLock {
            accessToken = access
            refreshToken = refresh
            accessExpiry = accessExp
            refreshExpiry = refreshExp
        }
    }

    override suspend fun clear() {
        mutex.withLock {
            accessToken = null
            refreshToken = null
            accessExpiry = null
            refreshExpiry = null
        }
    }
}
