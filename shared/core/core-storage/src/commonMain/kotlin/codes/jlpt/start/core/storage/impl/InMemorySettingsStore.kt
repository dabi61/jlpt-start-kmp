package codes.jlpt.start.core.storage.impl

import codes.jlpt.start.core.storage.SettingsStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemorySettingsStore : SettingsStore {
    private val mutex = Mutex()
    private val values = mutableMapOf<String, Any>()

    override suspend fun getString(key: String): String? = mutex.withLock { values[key] as? String }

    override suspend fun putString(key: String, value: String) {
        mutex.withLock {
            values[key] = value
        }
    }

    override suspend fun getLong(key: String): Long? = mutex.withLock { values[key] as? Long }

    override suspend fun putLong(key: String, value: Long) {
        mutex.withLock {
            values[key] = value
        }
    }

    override suspend fun getBoolean(key: String): Boolean? = mutex.withLock { values[key] as? Boolean }

    override suspend fun putBoolean(key: String, value: Boolean) {
        mutex.withLock {
            values[key] = value
        }
    }

    override suspend fun remove(key: String) {
        mutex.withLock {
            values.remove(key)
        }
    }

    override suspend fun clear() {
        mutex.withLock {
            values.clear()
        }
    }
}
