package io.github.aimindseye.tenseven.spaces.work

import android.app.admin.DevicePolicyManager
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.aimindseye.tenseven.spaces.admin.SpacesAdminReceiver
import io.github.aimindseye.tenseven.spaces.admin.WorkProfileSetup
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.ui.ConfirmScreen
import io.github.aimindseye.tenseven.spaces.ui.design.KeyRoot
import io.github.aimindseye.tenseven.spaces.ui.design.SpacesTheme
import io.github.aimindseye.tenseven.spaces.ui.design.isEnter

/**
 * Inside the Work space: adds an app the user already has, or removes the Work space. Any app on the personal side
 * can send these two requests through the forwarding, so each is confirmed here first: Enter or Y adds the named
 * package, and only Y removes the space.
 */
class InWorkActivity : ComponentActivity() {
    private sealed interface Request {
        data class Add(
            val packageName: String,
            val label: String,
        ) : Request

        data object Remove : Request
    }

    private var request: Request? = null
    private lateinit var dpm: DevicePolicyManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dpm = getSystemService(DevicePolicyManager::class.java)
        val asked = if (dpm.isProfileOwnerApp(packageName)) read() else null
        if (asked == null) {
            finish()
            return
        }
        request = asked
        enableEdgeToEdge()
        val appearance = workAppearance(this, intent)
        val question =
            when (asked) {
                is Request.Add -> t("add_confirm", asked.label, asked.packageName)
                Request.Remove -> t("remove_confirm")
            }
        setContent {
            SpacesTheme(window = window, appearance = appearance) {
                KeyRoot(onKey = ::onKey) {
                    ConfirmScreen(question = question, onYes = ::confirm, onNo = ::finish)
                }
            }
        }
    }

    private fun read(): Request? =
        when (intent?.action) {
            WorkSpace.ACTION_ADD_APP -> {
                intent.getStringExtra(WorkSpace.EXTRA_PACKAGE)?.takeIf(WorkSpace::isPackageName)?.let { pkg ->
                    Request.Add(pkg, WorkSpace.shownLabel(intent.getStringExtra(WorkSpace.EXTRA_LABEL), pkg))
                }
            }

            WorkSpace.ACTION_REMOVE -> {
                Request.Remove
            }

            else -> {
                null
            }
        }

    /** Enter adds (never removes), Y confirms either, N or Esc cancels. */
    private fun onKey(event: KeyEvent): Boolean =
        when {
            isEnter(event.keyCode) -> true.also { if (request is Request.Add) confirm() }
            event.keyCode == KeyEvent.KEYCODE_Y -> true.also { confirm() }
            event.keyCode == KeyEvent.KEYCODE_N || event.keyCode == KeyEvent.KEYCODE_ESCAPE -> true.also { finish() }
            else -> false
        }

    private fun confirm() {
        when (val asked = request) {
            is Request.Add -> {
                val done = WorkProfileSetup.turnOn(dpm, SpacesAdminReceiver.component(this), asked.packageName)
                Toast.makeText(this, t(if (done) "added" else "add_failed", asked.label), Toast.LENGTH_SHORT).show()
            }

            Request.Remove -> {
                removeWorkSpace()
            }

            null -> {
                Unit
            }
        }
        finish()
    }

    /** As the profile owner, removing its own data removes the Work space and everything in it. */
    private fun removeWorkSpace() {
        try {
            dpm.wipeData(0)
        } catch (e: SecurityException) {
            Log.w(TAG, "Android refused to remove the Work space", e)
        }
    }

    private companion object {
        const val TAG = "TenSevenSpaces"
    }
}
