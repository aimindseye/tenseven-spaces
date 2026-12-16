package io.github.aimindseye.tenseven.spaces.core

/** Where the Work space stands, seen from the personal side. */
enum class SpaceState { NotAllowed, None, On, Paused }

/**
 * The Work space's own options, set by TenSeven Spaces inside it as the profile owner. Each starts as Allowed
 * and only the user changes it, on the options screen inside the Work space.
 */
enum class WorkOption(
    val key: String,
) {
    /** Copying text from a work app and pasting it in a personal app (Android's cross-profile copy). */
    COPY_OUT("option_copy"),

    /** Sharing from a personal app into a work app (the Work tab in the share sheet). */
    SHARE_IN("option_share"),

    /** Screenshots and screen recordings of work apps. */
    SCREENSHOTS("option_screenshots"),

    /**
     * Apps in Work connected to their own personal copies (Android's connected work and personal apps), such as
     * TenSeven Calendar, Tasks and Notes showing Work items on the personal side and sharing them with Cosgrove.
     */
    CONNECTED_APPS("option_connected"),
}

/**
 * An app the user can add to the Work space; [fromPlay] when the personal copy came from the Play Store, and [apks]
 * its files on the phone, for copying one that did not.
 */
data class AppChoice(
    val packageName: String,
    val label: String,
    val fromPlay: Boolean = false,
    val apks: List<String> = emptyList(),
)

/** Where adding an app stands, with the line the Added screen shows under it. */
enum class AddResult(
    val key: String,
) {
    /** In Work now: a phone app turned on or shown, or a copy the user confirmed. */
    Added("added_one"),

    /** From the Play Store: installed from the work Play Store, which a tap opens on the app's page. */
    OnPlay("on_play"),

    /** Being copied into Work: Android asks the user to confirm the install. */
    Confirming("copy_wait"),

    Failed("not_added"),
}

/** What adding [app] to the Work space came to. */
data class AddOutcome(
    val app: AppChoice,
    val result: AddResult,
)

/** What TenSeven Spaces does with the Work space, without Android, so it can be tested. */
object WorkSpace {
    /**
     * Turned on inside a new Work space without asking, because a work account needs them: Play Store (to install
     * and update work apps) and Gmail. Both are system apps on a phone with Google services; a phone without them
     * just skips them.
     */
    val DEFAULT_WORK_APPS: List<String> = listOf("com.android.vending", "com.google.android.gm")

    /** Offered first when adding apps, in this order: what a work account usually needs next. */
    val SUGGESTED_WORK_APPS: List<String> =
        listOf(
            "com.google.android.calendar",
            "com.google.android.contacts",
            "com.google.android.apps.docs",
            "com.google.android.apps.meetings",
            "com.microsoft.office.outlook",
            "com.microsoft.teams",
        )

    fun state(
        hasWorkSpace: Boolean,
        paused: Boolean,
        allowed: Boolean,
    ): SpaceState =
        when {
            hasWorkSpace && paused -> SpaceState.Paused
            hasWorkSpace -> SpaceState.On
            allowed -> SpaceState.None
            else -> SpaceState.NotAllowed
        }

    /** The line under the title for [state]. */
    fun detailKey(state: SpaceState): String =
        when (state) {
            SpaceState.NotAllowed -> "not_allowed"
            SpaceState.None -> "intro"
            SpaceState.On -> "ready"
            SpaceState.Paused -> "paused"
        }

    /**
     * Apps the user can still add: not TenSeven Spaces itself, not already in Work, one row per app. The
     * [SUGGESTED_WORK_APPS] come first in their order, then the rest by name.
     */
    fun addable(
        apps: List<AppChoice>,
        ownPackage: String,
        inWork: Set<String>,
    ): List<AppChoice> =
        apps
            .filter { it.packageName != ownPackage && it.packageName !in inWork }
            .distinctBy { it.packageName }
            .sortedWith(
                compareBy<AppChoice> { suggestionRank(it.packageName) }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label },
            )

    /**
     * The apps to hide in a new Work space: what Android put there on its own (Contacts, Files and the like),
     * leaving [DEFAULT_WORK_APPS] and TenSeven Spaces itself.
     */
    fun extrasToHide(
        inWork: Set<String>,
        ownPackage: String,
    ): Set<String> = inWork - DEFAULT_WORK_APPS.toSet() - ownPackage

    /**
     * How an app gets into Work once turning it on (a phone app, hidden or turned off here) did not work: from the
     * work Play Store when the personal copy came from there, so it keeps updating, else copied from its files.
     */
    fun route(
        app: AppChoice,
        turnedOn: Boolean,
    ): AddResult =
        when {
            turnedOn -> AddResult.Added
            app.fromPlay -> AddResult.OnPlay
            app.apks.isNotEmpty() -> AddResult.Confirming
            else -> AddResult.Failed
        }

    /** Whether [packageName] is one of the [SUGGESTED_WORK_APPS], shown under their own heading. */
    fun isSuggested(packageName: String): Boolean = packageName in SUGGESTED_WORK_APPS

    /** The ticked apps after the user ticks or unticks [packageName]. */
    fun toggle(
        ticked: Set<String>,
        packageName: String,
    ): Set<String> = if (packageName in ticked) ticked - packageName else ticked + packageName

    /**
     * Whether the Work copy opens on adding apps: when the personal side opened it (the referrer is this app),
     * not when the user tapped its briefcase icon in the launcher.
     */
    fun opensOnAdd(
        referrer: String?,
        ownPackage: String,
    ): Boolean = referrer == ownPackage

    private fun suggestionRank(packageName: String): Int =
        SUGGESTED_WORK_APPS.indexOf(packageName).let { if (it < 0) SUGGESTED_WORK_APPS.size else it }

    /** The options screen's line for [option]: its name and Allowed or Blocked. */
    fun optionValueKey(blocked: Boolean): String = if (blocked) "blocked" else "allowed"

    /** The selection after Up or Down, kept on the list. */
    fun move(
        selected: Int,
        delta: Int,
        size: Int,
    ): Int = if (size == 0) 0 else (selected + delta).coerceIn(0, size - 1)
}
