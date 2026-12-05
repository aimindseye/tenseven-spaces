package io.github.aimindseye.tenseven.spaces.core

/**
 * Which apps the Work space lets connect to their own copies on the personal side (Android's connected work and
 * personal apps), without Android. Allowed means every app in Work, TenSeven Calendar, Tasks and Notes always among
 * them; each app must still ask for it (INTERACT_ACROSS_PROFILES), and the user approves each one in Settings.
 */
object ConnectedApps {
    /** TenSeven's own apps, listed even before they are added to Work, so they work as soon as they are. */
    val TENSEVEN: Set<String> =
        setOf(
            "io.github.aimindseye.tenseven.calendar",
            "io.github.aimindseye.tenseven.tasks",
            "io.github.aimindseye.tenseven.notes",
        )

    /** Android's list while the option is allowed: TenSeven's apps and every app in Work. */
    fun allowedList(inWork: Set<String>): Set<String> = TENSEVEN + inWork

    /** True when Android's list (null when none was set) does not include TenSeven's apps: the option is off. */
    fun isBlocked(allowed: Set<String>?): Boolean = allowed == null || !allowed.containsAll(TENSEVEN)
}
