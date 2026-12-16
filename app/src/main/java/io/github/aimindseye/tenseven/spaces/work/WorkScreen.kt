package io.github.aimindseye.tenseven.spaces.work

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.aimindseye.tenseven.spaces.core.AddOutcome
import io.github.aimindseye.tenseven.spaces.core.AppChoice
import io.github.aimindseye.tenseven.spaces.core.WorkOption
import io.github.aimindseye.tenseven.spaces.ui.Status

/** The Work copy's screens. */
enum class WorkPage { Home, Add, Added, Remove }

/** A row of the Work copy's home screen, in order. */
enum class WorkRow { AddApps, CopyOut, ShareIn, Screenshots, Connected, WorkLock }

/** The option a [WorkRow] switches, if it is one. */
val WorkRow.option: WorkOption?
    get() =
        when (this) {
            WorkRow.CopyOut -> WorkOption.COPY_OUT
            WorkRow.ShareIn -> WorkOption.SHARE_IN
            WorkRow.Screenshots -> WorkOption.SCREENSHOTS
            WorkRow.Connected -> WorkOption.CONNECTED_APPS
            WorkRow.AddApps, WorkRow.WorkLock -> null
        }

/** What the Work copy's screens show. WorkActivity changes it; Compose reads it. */
class WorkUi {
    var page by mutableStateOf(WorkPage.Home)
    var selected by mutableIntStateOf(0)
    var status by mutableStateOf<Status?>(null)

    /** True when a crash was recorded and its report can be copied. */
    var crashed by mutableStateOf(false)
    var inWork by mutableIntStateOf(0)
    var blocked by mutableStateOf<Map<WorkOption, Boolean>>(emptyMap())

    /** Apps that can still be added; null while they are being listed. */
    var apps by mutableStateOf<List<AppChoice>?>(null)
    var ticked by mutableStateOf<Set<String>>(emptySet())

    /** True while the ticked apps are being added. */
    var adding by mutableStateOf(false)
    var outcomes by mutableStateOf<List<AddOutcome>>(emptyList())
}

/** The Work copy's requests, answered by WorkActivity. */
interface WorkActions {
    fun copyCrash()

    fun open(row: WorkRow)

    fun tick(app: AppChoice)

    fun addTicked()

    fun showAdd()

    fun openOutcome(outcome: AddOutcome)

    fun home()

    fun askRemove()

    fun remove()
}
