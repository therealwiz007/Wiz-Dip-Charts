package com.wizlabs.wizdipcharts.ui.mascot

import com.wizlabs.wizdipcharts.engine.DipsyAction
import com.wizlabs.wizdipcharts.engine.DipsyExpression
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin

/**
 * Mutable pose, updated in place for every drawn frame (no allocation per frame). Every feature is a continuous
 * number, so an emotion change morphs over about 200 ms (eye height, brow angle, mouth curve, tilt ...).
 * Idle life (blink, breathe, glance, an idle beat every 8-15 s) is added on top and never stops by itself.
 */
class DipsyPose {
    // eyes
    var eyeH = 1f; var eyeW = 1f
    /** 0 = round eyes, 1 = happy ^ arcs. */
    var eyeArc = 0f
    var pupilDx = 0f; var pupilDy = 0f
    var blinkL = 1f; var blinkR = 1f
    // brows: angle > 0 = inner ends up (worried), < 0 = inner ends down (focused); raise moves both up
    var browAngle = 0f; var browRaise = 0f; var browRightExtra = 0f
    // mouth: smile -1 (frown) .. 1.2 (big smile); open 0..1
    var smile = 0.5f; var mouthOpen = 0f
    // body
    var tilt = 0f; var armsUp = 0f; var waveDeg = 0f; var chin = false
    var dx = 0f; var dy = 0f; var scaleX = 1f; var scaleY = 1f
    // extras (alpha 0..1)
    var blush = 0f; var sweat = 0f; var tear = 0f; var zz = 0f
    var markAlpha = 0f
    /** 1 = "!", 2 = "?". */
    var markType = 1
    var dropSpin = 0f; var sparkle = 0f

    // targets
    private var tEyeH = 1f; private var tEyeW = 1f; private var tEyeArc = 0f
    private var tPupilX = 0f; private var tPupilY = 0f
    private var tBrowAngle = 0f; private var tBrowRaise = 0f; private var tBrowRight = 0f
    private var tSmile = 0.5f; private var tOpen = 0f
    private var tTilt = 0f; private var tArms = 0f
    private var tBlush = 0f; private var tSweat = 0f; private var tTear = 0f; private var tZz = 0f; private var tMark = 0f
    private var tSquashY = 1f

    // idle schedule
    private var lastT = -1f
    private var seed = 0x2545F491
    private var nextBlink = -1f; private var blinkStart = -1f
    private var nextBeat = -1f; private var beatStart = -1f; private var beatType = 0
    /** Time the current one-shot action started (set by the composable when its play key changes). */
    var actionStart = -10f

    private fun rnd(): Float { seed = seed xor (seed shl 13); seed = seed xor (seed ushr 17); seed = seed xor (seed shl 5); return ((seed ushr 8) and 0xFFFF) / 65535f }

    private fun setTargets(e: DipsyExpression) {
        tEyeH = 1f; tEyeW = 1f; tEyeArc = 0f; tPupilX = 0f; tPupilY = 0f
        tBrowAngle = 0f; tBrowRaise = 0f; tBrowRight = 0f; tSmile = 0.5f; tOpen = 0f; tTilt = 0f; tArms = 0f
        tBlush = 0f; tSweat = 0f; tTear = 0f; tZz = 0f; tMark = 0f; tSquashY = 1f; chin = false
        when (e) {
            DipsyExpression.NEUTRAL -> Unit
            DipsyExpression.HAPPY -> { tSmile = 1f; tOpen = 0.2f; tBrowRaise = 0.3f; tBlush = 0.5f }
            DipsyExpression.EXCITED -> { tEyeArc = 1f; tSmile = 1.2f; tOpen = 0.7f; tBrowRaise = 0.8f; tArms = 0.9f; tBlush = 0.6f }
            DipsyExpression.PROUD -> { tEyeArc = 1f; tSmile = 1f; tBrowRaise = 0.2f; tTilt = -3f; tBlush = 0.3f }
            DipsyExpression.CURIOUS -> { tEyeH = 1.15f; tEyeW = 1.1f; tBrowRaise = 0.3f; tBrowRight = 0.8f; tTilt = 7f; tSmile = 0.1f; tPupilX = 1.2f; tMark = 0.85f; markType = 2 }
            DipsyExpression.FOCUSED -> { tEyeH = 0.45f; tEyeW = 1.25f; tBrowAngle = -0.8f; tSmile = 0f }
            DipsyExpression.THINKING -> { tPupilX = 1.2f; tPupilY = -1.4f; tBrowRaise = 0.4f; tBrowRight = 0.6f; tSmile = 0.1f; tTilt = -5f; chin = true }
            DipsyExpression.SURPRISED -> { tEyeH = 1.5f; tEyeW = 1.3f; tBrowRaise = 1f; tOpen = 1f; tSmile = 0f; tMark = 1f; markType = 1 }
            DipsyExpression.WORRIED -> { tBrowAngle = 1f; tBrowRaise = 0.4f; tSmile = -0.9f; tPupilY = 1f; tSweat = 1f }
            DipsyExpression.SAD -> { tBrowAngle = 0.9f; tBrowRaise = -0.2f; tSmile = -1f; tEyeH = 0.8f; tTear = 1f; tTilt = 4f; tSquashY = 0.97f }
            DipsyExpression.SLEEPY -> { tEyeH = 0.12f; tBrowRaise = -0.5f; tSmile = 0f; tOpen = 0.3f; tZz = 1f; tTilt = 6f; tSquashY = 0.98f }
        }
    }

    /** Sets every field for [expression] + [action] at animation time [t] seconds. [still] freezes all loops. */
    fun update(expression: DipsyExpression, action: DipsyAction, t: Float, still: Boolean) {
        setTargets(expression)
        var dt = if (lastT < 0f || t < lastT) 0f else t - lastT
        if (t < lastT) { nextBlink = -1f; blinkStart = -1f; nextBeat = -1f; beatStart = -1f }
        lastT = t
        val k = if (still) 1f else 1f - exp(-dt / 0.075f)
        eyeH += (tEyeH - eyeH) * k; eyeW += (tEyeW - eyeW) * k; eyeArc += (tEyeArc - eyeArc) * k
        pupilDx += (tPupilX - pupilDx) * k; pupilDy += (tPupilY - pupilDy) * k
        browAngle += (tBrowAngle - browAngle) * k; browRaise += (tBrowRaise - browRaise) * k; browRightExtra += (tBrowRight - browRightExtra) * k
        smile += (tSmile - smile) * k; mouthOpen += (tOpen - mouthOpen) * k
        tilt += (tTilt - tilt) * k; armsUp += (tArms - armsUp) * k
        blush += (tBlush - blush) * k; sweat += (tSweat - sweat) * k; tear += (tTear - tear) * k; zz += (tZz - zz) * k; markAlpha += (tMark - markAlpha) * k
        scaleY += (tSquashY - scaleY) * k

        blinkL = 1f; blinkR = 1f; dx = 0f; dy = 0f; scaleX = 1f; waveDeg = 0f; dropSpin = 0f; sparkle = 0f
        if (still) { if (action == DipsyAction.SPARKLE) sparkle = 0.8f; if (action == DipsyAction.WAVE) waveDeg = 20f; scaleX = 1f; return }

        // idle life: breathe, blink every 3-5 s, glance, and a small beat every 8-15 s
        val breathe = 0.015f * sin(t * (if (expression == DipsyExpression.SLEEPY) 1.2f else 2.3f))
        scaleX = 1f + breathe; scaleY += breathe
        dy = sin(t * 2.3f) * 0.8f
        if (nextBlink < 0f) nextBlink = t + 3f + rnd() * 2f
        if (blinkStart < 0f && t >= nextBlink && expression != DipsyExpression.SLEEPY) blinkStart = t
        if (blinkStart >= 0f) {
            val p = (t - blinkStart) / 0.14f
            if (p >= 1f) { blinkStart = -1f; nextBlink = t + 3f + rnd() * 2f } else { val b = 1f - 0.9f * sin(PI.toFloat() * p); blinkL = b; blinkR = b }
        }
        if (nextBeat < 0f) nextBeat = t + 8f + rnd() * 7f
        if (beatStart < 0f && t >= nextBeat) { beatStart = t; beatType = (rnd() * 3f).toInt().coerceAtMost(2) }
        if (beatStart >= 0f) {
            val d = if (beatType == 0) 1.4f else 0.9f
            val p = (t - beatStart) / d
            if (p >= 1f) { beatStart = -1f; nextBeat = t + 8f + rnd() * 7f } else {
                val s = sin(PI.toFloat() * p)
                when (beatType) {
                    0 -> pupilDx += sin(p * 2f * PI.toFloat()) * 2.2f          // look around
                    1 -> { armsUp = maxOf(armsUp, 0.7f * s); scaleY += 0.025f * s }    // stretch
                    else -> dropSpin = p                                        // fiddle with the drop
                }
            }
        }
        if (expression == DipsyExpression.EXCITED) dy -= abs(sin(t * 5.5f)) * 2.5f
        if (expression == DipsyExpression.SLEEPY) dy += sin(t * 1.2f) * 0.8f
        if (expression == DipsyExpression.THINKING) pupilDx += sin(t * 0.9f) * 0.5f
        if (expression == DipsyExpression.WORRIED) dx = sin(t * 13f) * 0.35f

        // one-shot action (restarted by the composable when its play key changes) and persistent wave
        val u = t - actionStart
        when (action) {
            DipsyAction.WAVE -> waveDeg = 20f + sin(t * 7f) * 16f
            DipsyAction.DIP -> if (u in 0f..0.3f) dy += sin(u / 0.3f * PI.toFloat()) * 6f
            DipsyAction.SHAKE -> if (u in 0f..0.24f) dx += sin(u / 0.24f * 3f * 2f * PI.toFloat()) * 2.4f
            DipsyAction.SPARKLE -> if (u in 0f..0.42f) sparkle = sin(u / 0.42f * PI.toFloat())
            DipsyAction.HOP -> if (u in 0f..0.42f) dy -= sin(u / 0.42f * PI.toFloat()) * 7f
            DipsyAction.WINK -> if (u in 0f..0.3f) blinkL = 1f - 0.92f * sin(u / 0.3f * PI.toFloat())
            DipsyAction.GIGGLE -> if (u in 0f..0.4f) { val g = sin(u / 0.4f * 3f * PI.toFloat()); scaleY += 0.06f * g; scaleX -= 0.04f * g; sparkle = 0.5f }
            DipsyAction.SPIN_DROP -> if (u in 0f..0.5f) dropSpin = u / 0.5f
            DipsyAction.NONE -> Unit
        }
    }
}
