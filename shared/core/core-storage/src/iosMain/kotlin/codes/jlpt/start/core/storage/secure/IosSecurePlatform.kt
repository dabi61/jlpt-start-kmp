package codes.jlpt.start.core.storage.secure

import com.liftric.kvault.KVault

internal actual fun createPlatformVault(name: String): KVault {
    return KVault(serviceName = name)
}
