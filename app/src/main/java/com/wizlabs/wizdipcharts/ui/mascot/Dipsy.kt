package com.wizlabs.wizdipcharts.ui.mascot

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wizlabs.wizdipcharts.engine.DipsyAction
import com.wizlabs.wizdipcharts.engine.DipsyExpression
import com.wizlabs.wizdipcharts.ui.motion.motionAllowed
import com.wizlabs.wizdipcharts.ui.motion.rememberThrottledClock

/**
 * Dipsy, code-drawn. Decorative: no content description; any line it says is real Text beside it.
 * The shared clock is read only inside the draw lambda. With reduce-motion, Battery Saver, 8 s idle or an
 * unfocused window the clock stops and Dipsy shows a still frame. [playKey] restarts a one-shot action.
 */
@Composable
fun Dipsy(
    expression: DipsyExpression,
    dropColor: Color,
    action: DipsyAction = DipsyAction.NONE,
    size: Dp = 96.dp,
    modifier: Modifier = Modifier,
    playKey: Any? = null,
    onTap: (() -> Unit)? = null,
) {
    val art = remember { DipsyArt() }
    val pose = remember { DipsyPose() }
    val allowed = motionAllowed()
    val clock = rememberThrottledClock(
        running = allowed && (action != DipsyAction.NONE || expression != DipsyExpression.NEUTRAL),
        fps = if (action == DipsyAction.WAVE) 24 else 30,
        key = playKey ?: action,
        maxSeconds = if (action == DipsyAction.WAVE) 6f else 8f,
    )
    var m = modifier.size(size).semantics { contentDescription = "" }
    if (onTap != null) m = m.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onTap() }
    Canvas(m) {
        pose.update(expression, action, clock.value, still = !allowed)
        art.draw(this, pose, dropColor)
    }
}
