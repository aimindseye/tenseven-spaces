package io.github.aimindseye.tenseven.spaces.work

import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.os.UserManager
import android.util.Log
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import io.github.aimindseye.tenseven.spaces.admin.CrossProfileAccess
import io.github.aimindseye.tenseven.spaces.admin.SpacesAdminReceiver
import io.github.aimindseye.tenseven.spaces.admin.WorkProfileSetup
import io.github.aimindseye.tenseven.spaces.core.AddOutcome
import io.github.aimindseye.tenseven.spaces.core.AddResult
import io.github.aimindseye.tenseven.spaces.core.AppChoice
import io.github.aimindseye.tenseven.spaces.core.PersonalAnswer
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkOption
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.platform.AppCopier
import io.github.aimindseye.tenseven.spaces.platform.Copies
import io.github.aimindseye.tenseven.spaces.platform.CrashLog
import io.github.aimindseye.tenseven.spaces.platform.SpacesStore
import io.github.aimindseye.tenseven.spaces.platform.WorkApps
import io.github.aimindseye.tenseven.spaces.platform.copyCrashReport
import io.github.aimindseye.tenseven.spaces.ui.AddAppsScreen
import io.github.aimindseye.tenseven.spaces.ui.AddedScreen
import io.github.aimindseye.tenseven.spaces.ui.ConfirmScreen
import io.github.aimindseye.tenseven.spaces.ui.Status
import io.github.aimindseye.tenseven.spaces.ui.WorkHomeScreen
import io.github.aimindseye.tenseven.spaces.ui.design.KeyRoot
import io.github.aimindseye.tenseven.spaces.ui.design.SpacesTheme
import io.github.aimindseye.tenseven.spaces.ui.design.isEnter

/**
 * Inside the Work space only, opened by MainActivity there (its briefcase icon, or the personal side opening it):
 * adding apps, several at once, the Work space's options, the Work lock and removing the Work space. Not exported:
 * nothing outside this app starts it, and every change is a tap or key press here.
 */
class WorkActivity : ComponentActivity() {
    private lateinit var dpm: DevicePolicyManager
    private val admin by lazy { SpacesAdminReceiver.component(this) }
    private val apps by lazy { WorkApps(this) }
    private val crossProfile by lazy { CrossProfileAccess(dpm, admin, apps::inWorkPackages) }
    private val copier by lazy { AppCopier(this) }
    private val ui = WorkUi()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dpm = getSystemService(DevicePolicyManager::class.java)
        if (!dpm.isProfileOwnerApp(packageName)) {
            finish()
            return
        }
        enableEdgeToEdge()
        val appearance = SpacesStore(this).appearance
        onBackPressedDispatcher.addCallback(this, Back())
        if (intent.getBooleanExtra(EXTRA_ADD, false)) showAdd()
        val actions = Actions()
        setContent {
            SpacesTheme(window = window, appearance = appearance) {
                KeyRoot(onKey = ::onKey) {
                    when (ui.page) {
                        WorkPage.Home -> WorkHomeScreen(ui, actions)
                        WorkPage.Add -> AddAppsScreen(ui, actions)
                        WorkPage.Added -> AddedScreen(ui, actions)
                        WorkPage.Remove -> ConfirmScreen(t("remove_confirm"), onYes = ::remove, onNo = ::home)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        updateCopies()
        ui.crashed = CrashLog(this).last != null
        ui.blocked = WorkOption.entries.associateWith(::isBlocked)
        ui.inWork = apps.inWorkCount()
    }

    private fun home() {
        ui.page = WorkPage.Home
        ui.selected = 0
        ui.status = null
        refresh()
    }

    /**
     * Lists the apps that can be added: the phone's own apps Work can see (hidden or turned off here), and the
     * personal apps, which only the personal side can see, so it is asked for them through Android's forwarding.
     */
    private fun showAdd() {
        ui.page = WorkPage.Add
        ui.selected = 0
        ui.ticked = emptySet()
        ui.apps = null
        ui.status = null
        localApps = null
        personalApps = null
        Thread {
            val found = runCatching { apps.addable() }.onFailure { Log.w(TAG, "Could not list Work's apps", it) }
            runOnUiThread {
                localApps = found.getOrDefault(emptyList())
                showList()
            }
        }.start()
        try {
            askPersonalSide.launch(Intent(PersonalAnswer.ACTION_LIST_APPS))
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "The personal side is not reachable", e)
            personalAnswered(null)
        }
    }

    private val askPersonalSide =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            personalAnswered(result.data?.takeIf { result.resultCode == RESULT_OK })
        }

    private var localApps: List<AppChoice>? = null
    private var personalApps: List<AppChoice>? = null

    private fun personalAnswered(answer: Intent?) {
        val listed =
            PersonalAnswer.read(
                answer?.getStringArrayListExtra(PersonalAnswer.EXTRA_PACKAGES),
                answer?.getStringArrayListExtra(PersonalAnswer.EXTRA_LABELS),
                answer?.getBooleanArrayExtra(PersonalAnswer.EXTRA_FROM_PLAY),
                answer?.getStringArrayListExtra(PersonalAnswer.EXTRA_APKS),
            )
        Log.i(TAG, "Personal apps listed: ${listed.size}")
        if (listed.isEmpty()) ui.status = Status(t("personal_list_failed"), failure = true)
        personalApps = listed
        showList()
    }

    /** Once both lists are in: one row per app not in Work yet, the personal entry first (it knows Play). */
    private fun showList() {
        val local = localApps ?: return
        val personal = personalApps ?: return
        val inWork = runCatching { apps.inWorkPackages() }.getOrDefault(emptySet())
        val list = WorkSpace.addable(personal + local, packageName, inWork)
        list.forEachIndexed { i, app -> Log.d(TAG, "Add list $i ${app.packageName}") }
        ui.apps = list
    }

    private fun tick(app: AppChoice) {
        ui.ticked = WorkSpace.toggle(ui.ticked, app.packageName)
    }

    /** Adds every ticked app (or the selected one when none is ticked), then shows what came of each. */
    private fun addTicked() {
        val list = ui.apps.orEmpty()
        val chosen = list.filter { it.packageName in ui.ticked }.ifEmpty { listOfNotNull(list.getOrNull(ui.selected)) }
        if (chosen.isEmpty() || ui.adding) return
        ui.adding = true
        Thread {
            val outcomes = chosen.map(::addOne)
            runOnUiThread {
                ui.adding = false
                ui.outcomes = outcomes
                ui.page = WorkPage.Added
                runCatching { crossProfile.refresh() }
                refresh()
            }
        }.start()
    }

    /** Turns [app] on in Work, else opens it on the work Play Store or starts copying it in. */
    private fun addOne(app: AppChoice): AddOutcome {
        val turned =
            runCatching { WorkProfileSetup.turnOn(dpm, admin, app.packageName) }
                .onFailure { Log.w(TAG, "Could not turn on ${app.packageName}", it) }
                .getOrDefault(false)
        val result =
            when (val route = WorkSpace.route(app, turned)) {
                AddResult.Confirming -> {
                    runCatching { dpm.clearUserRestriction(admin, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES) }
                    if (copier.copy(app)) route else AddResult.Failed
                }

                else -> {
                    route
                }
            }
        Log.i(TAG, "Added ${app.packageName}: $result")
        return AddOutcome(app, result)
    }

    /** On the Added screen: a Play Store app opens on the work Play Store. */
    private fun openOutcome(outcome: AddOutcome) {
        if (outcome.result == AddResult.OnPlay && !copier.openOnPlay(outcome.app)) {
            ui.status = Status(t("not_added"))
        }
    }

    /** Copies Android has finished asking about, shown as added or not. */
    private fun updateCopies() {
        if (ui.outcomes.none { it.result == AddResult.Confirming }) return
        ui.outcomes =
            ui.outcomes.map { outcome ->
                val ended = Copies.result(outcome.app.packageName)
                when {
                    outcome.result != AddResult.Confirming || ended == null -> outcome
                    ended -> outcome.copy(result = AddResult.Added)
                    else -> outcome.copy(result = AddResult.Failed)
                }
            }
    }

    private fun open(row: WorkRow) {
        ui.selected = row.ordinal
        val option = row.option
        when {
            row == WorkRow.AddApps -> showAdd()
            row == WorkRow.WorkLock -> workLock()
            option != null -> toggle(option)
        }
    }

    private fun isBlocked(option: WorkOption): Boolean =
        when (option) {
            WorkOption.COPY_OUT -> restricted(UserManager.DISALLOW_CROSS_PROFILE_COPY_PASTE)
            WorkOption.SHARE_IN -> restricted(UserManager.DISALLOW_SHARE_INTO_MANAGED_PROFILE)
            WorkOption.SCREENSHOTS -> dpm.getScreenCaptureDisabled(admin)
            WorkOption.CONNECTED_APPS -> crossProfile.connectedBlocked()
        }

    private fun restricted(key: String): Boolean = dpm.getUserRestrictions(admin).getBoolean(key, false)

    private fun toggle(option: WorkOption) {
        val block = !isBlocked(option)
        ui.status =
            try {
                when (option) {
                    WorkOption.COPY_OUT -> restrict(UserManager.DISALLOW_CROSS_PROFILE_COPY_PASTE, block)
                    WorkOption.SHARE_IN -> restrict(UserManager.DISALLOW_SHARE_INTO_MANAGED_PROFILE, block)
                    WorkOption.SCREENSHOTS -> dpm.setScreenCaptureDisabled(admin, block)
                    WorkOption.CONNECTED_APPS -> crossProfile.setConnectedBlocked(block)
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
        if (block) dpm.addUserRestriction(admin, key) else dpm.clearUserRestriction(admin, key)
    }

    /** Android's own screen for the Work space's lock, started here so it applies to Work. */
    private fun workLock() {
        try {
            startActivity(Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD))
        } catch (_: ActivityNotFoundException) {
            ui.status = Status(t("options_failed"), failure = true)
        }
    }

    /** As the profile owner, removing its own data removes the Work space and everything in it. */
    private fun remove() {
        try {
            dpm.wipeData(0)
        } catch (e: SecurityException) {
            Log.w(TAG, "Android refused to remove the Work space", e)
            ui.status = Status(t("options_failed"), failure = true)
            ui.page = WorkPage.Home
        }
    }

    /** The screens' keys, before Compose moves focus with them; the hint lines name them. */
    private fun onKey(event: KeyEvent): Boolean =
        event.repeatCount == 0 &&
            when (ui.page) {
                WorkPage.Home -> homeKey(event.keyCode)
                WorkPage.Add -> addKey(event.keyCode)
                WorkPage.Added -> addedKey(event.keyCode)
                WorkPage.Remove -> removeKey(event.keyCode)
            }

    private fun moved(
        keyCode: Int,
        size: Int,
    ): Boolean {
        val delta =
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> -1
                KeyEvent.KEYCODE_DPAD_DOWN -> 1
                else -> return false
            }
        ui.selected = WorkSpace.move(ui.selected, delta, size)
        return true
    }

    private fun homeKey(keyCode: Int): Boolean =
        when {
            moved(keyCode, WorkRow.entries.size) -> true
            isEnter(keyCode) -> true.also { open(WorkRow.entries[ui.selected]) }
            keyCode == KeyEvent.KEYCODE_R -> true.also { ui.page = WorkPage.Remove }
            keyCode == KeyEvent.KEYCODE_ESCAPE -> true.also { finish() }
            else -> false
        }

    private fun addKey(keyCode: Int): Boolean {
        val list = ui.apps.orEmpty()
        return when {
            moved(keyCode, list.size) -> true
            keyCode == KeyEvent.KEYCODE_SPACE -> true.also { list.getOrNull(ui.selected)?.let(::tick) }
            isEnter(keyCode) -> true.also { addTicked() }
            keyCode == KeyEvent.KEYCODE_ESCAPE -> true.also { home() }
            else -> false
        }
    }

    private fun addedKey(keyCode: Int): Boolean =
        when {
            keyCode == KeyEvent.KEYCODE_A -> true.also { showAdd() }
            isEnter(keyCode) || keyCode == KeyEvent.KEYCODE_ESCAPE -> true.also { home() }
            else -> false
        }

    private fun removeKey(keyCode: Int): Boolean =
        when (keyCode) {
            KeyEvent.KEYCODE_Y -> true.also { remove() }
            KeyEvent.KEYCODE_N, KeyEvent.KEYCODE_ESCAPE -> true.also { home() }
            else -> false
        }

    /** Back returns to the Work space screen, and leaves from it. */
    private inner class Back : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            if (ui.page == WorkPage.Home) finish() else home()
        }
    }

    private inner class Actions : WorkActions {
        override fun open(row: WorkRow) = this@WorkActivity.open(row)

        override fun tick(app: AppChoice) = this@WorkActivity.tick(app)

        override fun addTicked() = this@WorkActivity.addTicked()

        override fun showAdd() = this@WorkActivity.showAdd()

        override fun openOutcome(outcome: AddOutcome) = this@WorkActivity.openOutcome(outcome)

        override fun home() = this@WorkActivity.home()

        override fun askRemove() {
            ui.page = WorkPage.Remove
        }

        override fun remove() = this@WorkActivity.remove()

        override fun copyCrash() {
            if (copyCrashReport(this@WorkActivity)) ui.status = Status(t("crash_copied"))
            ui.crashed = false
        }
    }

    companion object {
        /** True to open on adding apps rather than on the Work space screen. */
        const val EXTRA_ADD = "io.github.aimindseye.tenseven.spaces.extra.ADD"
        private const val TAG = "TenSevenSpaces"
    }
}
