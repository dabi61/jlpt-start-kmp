package codes.jlpt.start.core.storage.secure

import codes.jlpt.start.core.storage.TokenStore
import com.liftric.kvault.KVault

private const val VAULT_NAME = "jlpt-start-secure-vault"
private const val KEY_ACCESS = "token.access"
private const val KEY_REFRESH = "token.refresh"
private const val KEY_ACCESS_EXP = "token.access.exp"
private const val KEY_REFRESH_EXP = "token.refresh.exp"

internal expect fun createPlatformVault(name: String): KVault

class SecureTokenStore : TokenStore {
    private val vault: KVault = createPlatformVault(VAULT_NAME)

    override suspend fun getAccessToken(): String? = vault.string(KEY_ACCESS)

    override suspend fun getRefreshToken(): String? = vault.string(KEY_REFRESH)

    override suspend fun getAccessExpiryEpochSec(): Long? = vault.long(KEY_ACCESS_EXP)

    override suspend fun getRefreshExpiryEpochSec(): Long? = vault.long(KEY_REFRESH_EXP)

    override suspend fun save(access: String, accessExp: Long, refresh: String, refreshExp: Long?) {
        vault.set(KEY_ACCESS, access)
        vault.set(KEY_REFRESH, refresh)
        vault.set(KEY_ACCESS_EXP, accessExp)

        if (refreshExp != null) {
            vault.set(KEY_REFRESH_EXP, refreshExp)
        } else {
            vault.deleteObject(KEY_REFRESH_EXP)
        }
    }

    override suspend fun clear() {
        vault.deleteObject(KEY_ACCESS)
        vault.deleteObject(KEY_REFRESH)
        vault.deleteObject(KEY_ACCESS_EXP)
        vault.deleteObject(KEY_REFRESH_EXP)
    }
}
