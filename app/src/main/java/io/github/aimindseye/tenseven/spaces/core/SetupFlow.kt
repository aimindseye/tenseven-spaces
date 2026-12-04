package io.github.aimindseye.tenseven.spaces.core

/** The first-run setup on the personal side, one screen a step, in order. */
enum class SetupStep(
    val titleKey: String,
) {
    /** What a Work space is, and that no company manager is involved. */
    Welcome("welcome_title"),

    /** TenSeven colours or the phone's theme. */
    Look("appearance"),

    /** Android's own setup makes the work profile. */
    Make("make_title"),

    /** Play Store and Gmail are on; apps are added from the Work copy, which opens from here. */
    Ready("ready_title"),
}

/** Moves through [SetupStep]s. Pure, so the order and the skips are tested. */
object SetupFlow {
    /** Where setup opens: a phone that already has the Work space starts at Ready. */
    fun first(hasWorkSpace: Boolean): SetupStep = if (hasWorkSpace) SetupStep.Ready else SetupStep.Welcome

    /**
     * The step after [step]. Making the Work space cannot be skipped: until it exists, [SetupStep.Make] stays,
     * and once it exists that step is passed over. [SetupStep.Ready] is the last; finishing it leaves setup.
     */
    fun next(
        step: SetupStep,
        hasWorkSpace: Boolean,
    ): SetupStep =
        when (step) {
            SetupStep.Welcome -> SetupStep.Look
            SetupStep.Look, SetupStep.Make -> if (hasWorkSpace) SetupStep.Ready else SetupStep.Make
            SetupStep.Ready -> SetupStep.Ready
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
            SetupStep.Ready -> if (hasWorkSpace) SetupStep.Look else SetupStep.Make
        }

    /** "Step n of m", counted over every step. */
    fun number(step: SetupStep): Int = step.ordinal + 1

    val count: Int = SetupStep.entries.size
}
