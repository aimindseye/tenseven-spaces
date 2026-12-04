package io.github.aimindseye.tenseven.spaces.ui

import androidx.compose.runtime.Composable
import io.github.aimindseye.tenseven.spaces.core.SpaceState
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.ui.design.ActionButton
import io.github.aimindseye.tenseven.spaces.ui.design.BodyText
import io.github.aimindseye.tenseven.spaces.ui.design.KeyHint
import io.github.aimindseye.tenseven.spaces.ui.design.PageHeader
import io.github.aimindseye.tenseven.spaces.ui.design.ScrollableScreen
import io.github.aimindseye.tenseven.spaces.ui.design.SectionHeader
import io.github.aimindseye.tenseven.spaces.ui.design.StatusLine

/** After setup: the Work space's state, apps to add, its options, removing it, and the app's look. */
@Composable
fun HomeScreen(
    ui: SpacesUi,
    actions: SpacesActions,
) {
    ScrollableScreen {
        PageHeader(t("work_space"))
        BodyText(t(WorkSpace.detailKey(ui.space)), muted = ui.space == SpaceState.NotAllowed)
        ui.status?.let { StatusLine(it.text, failure = it.failure) }
        when (ui.space) {
            SpaceState.None -> {
                ActionButton(t("make"), onClick = actions::make)
            }

            SpaceState.On -> {
                AppList(ui, actions)
                ActionButton(t("options"), onClick = actions::options)
                ActionButton(t("remove"), primary = false, onClick = actions::remove)
                KeyHint(t("hint"))
            }

            SpaceState.Paused -> {
                ActionButton(t("remove"), primary = false, onClick = actions::remove)
            }

            SpaceState.NotAllowed -> {
                Unit
            }
        }
        SectionHeader(t("appearance"))
        AppearanceChoice(ui.appearance, actions::choose)
        ActionButton(t("setup_again"), primary = false, onClick = actions::setupAgain)
    }
}
