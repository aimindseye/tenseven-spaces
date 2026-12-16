package io.github.aimindseye.tenseven.spaces.admin

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.util.Log
import io.github.aimindseye.tenseven.spaces.MainActivity
import io.github.aimindseye.tenseven.spaces.core.PersonalAnswer
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.personal.PersonalAppsActivity
import io.github.aimindseye.tenseven.spaces.platform.SpacesStore
import io.github.aimindseye.tenseven.spaces.platform.WorkApps

/**
 * Finishes the Work space from inside it: names it Work, the first time turns on Play Store and Gmail and hides the
 * other apps Android put there, and turns the profile on. Nothing is forwarded across profiles: the personal side
 * opens this copy like the launcher does, and every change is made on its screens. The first time it also lets the
 * apps in Work connect to their personal copies (the owner's choice; an option inside Work). No
 * other policy is set: every option starts as Allowed. Safe to run any number of times: Android's setup, the first
 * opening and every app update call it.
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
            // Earlier versions forwarded requests from the personal side and hid this copy's icon; undo both, then
            // set the one request this copy sends across.
            dpm.clearCrossProfileIntentFilters(admin)
            askPersonalForApps(dpm, admin)
            // Android sends the request across only when nothing in Work answers it, so this copy must not.
            setEnabled(context, PersonalAppsActivity::class.java, false)
            val probe = Intent(PersonalAnswer.ACTION_LIST_APPS)
            val dial = Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:123"))
            val dialFound = context.packageManager.queryIntentActivities(dial, 0)
            Log.i(TAG, "Dial resolves to " + dialFound.map { it.activityInfo?.name })
            for (flags in listOf(0, PackageManager.MATCH_DEFAULT_ONLY, PackageManager.MATCH_DISABLED_COMPONENTS)) {
                val found = context.packageManager.queryIntentActivities(probe, flags)
                Log.i(TAG, "Personal apps request ($flags) resolves to " + found.map { it.activityInfo?.name })
            }
            setEnabled(context, MainActivity::class.java, true)
            val store = SpacesStore(context)
            if (!store.defaultAppsOn) {
                WorkSpace.DEFAULT_WORK_APPS.forEach { turnOn(dpm, admin, it) }
                store.defaultAppsOn = true
            }
            val crossProfile = CrossProfileAccess(dpm, admin) { WorkApps(context).inWorkPackages() }
            if (store.crossProfileOn) {
                crossProfile.refresh()
            } else {
                crossProfile.setConnectedBlocked(false)
                store.crossProfileOn = true
            }
            if (!store.extrasHidden) {
                hideExtras(context, dpm, admin)
                store.extrasHidden = true
            }
            dpm.setProfileEnabled(admin)
        } catch (e: SecurityException) {
            Log.w(TAG, "Android refused part of the Work space setup", e)
        }
    }

    /**
     * Hides the apps Android puts in a new work profile on its own (Contacts, Files and the like, which vary by
     * phone), keeping Play Store, Gmail and TenSeven Spaces. Hidden, not removed: Add work apps brings one back.
     */
    private fun hideExtras(
        context: Context,
        dpm: DevicePolicyManager,
        admin: ComponentName,
    ) {
        WorkSpace.extrasToHide(WorkApps(context).inWorkPackages(), context.packageName).forEach { pkg ->
            if (!dpm.setApplicationHidden(admin, pkg, true)) Log.w(TAG, "Could not hide $pkg in the Work space")
        }
    }

    /**
     * Lets this copy ask the personal side for its apps (Add work apps): the one request Work may send across,
     * answered only to TenSeven Spaces itself (PersonalAppsActivity).
     */
    private fun askPersonalForApps(
        dpm: DevicePolicyManager,
        admin: ComponentName,
    ) {
        val filter = IntentFilter(PersonalAnswer.ACTION_LIST_APPS).apply { addCategory(Intent.CATEGORY_DEFAULT) }
        dpm.addCrossProfileIntentFilter(admin, filter, DevicePolicyManager.FLAG_PARENT_CAN_ACCESS_MANAGED)
        Log.i(TAG, "Work copy now asks the personal side for its apps")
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
     * Turns [pkg] on inside the Work space: a hidden app is shown again, a system app is enabled, any other app the
     * personal side has is installed here too with its own data. False if none worked (the phone does not have it).
     */
    fun turnOn(
        dpm: DevicePolicyManager,
        admin: ComponentName,
        pkg: String,
    ): Boolean {
        val shown = dpm.isApplicationHidden(admin, pkg) && dpm.setApplicationHidden(admin, pkg, false)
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
        return enabled || install(dpm, admin, pkg) || shown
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
