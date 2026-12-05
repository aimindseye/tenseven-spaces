package io.github.aimindseye.tenseven.spaces.core

/** The TenSeven apps the Work space lets connect to their own copies, and Android's list for it, without Android. */
object ConnectedApps {
    /**
     * The apps that may connect to their own copy across the two sides while [WorkOption.CONNECTED_APPS] is
     * allowed. Each app must also ask for it (INTERACT_ACROSS_PROFILES), and the user approves it once in Settings.
     */
    val PACKAGES: Set<String> =
        setOf(
            "io.github.aimindseye.tenseven.calendar",
            "io.github.aimindseye.tenseven.tasks",
            "io.github.aimindseye.tenseven.notes",
        )

    /** True when [allowed] (Android's connected-apps list; null when none was set) leaves out one of [ours]. */
    fun leavesOut(
        allowed: Set<String>?,
        ours: Set<String>,
    ): Boolean = allowed == null || !allowed.containsAll(ours)

    /** Android's list after [ours] is let in or taken out; apps someone else let in stay as they are. */
    fun changeList(
        allowed: Set<String>?,
        ours: Set<String>,
        block: Boolean,
    ): Set<String> = if (block) allowed.orEmpty() - ours else allowed.orEmpty() + ours
}
