package io.github.aimindseye.tenseven.spaces.platform

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.CrossProfileApps
import android.os.UserHandle
import android.os.UserManager
import android.util.Log
import io.github.aimindseye.tenseven.spaces.MainActivity
import io.github.aimindseye.tenseven.spaces.admin.SpacesAdminReceiver
import io.github.aimindseye.tenseven.spaces.core.SpaceState
import io.github.aimindseye.tenseven.spaces.core.WorkSpace

/** What the personal side asks Android about the Work space, and how it opens the copy inside it. */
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

    /** Android's own managed-profile setup, with TenSeven Spaces as the new profile's owner. */
    fun makeIntent(): Intent =
        Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).putExtra(
            DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
            SpacesAdminReceiver.component(context),
        )

    /**
     * Opens TenSeven Spaces inside the Work space, the same as its briefcase icon in the launcher. Adding apps and
     * the Work space's options are there, so nothing is sent across from this side. False when there is no Work
     * space or Android refused.
     */
    fun openWork(): Boolean {
        val work = workSpace() ?: return false
        return runCatching {
            context
                .getSystemService(CrossProfileApps::class.java)
                .startMainActivity(ComponentName(context, MainActivity::class.java), work)
        }.onFailure { Log.w(TAG, "Could not open the Work space", it) }
            .isSuccess
    }

    private companion object {
        const val TAG = "TenSevenSpaces"
    }
}
