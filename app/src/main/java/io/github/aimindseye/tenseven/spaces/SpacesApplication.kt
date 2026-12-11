package io.github.aimindseye.tenseven.spaces

import android.app.Application
import android.app.admin.DevicePolicyManager
import io.github.aimindseye.tenseven.spaces.core.SpacesText
import io.github.aimindseye.tenseven.spaces.platform.CrashLog

/**
 * Binds the app's text to the string resources once per process, so the phone's language is used, and keeps the
 * last crash so the user can copy it from the home screen.
 */
class SpacesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SpacesText.t.bindTo(this)
        val version = runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull() ?: "?"
        CrashLog(this).install(
            inWork = { getSystemService(DevicePolicyManager::class.java).isProfileOwnerApp(packageName) },
            version = version,
        )
    }
}
