package io.github.aimindseye.tenseven.spaces.platform

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import io.github.aimindseye.tenseven.spaces.core.AppChoice
import io.github.aimindseye.tenseven.spaces.core.WorkSpace

/**
 * Inside the Work space: the phone's launchable apps, seen from here. An app the personal side has but this profile
 * does not is listed by Android as not installed here (MATCH_UNINSTALLED_PACKAGES); a system app the work profile
 * starts without is listed as disabled; one TenSeven Spaces hid is listed as hidden. Any of them can be added.
 */
class WorkApps(
    private val context: Context,
) {
    private val pm: PackageManager = context.packageManager

    /**
     * Apps that can still go into Work, suggestions first, then by name: every launchable app on the phone, hidden,
     * disabled or not installed here included, less the ones Work shows now.
     */
    fun addable(): List<AppChoice> {
        val flags = PackageManager.MATCH_UNINSTALLED_PACKAGES or PackageManager.MATCH_DISABLED_COMPONENTS
        val apps =
            launchable(flags).map { AppChoice(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
        return WorkSpace.addable(apps, context.packageName, inWorkPackages())
    }

    /** The packages Work shows in the launcher now: installed here, enabled and not hidden. */
    fun inWorkPackages(): Set<String> = launchable(0).map { it.activityInfo.packageName }.toSet()

    /** How many apps are in Work now, TenSeven Spaces itself left out. */
    fun inWorkCount(): Int = (inWorkPackages() - context.packageName).size

    private fun launchable(flags: Int): List<ResolveInfo> =
        runCatching {
            pm.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
                PackageManager.ResolveInfoFlags.of(flags.toLong()),
            )
        }.getOrDefault(emptyList())
}
