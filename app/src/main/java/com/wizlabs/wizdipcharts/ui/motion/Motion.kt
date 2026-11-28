package com.wizlabs.wizdipcharts.ui.motion

import android.animation.ValueAnimator
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Whether continuous (looping) animation may run right now: the window has focus,
 * system animations are on and Battery Saver is off. One-shot transitions still run.
 */
@Composable
fun motionAllowed(): Boolean {
    val context = LocalContext.current
    val focused = LocalWindowInfo.current.isWindowFocused
    val power = remember { context.getSystemService(Context.POWER_SERVICE) as? PowerManager }
    // Re-read on every focus change, so toggling Battery Saver in quick settings is picked up.
    return focused && animatorsEnabled(context) && power?.isPowerSaveMode != true
}

private fun animatorsEnabled(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= 26) ValueAnimator.areAnimatorsEnabled()
    else Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

/** Entrance: spring(0.78, 260), 28 dp rise, 45 ms stagger, index capped at 8. Runs in the layer phase only. */
fun Modifier.enterStagger(index: Int): Modifier = composed {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(30L + index.coerceAtMost(8) * 45L)
        a.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 260f))
    }
    graphicsLayer {
        alpha = a.value.coerceIn(0f, 1f)
        translationY = (1f - a.value) * 28.dp.toPx()
    }
}

/** Click with a press-in tween(90) and spring(0.5, 500) release; cards 0.96, icon buttons 0.90. */
fun Modifier.pressClick(scaleTo: Float = 0.96f, enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val s = animateFloatAsState(
        if (pressed) scaleTo else 1f,
        if (pressed) tween(90) else spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "press",
    )
    graphicsLayer { scaleX = s.value; scaleY = s.value }
        .clickable(interactionSource = source, indication = LocalIndication.current, enabled = enabled, onClick = onClick)
}

/**
 * Seconds of animation time, advanced at most [fps] times a second while [running], for [maxSeconds]
 * after each (re)start of [key], then it stops on a still frame. Read `.value` only inside a draw lambda.
 */
@Composable
fun rememberThrottledClock(running: Boolean, fps: Int = 30, key: Any? = null, maxSeconds: Float = 8f): State<Float> {
    val t = remember(key) { mutableFloatStateOf(0f) }
    LaunchedEffect(running, fps, key) {
        if (!running) return@LaunchedEffect
        val pause = (1000L / fps - 8L).coerceAtLeast(8L)
        var last = -1L
        while (t.floatValue < maxSeconds) {
            androidx.compose.runtime.withFrameNanos { now ->
                if (last >= 0) t.floatValue += ((now - last) / 1e9f).coerceAtMost(0.1f)
                last = now
            }
            delay(pause)
        }
    }
    return t
}
