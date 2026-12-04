package io.github.aimindseye.tenseven.spaces.ui.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.aimindseye.tenseven.spaces.R

private val ProgressHeight = 4.dp
private val BadgeIcon = 16.dp

/**
 * A screen with its [top] (step bar, title, a line or two) fixed, a scrolling [list] in the middle, and its
 * [bottom] (key hint and buttons) pinned to the foot, so the buttons stay in the same place on every step.
 */
@Composable
fun PinnedScreen(
    top: @Composable ColumnScope.() -> Unit,
    bottom: @Composable ColumnScope.() -> Unit,
    listState: LazyListState = rememberLazyListState(),
    list: LazyListScope.() -> Unit = {},
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .imePadding()
                    .screenPadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.Lg),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.Lg), content = top)
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.Xs),
                content = list,
            )
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.Sm), content = bottom)
        }
    }
}

/** "Step n of m" over a bar with one segment a step, the steps so far in the accent colour. */
@Composable
fun StepProgress(
    label: String,
    number: Int,
    count: Int,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Sm)) {
        KeyHint(label)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Sm)) {
            repeat(count) { i ->
                val done = i < number
                Box(
                    Modifier
                        .weight(1f)
                        .height(ProgressHeight)
                        .clip(RoundedCornerShape(ProgressHeight / 2))
                        .background(
                            if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                )
            }
        }
    }
}

/** The briefcase and "Inside Work", above the title of every screen of the Work copy. */
@Composable
fun WorkBadge(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.Sm)) {
        Icon(
            painter = painterResource(R.drawable.ic_briefcase),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(BadgeIcon),
        )
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** A small heading inside a list, such as Suggested or Options. */
@Composable
fun ListLabel(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().padding(top = Spacing.Sm, bottom = Spacing.Xs),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
