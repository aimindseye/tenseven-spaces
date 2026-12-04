package io.github.aimindseye.tenseven.spaces.work

import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.os.UserManager
import android.util.Log
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.aimindseye.tenseven.spaces.admin.SpacesAdminReceiver
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkOption
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.ui.OptionsScreen
import io.github.aimindseye.tenseven.spaces.ui.Status
import io.github.aimindseye.tenseven.spaces.ui.design.KeyRoot
import io.github.aimindseye.tenseven.spaces.ui.design.SpacesTheme
import io.github.aimindseye.tenseven.spaces.ui.design.isEnter

/**
 * Inside the Work space: its options. Copying out of Work, sharing into Work and screenshots of work apps each start
 * as Allowed; Enter on one switches it between Allowed and Blocked. L opens Android's own screen for a Work lock,
 * separate from the phone's. Any app on the personal side can open this screen through the forwarding, but only a
 * key press or tap here changes anything.
 */
class WorkOptionsActivity : ComponentActivity() {
    private lateinit var dpm: DevicePolicyManager
    private var blocked by mutableStateOf<Map<WorkOption, Boolean>>(emptyMap())
    private var selected by mutableIntStateOf(0)
    private var status by mutableStateOf<Status?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dpm = getSystemService(DevicePolicyManager::class.java)
        if (!dpm.isProfileOwnerApp(packageName)) {
            finish()
            return
        }
        enableEdgeToEdge()
        val appearance = workAppearance(this, intent)
        refresh()
        setContent {
            SpacesTheme(window = window, appearance = appearance) {
                KeyRoot(onKey = ::onKey) {
                    OptionsScreen(blocked, selected, status, onToggle = ::toggle, onWorkLock = ::workLock)
                }
            }
        }
    }

    private fun refresh() {
        blocked = WorkOption.entries.associateWith(::isBlocked)
    }

    private fun isBlocked(option: WorkOption): Boolean {
        val admin = SpacesAdminReceiver.component(this)
        return when (option) {
            WorkOption.COPY_OUT -> restricted(UserManager.DISALLOW_CROSS_PROFILE_COPY_PASTE)
            WorkOption.SHARE_IN -> restricted(UserManager.DISALLOW_SHARE_INTO_MANAGED_PROFILE)
            WorkOption.SCREENSHOTS -> dpm.getScreenCaptureDisabled(admin)
        }
    }

    private fun restricted(key: String): Boolean =
        dpm.getUserRestrictions(SpacesAdminReceiver.component(this)).getBoolean(key, false)

    private fun toggle(option: WorkOption) {
        selected = option.ordinal
        val admin = SpacesAdminReceiver.component(this)
        val block = !isBlocked(option)
        status =
            try {
                when (option) {
                    WorkOption.COPY_OUT -> restrict(UserManager.DISALLOW_CROSS_PROFILE_COPY_PASTE, block)
                    WorkOption.SHARE_IN -> restrict(UserManager.DISALLOW_SHARE_INTO_MANAGED_PROFILE, block)
                    WorkOption.SCREENSHOTS -> dpm.setScreenCaptureDisabled(admin, block)
                }
                null
            } catch (e: SecurityException) {
                Log.w(TAG, "Android refused to change ${option.name}", e)
                Status(t("options_failed"), failure = true)
            }
        refresh()
    }

    private fun restrict(
        key: String,
        block: Boolean,
    ) {
        val admin = SpacesAdminReceiver.component(this)
        if (block) dpm.addUserRestriction(admin, key) else dpm.clearUserRestriction(admin, key)
    }

    /** Android's own screen for the Work space's lock, started here so it applies to Work. */
    private fun workLock() {
        try {
            startActivity(Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD))
        } catch (_: ActivityNotFoundException) {
            status = Status(t("options_failed"), failure = true)
        }
    }

    /** Up and Down choose, Enter switches the option, L sets the Work lock, Esc leaves. */
    private fun onKey(event: KeyEvent): Boolean {
        val options = WorkOption.entries
        return when {
            event.keyCode == KeyEvent.KEYCODE_DPAD_UP -> {
                true.also {
                    selected =
                        WorkSpace.move(selected, -1, options.size)
                }
            }

            event.keyCode == KeyEvent.KEYCODE_DPAD_DOWN -> {
                true.also {
                    selected =
                        WorkSpace.move(selected, 1, options.size)
                }
            }

            isEnter(event.keyCode) -> {
                true.also { toggle(options[selected]) }
            }

            event.keyCode == KeyEvent.KEYCODE_L -> {
                true.also { workLock() }
            }

            event.keyCode == KeyEvent.KEYCODE_ESCAPE -> {
                true.also { finish() }
            }

            else -> {
                false
            }
        }
    }

    private companion object {
        const val TAG = "TenSevenSpaces"
    }
}
