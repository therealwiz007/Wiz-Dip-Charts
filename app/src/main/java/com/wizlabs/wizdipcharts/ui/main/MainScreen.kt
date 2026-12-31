package com.wizlabs.wizdipcharts.ui.main

import com.wizlabs.wizdipcharts.engine.numberFormat
import android.content.res.Configuration
import androidx.compose.ui.res.stringResource
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.DipUi
import com.wizlabs.wizdipcharts.ui.mascot.text
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.AdsSetup
import com.wizlabs.wizdipcharts.Calibration
import com.wizlabs.wizdipcharts.DipForVolumeResult
import com.wizlabs.wizdipcharts.DipResult
import com.wizlabs.wizdipcharts.Tank
import com.wizlabs.wizdipcharts.data.StockEntry
import com.wizlabs.wizdipcharts.engine.DipsyAction
import com.wizlabs.wizdipcharts.engine.DipsyBrain
import com.wizlabs.wizdipcharts.engine.DipsyMood
import com.wizlabs.wizdipcharts.engine.DipsyEvent
import com.wizlabs.wizdipcharts.ui.mascot.Dipsy
import com.wizlabs.wizdipcharts.ui.motion.enterStagger
import com.wizlabs.wizdipcharts.ui.motion.pressClick
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal
import kotlinx.coroutines.delay

internal val volFmt = numberFormat("#,##0.0")
internal val volFmt0 = numberFormat("#,##0")
internal val dipFmt = numberFormat("0.0")

/** Everything the main screen needs from the app shell. */
internal class MainActions(
    val onOpenStock: () -> Unit,
    val onOpenManage: () -> Unit,
    val onOpenFind: () -> Unit,
    val onOpenAbout: () -> Unit,
    val onOpenHistory: () -> Unit,
    val onShareApp: () -> Unit,
    val onRate: () -> Unit,
    val onRename: (Tank) -> Unit,
    val onCopy: (String) -> Unit,
    val onShare: (String, String) -> Unit,
    val onHaptic: () -> Unit,
    val onDipsyTap: () -> Unit,
    val onHideKeyboard: () -> Unit,
    val onFocusChange: (Boolean) -> Unit,
)

/** Main screen (handoff 12.2): chips, gauge hero, input with mode toggle, result card. */
@Composable
internal fun MainScreen(
    state: DipState,
    volumeText: String,
    onVolumeText: (String) -> Unit,
    reverse: Boolean,
    onReverse: (Boolean) -> Unit,
    stock: List<StockEntry>,
    yesterdayBanner: Boolean,
    onDismissBanner: () -> Unit,
    keyboardOpen: Boolean,
    actions: MainActions,
) {
    val pal = LocalPal.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val shareReadingTitle = stringResource(R.string.share_reading)
    val tank = state.tank
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val dipText = state.dips[tank.id].orEmpty()
    val forward = Calibration.compute(tank, dipText)
    val back = Calibration.dipForVolume(tank, volumeText)
    val product = state.productOf(tank)
    val fuel = pal.product(product)
    val gaugeLevel: Float
    val gaugeError: Boolean
    if (!reverse) {
        val n = dipText.trim().replace(',', '.').toDoubleOrNull()
        gaugeLevel = when { forward is DipResult.Ok && n != null -> (n / tank.maxDipCm).toFloat(); forward is DipResult.OutOfRange -> 1f; else -> 0f }
        gaugeError = forward is DipResult.Invalid || forward is DipResult.OutOfRange
    } else {
        gaugeLevel = when { back is DipForVolumeResult.Ok -> (back.dipCm / tank.maxDipCm).toFloat(); back is DipForVolumeResult.OutOfRange -> 1f; else -> 0f }
        gaugeError = back is DipForVolumeResult.Invalid || back is DipForVolumeResult.OutOfRange
    }

    // Dipsy lives beside the tank details (72 dp): dips into the tank on every calculation, reacts to the result,
    // and plays a different reaction on each tap. Decorative; never covers numbers, gauge or input.
    val event: DipsyEvent = if (!reverse) when (forward) {
        is DipResult.Ok -> DipsyEvent.ResultCalculated((forward.netVolume / capacity(tank)).toFloat())
        is DipResult.OutOfRange -> DipsyEvent.DipOutOfRange
        DipResult.Invalid -> DipsyEvent.InvalidInput
        DipResult.Empty -> DipsyEvent.Waiting
    } else when (back) {
        is DipForVolumeResult.Ok -> DipsyEvent.ResultCalculated((back.chartVolume / capacity(tank)).toFloat())
        is DipForVolumeResult.OutOfRange -> DipsyEvent.DipOutOfRange
        DipForVolumeResult.Invalid -> DipsyEvent.InvalidInput
        DipForVolumeResult.Empty -> DipsyEvent.Waiting
    }
    var tapCount by remember { mutableIntStateOf(0) }
    var tapMood by remember { mutableStateOf<DipsyMood?>(null) }
    LaunchedEffect(tapCount) { if (tapCount > 0) { delay(900); tapMood = null } }
    val mood = tapMood ?: DipsyBrain.react(event)
    val valueKey = if (reverse) volumeText else dipText
    val dipsy: @Composable () -> Unit = {
        Dipsy(
            mood.expression, fuel, mood.action, 72.dp, playKey = Triple(event::class, tank.id + reverse + valueKey, tapCount),
            onTap = { tapCount++; tapMood = DipsyBrain.tapReaction(tapCount); actions.onDipsyTap() },
        )
    }
    val header: @Composable () -> Unit = {
        TopBar(actions, state.bigNumbers, state)
        if (yesterdayBanner) YesterdayBanner(onDismissBanner, actions.onOpenHistory, fuel)
        TankChipRow(state, stock, actions)
        TankDetails(tank, actions, dipsy, state.isFavourite(tank)) { actions.onHaptic(); state.toggleFavourite(tank) }
    }
    val gauge: @Composable () -> Unit = {
        Column(
            Modifier.fillMaxWidth().background(pal.surface, CardShape).border(1.dp, pal.line, CardShape).padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            GaugeHero(gaugeLevel, fuel, pal, gaugeError, Modifier.fillMaxWidth().height(112.dp))
        }
    }
    val inputAndResult: @Composable () -> Unit = {
        SegmentedControl(listOf(stringResource(R.string.mode_dip_to_vol), stringResource(R.string.mode_vol_to_dip)), if (reverse) 1 else 0, Modifier.enterStagger(3)) { index ->
            if ((index == 1) != reverse) actions.onHaptic()
            onReverse(index == 1)
        }
        Spacer(Modifier.height(12.dp))
        AnimatedContent(
            targetState = reverse,
            transitionSpec = {
                val dir = if (targetState) 1 else -1
                (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { dir * it / 8 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(200)) { -dir * it / 8 } + fadeOut(tween(120)))
            },
            label = "mode",
            modifier = Modifier.enterStagger(4),
        ) { rev ->
            Column(Modifier.fillMaxWidth().onFocusChanged { actions.onFocusChange(it.hasFocus) }) {
                Column(Modifier.fillMaxWidth().background(pal.surface, CardShape).border(1.dp, pal.line, CardShape)) {
                    if (!rev) {
                        DipInput(
                            stringResource(R.string.label_dip), stringResource(R.string.hint_max_dip, tank.maxDipCm), dipText, "cm", 7, forward is DipResult.Invalid || forward is DipResult.OutOfRange,
                            if (state.bigNumbers) 1.5f else 1f, actions.onHideKeyboard, DipUi.focusDip.intValue,
                        ) { state.setDip(tank, it) }
                    } else {
                        DipInput(
                            stringResource(R.string.label_volume), stringResource(R.string.hint_max_vol, volFmt0.format(capacity(tank))), volumeText, "L", 9, back is DipForVolumeResult.Invalid || back is DipForVolumeResult.OutOfRange,
                            if (state.bigNumbers) 1.5f else 1f, actions.onHideKeyboard, 0, onVolumeText,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (!rev) {
                    val ok = forward as? DipResult.Ok
                    ResultCard(
                        label = stringResource(R.string.label_volume), unit = "L", value = ok?.netVolume, format = volFmt::format,
                        message = when (forward) {
                            is DipResult.Ok -> null
                            DipResult.Empty -> stringResource(R.string.msg_enter_dip)
                            DipResult.Invalid -> stringResource(R.string.msg_invalid)
                            is DipResult.OutOfRange -> stringResource(R.string.msg_dip_over, forward.maxDipCm)
                        },
                        error = forward is DipResult.Invalid || forward is DipResult.OutOfRange,
                        fill = ok?.let { (it.netVolume / capacity(tank)).toFloat() },
                        space = ok?.let { capacity(tank) - it.netVolume },
                        tank = tank, big = state.bigNumbers,
                        onCopy = { ok?.let { actions.onCopy(volFmt.format(it.netVolume)) } },
                        onShare = { ok?.let { actions.onShare(shareReadingTitle, "${tankLine(state, tank)}\n${context.getString(R.string.share_dip_line, dipText.replace(',', '.'), volFmt.format(it.netVolume))}") } },
                    )
                } else {
                    val ok = back as? DipForVolumeResult.Ok
                    ResultCard(
                        label = stringResource(R.string.label_dip), unit = "cm", value = ok?.dipCm, format = dipFmt::format,
                        message = when (back) {
                            is DipForVolumeResult.Ok -> null
                            DipForVolumeResult.Empty -> stringResource(R.string.msg_enter_volume)
                            DipForVolumeResult.Invalid -> stringResource(R.string.msg_invalid)
                            is DipForVolumeResult.OutOfRange -> stringResource(R.string.msg_vol_over, volFmt0.format(back.maxVolumeLitres))
                        },
                        error = back is DipForVolumeResult.Invalid || back is DipForVolumeResult.OutOfRange,
                        fill = ok?.let { (it.chartVolume / capacity(tank)).toFloat() },
                        space = ok?.let { capacity(tank) - it.chartVolume },
                        tank = tank, big = state.bigNumbers,
                        onCopy = { ok?.let { actions.onCopy(dipFmt.format(it.dipCm)) } },
                        onShare = { ok?.let { actions.onShare(shareReadingTitle, "${tankLine(state, tank)}\n${context.getString(R.string.share_vol_line, volFmt.format(it.chartVolume), dipFmt.format(it.dipCm))}") } },
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = stock.isNotEmpty(),
            enter = fadeIn(tween(240)) + expandVertically(tween(300, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(200)),
        ) { StockSummary(stock, actions.onOpenStock) }
        Text(
            stringResource(R.string.main_disclaimer),
            color = pal.muted, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 14.dp),
        )
    }

    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        if (landscape) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                header()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(0.9f).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) { gauge() }
                    Column(Modifier.weight(1.1f).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) { inputAndResult() }
                }
            }
        } else {
            Column(Modifier.widthIn(max = 600.dp).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
                header()
                Box(Modifier.enterStagger(2)) { gauge() }
                Spacer(Modifier.height(12.dp))
                inputAndResult()
                // Ad slot (zero height while ads are off); hidden while the keyboard is open.
                if (!keyboardOpen) AdsSetup.BannerSlot(AdsSetup.MAIN, Modifier.padding(top = 24.dp))
            }
        }
    }
}

internal fun tankLine(state: DipState, t: Tank): String {
    val p = state.productOf(t)
    return if (p.isNotEmpty()) "$p · ${t.label}" else t.label
}

@Composable
private fun TopBar(a: MainActions, big: Boolean, state: DipState) {
    val pal = LocalPal.current
    var menuOpen by remember { mutableStateOf(false) }
    // At very large font scales the bar gives up the logo tile and shrinks the wordmark so nothing clips.
    val bigFont = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.4f
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).enterStagger(0), verticalAlignment = Alignment.CenterVertically) {
        if (!bigFont) { AppMark(); Spacer(Modifier.width(10.dp)) }
        Box(Modifier.weight(1f)) { Wordmark(size = if (bigFont) 13.sp else 20.sp) }
        Row(
            Modifier.heightIn(min = 48.dp).clip(CircleShape).border(1.dp, pal.line, CircleShape).pressClick(onClick = a.onOpenStock).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.List, null, tint = pal.primaryInk, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.stock), color = pal.text, style = DipType.h2.copy(fontSize = 15.sp))
        }
        Box {
            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) { Icon(Icons.Default.MoreVert, stringResource(R.string.nav_more_options), tint = pal.muted) }
            DropdownMenu(
                expanded = menuOpen, onDismissRequest = { menuOpen = false }, containerColor = pal.surface,
                shape = RoundedCornerShape(18.dp), tonalElevation = 0.dp, shadowElevation = 8.dp,
            ) {
                MenuItem(Icons.Default.List, stringResource(R.string.menu_manage)) { menuOpen = false; a.onOpenManage() }
                MenuItem(Icons.Default.Search, stringResource(R.string.menu_find)) { menuOpen = false; a.onOpenFind() }
                MenuItem(if (big) Icons.Default.Check else Icons.Default.Edit, if (big) stringResource(R.string.menu_big_on) else stringResource(R.string.menu_big)) {
                    menuOpen = false; state.applyBigNumbers(!big)
                }
                MenuItem(Icons.Default.Share, stringResource(R.string.menu_share_app)) { menuOpen = false; a.onShareApp() }
                MenuItem(Icons.Default.Star, stringResource(R.string.menu_rate)) { menuOpen = false; a.onRate() }
                MenuItem(Icons.Default.Info, stringResource(R.string.menu_about)) { menuOpen = false; a.onOpenAbout() }
            }
        }
    }
}

@Composable
private fun MenuItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    val pal = LocalPal.current
    DropdownMenuItem(
        text = { Text(label, color = pal.text, fontSize = 15.sp) },
        leadingIcon = { Icon(icon, null, tint = pal.muted, modifier = Modifier.size(20.dp)) },
        onClick = onClick,
    )
}

@Composable
private fun YesterdayBanner(onDismiss: () -> Unit, onOpen: () -> Unit, drop: androidx.compose.ui.graphics.Color) {
    val pal = LocalPal.current
    val mood = DipsyBrain.react(DipsyEvent.YesterdaySaved)
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(18.dp)).background(pal.surfaceHi).pressClick(0.98f, onClick = onOpen).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Dipsy(mood.expression, drop, mood.action, 40.dp)
        Spacer(Modifier.width(10.dp))
        Text(mood.text(), color = pal.text, style = DipType.h2.copy(fontSize = 15.sp), modifier = Modifier.weight(1f))
        Text(stringResource(R.string.view), color = pal.primaryInk, style = DipType.h2.copy(fontSize = 15.sp), modifier = Modifier.padding(horizontal = 8.dp))
        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) { Icon(androidx.compose.material.icons.Icons.Default.Check, stringResource(R.string.nav_dismiss), tint = pal.muted, modifier = Modifier.size(18.dp)) }
    }
}

@Composable
private fun TankChipRow(state: DipState, stock: List<StockEntry>, a: MainActions) {
    val pal = LocalPal.current
    val manageDesc = stringResource(R.string.manage_my_charts)
    Row(
        Modifier.fillMaxWidth().enterStagger(1).horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.visibleTanks.forEach { t ->
            TankChip(t, state.productOf(t), t.id == state.tank.id, hasDip = stock.any { it.tankId == t.id }) {
                if (t.id != state.selectedChartId) a.onHaptic()
                state.selectTank(t)
                if (state.productOf(t).isEmpty() && state.chartsConfigured) a.onRename(t)
            }
        }
        Box(
            Modifier.heightIn(min = 52.dp).clip(CircleShape).border(1.dp, pal.line, CircleShape).pressClick(onClick = a.onOpenManage).padding(horizontal = 16.dp)
                .semantics { contentDescription = manageDesc },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Default.Add, null, tint = pal.muted, modifier = Modifier.size(20.dp)) }
    }
}

@Composable
private fun TankDetails(tank: Tank, a: MainActions, dipsy: @Composable () -> Unit, favourite: Boolean, onFavourite: () -> Unit) {
    val pal = LocalPal.current
    AnimatedContent(
        targetState = tank,
        transitionSpec = { (fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 3 }) togetherWith fadeOut(tween(120)) },
        contentKey = { it.id }, label = "tankDetails",
    ) { t ->
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 6.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(t.label, color = pal.text, style = DipType.h2.copy(fontSize = 15.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!t.hasDeadwood) { com.wizlabs.wizdipcharts.ui.charts.NoDwBadge(); Spacer(Modifier.width(6.dp)) }
                    Text(stringResource(R.string.result_p1p2_max, t.p1Cm, t.p2Cm, t.maxDipCm), color = pal.muted, fontSize = 12.sp, maxLines = 2)
                }
            }
            FavouriteStar(favourite, onFavourite)
            IconButton(onClick = { a.onRename(t) }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.Edit, stringResource(R.string.edit_product_name), tint = pal.muted, modifier = Modifier.size(18.dp))
            }
            dipsy()
        }
    }
}

/** ResultCard: litres, % full, space left, P1/P2/DW row, copy/share. Announced as one live region. */
@Composable
private fun ResultCard(
    label: String, unit: String, value: Double?, format: (Double) -> String, message: String?, error: Boolean,
    fill: Float?, space: Double?, tank: Tank, big: Boolean, onCopy: () -> Unit, onShare: () -> Unit,
) {
    val pal = LocalPal.current
    val spoken = if (message == null && value != null) "$label ${format(value)} $unit" else message.orEmpty()
    Column(
        Modifier.fillMaxWidth().background(pal.surface, ResultShape).border(1.dp, if (error) pal.bad else pal.line, ResultShape)
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 18.dp),
    ) {
        Text(label.uppercase(), color = pal.muted, style = DipType.label.copy(letterSpacing = 0.8.sp))
        AnimatedContent(
            targetState = message,
            transitionSpec = { (fadeIn(tween(200)) + slideInVertically(tween(240)) { it / 4 }) togetherWith fadeOut(tween(100)) },
            label = "result",
            modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite; contentDescription = spoken },
        ) { msg ->
            Box(Modifier.fillMaxWidth().heightIn(min = if (big) 92.dp else 66.dp), contentAlignment = Alignment.CenterStart) {
                if (msg == null && value != null) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        RollingNumber(format(value), if (big) 84f else 56f, Modifier.weight(1f, fill = false))
                        Spacer(Modifier.width(8.dp))
                        Text(unit, color = pal.muted, style = DipType.h2.copy(fontSize = 20.sp), modifier = Modifier.padding(bottom = if (big) 16.dp else 10.dp))
                    }
                } else {
                    Text(msg.orEmpty(), color = if (error) pal.bad else pal.muted, fontSize = 16.sp, fontWeight = if (error) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 20.dp)) {
            if (fill != null && space != null) {
                Text(stringResource(R.string.result_full, numberFormat("0").format((fill * 100).coerceIn(0f, 100f))), color = pal.text, style = DipType.h2.copy(fontSize = 15.sp), modifier = Modifier.weight(1f))
                Text(stringResource(R.string.result_space, volFmt0.format(space.coerceAtLeast(0.0))), color = pal.text, style = DipType.h2.copy(fontSize = 15.sp))
            } else {
                Text(stringResource(R.string.result_waiting), color = pal.muted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.result_p1p2_dw, tank.p1Cm, tank.p2Cm, (tank.deadwoodLitres?.let { "$it L" } ?: stringResource(R.string.dw_na))),
            color = pal.muted, fontSize = 12.sp, maxLines = 2,
        )
        Spacer(Modifier.height(14.dp))
        val enabled = value != null && message == null
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CopyButton(enabled, Modifier.weight(1f), onCopy)
            ActionButton(stringResource(R.string.btn_share), Icons.Default.Share, enabled, primary = true, Modifier.weight(1f), onShare)
        }
    }
}

/**
 * Result number: when it changes only the digits that changed roll vertically (slide + fade 160 ms),
 * so typing a dip costs a few short animations. Always LTR; falls back to plain text with reduce-motion.
 */
@Composable
private fun RollingNumber(text: String, sizeSp: Float, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    val style = DipType.result.copy(fontSize = sizeSp.sp, lineHeight = (sizeSp * 1.07f).sp)
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
        if (!com.wizlabs.wizdipcharts.ui.motion.motionAllowed()) {
            FitText(text, style, 52.sp, pal.text, modifier); return@CompositionLocalProvider
        }
        // Digit roll lives inside a FitText-sized box: measure the whole string, then draw per character.
        val measurer = androidx.compose.ui.text.rememberTextMeasurer()
        androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
            val maxPx = constraints.maxWidth.toFloat()
            val w = measurer.measure(text, style, maxLines = 1, softWrap = false).size.width
            val k = if (w > maxPx && maxPx > 0f) (maxPx / w).coerceAtLeast(52f / sizeSp) else 1f
            val s = style.copy(fontSize = style.fontSize * k, lineHeight = style.lineHeight * k, color = pal.text)
            Row {
                val n = text.length
                for (i in 0 until n) {
                    androidx.compose.runtime.key(n - i) {
                        AnimatedContent(
                            text[i],
                            transitionSpec = {
                                (slideInVertically(tween(160)) { it / 2 } + fadeIn(tween(160))) togetherWith
                                    (slideOutVertically(tween(120)) { -it / 2 } + fadeOut(tween(100))) using SizeTransform(clip = false)
                            },
                            label = "digit",
                        ) { c -> Text(c.toString(), style = s, maxLines = 1, softWrap = false) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StockSummary(stock: List<StockEntry>, onOpen: () -> Unit) {
    val pal = LocalPal.current
    val total = stock.sumOf { it.volume }
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp).clip(CardShape).background(pal.surface).border(1.dp, pal.line, CardShape)
            .pressClick(0.98f, onClick = onOpen).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.todays_stock), color = pal.text, style = DipType.h2)
            Text(tanksText(R.plurals.tanks_dipped, stock.size), color = pal.muted, fontSize = 13.sp)
        }
        Text("${volFmt0.format(total)} L", color = pal.text, style = DipType.mono.copy(fontSize = 20.sp))
    }
}
