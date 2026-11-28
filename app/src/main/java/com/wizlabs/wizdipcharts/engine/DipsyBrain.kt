package com.wizlabs.wizdipcharts.engine

/** Dipsy's faces: 11 emotions. Pure Kotlin, no Android types, so the mapping is unit-tested. */
enum class DipsyExpression { NEUTRAL, HAPPY, EXCITED, PROUD, CURIOUS, FOCUSED, THINKING, SURPRISED, WORRIED, SAD, SLEEPY }

/** What Dipsy does while showing the face. One-shot actions last 600 ms at most. */
enum class DipsyAction { NONE, WAVE, DIP, SHAKE, SPARKLE, HOP, WINK, GIGGLE, SPIN_DROP }

/** App events Dipsy reacts to (handoff section 14 + liveliness contract). */
sealed interface DipsyEvent {
    data object FirstRun : DipsyEvent
    /** A valid result; [fill] is 0..1 of the tank capacity. */
    data class ResultCalculated(val fill: Float) : DipsyEvent
    data object DipOutOfRange : DipsyEvent
    data object InvalidInput : DipsyEvent
    /** Nothing typed yet. */
    data object Waiting : DipsyEvent
    data object Copied : DipsyEvent
    data object Shared : DipsyEvent
    data object NoDipsToday : DipsyEvent
    data object FindChartHelp : DipsyEvent
    data object NoChartMatch : DipsyEvent
    data object YesterdaySaved : DipsyEvent
}

data class DipsyMood(val expression: DipsyExpression, val action: DipsyAction, val line: String, val durationMs: Int = 0)

object DipsyBrain {
    /** Longest speech line Dipsy may use. */
    const val MAX_LINE = 50
    /** Fill at or above this counts as "near full" (surprised). */
    const val NEAR_FULL = 0.9f

    fun react(e: DipsyEvent): DipsyMood = when (e) {
        DipsyEvent.FirstRun -> DipsyMood(DipsyExpression.HAPPY, DipsyAction.WAVE, "Let's set up your tanks.")
        // Main screen: no speech line; Dipsy dips into the tank and shows how the result feels.
        is DipsyEvent.ResultCalculated ->
            if (e.fill >= NEAR_FULL) DipsyMood(DipsyExpression.SURPRISED, DipsyAction.DIP, "", 300)
            else DipsyMood(DipsyExpression.HAPPY, DipsyAction.DIP, "", 300)
        DipsyEvent.DipOutOfRange -> DipsyMood(DipsyExpression.WORRIED, DipsyAction.SHAKE, "That dip is above this tank's max.", 240)
        DipsyEvent.InvalidInput -> DipsyMood(DipsyExpression.WORRIED, DipsyAction.NONE, "")
        DipsyEvent.Waiting -> DipsyMood(DipsyExpression.CURIOUS, DipsyAction.NONE, "")
        DipsyEvent.Copied -> DipsyMood(DipsyExpression.PROUD, DipsyAction.SPARKLE, "Copied.", 420)
        DipsyEvent.Shared -> DipsyMood(DipsyExpression.EXCITED, DipsyAction.SPARKLE, "", 420)
        DipsyEvent.NoDipsToday -> DipsyMood(DipsyExpression.SLEEPY, DipsyAction.NONE, "No dips yet today.")
        DipsyEvent.FindChartHelp -> DipsyMood(DipsyExpression.THINKING, DipsyAction.NONE, "Match the tank size from your chart sheet.")
        DipsyEvent.NoChartMatch -> DipsyMood(DipsyExpression.SAD, DipsyAction.NONE, "No chart matches those readings.")
        DipsyEvent.YesterdaySaved -> DipsyMood(DipsyExpression.HAPPY, DipsyAction.HOP, "Yesterday's stock is saved.", 420)
    }

    /** Tap reactions pool (4): each tap shows a different one, then Dipsy settles back. */
    val tapPool: List<DipsyMood> = listOf(
        DipsyMood(DipsyExpression.HAPPY, DipsyAction.WINK, "", 300),
        DipsyMood(DipsyExpression.EXCITED, DipsyAction.GIGGLE, "", 400),
        DipsyMood(DipsyExpression.CURIOUS, DipsyAction.SPIN_DROP, "", 500),
        DipsyMood(DipsyExpression.HAPPY, DipsyAction.WAVE, "", 600),
    )

    fun tapReaction(tapCount: Int): DipsyMood = tapPool[Math.floorMod(tapCount - 1, tapPool.size)]
}
