package io.github.aimindseye.tenseven.spaces.core

/** The first-run setup, in order. */
enum class SetupStep(
    val titleKey: String,
) {
    /** What a Work space is, and that no company manager is involved. */
    Welcome("welcome_title"),

    /** TenSeven colours or the phone's theme. */
    Look("appearance"),

    /** Android's own setup makes the work profile. */
    Make("work_space"),

    /** Play Store and Gmail are on; add more apps. */
    Apps("apps_title"),

    /** What to do next. */
    Done("done_title"),
}

/** Moves through [SetupStep]s. Pure, so the order and the skips are tested. */
object SetupFlow {
    /** Where setup opens: a phone that already has the Work space starts at its apps. */
    fun first(hasWorkSpace: Boolean): SetupStep = if (hasWorkSpace) SetupStep.Apps else SetupStep.Welcome

    /**
     * The step after [step]. Making the Work space cannot be skipped: until it exists, [SetupStep.Make] stays,
     * and once it exists that step is passed over.
     */
    fun next(
        step: SetupStep,
        hasWorkSpace: Boolean,
    ): SetupStep =
        when (step) {
            SetupStep.Welcome -> SetupStep.Look
            SetupStep.Look -> if (hasWorkSpace) SetupStep.Apps else SetupStep.Make
            SetupStep.Make -> if (hasWorkSpace) SetupStep.Apps else SetupStep.Make
            SetupStep.Apps -> SetupStep.Done
            SetupStep.Done -> SetupStep.Done
        }

    /** The step before [step], or null at the start (Back then leaves setup). */
    fun previous(
        step: SetupStep,
        hasWorkSpace: Boolean,
    ): SetupStep? =
        when (step) {
            SetupStep.Welcome -> null
            SetupStep.Look -> SetupStep.Welcome
            SetupStep.Make -> SetupStep.Look
            SetupStep.Apps -> if (hasWorkSpace) SetupStep.Look else SetupStep.Make
            SetupStep.Done -> SetupStep.Apps
        }

    /** "Step n of m", counted over every step. */
    fun number(step: SetupStep): Int = step.ordinal + 1

    val count: Int = SetupStep.entries.size
}
