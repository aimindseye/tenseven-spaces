package io.github.aimindseye.tenseven.spaces.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.aimindseye.tenseven.spaces.core.AppChoice
import io.github.aimindseye.tenseven.spaces.core.Appearance
import io.github.aimindseye.tenseven.spaces.core.SetupStep
import io.github.aimindseye.tenseven.spaces.core.SpaceState

/** A one-line status after an action. */
data class Status(
    val text: String,
    val failure: Boolean = false,
)

/** What the personal side's screens show. The activity changes it; Compose reads it. */
class SpacesUi {
    var appearance by mutableStateOf(Appearance.TenSeven)

    /** The setup step on screen, or null for the home screen. */
    var step by mutableStateOf<SetupStep?>(null)
    var space by mutableStateOf(SpaceState.None)
    var apps by mutableStateOf<List<AppChoice>>(emptyList())
    var selected by mutableIntStateOf(0)
    var status by mutableStateOf<Status?>(null)
}

/** The screens' requests, answered by the activity. */
interface SpacesActions {
    fun next()

    fun make()

    fun add(app: AppChoice)

    fun choose(appearance: Appearance)

    fun options()

    fun remove()

    fun setupAgain()
}
