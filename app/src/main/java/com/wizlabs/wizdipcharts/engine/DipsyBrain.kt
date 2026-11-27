package com.wizlabs.wizdipcharts.engine

/** Dipsy's faces. Pure Kotlin, no Android types, so the mapping is unit-tested. */
enum class DipsyExpression { NEUTRAL, HAPPY, PROUD, FOCUSED, SLEEPY, WORRIED, THINKING }

/** What Dipsy does while showing the face. One-shot actions last 420 ms at most. */
enum class DipsyAction { NONE, WAVE, DIP, SHAKE, SPARKLE, HOP }

/** App events Dipsy reacts to (handoff section 14). */
sealed interface DipsyEvent {
    data object FirstRun : DipsyEvent
    data object ResultCalculated : DipsyEvent
    data object DipOutOfRange : DipsyEvent
    data object Copied : DipsyEvent
    data object NoDipsToday : DipsyEvent
    data object FindChartHelp : DipsyEvent
    data object NoChartMatch : DipsyEvent
    data object YesterdaySaved : DipsyEvent
}

data class DipsyMood(val expression: DipsyExpression, val action: DipsyAction, val line: String, val durationMs: Int = 0)

object DipsyBrain {
    /** Longest speech line Dipsy may use. */
    const val MAX_LINE = 50

    fun react(e: DipsyEvent): DipsyMood = when (e) {
        DipsyEvent.FirstRun -> DipsyMood(DipsyExpression.HAPPY, DipsyAction.WAVE, "Let's set up your tanks.")
        DipsyEvent.ResultCalculated -> DipsyMood(DipsyExpression.PROUD, DipsyAction.DIP, "", 300)
        DipsyEvent.DipOutOfRange -> DipsyMood(DipsyExpression.WORRIED, DipsyAction.SHAKE, "That dip is above this tank's max.", 240)
        DipsyEvent.Copied -> DipsyMood(DipsyExpression.PROUD, DipsyAction.SPARKLE, "Copied.", 420)
        DipsyEvent.NoDipsToday -> DipsyMood(DipsyExpression.SLEEPY, DipsyAction.NONE, "No dips yet today.")
        DipsyEvent.FindChartHelp -> DipsyMood(DipsyExpression.THINKING, DipsyAction.NONE, "Match the tank size from your chart sheet.")
        DipsyEvent.NoChartMatch -> DipsyMood(DipsyExpression.WORRIED, DipsyAction.NONE, "No chart matches those readings.")
        DipsyEvent.YesterdaySaved -> DipsyMood(DipsyExpression.HAPPY, DipsyAction.HOP, "Yesterday's stock is saved.", 420)
    }
}
