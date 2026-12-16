package io.github.aimindseye.tenseven.spaces.platform

import android.content.Context
import android.os.Build
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Keeps the last crash on this phone only, in the app's private preferences, so the user can copy it and send it
 * when they choose. Nothing is sent anywhere by the app.
 */
class CrashLog(
    context: Context,
) {
    private val preferences = context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    /** The last crash's report, or null when there is none. */
    val last: String? get() = preferences.getString(KEY_REPORT, null)

    fun clear() {
        preferences.edit().remove(KEY_REPORT).apply()
    }

    /** Records [error] at once (the process is about to end), short enough to paste in a message. */
    fun record(
        error: Throwable,
        inWork: Boolean,
        version: String,
    ) {
        val trace = StringWriter().also { error.printStackTrace(PrintWriter(it)) }.toString()
        val report =
            "TenSeven Spaces $version · Android ${Build.VERSION.RELEASE} · ${Build.MODEL} · " +
                (if (inWork) "Work" else "personal") + "\n" + trace.take(MAX_REPORT)
        preferences.edit().putString(KEY_REPORT, report).commit() // NOSONAR: written now, the process is about to end
    }

    /** Catches any crash in this process, records it, then lets Android end the app as before. */
    fun install(
        inWork: () -> Boolean,
        version: String,
    ) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { record(error, runCatching(inWork).getOrDefault(false), version) }
            previous?.uncaughtException(thread, error)
        }
    }

    private companion object {
        const val NAME = "crash"
        const val KEY_REPORT = "report"
        const val MAX_REPORT = 6000
    }
}
