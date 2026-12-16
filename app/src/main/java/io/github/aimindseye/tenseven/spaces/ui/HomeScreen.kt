package io.github.aimindseye.tenseven.spaces.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.aimindseye.tenseven.spaces.core.Appearance
import io.github.aimindseye.tenseven.spaces.core.SpaceState
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.ui.design.ActionButton
import io.github.aimindseye.tenseven.spaces.ui.design.BodyText
import io.github.aimindseye.tenseven.spaces.ui.design.KeyHint
import io.github.aimindseye.tenseven.spaces.ui.design.ListLabel
import io.github.aimindseye.tenseven.spaces.ui.design.ListRow
import io.github.aimindseye.tenseven.spaces.ui.design.PageHeader
import io.github.aimindseye.tenseven.spaces.ui.design.PinnedScreen
import io.github.aimindseye.tenseven.spaces.ui.design.StatusLine
import io.github.aimindseye.tenseven.spaces.ui.design.TickRow

/** After setup: the Work space's state, the two ways into it, and the app's look. */
@Composable
fun HomeScreen(
    ui: SpacesUi,
    actions: SpacesActions,
) {
    val rows = ui.homeRows
    PinnedScreen(
        top = {
            PageHeader(t("work_space"))
            BodyText(t(WorkSpace.detailKey(ui.space)), muted = ui.space == SpaceState.NotAllowed)
            ui.status?.let { StatusLine(it.text, failure = it.failure) }
            CrashNotice(ui.crashed, actions::copyCrash)
            if (ui.space == SpaceState.None) ActionButton(t("make"), onClick = actions::make)
        },
        bottom = {
            KeyHint(t("home_hint"))
            ActionButton(t("setup_again"), Modifier.fillMaxWidth(), primary = false, onClick = actions::setupAgain)
        },
    ) {
        itemsIndexed(rows) { i, row ->
            if (row == HomeRow.TenSeven) ListLabel(t("appearance"))
            HomeRowView(row, ui.appearance, selected = i == ui.selected, actions = actions)
        }
    }
}

@Composable
private fun HomeRowView(
    row: HomeRow,
    appearance: Appearance,
    selected: Boolean,
    actions: SpacesActions,
) {
    when (row) {
        HomeRow.AddApps, HomeRow.Options -> {
            val title = if (row == HomeRow.AddApps) "add_apps" else "options"
            ListRow(t(title), subtitle = t("opens_in_work"), selected = selected, onClick = actions::openWork)
        }

        HomeRow.TenSeven, HomeRow.Phone -> {
            val look = if (row == HomeRow.TenSeven) Appearance.TenSeven else Appearance.Phone
            TickRow(
                t(look.key),
                ticked = look == appearance,
                selected = selected,
                onClick = { actions.choose(look) },
            )
        }
    }
}
