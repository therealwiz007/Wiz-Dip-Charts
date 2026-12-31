package com.wizlabs.wizdipcharts.ui.stock

import com.wizlabs.wizdipcharts.engine.latinDigits
import android.text.format.DateUtils
import androidx.compose.ui.res.stringResource
import com.wizlabs.wizdipcharts.R
import androidx.compose.ui.platform.LocalContext
import com.wizlabs.wizdipcharts.ui.mascot.text
import com.wizlabs.wizdipcharts.ui.main.tanksText
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.data.DayReport
import com.wizlabs.wizdipcharts.data.StockEntry
import com.wizlabs.wizdipcharts.data.StockFormat
import com.wizlabs.wizdipcharts.data.StockHistory
import com.wizlabs.wizdipcharts.engine.DipsyBrain
import com.wizlabs.wizdipcharts.engine.DipsyEvent
import com.wizlabs.wizdipcharts.ui.main.ActionButton
import com.wizlabs.wizdipcharts.ui.main.CardShape
import com.wizlabs.wizdipcharts.ui.main.CopyButton
import com.wizlabs.wizdipcharts.ui.main.HLine
import com.wizlabs.wizdipcharts.ui.main.MiniTank
import com.wizlabs.wizdipcharts.ui.main.ScreenTop
import com.wizlabs.wizdipcharts.ui.main.ProductDot
import com.wizlabs.wizdipcharts.ui.main.dipFmt
import com.wizlabs.wizdipcharts.ui.main.volFmt0
import com.wizlabs.wizdipcharts.ui.mascot.Dipsy
import com.wizlabs.wizdipcharts.ui.motion.WizBackHandler
import com.wizlabs.wizdipcharts.ui.motion.backPeek
import com.wizlabs.wizdipcharts.ui.motion.enterStagger
import com.wizlabs.wizdipcharts.ui.motion.pressClick
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val timeFmt get() = SimpleDateFormat("h:mm a", Locale.getDefault())

/** StockTable: one row per tank (product colour, name, dip, time, litres) plus per-product totals. */
@Composable
internal fun StockTable(entries: List<StockEntry>, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    Column(modifier.fillMaxWidth().background(pal.surface, CardShape).border(1.dp, pal.line, CardShape).padding(vertical = 6.dp)) {
        entries.forEachIndexed { i, e ->
            if (i > 0) HLine(inset = 16.dp)
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                MiniTank((e.volume / e.capacity).toFloat(), pal.product(e.product))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (e.product.isNotEmpty()) { ProductDot(pal.product(e.product), 9.dp); Spacer(Modifier.width(6.dp)) }
                        Text(
                            if (e.product.isNotEmpty()) e.product else stringResource(R.string.sheet_tank), color = pal.text, style = DipType.h2.copy(fontSize = 15.sp),
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(e.tankLabel, color = pal.muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${dipFmt.format(e.dip)} cm · ${timeFmt.format(Date(e.at)).latinDigits()}", color = pal.muted, fontSize = 12.sp)
                }
                Text("${volFmt0.format(e.volume)} L", color = pal.text, style = DipType.mono.copy(fontSize = 18.sp), textAlign = TextAlign.End)
            }
        }
        val totals = StockFormat.totals(entries)
        if (totals.isNotEmpty()) {
            HLine()
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                totals.forEach { (product, litres) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProductDot(pal.product(product), 10.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.sheet_total_of, product), color = pal.muted, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text("${volFmt0.format(litres)} L", color = pal.text, style = DipType.mono.copy(fontSize = 17.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CopyShareRow(onCopy: () -> Unit, onShare: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CopyButton(true, Modifier.weight(1f), onCopy)
        ActionButton(stringResource(R.string.btn_share), Icons.Default.Share, true, primary = true, Modifier.weight(1f), onShare)
    }
}

/** Today's stock (handoff 12.3). Saving to history happens automatically in the app shell. */
@Composable
internal fun StockScreen(entries: List<StockEntry>, drop: Color, onBack: () -> Unit, onHistory: () -> Unit, onSheet: () -> Unit, onCopy: (String) -> Unit, onShare: (String, String) -> Unit) {
    val pal = LocalPal.current
    WizBackHandler("stock", onBack = onBack)
    val shareStockTitle = stringResource(R.string.share_stock)
    val reportCtx = LocalContext.current
    val text = remember(entries) { StockFormat.report(entries, System.currentTimeMillis(), labels = reportLabels(reportCtx)) }
    Column(Modifier.fillMaxSize().backPeek("stock").background(pal.bg).safeDrawingPadding()) {
        ScreenTop(stringResource(R.string.todays_stock), if (entries.isEmpty()) null else tanksText(R.plurals.tanks_dipped, entries.size), onBack, trailing = {
            Row(
                Modifier.heightIn(min = 48.dp).clip(CircleShape).border(1.dp, pal.line, CircleShape).pressClick(onClick = onHistory).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.DateRange, null, tint = pal.primaryInk, modifier = Modifier.width(18.dp).height(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.history), color = pal.text, style = DipType.h2.copy(fontSize = 15.sp))
            }
            Spacer(Modifier.width(8.dp))
        })
        Column(Modifier.widthIn(max = 600.dp).align(Alignment.CenterHorizontally).padding(horizontal = 16.dp)) {
            if (entries.isEmpty()) {
                val mood = DipsyBrain.react(DipsyEvent.NoDipsToday)
                Column(Modifier.fillMaxWidth().padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Dipsy(mood.expression, drop, mood.action, 120.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(mood.text(), color = pal.text, style = DipType.h2.copy(fontSize = 19.sp))
                    Text(stringResource(R.string.stock_empty_hint), color = pal.muted, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    item {
                        StockTable(entries, Modifier.enterStagger(0)); CopyShareRow({ onCopy(text) }, { onShare(shareStockTitle, text) })
                        ActionButton(androidx.compose.ui.res.stringResource(com.wizlabs.wizdipcharts.R.string.sheet_button), Icons.Default.DateRange, true, primary = false, Modifier.fillMaxWidth().padding(top = 8.dp), onSheet)
                    }
                    item {
                        Text(stringResource(R.string.stock_saved_note), color = pal.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp, start = 4.dp))
                    }
                }
            }
        }
    }
}

private fun dayLabel(ctx: android.content.Context, day: String, history: StockHistory): String {
    val today = history.dayKey(System.currentTimeMillis())
    val yesterday = history.dayKey(System.currentTimeMillis() - DateUtils.DAY_IN_MILLIS)
    if (day == today) return ctx.getString(R.string.today)
    if (day == yesterday) return ctx.getString(R.string.yesterday)
    val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(day) ?: return day
    return SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(d).latinDigits()
}

/** Stock history (handoff 12.4): the last 7 saved days, tap for a read-only report you can share. */
@Composable
internal fun HistoryScreen(history: StockHistory, reports: List<DayReport>, drop: Color, onBack: () -> Unit, onCopy: (String) -> Unit, onShare: (String, String) -> Unit) {
    val pal = LocalPal.current
    val shareStockTitle = stringResource(R.string.share_stock)
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    WizBackHandler("history", onBack = { if (open != null) open = null else onBack() })
    val selected = reports.firstOrNull { it.day == open }
    Column(Modifier.fillMaxSize().backPeek("history").background(pal.bg).safeDrawingPadding()) {
        ScreenTop(
            if (selected != null) dayLabel(LocalContext.current, selected.day, history) else stringResource(R.string.stock_history),
            if (selected != null) stringResource(R.string.read_only_report) else stringResource(R.string.last_saved_days, StockHistory.SHOWN_DAYS),
            { if (open != null) open = null else onBack() },
        )
        AnimatedContent(
            selected?.day, label = "history",
            transitionSpec = {
                if (targetState != null) (slideInHorizontally(tween(260)) { it / 8 } + fadeIn(tween(220))) togetherWith fadeOut(tween(120))
                else fadeIn(tween(220)) togetherWith (slideOutHorizontally(tween(200)) { it / 8 } + fadeOut(tween(120)))
            },
            modifier = Modifier.widthIn(max = 600.dp).align(Alignment.CenterHorizontally),
        ) { day ->
            val rep = reports.firstOrNull { it.day == day }
            if (rep == null) {
                if (reports.isEmpty()) {
                    val mood = DipsyBrain.react(DipsyEvent.NoDipsToday)
                    Column(Modifier.fillMaxWidth().padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Dipsy(mood.expression, drop, mood.action, 120.dp)
                        Text(stringResource(R.string.no_saved_days), color = pal.text, style = DipType.h2.copy(fontSize = 19.sp), modifier = Modifier.padding(top = 12.dp))
                        Text(stringResource(R.string.saved_days_hint), color = pal.muted, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(reports, key = { it.day }) { r ->
                            Row(
                                Modifier.fillMaxWidth().clip(CardShape).background(pal.surface).border(1.dp, pal.line, CardShape)
                                    .clickable { open = r.day }.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(dayLabel(LocalContext.current, r.day, history), color = pal.text, style = DipType.h2)
                                    Text(tanksText(R.plurals.tanks_count, r.entries.size), color = pal.muted, fontSize = 13.sp)
                                }
                                Text("${volFmt0.format(r.entries.sumOf { it.volume })} L", color = pal.text, style = DipType.mono.copy(fontSize = 18.sp))
                            }
                        }
                    }
                }
            } else {
                val text = StockFormat.report(rep.entries, rep.savedAt, labels = reportLabels(LocalContext.current))
                LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
                    item { StockTable(rep.entries); CopyShareRow({ onCopy(text) }, { onShare(shareStockTitle, text) }) }
                }
            }
        }
    }
}

/** Report labels in the user's language (the share text people paste into WhatsApp). */
internal fun reportLabels(ctx: android.content.Context) =
    com.wizlabs.wizdipcharts.data.ReportLabels(ctx.getString(R.string.report_title)) { product -> ctx.getString(R.string.sheet_total_of, product) }
