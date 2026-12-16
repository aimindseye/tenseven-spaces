package io.github.aimindseye.tenseven.spaces.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.ui.design.ActionButton
import io.github.aimindseye.tenseven.spaces.ui.design.BodyText
import io.github.aimindseye.tenseven.spaces.ui.design.KeyHint
import io.github.aimindseye.tenseven.spaces.ui.design.ListLabel
import io.github.aimindseye.tenseven.spaces.ui.design.ListRow
import io.github.aimindseye.tenseven.spaces.ui.design.PageHeader
import io.github.aimindseye.tenseven.spaces.ui.design.PinnedScreen
import io.github.aimindseye.tenseven.spaces.ui.design.Spacing
import io.github.aimindseye.tenseven.spaces.ui.design.StatusLine
import io.github.aimindseye.tenseven.spaces.ui.design.TickRow
import io.github.aimindseye.tenseven.spaces.ui.design.WorkBadge
import io.github.aimindseye.tenseven.spaces.work.WorkActions
import io.github.aimindseye.tenseven.spaces.work.WorkRow
import io.github.aimindseye.tenseven.spaces.work.WorkUi
import io.github.aimindseye.tenseven.spaces.work.option

/** Inside the Work space: adding apps, its options, the Work lock and removing it. */
@Composable
fun WorkHomeScreen(
    ui: WorkUi,
    actions: WorkActions,
) {
    PinnedScreen(
        top = {
            WorkBadge(t("inside_work"))
            PageHeader(t("work_space"))
            ui.status?.let { StatusLine(it.text, failure = it.failure) }
            CrashNotice(ui.crashed, actions::copyCrash)
        },
        bottom = {
            KeyHint(t("work_hint"))
            ActionButton(t("remove"), Modifier.fillMaxWidth(), primary = false, onClick = actions::askRemove)
        },
    ) {
        itemsIndexed(WorkRow.entries) { i, row ->
            if (row == WorkRow.CopyOut) ListLabel(t("options"))
            val option = row.option
            val subtitle =
                when {
                    row == WorkRow.AddApps -> t("in_work_count", ui.inWork)
                    row == WorkRow.WorkLock -> t("work_lock_about")
                    option != null -> t(WorkSpace.optionValueKey(ui.blocked[option] == true))
                    else -> null
                }
            val title =
                when (row) {
                    WorkRow.AddApps -> t("add_apps")
                    WorkRow.WorkLock -> t("work_lock")
                    else -> t(option?.key ?: "options")
                }
            ListRow(title, subtitle = subtitle, selected = i == ui.selected, onClick = { actions.open(row) })
        }
    }
}

/** Inside the Work space: every app that can still be added, suggestions first; tick several, add them at once. */
@Composable
fun AddAppsScreen(
    ui: WorkUi,
    actions: WorkActions,
) {
    val apps = ui.apps
    val listState = rememberLazyListState()
    LaunchedEffect(ui.selected) { if (apps != null) listState.animateScrollToItem(ui.selected) }
    PinnedScreen(
        top = {
            WorkBadge(t("inside_work"))
            PageHeader(t("add_apps"))
            BodyText(t("add_body"), muted = true)
            if (apps != null && apps.isEmpty()) BodyText(t("no_apps"), muted = true)
        },
        bottom = {
            KeyHint(t("add_hint"))
            val count = ui.ticked.size
            if (count > 0 && !ui.adding) {
                ActionButton(t("add_n", count), Modifier.fillMaxWidth(), onClick = actions::addTicked)
            }
        },
        listState = listState,
    ) {
        itemsIndexed(apps.orEmpty(), key = { _, app -> app.packageName }) { i, app ->
            val suggested = WorkSpace.isSuggested(app.packageName)
            val firstOfGroup = i == 0 || suggested != WorkSpace.isSuggested(apps.orEmpty()[i - 1].packageName)
            if (firstOfGroup) ListLabel(t(if (suggested) "suggested" else "all_apps"))
            TickRow(
                app.label,
                ticked = app.packageName in ui.ticked,
                selected = i == ui.selected,
                onClick = { actions.tick(app) },
            )
        }
    }
}

/** Inside the Work space: what came of each app the user added. */
@Composable
fun AddedScreen(
    ui: WorkUi,
    actions: WorkActions,
) {
    PinnedScreen(
        top = {
            WorkBadge(t("inside_work"))
            PageHeader(t("added_title"))
        },
        bottom = {
            BodyText(t("added_body"), muted = true)
            ActionButton(t("add_more"), Modifier.fillMaxWidth(), onClick = actions::showAdd)
            ActionButton(t("done"), Modifier.fillMaxWidth(), primary = false, onClick = actions::home)
        },
    ) {
        items(ui.outcomes) { outcome ->
            ListRow(
                outcome.app.label,
                subtitle = t(outcome.result.key),
                onClick = { actions.openOutcome(outcome) },
            )
        }
    }
}

/** Inside the Work space: removing it, confirmed here. */
@Composable
fun ConfirmScreen(
    question: String,
    onYes: () -> Unit,
    onNo: () -> Unit,
) {
    PinnedScreen(
        top = {
            WorkBadge(t("inside_work"))
            PageHeader(t("remove"))
            BodyText(question)
        },
        bottom = {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Md)) {
                ActionButton(t("no"), Modifier.weight(1f), primary = false, onClick = onNo)
                ActionButton(t("yes"), Modifier.weight(1f), onClick = onYes)
            }
        },
    )
}
