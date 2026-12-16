package io.github.aimindseye.tenseven.spaces.platform

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import io.github.aimindseye.tenseven.spaces.core.AppChoice

/** On the personal side: its launchable apps, each with whether it came from the Play Store, and its files. */
class PersonalApps(
    private val context: Context,
) {
    fun launchable(): List<AppChoice> {
        val launcher = context.getSystemService(LauncherApps::class.java)
        return launcher
            .getActivityList(null, Process.myUserHandle())
            .filter { it.componentName.packageName != context.packageName }
            .distinctBy { it.componentName.packageName }
            .map { info ->
                val pkg = info.componentName.packageName
                val app = info.applicationInfo
                val files = listOfNotNull(app.sourceDir) + app.splitSourceDirs.orEmpty()
                AppChoice(pkg, info.label.toString(), fromPlay = installedByPlay(pkg), apks = files)
            }
    }

    private fun installedByPlay(pkg: String): Boolean =
        runCatching { context.packageManager.getInstallSourceInfo(pkg).installingPackageName == PLAY_STORE }
            .getOrDefault(false)

    private companion object {
        const val PLAY_STORE = "com.android.vending"
    }
}
