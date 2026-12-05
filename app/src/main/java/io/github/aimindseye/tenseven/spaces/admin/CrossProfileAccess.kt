package io.github.aimindseye.tenseven.spaces.admin

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import io.github.aimindseye.tenseven.spaces.core.ConnectedApps

/**
 * The Work option that lets apps in Work connect to their own copies on the personal side, set by TenSeven Spaces
 * as the profile owner. It starts allowed (the owner's choice) and is switched on the options screen inside Work.
 * Each app must still ask for the connection, and the user approves each one in Android Settings.
 */
class CrossProfileAccess(
    private val dpm: DevicePolicyManager,
    private val admin: ComponentName,
    private val inWork: () -> Set<String>,
) {
    fun connectedBlocked(): Boolean = ConnectedApps.isBlocked(dpm.getCrossProfilePackages(admin))

    fun setConnectedBlocked(block: Boolean) {
        dpm.setCrossProfilePackages(admin, if (block) emptySet() else ConnectedApps.allowedList(inWork()))
    }

    /** While allowed, adds the apps put in Work since the list was last set. */
    fun refresh() {
        if (!connectedBlocked()) setConnectedBlocked(false)
    }
}
