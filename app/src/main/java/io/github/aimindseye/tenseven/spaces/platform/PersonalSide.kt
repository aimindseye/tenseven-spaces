package io.github.aimindseye.tenseven.spaces.platform

import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.CrossProfileApps
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import io.github.aimindseye.tenseven.spaces.MainActivity
import io.github.aimindseye.tenseven.spaces.admin.SpacesAdminReceiver
import io.github.aimindseye.tenseven.spaces.core.AppChoice
import io.github.aimindseye.tenseven.spaces.core.Appearance
import io.github.aimindseye.tenseven.spaces.core.SpaceState
import io.github.aimindseye.tenseven.spaces.core.WorkSpace

/** What the personal side asks Android about the Work space, and how it reaches the copy inside it. */
class PersonalSide(
    private val context: Context,
) {
    /** The Work space: the only other profile of this phone where TenSeven Spaces is installed. */
    fun workSpace(): UserHandle? =
        runCatching {
            context.getSystemService(CrossProfileApps::class.java).targetUserProfiles.firstOrNull()
        }.getOrNull()

    fun state(): SpaceState {
        val work = workSpace()
        val paused =
            work != null &&
                runCatching { context.getSystemService(UserManager::class.java).isQuietModeEnabled(work) }
                    .getOrDefault(true)
        val allowed =
            runCatching {
                context
                    .getSystemService(DevicePolicyManager::class.java)
                    .isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)
            }.getOrDefault(false)
        return WorkSpace.state(hasWorkSpace = work != null, paused = paused, allowed = allowed)
    }

    /** Personal apps that can still go into Work, suggestions first. Empty unless the Work space is on. */
    fun addableApps(): List<AppChoice> {
        val work = workSpace() ?: return emptyList()
        val inWork = launchable(work).map { it.componentName.packageName }.toSet()
        val own =
            launchable(
                Process.myUserHandle(),
            ).map { AppChoice(it.componentName.packageName, it.label.toString()) }
        return WorkSpace.addable(own, context.packageName, inWork)
    }

    private fun launchable(user: UserHandle): List<LauncherActivityInfo> =
        runCatching {
            context.getSystemService(LauncherApps::class.java).getActivityList(null, user)
        }.getOrDefault(emptyList())

    /** Android's own managed-profile setup, with TenSeven Spaces as the new profile's owner. */
    fun makeIntent(): Intent =
        Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).putExtra(
            DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
            SpacesAdminReceiver.component(context),
        )

    fun addIntent(app: AppChoice): Intent =
        Intent(WorkSpace.ACTION_ADD_APP)
            .putExtra(WorkSpace.EXTRA_PACKAGE, app.packageName)
            .putExtra(WorkSpace.EXTRA_LABEL, app.label)

    fun removeIntent(): Intent = Intent(WorkSpace.ACTION_REMOVE)

    fun optionsIntent(): Intent = Intent(WorkSpace.ACTION_OPTIONS)

    /** True when Android forwards [WorkSpace.ACTION_ADD_APP] into the Work space, so the Work copy finished setup. */
    fun forwardingReady(): Boolean =
        runCatching {
            context.packageManager
                .queryIntentActivities(Intent(WorkSpace.ACTION_ADD_APP), PackageManager.MATCH_DEFAULT_ONLY)
                .isNotEmpty()
        }.getOrDefault(false)

    /**
     * Opens TenSeven Spaces inside the Work space, which finishes its setup there (the forwarding included) if
     * Android's setup did not let it. False when Android refused or there is no Work space.
     */
    fun finishInWork(): Boolean {
        val work = workSpace() ?: return false
        return runCatching {
            context
                .getSystemService(CrossProfileApps::class.java)
                .startMainActivity(ComponentName(context, MainActivity::class.java), work)
        }.isSuccess
    }

    /**
     * Into the Work space through the forwarding it set up. The intent has no package, so Android picks its
     * forwarder; [appearance] goes along so the screen there looks the same. False if nothing answered.
     */
    fun forward(
        intent: Intent,
        appearance: Appearance,
    ): Boolean =
        try {
            context.startActivity(intent.putExtra(WorkSpace.EXTRA_APPEARANCE, appearance.name))
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
}
