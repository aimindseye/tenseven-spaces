package io.github.aimindseye.tenseven.spaces.admin

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.util.Log
import io.github.aimindseye.tenseven.spaces.MainActivity
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.work.InWorkActivity
import io.github.aimindseye.tenseven.spaces.work.WorkOptionsActivity

/**
 * Finishes a new Work space from inside it: names it Work, lets the personal side's TenSeven Spaces reach this copy
 * for adding apps, its options and removing the space, turns on Play Store and Gmail, and turns the profile on.
 * No other policy is set: every option starts as Allowed. Safe to run twice (the setup broadcast and the policy
 * compliance screen both call it).
 */
object WorkProfileSetup {
    private const val TAG = "TenSevenSpaces"

    fun finish(context: Context) {
        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        if (dpm == null || !dpm.isProfileOwnerApp(context.packageName)) {
            Log.w(TAG, "Not the Work space's profile owner; nothing to finish")
            return
        }
        val admin = SpacesAdminReceiver.component(context)
        try {
            dpm.setProfileName(admin, t("work"))
            forwardOwnActions(dpm, admin)
            listOf(InWorkActivity::class.java, WorkOptionsActivity::class.java).forEach { screen ->
                setEnabled(context, screen, true)
            }
            // One TenSeven Spaces icon in the launcher: the personal side's. The Work copy is reached from it.
            setEnabled(context, MainActivity::class.java, false)
            WorkSpace.DEFAULT_WORK_APPS.forEach { turnOn(dpm, admin, it) }
            dpm.setProfileEnabled(admin)
        } catch (e: SecurityException) {
            Log.w(TAG, "Android refused part of the Work space setup", e)
        }
    }

    private fun setEnabled(
        context: Context,
        screen: Class<*>,
        enabled: Boolean,
    ) {
        val state =
            if (enabled) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
        val component = ComponentName(context, screen)
        context.packageManager.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
    }

    private fun forwardOwnActions(
        dpm: DevicePolicyManager,
        admin: ComponentName,
    ) {
        listOf(WorkSpace.ACTION_ADD_APP, WorkSpace.ACTION_REMOVE, WorkSpace.ACTION_OPTIONS).forEach { action ->
            val filter = IntentFilter(action).apply { addCategory(Intent.CATEGORY_DEFAULT) }
            dpm.addCrossProfileIntentFilter(admin, filter, DevicePolicyManager.FLAG_PARENT_CAN_ACCESS_MANAGED)
        }
    }

    /**
     * Turns [pkg] on inside the Work space: a system app is enabled, any other app the personal side has is
     * installed here too with its own data. False if neither worked (the phone does not have it).
     */
    fun turnOn(
        dpm: DevicePolicyManager,
        admin: ComponentName,
        pkg: String,
    ): Boolean {
        val enabled =
            try {
                dpm.enableSystemApp(admin, pkg)
                true
            } catch (_: IllegalArgumentException) {
                false
            } catch (e: SecurityException) {
                Log.w(TAG, "Could not turn on $pkg in the Work space", e)
                false
            }
        return enabled || install(dpm, admin, pkg)
    }

    private fun install(
        dpm: DevicePolicyManager,
        admin: ComponentName,
        pkg: String,
    ): Boolean =
        try {
            dpm.installExistingPackage(admin, pkg)
        } catch (e: SecurityException) {
            Log.w(TAG, "Could not install $pkg in the Work space", e)
            false
        }
}
