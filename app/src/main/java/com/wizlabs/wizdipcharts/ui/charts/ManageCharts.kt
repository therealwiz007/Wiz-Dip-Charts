package com.wizlabs.wizdipcharts.ui.charts

import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.res.stringResource
import com.wizlabs.wizdipcharts.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.wizlabs.wizdipcharts.engine.Favourites
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.Tank
import com.wizlabs.wizdipcharts.ui.main.FavouriteStar
import com.wizlabs.wizdipcharts.ui.main.PopCheck
import com.wizlabs.wizdipcharts.ui.main.ProductDot
import com.wizlabs.wizdipcharts.ui.main.ScreenTop
import com.wizlabs.wizdipcharts.ui.motion.WizBackHandler
import com.wizlabs.wizdipcharts.ui.motion.backPeek
import com.wizlabs.wizdipcharts.ui.motion.enterStagger
import com.wizlabs.wizdipcharts.ui.motion.pressClick
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal

/** Pick the charts used at the outlet and name each product ("my charts"). */
@Composable
internal fun ManageChartsScreen(
    tanks: List<Tank>,
    selectedIds: List<String>,
    productNames: SnapshotStateMap<String, String>,
    favourites: List<String>,
    onToggleFavourite: (Tank) -> Unit,
    onDismiss: () -> Unit,
    onFind: () -> Unit,
    onRequest: (kl: Int?) -> Unit,
    onSave: (List<String>) -> Unit,
) {
    val pal = LocalPal.current
    val checked = remember { mutableStateListOf<String>().apply { addAll(selectedIds) } }
    var klFilter by rememberSaveable { mutableStateOf<Int?>(null) }
    val kls = remember(tanks) { tanks.map { it.kl }.distinct().sorted() }
    val shown = Favourites.favouritesFirst(if (klFilter == null) tanks else tanks.filter { it.kl == klFilter }, { it.id }, favourites)
    WizBackHandler("manage", onBack = onDismiss)
    Column(Modifier.fillMaxSize().backPeek("manage").background(pal.bg).safeDrawingPadding()) {
        ScreenTop(stringResource(R.string.menu_manage), null, onDismiss, trailing = {
            Box(
                Modifier.padding(end = 10.dp).heightIn(min = 48.dp).clip(CircleShape).background(pal.primary)
                    .pressClick { onSave(checked.toList()) }.padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center,
            ) { Text(stringResource(R.string.save), color = pal.onPrimary, style = DipType.h2.copy(fontSize = 16.sp)) }
        })
        Column(Modifier.widthIn(max = 600.dp).align(Alignment.CenterHorizontally)) {
            AnimatedContent(checked.size, transitionSpec = { (fadeIn() + slideInVertically { -it / 2 }) togetherWith fadeOut() }, label = "count") { n ->
                Text(
                    if (n == 0) stringResource(R.string.manage_none) else stringResource(R.string.manage_picked, n),
                    color = pal.muted, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                )
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(stringResource(R.string.all), klFilter == null) { klFilter = null }
                kls.forEach { FilterChip("$it KL", klFilter == it) { klFilter = it } }
            }
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "find") {
                    Row(
                        Modifier.fillMaxWidth().enterStagger(0).clip(RoundedCornerShape(20.dp)).background(pal.surfaceHi)
                            .pressClick(scaleTo = 0.97f, onClick = onFind).padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(36.dp).background(pal.primary, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Search, null, tint = pal.onPrimary, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.manage_not_sure), color = pal.text, style = DipType.h2.copy(fontSize = 15.sp))
                            Text(stringResource(R.string.manage_find_sub), color = pal.muted, fontSize = 13.sp)
                        }
                    }
                }
                items(shown, key = { it.id }, contentType = { "chart" }) { chart ->
                    ChartCard(chart, chart.id in checked, productNames[chart.id].orEmpty(), { productNames[chart.id] = it.take(32) }, chart.id in favourites, { onToggleFavourite(chart) }) {
                        if (chart.id in checked) checked.remove(chart.id) else checked.add(chart.id)
                    }
                }
                item(key = "request", contentType = "request") {
                    val notListedDesc = stringResource(R.string.manage_not_listed_desc)
                    Column(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(20.dp)).pressClick(scaleTo = 0.97f) { onRequest(klFilter) }
                            .semantics(mergeDescendants = true) { role = Role.Button; contentDescription = notListedDesc }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(stringResource(R.string.manage_not_listed), color = pal.muted, fontSize = 13.sp)
                        Text(stringResource(R.string.manage_send_chart), color = pal.primaryInk, style = DipType.h2.copy(fontSize = 15.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, on: Boolean, onClick: () -> Unit) {
    val pal = LocalPal.current
    val bg by animateColorAsState(if (on) pal.primary else pal.surface, tween(180), label = "fc")
    Text(
        label, color = if (on) pal.onPrimary else pal.text, style = DipType.h2.copy(fontSize = 15.sp),
        modifier = Modifier.heightIn(min = 48.dp).clip(CircleShape).drawBehind {
            drawRect(bg); if (!on) drawRoundRect(pal.line, cornerRadius = CornerRadius(size.height / 2f), style = Stroke(1.dp.toPx()))
        }.pressClick(onClick = onClick).padding(horizontal = 18.dp, vertical = 12.dp),
    )
}

/** ChartCard: size, dimensions, source and DW; a checked card shows a product-name field. */
@Composable
private fun ChartCard(chart: Tank, isChecked: Boolean, product: String, onProduct: (String) -> Unit, favourite: Boolean, onFavourite: () -> Unit, onToggle: () -> Unit) {
    val pal = LocalPal.current
    val stroke = animateColorAsState(if (isChecked) pal.primary else pal.line, tween(200), label = "rowStroke")
    val pickedWord = stringResource(R.string.picked_suffix)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(pal.surface)
            .drawBehind { drawRoundRect(stroke.value, cornerRadius = CornerRadius(20.dp.toPx()), style = Stroke(1.5.dp.toPx())) }
            .clickable { onToggle() }
            .semantics(mergeDescendants = true) { contentDescription = "${chart.label}${if (isChecked) pickedWord else ""}" }
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PopCheck(isChecked)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(chart.label, color = pal.text, style = DipType.h2.copy(fontSize = 15.sp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!chart.hasDeadwood) { NoDwBadge(); Spacer(Modifier.width(6.dp)) }
                    Text(stringResource(R.string.manage_p1p2, chart.p1Cm, chart.p2Cm, chart.maxDipCm), color = pal.muted, fontSize = 12.sp)
                }
                chart.source?.let { Text(stringResource(R.string.source_label, it), color = pal.muted, fontSize = 11.sp, maxLines = 2) }
            }
            FavouriteStar(favourite, onFavourite)
        }
        AnimatedVisibility(isChecked, enter = fadeIn(tween(200)) + expandVertically(tween(240)), exit = fadeOut(tween(120)) + shrinkVertically(tween(200))) {
            Row(Modifier.fillMaxWidth().padding(start = 38.dp, top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                ProductDot(pal.product(product), 12.dp)
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = product, onValueChange = onProduct, singleLine = true,
                    textStyle = TextStyle(color = pal.text, fontSize = 15.sp, fontWeight = FontWeight.Medium),
                    cursorBrush = SolidColor(pal.primary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).background(pal.surfaceHi, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 14.dp),
                    decorationBox = { inner -> Box { if (product.isEmpty()) Text(stringResource(R.string.product_hint), color = pal.muted, fontSize = 15.sp); inner() } },
                )
            }
        }
    }
}
