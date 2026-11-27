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

/**
 * Dipsy geometry in a 100×100 unit box (the same numbers as store-assets/mascot/dipsy.svg):
 * a brass dipstick with orange cm ticks, a round head, an orange cap band, mitten hands and a drop at the tip.
 * Paths are built once; drawing allocates nothing.
 */
class DipsyArt {
    private val drop = Path().apply {
        moveTo(50f, 86f)
        cubicTo(52f, 90f, 55f, 93f, 55f, 95.5f)
        cubicTo(55f, 98.3f, 52.8f, 100f, 50f, 100f)
        cubicTo(47.2f, 100f, 45f, 98.3f, 45f, 95.5f)
        cubicTo(45f, 93f, 48f, 90f, 50f, 86f)
        close()
    }
    private val smile = Path().apply { moveTo(46f, 27f); quadraticTo(50f, 30.5f, 54f, 27f) }
    private val bigSmile = Path().apply { moveTo(44.5f, 26.5f); quadraticTo(50f, 33f, 55.5f, 26.5f) }
    private val frown = Path().apply { moveTo(46f, 30f); quadraticTo(50f, 26.5f, 54f, 30f) }
    private val star = Path().apply {
        moveTo(0f, -5f); quadraticTo(0.8f, -0.8f, 5f, 0f); quadraticTo(0.8f, 0.8f, 0f, 5f)
        quadraticTo(-0.8f, 0.8f, -5f, 0f); quadraticTo(-0.8f, -0.8f, 0f, -5f); close()
    }
    private val arc = Path()

    private val brassTop = Color(0xFFD4A048)
    private val brassBottom = Color(0xFFA8782A)
    private val orange = Color(0xFFFF8A00)
    private val head = Color(0xFFF3D28C)
    private val ink = Color(0xFF0F141B)
    private val stroke3 = Stroke(2.6f, cap = StrokeCap.Round)
    private val rodBrush = Brush.verticalGradient(listOf(brassTop, brassBottom), startY = 10f, endY = 86f)

    fun draw(d: DrawScope, p: DipsyPose, dropColor: Color) = with(d) {
        val u = size.minDimension / 100f
        scale(u, u, Offset.Zero) {
            translate(p.dx, p.dy) {
                // rod, ticks
                drawRoundRect(rodBrush, Offset(41f, 10f), Size(18f, 76f), CornerRadius(9f))
                for (i in 0 until 8) {
                    val y = 46f + i * 5f
                    drawLine(orange, Offset(59f, y), Offset(if (i % 2 == 0) 53f else 55.5f, y), 1.3f, StrokeCap.Round)
                }
                // drop at the tip
                drawPath(drop, dropColor)
                drawOval(Color.White.copy(alpha = 0.55f), Offset(47.4f, 92f), Size(2.2f, 3.6f))
                if (p.sparkle > 0.01f) {
                    val k = p.sparkle
                    translate(63f, 90f) { scale(0.6f + 0.8f * k, Offset.Zero) { drawPath(star, Color.White.copy(alpha = k)); drawPath(star, orange.copy(alpha = k), style = Stroke(0.8f)) } }
                }
                // arms and mittens
                drawLine(brassBottom, Offset(41f, 62f), Offset(35f, 62f), 3f, StrokeCap.Round)
                if (p.handOnChin) {
                    drawLine(brassBottom, Offset(41f, 56f), Offset(40f, 36f), 3f, StrokeCap.Round)
                    drawCircle(head, 4.2f, Offset(40f, 35f)); drawCircle(brassBottom, 4.2f, Offset(40f, 35f), style = Stroke(1f))
                } else {
                    drawCircle(head, 4.2f, Offset(33.5f, 62f)); drawCircle(brassBottom, 4.2f, Offset(33.5f, 62f), style = Stroke(1f))
                }
                rotate(-p.waveDeg, Offset(59f, 62f)) {
                    drawLine(brassBottom, Offset(59f, 62f), Offset(65f, 62f), 3f, StrokeCap.Round)
                    drawCircle(head, 4.2f, Offset(66.5f, 62f)); drawCircle(brassBottom, 4.2f, Offset(66.5f, 62f), style = Stroke(1f))
                }
                // cap band and head
                drawRoundRect(orange, Offset(38f, 35f), Size(24f, 7f), CornerRadius(3.5f))
                drawCircle(head, 15f, Offset(50f, 22f))
                drawCircle(brassBottom.copy(alpha = 0.55f), 15f, Offset(50f, 22f), style = Stroke(1f))
                // eyes
                val ey = 21f + p.pupilDy
                when (p.eyes) {
                    Eyes.DOTS -> for (cx in floatArrayOf(44f, 56f)) {
                        val h = 6.2f * p.eyeOpen
                        drawOval(ink, Offset(cx - 2.3f + p.pupilDx, ey - h / 2f), Size(4.6f, h))
                    }
                    Eyes.NARROW -> for (cx in floatArrayOf(44f, 56f)) drawOval(ink, Offset(cx - 2.8f, ey - 1.4f), Size(5.6f, 2.8f))
                    Eyes.ARCS -> for (cx in floatArrayOf(44f, 56f)) {
                        arc.reset(); arc.moveTo(cx - 3.2f, ey + 1.6f); arc.quadraticTo(cx, ey - 3.6f, cx + 3.2f, ey + 1.6f)
                        drawPath(arc, ink, style = stroke3)
                    }
                    Eyes.CLOSED -> for (cx in floatArrayOf(44f, 56f)) drawLine(ink, Offset(cx - 3f, ey + 0.5f), Offset(cx + 3f, ey + 0.5f), 2.4f, StrokeCap.Round)
                }
                when (p.mouth) {
                    Mouth.SMILE -> drawPath(smile, ink, style = stroke3)
                    Mouth.BIG_SMILE -> drawPath(bigSmile, ink, style = stroke3)
                    Mouth.FROWN -> drawPath(frown, ink, style = stroke3)
                    Mouth.FLAT -> drawLine(ink, Offset(46.5f, 28.5f), Offset(53.5f, 28.5f), 2.6f, StrokeCap.Round)
                    Mouth.O -> drawCircle(ink, 2.2f, Offset(50f, 28.5f), style = Stroke(2.1f))
                }
            }
        }
    }
}
