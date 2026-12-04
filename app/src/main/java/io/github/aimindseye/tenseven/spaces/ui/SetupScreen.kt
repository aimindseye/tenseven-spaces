package io.github.aimindseye.tenseven.spaces.ui

import androidx.compose.runtime.Composable
import io.github.aimindseye.tenseven.spaces.core.Appearance
import io.github.aimindseye.tenseven.spaces.core.SetupFlow
import io.github.aimindseye.tenseven.spaces.core.SetupStep
import io.github.aimindseye.tenseven.spaces.core.SpaceState
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.ui.design.ActionButton
import io.github.aimindseye.tenseven.spaces.ui.design.BodyText
import io.github.aimindseye.tenseven.spaces.ui.design.KeyHint
import io.github.aimindseye.tenseven.spaces.ui.design.ListRow
import io.github.aimindseye.tenseven.spaces.ui.design.PageHeader
import io.github.aimindseye.tenseven.spaces.ui.design.ScrollableScreen
import io.github.aimindseye.tenseven.spaces.ui.design.StatusLine

/** The first-run setup: one step a screen, with the step's own action and Next. */
@Composable
fun SetupScreen(
    ui: SpacesUi,
    step: SetupStep,
    actions: SpacesActions,
) {
    ScrollableScreen {
        KeyHint(t("setup_step", SetupFlow.number(step), SetupFlow.count))
        PageHeader(t(step.titleKey))
        when (step) {
            SetupStep.Welcome -> BodyText(t("welcome_body"))
            SetupStep.Look -> AppearanceChoice(ui.appearance, actions::choose)
            SetupStep.Make -> MakeStep(ui, actions)
            SetupStep.Apps -> AppsStep(ui, actions)
            SetupStep.Done -> BodyText(t("done_body"))
        }
        ui.status?.let { StatusLine(it.text, failure = it.failure) }
        val canGoOn = step != SetupStep.Make
        if (canGoOn) ActionButton(t(if (step == SetupStep.Done) "finish" else "next"), onClick = actions::next)
        KeyHint(t(if (step == SetupStep.Apps) "apps_hint" else "setup_hint"))
    }
}

@Composable
private fun MakeStep(
    ui: SpacesUi,
    actions: SpacesActions,
) {
    BodyText(t(WorkSpace.detailKey(ui.space)), muted = ui.space == SpaceState.NotAllowed)
    if (ui.space == SpaceState.None) ActionButton(t("make"), onClick = actions::make)
}

@Composable
private fun AppsStep(
    ui: SpacesUi,
    actions: SpacesActions,
) {
    BodyText(t("apps_defaults"))
    when (ui.space) {
        SpaceState.On -> {
            AppList(ui, actions)
        }

        SpaceState.Paused, SpaceState.NotAllowed, SpaceState.None -> {
            BodyText(
                t(WorkSpace.detailKey(ui.space)),
                muted = true,
            )
        }
    }
}

/** The two looks, the chosen one marked; choosing one applies it at once. */
@Composable
fun AppearanceChoice(
    chosen: Appearance,
    onChoose: (Appearance) -> Unit,
) {
    Appearance.entries.forEach { appearance ->
        ListRow(
            title = t(appearance.key),
            subtitle = t(appearance.detailKey),
            selected = appearance == chosen,
            onClick = { onChoose(appearance) },
        )
    }
}

/** The apps that can still go into Work, the selected one marked; a tap or Enter adds it. */
@Composable
fun AppList(
    ui: SpacesUi,
    actions: SpacesActions,
) {
    if (ui.apps.isEmpty()) BodyText(t("no_apps"), muted = true)
    ui.apps.forEachIndexed { i, app ->
        ListRow(title = app.label, selected = i == ui.selected, onClick = {
            ui.selected = i
            actions.add(app)
        })
    }
}
