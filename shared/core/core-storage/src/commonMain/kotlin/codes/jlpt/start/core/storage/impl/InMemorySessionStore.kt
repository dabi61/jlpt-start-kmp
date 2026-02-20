package codes.jlpt.start.core.storage.impl

import codes.jlpt.start.core.storage.SessionSnapshot
import codes.jlpt.start.core.storage.SessionStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemorySessionStore : SessionStore {
    private val mutex = Mutex()
    private var snapshot: SessionSnapshot? = null

    override suspend fun get(): SessionSnapshot? = mutex.withLock { snapshot }

    override suspend fun save(snapshot: SessionSnapshot) {
        mutex.withLock {
            this.snapshot = snapshot
        }
    }

    override suspend fun clear() {
        mutex.withLock {
            snapshot = null
        }
    }
}
