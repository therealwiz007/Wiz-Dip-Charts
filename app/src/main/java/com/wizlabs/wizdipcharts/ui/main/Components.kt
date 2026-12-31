package com.wizlabs.wizdipcharts.ui.main

import com.wizlabs.wizdipcharts.engine.latinDigits
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.res.stringResource
import com.wizlabs.wizdipcharts.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.Tank
import com.wizlabs.wizdipcharts.ui.motion.pressClick
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal
import com.wizlabs.wizdipcharts.ui.theme.Pal
import kotlinx.coroutines.delay

internal val CardShape = RoundedCornerShape(22.dp)
internal val ResultShape = RoundedCornerShape(24.dp)
internal val ChipShape = CircleShape
internal val ButtonShape = RoundedCornerShape(16.dp)

internal fun capacity(t: Tank) = t.volumes[t.maxDipCm]

/** Name without the KL prefix, e.g. "211×625 DW: 18 L". */
internal fun chartTitle(t: Tank) = t.label.substringAfter(" - ", t.label)

@Composable
internal fun HLine(inset: Dp = 0.dp) {
    Box(Modifier.fillMaxWidth().padding(horizontal = inset).height(1.dp).background(LocalPal.current.line))
}

/** Small product-coloured dot (the station colour code). */
@Composable
internal fun ProductDot(color: Color, size: Dp = 10.dp) {
    Box(Modifier.size(size).background(color, CircleShape))
}

/** TankChipRow item: product colour dot + capacity + product. */
@Composable
internal fun TankChip(t: Tank, product: String, selected: Boolean, hasDip: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    val bg = animateColorAsState(if (selected) pal.surfaceHi else pal.surface, tween(200), label = "chipBg")
    val stroke = animateColorAsState(if (selected) pal.primary else pal.line, tween(200), label = "chipStroke")
    val kindColor = pal.product(product)
    val tankWord = stringResource(R.string.chip_tank); val selWord = stringResource(R.string.chip_selected)
    val desc = "${t.kl} KL ${product.ifEmpty { tankWord }}${if (selected) selWord else ""}"
    Row(
        Modifier.heightIn(min = 52.dp).clip(ChipShape)
            .drawBehind {
                drawRect(bg.value)
                drawRoundRect(stroke.value, cornerRadius = CornerRadius(size.height / 2f), style = Stroke((if (selected) 2 else 1).dp.toPx()))
            }
            .pressClick(onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = desc; this.selected = selected }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProductDot(kindColor, 12.dp)
        Spacer(Modifier.width(10.dp))
        Column {
            Text("${t.kl} KL", color = pal.text, style = DipType.h2, maxLines = 1)
            Text(
                product.ifEmpty { chartTitle(t) }, color = pal.muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 120.dp),
            )
        }
        AnimatedVisibility(hasDip, enter = scaleIn(spring(dampingRatio = 0.5f)) + fadeIn(), exit = scaleOut() + fadeOut()) {
            Row { Spacer(Modifier.width(8.dp)); Box(Modifier.size(7.dp).background(pal.primary, CircleShape)) }
        }
    }
}

/** Two-way switch with a sliding pill drawn in the draw phase. */
@Composable
internal fun SegmentedControl(options: List<String>, selectedIndex: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    val pal = LocalPal.current
    val pos = animateFloatAsState(selectedIndex.toFloat(), spring(dampingRatio = 0.8f, stiffness = 420f), label = "seg")
    Row(
        modifier.fillMaxWidth().background(pal.surfaceHi, RoundedCornerShape(16.dp)).padding(4.dp)
            .drawBehind {
                val segW = size.width / options.size
                drawRoundRect(pal.surface, Offset(segW * pos.value, 0f), Size(segW, size.height), CornerRadius(13.dp.toPx()))
                drawRoundRect(pal.primary, Offset(segW * pos.value + 14.dp.toPx(), size.height - 3.dp.toPx()), Size(segW - 28.dp.toPx(), 3.dp.toPx()), CornerRadius(2.dp.toPx()))
            },
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val color by animateColorAsState(if (selected) pal.text else pal.muted, label = "segText")
            Box(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(13.dp)).clickable { onSelect(index) }
                    .semantics { this.selected = selected }.padding(vertical = 11.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, color = color, style = DipType.h2.copy(fontSize = 15.sp), maxLines = 1) }
        }
    }
}

/** Huge numeric field with a unit suffix. [scale] 1.5 gives big-number mode. */
@Composable
internal fun DipInput(
    label: String, hint: String, value: String, unit: String, maxLength: Int, error: Boolean, scale: Float,
    onDone: () -> Unit, focusKey: Int = 0, onChange: (String) -> Unit,
) {
    val requester = remember { androidx.compose.ui.focus.FocusRequester() }
    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    LaunchedEffect(focusKey) { if (focusKey > 0) { delay(350); runCatching { requester.requestFocus() }; keyboard?.show() } }
    val pal = LocalPal.current
    var focused by remember { mutableStateOf(false) }
    val bg = animateColorAsState(if (focused) pal.surfaceHi else pal.surface, tween(200), label = "fieldBg")
    val line = animateFloatAsState(if (focused) 1f else 0f, tween(300, easing = FastOutSlowInEasing), label = "fieldLine")
    val lineColor = if (error) pal.bad else pal.primary
    val size = (40 * scale).sp
    Column(
        Modifier.fillMaxWidth().padding(6.dp).clip(RoundedCornerShape(18.dp))
            .drawBehind {
                drawRect(bg.value)
                val lw = this.size.width * line.value
                if (lw > 0f) drawRect(lineColor, Offset((this.size.width - lw) / 2f, this.size.height - 3.dp.toPx()), Size(lw, 3.dp.toPx()))
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            Text(label.uppercase(), color = pal.muted, style = DipType.label.copy(letterSpacing = 0.8.sp), modifier = Modifier.weight(1f))
            Text(hint, color = if (error) pal.bad else pal.muted, fontSize = 13.sp, fontWeight = if (error) FontWeight.SemiBold else FontWeight.Normal)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value,
                onValueChange = { raw -> val new = raw.latinDigits(); if (new.length <= maxLength && new.all { it.isDigit() || it == '.' || it == ',' }) onChange(new) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                textStyle = DipType.dipInput.copy(fontSize = size, lineHeight = size * 1.1f, color = if (error) pal.bad else pal.text),
                cursorBrush = SolidColor(pal.primary),
                modifier = Modifier.weight(1f).focusRequester(requester).onFocusChanged { focused = it.isFocused },
                decorationBox = { inner ->
                    Box {
                        if (value.isEmpty()) Text("0", color = pal.muted.copy(alpha = 0.5f), style = DipType.dipInput.copy(fontSize = size, lineHeight = size * 1.1f))
                        inner()
                    }
                },
            )
            AnimatedVisibility(value.isNotEmpty(), enter = scaleIn(spring(dampingRatio = 0.5f)) + fadeIn(), exit = scaleOut() + fadeOut()) {
                IconButton(onClick = { onChange("") }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, stringResource(R.string.nav_clear), tint = pal.muted, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(4.dp))
            Text(unit, color = pal.muted, style = DipType.h2.copy(fontSize = 18.sp))
        }
    }
}

/** One line of text that shrinks (never below [minSize]) so it always fits the available width. */
@Composable
internal fun FitText(text: String, style: TextStyle, minSize: TextUnit, color: Color, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
        val maxPx = constraints.maxWidth.toFloat()
        var s = style
        val w = measurer.measure(text, style.copy(color = color), maxLines = 1, softWrap = false).size.width
        if (w > maxPx && maxPx > 0f) {
            val k = (maxPx / w).coerceAtLeast(minSize.value / style.fontSize.value)
            s = style.copy(fontSize = style.fontSize * k, lineHeight = style.lineHeight * k)
        }
        Text(text, style = s, color = color, maxLines = 1, softWrap = false)
    }
}

@Composable
internal fun ActionButton(label: String, icon: ImageVector?, enabled: Boolean, primary: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val pal = LocalPal.current
    val bg = if (primary) pal.primary else Color.Transparent
    val fg = if (primary) pal.onPrimary else pal.text
    Row(
        modifier.heightIn(min = 48.dp).graphicsLayer { alpha = if (enabled) 1f else 0.4f }.clip(ButtonShape).background(bg)
            .then(if (primary) Modifier else Modifier.border(1.dp, pal.line, ButtonShape))
            .pressClick(enabled = enabled, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(7.dp)) }
        Text(label, color = fg, style = DipType.h2.copy(fontSize = 16.sp), maxLines = 1)
    }
}

@Composable
internal fun CopyButton(enabled: Boolean, modifier: Modifier, onCopy: () -> Unit) {
    val pal = LocalPal.current
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) { if (copied) { delay(1400); copied = false } }
    Box(
        modifier.heightIn(min = 48.dp).graphicsLayer { alpha = if (enabled) 1f else 0.4f }.clip(ButtonShape).border(1.dp, pal.line, ButtonShape)
            .pressClick(enabled = enabled) { onCopy(); copied = true },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(copied, transitionSpec = { (scaleIn(spring(dampingRatio = 0.5f)) + fadeIn()) togetherWith fadeOut(tween(90)) }, label = "copied") { done ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (done) Icon(Icons.Default.Check, null, tint = pal.text, modifier = Modifier.size(18.dp)) else CopyGlyph(pal.text)
                Spacer(Modifier.width(7.dp))
                Text(if (done) stringResource(R.string.btn_copied) else stringResource(R.string.btn_copy), color = pal.text, style = DipType.h2.copy(fontSize = 16.sp))
            }
        }
    }
}

/** Two overlapping squares (material-icons-core has no copy icon). */
@Composable
internal fun CopyGlyph(color: Color, size: Dp = 17.dp) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width; val sw = s * 0.11f; val r = CornerRadius(s * 0.14f)
        drawRoundRect(color, topLeft = Offset(s * 0.34f, s * 0.34f), size = Size(s * 0.6f, s * 0.6f), cornerRadius = r, style = Stroke(sw))
        drawRoundRect(color, topLeft = Offset(s * 0.06f, s * 0.06f), size = Size(s * 0.6f, s * 0.6f), cornerRadius = r, style = Stroke(sw))
    }
}

/** Round check that pops in with a spring. */
@Composable
internal fun PopCheck(checked: Boolean) {
    val pal = LocalPal.current
    val s = animateFloatAsState(if (checked) 1f else 0f, spring(dampingRatio = 0.5f, stiffness = 500f), label = "check")
    Box(
        Modifier.size(26.dp).drawBehind {
            val r = size.minDimension / 2f
            drawCircle(pal.steel.copy(alpha = 0.7f), r - 1.dp.toPx(), style = Stroke(1.6.dp.toPx()))
            val k = s.value
            if (k > 0.01f) drawCircle(pal.primary, r * k.coerceAtMost(1.1f))
        },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Default.Check, null, tint = pal.onPrimary, modifier = Modifier.size(16.dp).graphicsLayer { val k = s.value; scaleX = k; scaleY = k; alpha = k.coerceIn(0f, 1f) })
    }
}

/** A tiny capsule showing how full a tank is (stock rows), in the product colour. */
@Composable
internal fun MiniTank(fill: Float, color: Color) {
    val pal = LocalPal.current
    val f = animateFloatAsState(fill.coerceIn(0f, 1f), tween(500, easing = FastOutSlowInEasing), label = "mini")
    Box(
        Modifier.size(width = 32.dp, height = 18.dp).drawBehind {
            val r = CornerRadius(size.height / 2f)
            val capsule = androidx.compose.ui.graphics.Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, size.width, size.height, r)) }
            drawPath(capsule, pal.surfaceHi)
            val fw = size.width * f.value
            if (fw > 0f) clipPath(capsule) { drawRect(color, Offset.Zero, Size(fw, size.height)) }
            drawPath(capsule, pal.steel, style = Stroke(1.5.dp.toPx()))
        },
    )
}

/** Wordmark: "Wiz" Bold then the product word SemiBold (family layer of every Wiz app). */
@Composable
internal fun Wordmark(product: String = "Dip Charts", size: TextUnit = 20.sp) {
    val pal = LocalPal.current
    // The brand name always reads "Wiz Dip Charts", also in right-to-left languages.
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("Wiz", color = pal.primaryInk, style = DipType.h1.copy(fontSize = size, lineHeight = size * 1.2f), maxLines = 1, softWrap = false)
            Spacer(Modifier.width(5.dp))
            Text(product, color = pal.text, style = DipType.h2.copy(fontSize = size, lineHeight = size * 1.2f), maxLines = 1, softWrap = false)
        }
    }
}

/** Tank-and-dipstick tile used in the top bar (code drawn; no letters). */
@Composable
internal fun AppMark(size: Dp = 36.dp) {
    val pal = LocalPal.current
    Box(Modifier.size(size).background(if (pal.dark) pal.surfaceHi else Color(0xFF171B22), RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size * 0.62f)) {
            val w = this.size.width; val h = this.size.height; val s = w * 0.1f
            drawRoundRect(Color(0xFFFF8A00), Offset(w * 0.06f, h * 0.38f), Size(w * 0.88f, h * 0.5f), CornerRadius(h * 0.25f), style = Stroke(s))
            drawLine(Color(0xFFD4A048), Offset(w * 0.5f, h * 0.04f), Offset(w * 0.5f, h * 0.72f), w * 0.13f, StrokeCap.Round)
            drawLine(Color(0xFFFF8A00), Offset(w * 0.16f, h * 0.64f), Offset(w * 0.84f, h * 0.64f), s * 0.8f, StrokeCap.Round)
        }
    }
}

/** Star toggle for a favourite tank: filled signal orange when on, muted when off. 48 dp target, announced as a toggle. */
@Composable
internal fun FavouriteStar(on: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    val tint by animateColorAsState(if (on) pal.primary else pal.muted, tween(180), label = "star")
    val scale by animateFloatAsState(if (on) 1.12f else 1f, spring(dampingRatio = 0.45f, stiffness = 500f), label = "starScale")
    val label = androidx.compose.ui.res.stringResource(if (on) com.wizlabs.wizdipcharts.R.string.fav_remove else com.wizlabs.wizdipcharts.R.string.fav_add)
    Box(
        modifier.size(48.dp).clip(CircleShape).clickable(onClick = onToggle).semantics { contentDescription = label; role = Role.Switch; toggleableState = ToggleableState(on) },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Default.Star, null, tint = tint, modifier = Modifier.size(24.dp).graphicsLayer { scaleX = scale; scaleY = scale })
    }
}

/** "3 tanks" style counts through Android plurals (Hindi has its own forms). */
@Composable
internal fun tanksText(@androidx.annotation.PluralsRes id: Int, n: Int): String =
    androidx.compose.ui.platform.LocalContext.current.resources.getQuantityString(id, n, n)
