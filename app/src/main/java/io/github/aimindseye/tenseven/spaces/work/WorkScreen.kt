package io.github.aimindseye.tenseven.spaces.work

import android.content.Context
import android.content.Intent
import io.github.aimindseye.tenseven.spaces.core.Appearance
import io.github.aimindseye.tenseven.spaces.core.WorkSpace
import io.github.aimindseye.tenseven.spaces.platform.SpacesStore

/**
 * The look of a screen inside the Work space: the personal side's choice when it sent one (kept for next time),
 * otherwise the last one kept here.
 */
internal fun workAppearance(
    context: Context,
    intent: Intent?,
): Appearance {
    val store = SpacesStore(context)
    val sent = intent?.getStringExtra(WorkSpace.EXTRA_APPEARANCE)
    if (sent != null) store.appearance = Appearance.byName(sent)
    return store.appearance
}
