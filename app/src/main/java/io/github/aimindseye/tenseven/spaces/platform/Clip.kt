package io.github.aimindseye.tenseven.spaces.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

/** Copies the last crash report to the clipboard and forgets it. False when there was none. */
fun copyCrashReport(context: Context): Boolean {
    val log = CrashLog(context)
    val report = log.last ?: return false
    context
        .getSystemService(ClipboardManager::class.java)
        .setPrimaryClip(ClipData.newPlainText("TenSeven Spaces crash", report))
    log.clear()
    return true
}
