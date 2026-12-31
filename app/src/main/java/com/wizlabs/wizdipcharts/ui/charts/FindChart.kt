package com.wizlabs.wizdipcharts.ui.charts

import com.wizlabs.wizdipcharts.engine.latinDigits
import com.wizlabs.wizdipcharts.engine.numberFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.res.stringResource
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.ui.mascot.text
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.wizlabs.wizdipcharts.engine.Favourites
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.Calibration
import com.wizlabs.wizdipcharts.Tank
import com.wizlabs.wizdipcharts.engine.DipsyAction
import com.wizlabs.wizdipcharts.engine.DipsyBrain
import com.wizlabs.wizdipcharts.engine.DipsyExpression
import com.wizlabs.wizdipcharts.engine.DipsyMood
import com.wizlabs.wizdipcharts.engine.DipsyEvent
import com.wizlabs.wizdipcharts.ui.main.ScreenTop
import com.wizlabs.wizdipcharts.ui.mascot.Dipsy
import com.wizlabs.wizdipcharts.ui.motion.WizBackHandler
import com.wizlabs.wizdipcharts.ui.motion.backPeek
import com.wizlabs.wizdipcharts.ui.motion.enterStagger
import com.wizlabs.wizdipcharts.ui.motion.pressClick
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal
import kotlinx.coroutines.delay
import kotlin.math.abs

/** The two dips a dealer reads off their own printed chart. */
private val FIND_DIPS = listOf(50, 100)
private const val EXACT_L = 1.0   // mean difference treated as the same chart
private const val CLOSE_L = 10.0  // still worth a look
private val litreFmt = numberFormat("#,##0.0")

/** Small "DW N/A" pill for charts whose source states no deadwood. */
@Composable
internal fun NoDwBadge() {
    val pal = LocalPal.current
    Text(
        stringResource(R.string.no_dw), color = pal.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp,
        modifier = Modifier.clip(CircleShape).background(pal.surfaceHi).padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

private fun parseLitres(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 && it.isFinite() }

@Composable
internal fun FindChartScreen(
    tanks: List<Tank>,
    drop: androidx.compose.ui.graphics.Color,
    isSaved: (Tank) -> Boolean,
    favourites: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onRequest: (kl: Int?, at50: Double?, at100: Double?) -> Unit,
    onAdd: (Tank) -> Unit,
) {
    val pal = LocalPal.current
    WizBackHandler("find", onBack = onDismiss)
    val capacities = remember(tanks) { tanks.map { it.kl }.distinct().sorted() }
    var kl by rememberSaveable { mutableStateOf<Int?>(null) }
    var at50 by rememberSaveable { mutableStateOf("") }
    var at100 by rememberSaveable { mutableStateOf("") }
    val readings = listOf(parseLitres(at50), parseLitres(at100))
    val ready = kl != null && readings.all { it != null }
    val results = remember(kl, at50, at100) {
        if (!ready) emptyList() else Calibration.findMatches(tanks, kl!!, FIND_DIPS, readings.map { it!! }).let { found ->
            // Starred tanks lead inside their own match tier (exact, close, different); the error order is never overridden.
            fun tier(m: Calibration.ChartMatch) = if (m.error <= EXACT_L) 0 else if (m.error <= CLOSE_L) 1 else 2
            found.groupBy(::tier).toSortedMap().values.flatMap { Favourites.favouritesFirst(it, { m -> m.tank.id }, favourites) }
        }
    }
    var curiousKey by rememberSaveable { mutableStateOf(0) }
    var curious by remember { mutableStateOf(false) }
    LaunchedEffect(curiousKey) { if (curiousKey > 0) { curious = true; delay(1600); curious = false } }
    val noMatch = ready && (results.isEmpty() || results.first().error > CLOSE_L)

    Column(Modifier.fillMaxSize().backPeek("find").background(pal.bg).safeDrawingPadding()) {
        ScreenTop(stringResource(R.string.find_title), stringResource(R.string.find_sub), onDismiss)
        LazyColumn(
            Modifier.widthIn(max = 600.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "intro") {
                val mood = if (curious) DipsyMood(DipsyExpression.CURIOUS, DipsyAction.SPIN_DROP, DipsyBrain.react(DipsyEvent.NoChartMatch).line, 500)
                else DipsyBrain.react(if (noMatch) DipsyEvent.NoChartMatch else DipsyEvent.FindChartHelp)
                Row(Modifier.fillMaxWidth().enterStagger(0), verticalAlignment = Alignment.CenterVertically) {
                    Dipsy(mood.expression, drop, mood.action, 64.dp, playKey = if (curious) 2 else if (noMatch) 1 else 0)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(mood.text(), color = pal.text, style = DipType.h2.copy(fontSize = 16.sp))
                        Text(
                            stringResource(R.string.find_intro),
                            color = pal.muted, fontSize = 13.sp, lineHeight = 18.sp,
                        )
                    }
                }
            }
            item(key = "kl") {
                Column(Modifier.enterStagger(1)) {
                    Text(stringResource(R.string.find_tank_size), color = pal.muted, style = DipType.label.copy(letterSpacing = 0.8.sp), modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        capacities.forEach { c ->
                            val on = c == kl
                            val bg by animateColorAsState(if (on) pal.primary else pal.surface, tween(200), label = "kl")
                            val stroke by animateColorAsState(if (on) pal.primary else pal.line, tween(200), label = "klStroke")
                            Text(
                                "$c", color = if (on) pal.onPrimary else pal.text, style = DipType.h2.copy(fontSize = 18.sp), textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(16.dp))
                                    .drawBehind { drawRect(bg); drawRoundRect(stroke, cornerRadius = CornerRadius(16.dp.toPx()), style = Stroke(1.dp.toPx())) }
                                    .pressClick { kl = c }.padding(vertical = 12.dp),
                            )
                        }
                    }
                }
            }
            item(key = "inputs") {
                Row(Modifier.enterStagger(2), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ReadingField(stringResource(R.string.find_at50), at50, Modifier.weight(1f)) { at50 = it }
                    ReadingField(stringResource(R.string.find_at100), at100, Modifier.weight(1f)) { at100 = it }
                }
            }
            item(key = "status") {
                val sendDesc = stringResource(R.string.find_send_desc)
                val status = when {
                    kl == null -> stringResource(R.string.find_st_pick)
                    !ready -> stringResource(R.string.find_st_enter)
                    results.isEmpty() -> stringResource(R.string.find_st_none_kl, kl!!)
                    results.first().error <= EXACT_L -> stringResource(R.string.find_st_exact)
                    results.first().error <= CLOSE_L -> stringResource(R.string.find_st_close)
                    else -> stringResource(R.string.find_st_nomatch)
                }
                Column {
                    AnimatedContent(status, transitionSpec = { (fadeIn(tween(200)) + slideInVertically { it / 3 }) togetherWith fadeOut(tween(120)) }, label = "findStatus") { st ->
                        Text(st, color = pal.text, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    }
                    if (noMatch) {
                        Spacer(Modifier.height(10.dp))
                        Box(
                            Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(16.dp)).background(pal.surfaceHi)
                                .pressClick { curiousKey++; onRequest(kl, parseLitres(at50), parseLitres(at100)) }
                                .semantics { role = Role.Button; contentDescription = sendDesc },
                            contentAlignment = Alignment.Center,
                        ) { Text(stringResource(R.string.find_send_us), color = pal.primaryInk, style = DipType.h2.copy(fontSize = 16.sp)) }
                    }
                }
            }
            itemsIndexed(results, key = { _, m -> m.tank.id }) { index, m ->
                MatchCard(index, m, readings.map { it ?: 0.0 }, isSaved(m.tank), Modifier.enterStagger(index)) { onAdd(m.tank) }
            }
        }
    }
}

@Composable
private fun ReadingField(label: String, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    val pal = LocalPal.current
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(pal.surface).padding(horizontal = 14.dp, vertical = 10.dp)) {
        Text(label.uppercase(), color = pal.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value,
                onValueChange = { raw -> val new = raw.latinDigits(); if (new.length <= 9 && new.all { it.isDigit() || it == '.' || it == ',' }) onChange(new) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                textStyle = DipType.dipInput.copy(color = pal.text, fontSize = 26.sp, lineHeight = 30.sp),
                cursorBrush = SolidColor(pal.primary),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                decorationBox = { inner -> Box(contentAlignment = Alignment.CenterStart) { if (value.isEmpty()) Text("0", color = pal.muted.copy(alpha = 0.5f), style = DipType.dipInput.copy(fontSize = 26.sp)); inner() } },
            )
            Text("L", color = pal.muted, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun MatchCard(index: Int, m: Calibration.ChartMatch, readings: List<Double>, saved: Boolean, modifier: Modifier, onAdd: () -> Unit) {
    val pal = LocalPal.current
    val exact = m.error <= EXACT_L
    val close = m.error <= CLOSE_L
    val best = index == 0 && close
    val shape = RoundedCornerShape(22.dp)
    val stroke = if (best) pal.primary else pal.line
    Column(
        modifier.fillMaxWidth().clip(shape).background(pal.surface)
            .drawBehind { drawRoundRect(stroke, cornerRadius = CornerRadius(22.dp.toPx()), style = Stroke((if (best) 2 else 1).dp.toPx())) }
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val (tag, tagBg, tagFg) = when {
                exact -> Triple(stringResource(R.string.tag_exact), pal.primary, pal.onPrimary)
                close -> Triple(stringResource(R.string.tag_close), pal.surfaceHi, pal.text)
                else -> Triple(stringResource(R.string.tag_different), pal.surfaceHi, pal.muted)
            }
            Text(tag, color = tagFg, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(CircleShape).background(tagBg).padding(horizontal = 10.dp, vertical = 3.dp))
            Spacer(Modifier.width(8.dp))
            if (!m.tank.hasDeadwood) NoDwBadge()
            Spacer(Modifier.weight(1f))
            Text("±${litreFmt.format(m.error)} L", color = pal.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(8.dp))
        Text(m.tank.label, color = pal.text, style = DipType.h2)
        Text(m.tank.source ?: m.tank.name.substringAfter(" · ", m.tank.name), color = pal.muted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FIND_DIPS.forEachIndexed { i, dip ->
                val delta = m.volumes[i] - readings[i]
                Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(pal.surfaceHi).padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(stringResource(R.string.dip_at, dip), color = pal.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("${litreFmt.format(m.volumes[i])} L", color = pal.text, style = DipType.mono)
                    Text(
                        if (abs(delta) < 0.05) stringResource(R.string.same_as_yours) else stringResource(R.string.vs_yours, "${if (delta > 0) "+" else "−"}${litreFmt.format(abs(delta))}"),
                        color = pal.muted, fontSize = 11.sp,
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val addShape = RoundedCornerShape(14.dp)
        Box(
            Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(addShape).background(if (saved) pal.surfaceHi else if (close) pal.primary else pal.surfaceHi)
                .pressClick(enabled = !saved, onClick = onAdd),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(saved, transitionSpec = { (scaleIn(spring(dampingRatio = 0.5f)) + fadeIn()) togetherWith fadeOut(tween(90)) }, label = "added") { done ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (done) { Icon(Icons.Default.Check, null, tint = pal.text, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
                    Text(
                        if (done) stringResource(R.string.in_my_charts) else stringResource(R.string.use_this_chart),
                        color = if (done) pal.text else if (close) pal.onPrimary else pal.text, style = DipType.h2.copy(fontSize = 16.sp),
                    )
                }
            }
        }
    }
}
