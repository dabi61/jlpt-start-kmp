package codes.jlpt.start.core.storage.secure

import android.content.Context
import com.liftric.kvault.KVault

private object AndroidSecureStorageContextHolder {
    var appContext: Context? = null
}

fun initializeAndroidSecureStorage(context: Context) {
    AndroidSecureStorageContextHolder.appContext = context.applicationContext
}

internal actual fun createPlatformVault(name: String): KVault {
    val context = AndroidSecureStorageContextHolder.appContext
        ?: error("Android secure storage is not initialized. Call initializeAndroidSecureStorage(context) first.")

    return KVault(context = context, fileName = name)
}
