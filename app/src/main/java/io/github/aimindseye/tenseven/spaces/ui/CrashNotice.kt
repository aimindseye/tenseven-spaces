package io.github.aimindseye.tenseven.spaces.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.aimindseye.tenseven.spaces.core.SpacesText.t
import io.github.aimindseye.tenseven.spaces.ui.design.ActionButton
import io.github.aimindseye.tenseven.spaces.ui.design.StatusLine

/** After a crash: says so and offers to copy the report, which the user can paste to whoever they choose. */
@Composable
fun CrashNotice(
    shown: Boolean,
    onCopy: () -> Unit,
) {
    if (!shown) return
    StatusLine(t("crash_title"), failure = true)
    ActionButton(t("crash_copy"), Modifier.fillMaxWidth(), primary = false, onClick = onCopy)
}
