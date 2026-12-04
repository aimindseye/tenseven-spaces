package io.github.aimindseye.tenseven.spaces

import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import io.github.aimindseye.tenseven.spaces.admin.WorkProfileSetup
import io.github.aimindseye.tenseven.spaces.core.AppChoice
import io.github.aimindseye.tenseven.spaces.core.Appearance
import io.github.aimindseye.tenseven.spaces.core.SetupFlow
import io.github.aimindseye.tenseven.spaces.core.SetupStep
import io.github.aimindseye.tenseven.spaces.core.SpaceState
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.platform.PersonalSide
import io.github.aimindseye.tenseven.spaces.platform.SpacesStore
import io.github.aimindseye.tenseven.spaces.ui.HomeScreen
import io.github.aimindseye.tenseven.spaces.ui.SetupScreen
import io.github.aimindseye.tenseven.spaces.ui.SpacesActions
import io.github.aimindseye.tenseven.spaces.ui.SpacesUi
import io.github.aimindseye.tenseven.spaces.ui.Status
import io.github.aimindseye.tenseven.spaces.ui.design.KeyRoot
import io.github.aimindseye.tenseven.spaces.ui.design.SpacesTheme
import io.github.aimindseye.tenseven.spaces.ui.design.isEnter
import io.github.aimindseye.tenseven.spaces.work.WorkOptionsActivity

/**
 * The personal side of TenSeven Spaces: the first-run setup, then the home screen. It makes the Work space with
 * Android's own managed-profile setup, offers apps to add, and asks the copy inside the Work space to change its
 * options or remove it; every such request is confirmed again inside the Work space.
 */
class MainActivity : ComponentActivity() {
    private val store by lazy { SpacesStore(this) }
    private val side by lazy { PersonalSide(this) }
    private val ui = SpacesUi()

    private val makeWorkSpace =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            ui.status = Status(t(if (result.resultCode == RESULT_OK) "making" else "cancelled"))
            refresh()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Opened inside the Work space: by the personal side when Android's setup did not let this copy finish its
        // own (finishInWork), or from a surviving shortcut. Finish it now (safe to repeat), which turns on the
        // forwarding and this copy's screens, then show the Work space options.
        if (getSystemService(DevicePolicyManager::class.java).isProfileOwnerApp(packageName)) {
            WorkProfileSetup.finish(this)
            startActivity(Intent(this, WorkOptionsActivity::class.java))
            finish()
            return
        }
        enableEdgeToEdge()
        ui.appearance = store.appearance
        if (!store.setupDone) ui.step = SetupFlow.first(hasWorkSpace = side.workSpace() != null)
        onBackPressedDispatcher.addCallback(this, BackInSetup())
        val actions = Actions()
        setContent {
            SpacesTheme(window = window, appearance = ui.appearance) {
                KeyRoot(onKey = ::onKey) {
                    val step = ui.step
                    if (step == null) HomeScreen(ui, actions) else SetupScreen(ui, step, actions)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        ui.space = side.state()
        ui.apps = if (ui.space == SpaceState.On) side.addableApps() else emptyList()
        ui.selected = WorkSpace.move(ui.selected, 0, ui.apps.size)
        // Android's setup has finished making the Work space: carry on to its apps.
        if (ui.step == SetupStep.Make && ui.space != SpaceState.None && ui.space != SpaceState.NotAllowed) next()
    }

    private fun hasWorkSpace(): Boolean = ui.space == SpaceState.On || ui.space == SpaceState.Paused

    private fun next() {
        val step = ui.step ?: return
        ui.status = null
        if (step == SetupStep.Done) {
            store.setupDone = true
            ui.step = null
        } else {
            ui.step = SetupFlow.next(step, hasWorkSpace())
        }
    }

    private fun make() {
        try {
            makeWorkSpace.launch(side.makeIntent())
        } catch (_: ActivityNotFoundException) {
            ui.status = Status(t("not_allowed"), failure = true)
        }
    }

    /**
     * Sends [intent] into the Work space. If the Work copy never finished its setup, there is no forwarding yet: open
     * the Work copy so it finishes, and ask the user to try again.
     */
    private fun forward(intent: Intent) {
        val sent = side.forwardingReady() && side.forward(intent, ui.appearance)
        if (!sent) {
            side.finishInWork()
            ui.status = Status(t("could_not_open"), failure = true)
        }
    }

    private fun choose(appearance: Appearance) {
        ui.appearance = appearance
        store.appearance = appearance
    }

    /** The screens' keys, before Compose moves focus with them; the hint lines name them. */
    private fun onKey(event: KeyEvent): Boolean =
        event.repeatCount == 0 &&
            when (ui.step) {
                null -> homeKey(event.keyCode)
                SetupStep.Look -> lookKey(event.keyCode)
                SetupStep.Apps -> appsKey(event.keyCode)
                SetupStep.Make -> enterDoes(event.keyCode, ui.space == SpaceState.None, ::make)
                SetupStep.Welcome, SetupStep.Done -> enterDoes(event.keyCode, true, ::next)
            }

    /** Enter runs [action] when [allowed]; true if it did. */
    private fun enterDoes(
        keyCode: Int,
        allowed: Boolean,
        action: () -> Unit,
    ): Boolean = (isEnter(keyCode) && allowed).also { if (it) action() }

    /** Up and Down move the selection, Enter adds the selected app. False when the key is not one of them. */
    private fun appKey(keyCode: Int): Boolean =
        when {
            keyCode == KeyEvent.KEYCODE_DPAD_UP -> true.also { moveApp(-1) }
            keyCode == KeyEvent.KEYCODE_DPAD_DOWN -> true.also { moveApp(1) }
            isEnter(keyCode) -> true.also { ui.apps.getOrNull(ui.selected)?.let { forward(side.addIntent(it)) } }
            else -> false
        }

    private fun moveApp(delta: Int) {
        ui.selected = WorkSpace.move(ui.selected, delta, ui.apps.size)
    }

    private fun appsKey(keyCode: Int): Boolean =
        when (keyCode) {
            KeyEvent.KEYCODE_N -> true.also { next() }
            else -> appKey(keyCode)
        }

    private fun lookKey(keyCode: Int): Boolean =
        when {
            keyCode == KeyEvent.KEYCODE_DPAD_UP -> true.also { moveLook(-1) }
            keyCode == KeyEvent.KEYCODE_DPAD_DOWN -> true.also { moveLook(1) }
            isEnter(keyCode) -> true.also { next() }
            else -> false
        }

    private fun moveLook(delta: Int) {
        val looks = Appearance.entries
        choose(looks[WorkSpace.move(ui.appearance.ordinal, delta, looks.size)])
    }

    private fun homeKey(keyCode: Int): Boolean {
        val on = ui.space == SpaceState.On
        return when {
            keyCode == KeyEvent.KEYCODE_O && on -> true.also { forward(side.optionsIntent()) }
            keyCode == KeyEvent.KEYCODE_R && hasWorkSpace() -> true.also { forward(side.removeIntent()) }
            keyCode == KeyEvent.KEYCODE_ESCAPE -> true.also { finish() }
            on -> appKey(keyCode)
            else -> enterDoes(keyCode, ui.space == SpaceState.None, ::make)
        }
    }

    /** Back in setup goes one step back; on the first step, or on the home screen, it leaves. */
    private inner class BackInSetup : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            val step = ui.step
            val previous = step?.let { SetupFlow.previous(it, hasWorkSpace()) }
            if (previous == null) {
                finish()
            } else {
                ui.status = null
                ui.step = previous
            }
        }
    }

    private inner class Actions : SpacesActions {
        override fun next() = this@MainActivity.next()

        override fun make() = this@MainActivity.make()

        override fun add(app: AppChoice) = forward(side.addIntent(app))

        override fun choose(appearance: Appearance) = this@MainActivity.choose(appearance)

        override fun options() = forward(side.optionsIntent())

        override fun remove() = forward(side.removeIntent())

        override fun setupAgain() {
            ui.status = null
            ui.step = SetupFlow.first(hasWorkSpace())
        }
    }
}
