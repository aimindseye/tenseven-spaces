package io.github.aimindseye.tenseven.spaces.ui.design

import android.view.KeyEvent
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type

/**
 * Gives the screen's keyboard keys to [onKey] before Compose moves focus with them, so Up, Down and Enter work on
 * the screen's own selection and letters act as shortcuts. Keys [onKey] does not take go on as usual.
 */
@Composable
fun KeyRoot(
    onKey: (KeyEvent) -> Boolean,
    content: @Composable () -> Unit,
) {
    val focus = remember { FocusRequester() }
    Box(
        Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { it.type == KeyEventType.KeyDown && onKey(it.nativeKeyEvent) }
            .focusRequester(focus)
            .focusable(),
    ) {
        content()
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
}

/** Enter, the keypad's Enter, or the D-pad's centre. */
fun isEnter(keyCode: Int): Boolean =
    keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER ||
        keyCode == KeyEvent.KEYCODE_DPAD_CENTER
