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
import io.github.aimindseye.tenseven.spaces.core.Appearance
import io.github.aimindseye.tenseven.spaces.core.SetupFlow
import io.github.aimindseye.tenseven.spaces.core.SetupStep
import io.github.aimindseye.tenseven.spaces.core.SpaceState
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.platform.CrashLog
import io.github.aimindseye.tenseven.spaces.platform.PersonalSide
import io.github.aimindseye.tenseven.spaces.platform.SpacesStore
import io.github.aimindseye.tenseven.spaces.platform.copyCrashReport
import io.github.aimindseye.tenseven.spaces.ui.HomeRow
import io.github.aimindseye.tenseven.spaces.ui.HomeScreen
import io.github.aimindseye.tenseven.spaces.ui.SetupScreen
import io.github.aimindseye.tenseven.spaces.ui.SpacesActions
import io.github.aimindseye.tenseven.spaces.ui.SpacesUi
import io.github.aimindseye.tenseven.spaces.ui.Status
import io.github.aimindseye.tenseven.spaces.ui.design.KeyRoot
import io.github.aimindseye.tenseven.spaces.ui.design.SpacesTheme
import io.github.aimindseye.tenseven.spaces.ui.design.isEnter
import io.github.aimindseye.tenseven.spaces.work.WorkActivity

/**
 * TenSeven Spaces' launcher entry, in both profiles. On the personal side: the first-run setup, then the home
 * screen. It makes the Work space with Android's own managed-profile setup and opens the copy inside it, where apps
 * are added and the Work space's options are. Inside the Work space (the briefcase icon) it finishes the Work
 * space's setup and opens the Work copy's own screens.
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
        if (getSystemService(DevicePolicyManager::class.java).isProfileOwnerApp(packageName)) {
            openWorkScreens()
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

    /** Inside the Work space: finish its setup (safe to repeat), then its screens; adding apps when sent here. */
    private fun openWorkScreens() {
        WorkProfileSetup.finish(this)
        val add = WorkSpace.opensOnAdd(referrer?.host, packageName)
        startActivity(Intent(this, WorkActivity::class.java).putExtra(WorkActivity.EXTRA_ADD, add))
        finish()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        ui.space = side.state()
        ui.crashed = CrashLog(this).last != null
        ui.selected = WorkSpace.move(ui.selected, 0, ui.homeRows.size)
        // Android's setup has finished making the Work space: carry on.
        if (ui.step == SetupStep.Make && hasWorkSpace()) next()
    }

    private fun hasWorkSpace(): Boolean = ui.space == SpaceState.On || ui.space == SpaceState.Paused

    private fun next() {
        val step = ui.step ?: return
        ui.status = null
        if (step == SetupStep.Ready) {
            store.setupDone = true
            ui.selected = 0
            ui.step = null
        } else {
            ui.step = SetupFlow.next(step, hasWorkSpace())
        }
    }

    private fun back() {
        val previous = ui.step?.let { SetupFlow.previous(it, hasWorkSpace()) }
        if (previous == null) {
            finish()
        } else {
            ui.status = null
            ui.step = previous
        }
    }

    private fun make() {
        try {
            makeWorkSpace.launch(side.makeIntent())
        } catch (_: ActivityNotFoundException) {
            ui.status = Status(t("not_allowed"), failure = true)
        }
    }

    private fun openWork() {
        ui.status =
            when {
                ui.space == SpaceState.Paused -> Status(t("paused"), failure = true)
                side.openWork() -> null
                else -> Status(t("open_failed"), failure = true)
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
                SetupStep.Ready -> readyKey(event.keyCode)
                SetupStep.Make -> enterDoes(event.keyCode, ui.space == SpaceState.None, ::make)
                SetupStep.Welcome -> enterDoes(event.keyCode, true, ::next)
            }

    /** Enter runs [action] when [allowed]; true if it did. */
    private fun enterDoes(
        keyCode: Int,
        allowed: Boolean,
        action: () -> Unit,
    ): Boolean = (isEnter(keyCode) && allowed).also { if (it) action() }

    private fun readyKey(keyCode: Int): Boolean =
        when (keyCode) {
            KeyEvent.KEYCODE_F -> true.also { next() }
            else -> enterDoes(keyCode, true, ::openWork)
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
        val rows = ui.homeRows
        return when {
            keyCode == KeyEvent.KEYCODE_DPAD_UP -> true.also { moveHome(-1) }
            keyCode == KeyEvent.KEYCODE_DPAD_DOWN -> true.also { moveHome(1) }
            keyCode == KeyEvent.KEYCODE_ESCAPE -> true.also { finish() }
            ui.space == SpaceState.None -> enterDoes(keyCode, true, ::make)
            else -> enterDoes(keyCode, rows.isNotEmpty()) { open(rows[ui.selected]) }
        }
    }

    private fun moveHome(delta: Int) {
        ui.selected = WorkSpace.move(ui.selected, delta, ui.homeRows.size)
    }

    private fun open(row: HomeRow) {
        when (row) {
            HomeRow.AddApps, HomeRow.Options -> openWork()
            HomeRow.TenSeven -> choose(Appearance.TenSeven)
            HomeRow.Phone -> choose(Appearance.Phone)
        }
    }

    /** Back in setup goes one step back; on the first step, or on the home screen, it leaves. */
    private inner class BackInSetup : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() = back()
    }

    private inner class Actions : SpacesActions {
        override fun next() = this@MainActivity.next()

        override fun back() = this@MainActivity.back()

        override fun make() = this@MainActivity.make()

        override fun openWork() = this@MainActivity.openWork()

        override fun choose(appearance: Appearance) = this@MainActivity.choose(appearance)

        override fun setupAgain() {
            ui.status = null
            ui.step = SetupFlow.first(hasWorkSpace())
        }

        override fun copyCrash() {
            if (copyCrashReport(this@MainActivity)) ui.status = Status(t("crash_copied"))
            ui.crashed = false
        }
    }
}
