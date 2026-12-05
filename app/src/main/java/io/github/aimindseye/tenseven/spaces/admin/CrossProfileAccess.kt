package io.github.aimindseye.tenseven.spaces.admin

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import io.github.aimindseye.tenseven.spaces.core.ConnectedApps

/**
 * The Work option that lets TenSeven Calendar, Tasks and Notes connect to their own Work copies, set by TenSeven
 * Spaces as the profile owner. It starts allowed (the owner's choice) and is switched on the options screen inside
 * Work. Each app must still ask for the connection, and the user approves it once in Android Settings.
 */
class CrossProfileAccess(
    private val dpm: DevicePolicyManager,
    private val admin: ComponentName,
) {
    fun connectedBlocked(): Boolean =
        ConnectedApps.leavesOut(dpm.getCrossProfilePackages(admin), ConnectedApps.PACKAGES)

    fun setConnectedBlocked(block: Boolean) {
        val now = dpm.getCrossProfilePackages(admin)
        dpm.setCrossProfilePackages(admin, ConnectedApps.changeList(now, ConnectedApps.PACKAGES, block))
    }
}
