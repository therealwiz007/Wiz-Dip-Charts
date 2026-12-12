package com.wizlabs.wizdipcharts.ui.main

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.wizlabs.wizdipcharts.ui.motion.motionAllowed
import com.wizlabs.wizdipcharts.ui.theme.Pal
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private const val TICK_MS = 84L           // ~12 fps: liveliness contract caps hero idle motion at 15 fps
private const val SETTLE_AFTER_MS = 4000L // the ripple from a change calms to a gentle idle wave after this
private const val IDLE_AMP = 0.3f

/**
 * Capsule tank in steel. The fuel (in the product colour) rises to [level] with a spring and a signal-orange
 * surface line; the ripple calms to a gentle idle wave (15 fps) a few seconds after each change; it stops with reduce-motion,
 * Battery Saver or an unfocused window. Paths and brushes are built once per size; animation only invalidates the draw phase.
 */
@Composable
internal fun GaugeHero(level: Float, fuel: Color, pal: Pal, error: Boolean, modifier: Modifier = Modifier) {
    val target = level.coerceIn(0f, 1f)
    val lv = remember { Animatable(0f) }
    val amp = remember { Animatable(0f) }
    val phase = remember { mutableFloatStateOf(0f) }
    val errorState = rememberUpdatedState(error)
    val allowed = motionAllowed()

    LaunchedEffect(target, allowed) {
        if (allowed) lv.animateTo(target, spring(dampingRatio = 0.7f, stiffness = 80f)) else lv.snapTo(target)
    }
    LaunchedEffect(target, allowed) {
        if (!allowed) { amp.snapTo(0f); return@LaunchedEffect }
        launch {
            amp.animateTo(1f, tween(400))
            delay(SETTLE_AFTER_MS)
            amp.animateTo(IDLE_AMP, tween(1800, easing = LinearEasing))
        }
        // The idle wave runs 20 s after each change or touch, then holds one still frame (decorative loop, PLAN 6).
        androidx.compose.runtime.snapshotFlow { com.wizlabs.wizdipcharts.ui.mascot.DipsyWake.stamp }.collectLatest {
            val start = System.nanoTime()
            val until = start + com.wizlabs.wizdipcharts.engine.DipsyIdle.STILL_AFTER_MS * 1_000_000L
            while (System.nanoTime() < until) {
                androidx.compose.runtime.withFrameNanos { now -> phase.floatValue = ((now - start) / 1_000_000L).toFloat() / 1000f }
                delay(TICK_MS - 8L)
            }
        }
    }

    Spacer(
        modifier.drawWithCache {
            val w = size.width
            val top = 14.dp.toPx()
            val h = size.height - top
            val wall = 3.dp.toPx()
            val r = h / 2f
            val shell = Path().apply { addRoundRect(RoundRect(0f, top, w, top + h, CornerRadius(r))) }
            val fillBrush = Brush.verticalGradient(listOf(fuel, fuel.copy(alpha = 0.78f)), startY = top, endY = top + h)
            val sheen = Brush.verticalGradient(listOf(Color.White.copy(alpha = if (pal.dark) 0.10f else 0.22f), Color.Transparent), startY = top, endY = top + h * 0.45f)
            val front = Path(); val back = Path(); val line = Path()
            val maxAmp = 4.dp.toPx()
            val rodX = w * 0.5f
            val hatchW = 26.dp.toPx()
            val tick = 6.dp.toPx()
            val dot = 5.dp.toPx()

            fun wave(p: Path, surface: Float, a: Float, ph: Float, k: Float, ln: Path? = null) {
                p.reset(); ln?.reset()
                p.moveTo(0f, top + h)
                val n = 28
                for (i in 0..n) {
                    val x = w * i / n
                    val y = surface + a * sin((x / w) * k * 2f * PI.toFloat() + ph)
                    p.lineTo(x, y)
                    if (ln != null) { if (i == 0) ln.moveTo(x, y) else ln.lineTo(x, y) }
                }
                p.lineTo(w, top + h)
                p.close()
            }

            onDrawBehind {
                val l = lv.value.coerceIn(0f, 1.02f)
                val t = phase.floatValue
                val edge = (sin(l.coerceIn(0f, 1f) * PI.toFloat()) * 0.7f + 0.3f)
                val a = maxAmp * amp.value * edge
                val surface = top + h * (1f - l)

                drawRoundRect(pal.steel, Offset(rodX - hatchW / 2, top - 7.dp.toPx()), Size(hatchW, 9.dp.toPx()), CornerRadius(3.dp.toPx()))
                clipPath(shell) {
                    drawRect(pal.surfaceHi)
                    if (l > 0.001f) {
                        wave(back, surface - a * 0.4f, a * 0.8f, -t * 2.1f + 1.7f, 1.15f)
                        drawPath(back, fuel.copy(alpha = 0.35f))
                        wave(front, surface, a, t * 2.6f, 1.6f, line)
                        drawPath(front, fillBrush)
                        drawPath(line, pal.primary, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                    }
                    drawRect(sheen)
                    for (i in 1..9) {
                        val y = top + h * i / 10f
                        val len = if (i == 5) tick * 1.8f else tick
                        drawLine(pal.text.copy(alpha = 0.22f), Offset(w - r * 0.35f - len, y), Offset(w - r * 0.35f, y), 1.dp.toPx())
                    }
                }
                drawPath(shell, if (errorState.value) pal.bad else pal.steel, style = Stroke(wall))
                drawLine(pal.steel, Offset(rodX, top - 10.dp.toPx()), Offset(rodX, top + h - wall), 2.dp.toPx(), cap = StrokeCap.Round)
                if (l > 0.001f) {
                    val my = surface + a * sin((rodX / w) * 1.6f * 2f * PI.toFloat() + t * 2.6f)
                    drawCircle(pal.surface, dot + 1.5.dp.toPx(), Offset(rodX, my))
                    drawCircle(pal.primary, dot, Offset(rodX, my))
                }
            }
        },
    )
}
