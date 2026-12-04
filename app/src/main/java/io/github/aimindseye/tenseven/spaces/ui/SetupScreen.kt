package io.github.aimindseye.tenseven.spaces.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import io.github.aimindseye.tenseven.spaces.ui.design.PinnedScreen
import io.github.aimindseye.tenseven.spaces.ui.design.Spacing
import io.github.aimindseye.tenseven.spaces.ui.design.StatusLine
import io.github.aimindseye.tenseven.spaces.ui.design.StepProgress

/** The first-run setup: one step a screen, its progress on top and Back and Next pinned to the foot. */
@Composable
fun SetupScreen(
    ui: SpacesUi,
    step: SetupStep,
    actions: SpacesActions,
) {
    PinnedScreen(
        top = {
            val number = SetupFlow.number(step)
            StepProgress(t("setup_step", number, SetupFlow.count), number, SetupFlow.count)
            PageHeader(t(step.titleKey))
            when (step) {
                SetupStep.Welcome -> {
                    BodyText(t("welcome_body"))
                }

                SetupStep.Look -> {
                    BodyText(t("look_body"), muted = true)
                    AppearanceChoice(ui.appearance, actions::choose)
                }

                SetupStep.Make -> {
                    MakeStep(ui.space)
                }

                SetupStep.Ready -> {
                    BodyText(t("apps_defaults"))
                    BodyText(t("ready_next"), muted = true)
                }
            }
            ui.status?.let { StatusLine(it.text, failure = it.failure) }
        },
        bottom = {
            KeyHint(t(hintKey(step)))
            if (step == SetupStep.Ready) {
                ActionButton(t("add_apps"), Modifier.fillMaxWidth(), onClick = actions::openWork)
                ActionButton(t("finish"), Modifier.fillMaxWidth(), primary = false, onClick = actions::next)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Md)) {
                    if (step != SetupStep.Welcome) {
                        ActionButton(t("back"), Modifier.weight(1f), primary = false, onClick = actions::back)
                    }
                    forwardButton(step, ui.space)?.let { (key, action) ->
                        val go = if (action == Forward.Make) actions::make else actions::next
                        ActionButton(t(key), Modifier.weight(1f), onClick = go)
                    }
                }
            }
        },
    )
}

private enum class Forward { Next, Make }

/** The step's forward button: Next, or on the Make step the button that starts Android's setup, if it can. */
private fun forwardButton(
    step: SetupStep,
    space: SpaceState,
): Pair<String, Forward>? =
    when {
        step != SetupStep.Make -> "next" to Forward.Next
        space == SpaceState.None -> "make" to Forward.Make
        else -> null
    }

private fun hintKey(step: SetupStep): String =
    when (step) {
        SetupStep.Welcome -> "welcome_hint"
        SetupStep.Look -> "setup_hint"
        SetupStep.Make -> "make_hint"
        SetupStep.Ready -> "ready_hint"
    }

@Composable
private fun MakeStep(space: SpaceState) {
    if (space == SpaceState.None) {
        BodyText(t("make_body"))
        BodyText(t("make_defaults"), muted = true)
    } else {
        BodyText(t(WorkSpace.detailKey(space)), muted = space == SpaceState.NotAllowed)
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
