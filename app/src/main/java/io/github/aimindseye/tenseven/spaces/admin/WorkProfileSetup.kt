package io.github.aimindseye.tenseven.spaces.admin

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import io.github.aimindseye.tenseven.spaces.MainActivity
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.platform.SpacesStore

/**
 * Finishes the Work space from inside it: names it Work, turns on Play Store and Gmail the first time, and turns the
 * profile on. Nothing is forwarded across profiles: the personal side opens this copy like the launcher does, and
 * every change is made on its screens. No other policy is set: every option starts as Allowed. Safe to run any
 * number of times: Android's setup, the first opening and every app update call it.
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
            // Earlier versions forwarded requests from the personal side and hid this copy's icon; undo both.
            dpm.clearCrossProfileIntentFilters(admin)
            setEnabled(context, MainActivity::class.java, true)
            val store = SpacesStore(context)
            if (!store.defaultAppsOn) {
                WorkSpace.DEFAULT_WORK_APPS.forEach { turnOn(dpm, admin, it) }
                store.defaultAppsOn = true
            }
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
