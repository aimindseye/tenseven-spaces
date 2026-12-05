package io.github.aimindseye.tenseven.spaces.platform

import android.content.Context
import io.github.aimindseye.tenseven.spaces.core.Appearance

/** The app's own settings, in its private preferences. Never backed up (allowBackup=false). */
class SpacesStore(
    context: Context,
) {
    private val preferences = context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    var appearance: Appearance
        get() = Appearance.byName(preferences.getString(KEY_APPEARANCE, null))
        set(value) = preferences.edit().putString(KEY_APPEARANCE, value.name).apply()

    /** True once the user finished the first-run setup; the home screen opens from then on. */
    var setupDone: Boolean
        get() = preferences.getBoolean(KEY_SETUP_DONE, false)
        set(value) = preferences.edit().putBoolean(KEY_SETUP_DONE, value).apply()

    /** Inside the Work space: true once Play Store and Gmail were turned on, so a removed one stays removed. */
    var defaultAppsOn: Boolean
        get() = preferences.getBoolean(KEY_DEFAULT_APPS_ON, false)
        set(value) = preferences.edit().putBoolean(KEY_DEFAULT_APPS_ON, value).apply()

    /** Inside the Work space: true once the apps Android added on its own were hidden, so it happens only once. */
    var extrasHidden: Boolean
        get() = preferences.getBoolean(KEY_EXTRAS_HIDDEN, false)
        set(value) = preferences.edit().putBoolean(KEY_EXTRAS_HIDDEN, value).apply()

    /** Inside the Work space: true once the apps in Work were first allowed to connect to their personal copies. */
    var crossProfileOn: Boolean
        get() = preferences.getBoolean(KEY_CROSS_PROFILE_ON, false)
        set(value) = preferences.edit().putBoolean(KEY_CROSS_PROFILE_ON, value).apply()

    private companion object {
        const val NAME = "spaces"
        const val KEY_APPEARANCE = "appearance"
        const val KEY_SETUP_DONE = "setup_done"
        const val KEY_DEFAULT_APPS_ON = "default_apps_on"
        const val KEY_EXTRAS_HIDDEN = "extras_hidden"
        const val KEY_CROSS_PROFILE_ON = "cross_profile_on"
    }
}
