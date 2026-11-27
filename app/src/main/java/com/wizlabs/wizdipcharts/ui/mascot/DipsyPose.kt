package com.wizlabs.wizdipcharts.ui.mascot

import com.wizlabs.wizdipcharts.engine.DipsyAction
import com.wizlabs.wizdipcharts.engine.DipsyExpression
import kotlin.math.PI
import kotlin.math.sin

enum class Eyes { DOTS, ARCS, NARROW, CLOSED }
enum class Mouth { SMILE, BIG_SMILE, FLAT, FROWN, O }

/** Mutable pose, updated in place for every drawn frame (no allocation per frame). */
class DipsyPose {
    var eyes = Eyes.DOTS
    var mouth = Mouth.SMILE
    var eyeOpen = 1f
    var pupilDx = 0f
    var pupilDy = 0f
    /** Degrees the right arm lifts. */
    var waveDeg = 0f
    var handOnChin = false
    /** Body offset in 100-unit box coordinates. */
    var dx = 0f
    var dy = 0f
    /** 0..1 sparkle on the drop. */
    var sparkle = 0f

    /** Sets every field for [expression] + [action] at animation time [t] seconds. [still] freezes all loops. */
    fun update(expression: DipsyExpression, action: DipsyAction, t: Float, still: Boolean) {
        val tt = if (still) 0f else t
        eyes = when (expression) {
            DipsyExpression.PROUD -> Eyes.ARCS
            DipsyExpression.SLEEPY -> Eyes.CLOSED
            DipsyExpression.FOCUSED -> Eyes.NARROW
            else -> Eyes.DOTS
        }
        mouth = when (expression) {
            DipsyExpression.HAPPY, DipsyExpression.PROUD -> Mouth.BIG_SMILE
            DipsyExpression.NEUTRAL -> Mouth.SMILE
            DipsyExpression.WORRIED -> Mouth.FROWN
            DipsyExpression.SLEEPY -> Mouth.O
            else -> Mouth.FLAT
        }
        eyeOpen = if (still || expression == DipsyExpression.SLEEPY) 1f else if (tt % 3.6f > 3.48f) 0.1f else 1f
        pupilDx = 0f
        pupilDy = when (expression) { DipsyExpression.THINKING -> -1.4f; DipsyExpression.WORRIED -> 1f; else -> 0f }
        handOnChin = expression == DipsyExpression.THINKING
        waveDeg = if (action == DipsyAction.WAVE) (if (still) 20f else 20f + sin(tt * 7f) * 16f) else 0f
        dx = 0f; dy = 0f; sparkle = 0f
        if (!still) when (action) {
            DipsyAction.DIP -> dy = if (tt < 0.3f) sin(tt / 0.3f * PI.toFloat()) * 6f else 0f
            DipsyAction.SHAKE -> dx = if (tt < 0.24f) sin(tt / 0.24f * 3f * 2f * PI.toFloat()) * 2.4f else 0f
            DipsyAction.SPARKLE -> sparkle = if (tt < 0.42f) sin(tt / 0.42f * PI.toFloat()) else 0f
            DipsyAction.HOP -> dy = if (tt < 0.42f) -sin(tt / 0.42f * PI.toFloat()) * 7f else 0f
            else -> Unit
        } else if (action == DipsyAction.SPARKLE) sparkle = 0.8f
        if (expression == DipsyExpression.SLEEPY && !still) dy = sin(tt * 1.6f) * 0.8f
    }
}
