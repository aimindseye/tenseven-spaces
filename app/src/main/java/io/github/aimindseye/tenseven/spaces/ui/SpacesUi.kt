package io.github.aimindseye.tenseven.spaces.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.aimindseye.tenseven.spaces.core.Appearance
import io.github.aimindseye.tenseven.spaces.core.SetupStep
import io.github.aimindseye.tenseven.spaces.core.SpaceState

/** A one-line status after an action. */
data class Status(
    val text: String,
    val failure: Boolean = false,
)

/** A row of the personal side's home screen. */
enum class HomeRow { AddApps, Options, TenSeven, Phone }

/** What the personal side's screens show. The activity changes it; Compose reads it. */
class SpacesUi {
    var appearance by mutableStateOf(Appearance.TenSeven)

    /** The setup step on screen, or null for the home screen. */
    var step by mutableStateOf<SetupStep?>(null)
    var space by mutableStateOf(SpaceState.None)
    var selected by mutableIntStateOf(0)
    var status by mutableStateOf<Status?>(null)

    /** True when a crash was recorded and its report can be copied. */
    var crashed by mutableStateOf(false)

    /** The home screen's rows: the two that open the Work space only while it is on, then the two looks. */
    val homeRows: List<HomeRow>
        get() =
            if (space == SpaceState.On) {
                HomeRow.entries
            } else {
                listOf(HomeRow.TenSeven, HomeRow.Phone)
            }
}

/** The screens' requests, answered by the activity. */
interface SpacesActions {
    fun next()

    fun back()

    fun make()

    /** Opens TenSeven Spaces inside the Work space, where apps are added and its options are. */
    fun openWork()

    fun choose(appearance: Appearance)

    fun setupAgain()

    fun copyCrash()
}
