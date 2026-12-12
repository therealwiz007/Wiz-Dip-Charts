package com.wizlabs.wizdipcharts.engine

/** Dipsy's idle-cost rule (PLAN 6: decorative loops stop after 20-30 s untouched). Pure Kotlin, unit-tested. */
object DipsyIdle {
    /** The alive loop (12 fps) gives way to one still frame this long after the last touch or event. */
    const val STILL_AFTER_MS = 20_000L

    /** True when the loop should be stopped: no touch, reaction or screen event for [STILL_AFTER_MS]. */
    fun shouldBeStill(lastWakeMs: Long, nowMs: Long): Boolean = nowMs - lastWakeMs >= STILL_AFTER_MS

    /** Touch pokes closer together than this are ignored (keeps the wake signal to about 1 write a second). */
    const val POKE_GAP_MS = 1_000L
    fun shouldPoke(lastPokeMs: Long, nowMs: Long): Boolean = nowMs - lastPokeMs >= POKE_GAP_MS
}
