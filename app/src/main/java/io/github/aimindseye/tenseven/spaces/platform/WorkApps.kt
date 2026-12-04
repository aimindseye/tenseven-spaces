package io.github.aimindseye.tenseven.spaces.platform

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import io.github.aimindseye.tenseven.spaces.core.AppChoice
import io.github.aimindseye.tenseven.spaces.core.WorkSpace

/**
 * Inside the Work space: the phone's launchable apps, seen from here. An app the personal side has but this profile
 * does not is listed by Android as not installed here (MATCH_UNINSTALLED_PACKAGES); a system app the work profile
 * starts without is listed as disabled. Either can be added.
 */
class WorkApps(
    private val context: Context,
) {
    private val pm: PackageManager = context.packageManager

    /** Apps that can still go into Work, suggestions first, then by name. */
    fun addable(): List<AppChoice> {
        val flags = PackageManager.MATCH_UNINSTALLED_PACKAGES or PackageManager.MATCH_DISABLED_COMPONENTS
        val apps =
            launchable(flags)
                .filter { !isInWork(it.activityInfo.applicationInfo) }
                .map { AppChoice(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
        return WorkSpace.addable(apps, context.packageName, emptySet())
    }

    /** How many apps are in Work now, TenSeven Spaces itself left out. */
    fun inWorkCount(): Int =
        launchable(0)
            .map { it.activityInfo.packageName }
            .filter { it != context.packageName }
            .toSet()
            .size

    private fun launchable(flags: Int): List<ResolveInfo> =
        runCatching {
            pm.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
                PackageManager.ResolveInfoFlags.of(flags.toLong()),
            )
        }.getOrDefault(emptyList())

    private fun isInWork(app: ApplicationInfo): Boolean =
        (app.flags and ApplicationInfo.FLAG_INSTALLED) != 0 && app.enabled
}
