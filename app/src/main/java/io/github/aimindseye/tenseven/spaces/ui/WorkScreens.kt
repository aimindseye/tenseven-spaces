package io.github.aimindseye.tenseven.spaces.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.core.WorkOption
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.ui.design.ActionButton
import io.github.aimindseye.tenseven.spaces.ui.design.BodyText
import io.github.aimindseye.tenseven.spaces.ui.design.KeyHint
import io.github.aimindseye.tenseven.spaces.ui.design.ListRow
import io.github.aimindseye.tenseven.spaces.ui.design.PageHeader
import io.github.aimindseye.tenseven.spaces.ui.design.ScrollableScreen
import io.github.aimindseye.tenseven.spaces.ui.design.Spacing
import io.github.aimindseye.tenseven.spaces.ui.design.StatusLine

/** Inside the Work space: a request from the personal side, shown in full and confirmed here. */
@Composable
fun ConfirmScreen(
    question: String,
    onYes: () -> Unit,
    onNo: () -> Unit,
) {
    ScrollableScreen {
        PageHeader(t("work_space"))
        BodyText(question)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Md)) {
            ActionButton(t("yes"), onClick = onYes)
            ActionButton(t("no"), primary = false, onClick = onNo)
        }
    }
}

/** Inside the Work space: its options, each Allowed or Blocked, and the Work lock. */
@Composable
fun OptionsScreen(
    blocked: Map<WorkOption, Boolean>,
    selected: Int,
    status: Status?,
    onToggle: (WorkOption) -> Unit,
    onWorkLock: () -> Unit,
) {
    ScrollableScreen {
        PageHeader(t("options"))
        BodyText(t("options_intro"), muted = true)
        WorkOption.entries.forEachIndexed { i, option ->
            val isBlocked = blocked[option] == true
            ListRow(
                title = t(option.key),
                subtitle = t(WorkSpace.optionValueKey(isBlocked)),
                selected = i == selected,
                onClick = { onToggle(option) },
            )
        }
        status?.let { StatusLine(it.text, failure = it.failure) }
        ActionButton(t("work_lock"), onClick = onWorkLock)
        BodyText(t("work_lock_about"), muted = true)
        KeyHint(t("options_hint"))
    }
}
