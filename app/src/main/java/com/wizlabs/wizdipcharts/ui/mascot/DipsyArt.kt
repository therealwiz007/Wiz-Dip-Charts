package com.wizlabs.wizdipcharts.ui.mascot

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.cos
import kotlin.math.max

/**
 * Dipsy geometry in a 100×100 unit box (same numbers as store-assets/mascot/dipsy.svg): a brass dipstick with orange
 * cm ticks, a round head with eyebrows, an orange cap band, mitten hands and a drop at the tip.
 * Paths, brushes and strokes are built once; drawing allocates nothing.
 */
class DipsyArt {
    private val drop = Path().apply {
        moveTo(50f, 86f); cubicTo(52f, 90f, 55f, 93f, 55f, 95.5f); cubicTo(55f, 98.3f, 52.8f, 100f, 50f, 100f)
        cubicTo(47.2f, 100f, 45f, 98.3f, 45f, 95.5f); cubicTo(45f, 93f, 48f, 90f, 50f, 86f); close()
    }
    private val sweatDrop = Path().apply { moveTo(0f, -3f); cubicTo(1.6f, -1f, 2.2f, 0.6f, 0f, 2f); cubicTo(-2.2f, 0.6f, -1.6f, -1f, 0f, -3f); close() }
    private val star = Path().apply {
        moveTo(0f, -5f); quadraticTo(0.8f, -0.8f, 5f, 0f); quadraticTo(0.8f, 0.8f, 0f, 5f)
        quadraticTo(-0.8f, 0.8f, -5f, 0f); quadraticTo(-0.8f, -0.8f, 0f, -5f); close()
    }
    private val mouth = Path()
    private val arc = Path()
    private val zPath = Path().apply { moveTo(-2.4f, -2.4f); lineTo(2.4f, -2.4f); lineTo(-2.4f, 2.4f); lineTo(2.4f, 2.4f) }
    private val qMark = Path().apply { moveTo(-2.6f, -2f); quadraticTo(-2.6f, -5.5f, 0f, -5.5f); quadraticTo(2.6f, -5.5f, 2.6f, -2.8f); quadraticTo(2.6f, -1f, 0f, 0.4f); lineTo(0f, 1.6f) }

    private val brassTop = Color(0xFFD4A048); private val brassBottom = Color(0xFFA8782A)
    private val orange = Color(0xFFFF8A00); private val head = Color(0xFFF3D28C); private val ink = Color(0xFF0F141B)
    private val blushColor = Color(0xFFFB7185); private val sweatColor = Color(0xFF7DD3FC); private val white = Color(0xFFFFFFFF)
    private val stroke3 = Stroke(2.6f, cap = StrokeCap.Round)
    private val strokeBrow = Stroke(1.9f, cap = StrokeCap.Round)
    private val strokeThin = Stroke(1f)
    private val strokeStarOutline = Stroke(0.8f)
    private val strokeZ = Stroke(1.2f, cap = StrokeCap.Round)
    private val strokeMark = Stroke(1.6f, cap = StrokeCap.Round)
    private val rodBrush = Brush.verticalGradient(listOf(brassTop, brassBottom), startY = 10f, endY = 86f)

    private fun eye(d: DrawScope, p: DipsyPose, cx: Float, ey: Float, blink: Float) = with(d) {
        if (p.eyeArc > 0.5f) {
            arc.reset(); arc.moveTo(cx - 3.2f, ey + 1.6f); arc.quadraticTo(cx, ey - 3.6f, cx + 3.2f, ey + 1.6f)
            drawPath(arc, ink, style = stroke3)
        } else {
            val h = max(1.1f, 6.2f * p.eyeH * blink)
            val w = 4.6f * p.eyeW
            drawOval(ink, Offset(cx - w / 2f + p.pupilDx, ey - h / 2f), Size(w, h))
        }
    }

    private fun brow(d: DrawScope, p: DipsyPose, cx: Float, inner: Float, extra: Float) = with(d) {
        // inner = +1 toward the face centre. Angle > 0 lifts the inner end (worried); < 0 lowers it (focused).
        val base = 14.2f - p.browRaise * 2.4f - extra * 1.6f
        val yIn = base - p.browAngle * 1.9f
        val yOut = base + p.browAngle * 1.0f
        drawLine(ink, Offset(cx + inner * 3.6f, yIn), Offset(cx - inner * 3.6f, yOut), strokeBrow.width, StrokeCap.Round)
    }

    fun draw(d: DrawScope, p: DipsyPose, dropColor: Color) = with(d) {
        val u = size.minDimension / 100f
        scale(u, u, Offset.Zero) {
            scale(p.scaleX, p.scaleY, Offset(50f, 100f)) {
                translate(p.dx, p.dy) {
                    drawRoundRect(rodBrush, Offset(41f, 10f), Size(18f, 76f), CornerRadius(9f))
                    for (i in 0 until 8) {
                        val y = 46f + i * 5f
                        drawLine(orange, Offset(59f, y), Offset(if (i % 2 == 0) 53f else 55.5f, y), 1.3f, StrokeCap.Round)
                    }
                    // drop (spins around its vertical axis when fiddled with)
                    val sx = if (p.dropSpin > 0f) cos(p.dropSpin * 6.2832f) else 1f
                    scale(sx, 1f, Offset(50f, 93f)) {
                        drawPath(drop, dropColor)
                        drawOval(white.copy(alpha = 0.55f), Offset(47.4f, 92f), Size(2.2f, 3.6f))
                    }
                    if (p.sparkle > 0.01f) {
                        val k = p.sparkle
                        translate(63f, 90f) { scale(0.6f + 0.8f * k, Offset.Zero) { drawPath(star, white.copy(alpha = k)); drawPath(star, orange.copy(alpha = k), style = strokeStarOutline) } }
                    }
                    // arms and mittens: raised by armsUp (excited, stretch) and the wave
                    rotate(p.armsUp * 62f, Offset(41f, 62f)) {
                        drawLine(brassBottom, Offset(41f, 62f), Offset(35f, 62f), 3f, StrokeCap.Round)
                        if (!p.chin) { drawCircle(head, 4.2f, Offset(33.5f, 62f)); drawCircle(brassBottom, 4.2f, Offset(33.5f, 62f), style = strokeThin) }
                    }
                    if (p.chin) {
                        drawLine(brassBottom, Offset(41f, 56f), Offset(40f, 36f), 3f, StrokeCap.Round)
                        drawCircle(head, 4.2f, Offset(40f, 35f)); drawCircle(brassBottom, 4.2f, Offset(40f, 35f), style = strokeThin)
                    }
                    rotate(-(p.waveDeg + p.armsUp * 62f), Offset(59f, 62f)) {
                        drawLine(brassBottom, Offset(59f, 62f), Offset(65f, 62f), 3f, StrokeCap.Round)
                        drawCircle(head, 4.2f, Offset(66.5f, 62f)); drawCircle(brassBottom, 4.2f, Offset(66.5f, 62f), style = strokeThin)
                    }
                    drawRoundRect(orange, Offset(38f, 35f), Size(24f, 7f), CornerRadius(3.5f))
                    // head group (tilts)
                    rotate(p.tilt, Offset(50f, 34f)) {
                        drawCircle(head, 15f, Offset(50f, 22f))
                        drawCircle(brassBottom.copy(alpha = 0.55f), 15f, Offset(50f, 22f), style = strokeThin)
                        if (p.blush > 0.02f) {
                            drawOval(blushColor.copy(alpha = 0.45f * p.blush), Offset(38.2f, 24.2f), Size(5.6f, 3.4f))
                            drawOval(blushColor.copy(alpha = 0.45f * p.blush), Offset(56.2f, 24.2f), Size(5.6f, 3.4f))
                        }
                        val ey = 21f + p.pupilDy
                        eye(d, p, 44f, ey, p.blinkL)
                        eye(d, p, 56f, ey, p.blinkR)
                        brow(d, p, 44f, 1f, 0f)
                        brow(d, p, 56f, -1f, p.browRightExtra)
                        // mouth: curve from smile (-1 frown .. 1.2 big smile), plus an open mouth shape
                        mouth.reset(); mouth.moveTo(45.2f, 27.6f); mouth.quadraticTo(50f, 27.6f + p.smile * 5.4f, 54.8f, 27.6f)
                        if (p.mouthOpen < 0.6f) drawPath(mouth, ink, style = stroke3)
                        if (p.mouthOpen > 0.05f) {
                            val ow = 2.2f + 2.2f * p.mouthOpen; val oh = 1.2f + 3.6f * p.mouthOpen
                            drawOval(ink, Offset(50f - ow / 2f, 29.4f - oh / 2f + (if (p.smile > 0.6f) 1f else 0f)), Size(ow, oh))
                        }
                        if (p.sweat > 0.02f) translate(66f, 13f) { drawPath(sweatDrop, sweatColor.copy(alpha = p.sweat)) }
                        if (p.tear > 0.02f) translate(40.4f, 26.6f + (1f - p.tear) * -2f) { scale(0.8f, Offset.Zero) { drawPath(sweatDrop, sweatColor.copy(alpha = p.tear)) } }
                    }
                    if (p.zz > 0.02f) {
                        translate(69f, 9f) { drawPath(zPath, ink.copy(alpha = 0.7f * p.zz), style = strokeZ) }
                        translate(76f, 2.5f) { scale(0.65f, Offset.Zero) { drawPath(zPath, ink.copy(alpha = 0.55f * p.zz), style = strokeZ) } }
                    }
                    if (p.markAlpha > 0.02f) translate(72f, 14f) {
                        if (p.markType == 2) {
                            drawPath(qMark, orange.copy(alpha = p.markAlpha), style = strokeMark); drawCircle(orange.copy(alpha = p.markAlpha), 1f, Offset(0f, 4f))
                        } else {
                            drawLine(orange.copy(alpha = p.markAlpha), Offset(0f, -6f), Offset(0f, 1f), 2.2f, StrokeCap.Round); drawCircle(orange.copy(alpha = p.markAlpha), 1.2f, Offset(0f, 4.2f))
                        }
                    }
                }
            }
        }
    }
}
