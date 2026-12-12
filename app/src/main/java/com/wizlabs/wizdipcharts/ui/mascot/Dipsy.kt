package com.wizlabs.wizdipcharts.ui.mascot

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import androidx.compose.runtime.snapshotFlow
import com.wizlabs.wizdipcharts.engine.DipsyIdle
import com.wizlabs.wizdipcharts.ui.motion.WizSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private const val IDLE_FPS = 12      // liveliness contract: idle loop 12-15 fps
private const val ACTIVE_FPS = 30    // during a one-shot reaction
private const val BURST_MS = 800L

/**
 * Dipsy, code-drawn and always alive while visible: blink, breathe, glance and an idle beat every 8-15 s at about
 * 14 fps, 30 fps during a reaction. Decorative: no content description; any line it says is real Text beside it.
 * The shared clock is read only inside the draw lambda. It shows a still frame of the current emotion only with
 * reduce-motion, Battery Saver or an unfocused window. [playKey] restarts a one-shot action.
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
    // Settings > Show Dipsy: off removes Dipsy everywhere and stops its clock.
    if (WizSettings.showDipsy) DipsyLive(expression, dropColor, action, size, modifier, playKey, onTap)
}

@Composable
private fun DipsyLive(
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
    var burst by remember { mutableStateOf(false) }
    LaunchedEffect(playKey, action) { burst = action != DipsyAction.NONE; if (burst) { delay(BURST_MS); burst = false } }
    // Still frame after 20 s without a touch, reaction or screen change; any of those wakes the loop again.
    var asleep by remember { mutableStateOf(false) }
    LaunchedEffect(playKey, action, expression, allowed) {
        snapshotFlow { DipsyWake.stamp }.collectLatest { asleep = false; delay(DipsyIdle.STILL_AFTER_MS); asleep = true }
    }
    val clock = rememberThrottledClock(running = allowed && !asleep, fps = if (burst || action == DipsyAction.WAVE) ACTIVE_FPS else IDLE_FPS, maxSeconds = Float.MAX_VALUE)
    val key = rememberUpdatedState(playKey)
    val lastKey = remember { arrayOfNulls<Any>(1) }
    var m = modifier.size(size).semantics { contentDescription = "" }
    if (onTap != null) m = m.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onTap() }
    Canvas(m) {
        val t = clock.value
        if (lastKey[0] != key.value) { lastKey[0] = key.value; pose.actionStart = t }
        pose.update(expression, action, t, still = !allowed || asleep)
        art.draw(this, pose, dropColor)
    }
}
