package codes.jlpt.start.core.storage

data class SessionSnapshot(
    val userId: Long? = null,
    val email: String? = null,
    val loggedInAtEpochSec: Long? = null,
)

interface SessionStore {
    suspend fun get(): SessionSnapshot?
    suspend fun save(snapshot: SessionSnapshot)
    suspend fun clear()
}
