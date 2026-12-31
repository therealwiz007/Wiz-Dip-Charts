package com.wizlabs.wizdipcharts.ui.stock

import com.wizlabs.wizdipcharts.engine.latinDigits
import com.wizlabs.wizdipcharts.engine.numberFormat
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.data.DayReport
import com.wizlabs.wizdipcharts.data.StockEntry
import com.wizlabs.wizdipcharts.engine.DaySheet
import com.wizlabs.wizdipcharts.engine.SheetRow
import com.wizlabs.wizdipcharts.ui.main.ActionButton
import com.wizlabs.wizdipcharts.ui.main.CardShape
import com.wizlabs.wizdipcharts.ui.main.ProductDot
import com.wizlabs.wizdipcharts.ui.main.ScreenTop
import com.wizlabs.wizdipcharts.ui.main.volFmt0
import com.wizlabs.wizdipcharts.ui.motion.WizBackHandler
import com.wizlabs.wizdipcharts.ui.motion.backPeek
import com.wizlabs.wizdipcharts.ui.motion.enterStagger
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal
import java.util.Date

private val editsSaver = Saver<SnapshotStateMap<String, String>, ArrayList<String>>(
    save = { m -> ArrayList(m.flatMap { listOf(it.key, it.value) }) },
    restore = { l -> mutableStateMapOf<String, String>().apply { for (i in 0 until l.size - 1 step 2) put(l[i], l[i + 1]) } },
)

private val plain = numberFormat("0.#")

/**
 * Day-end sheet: today's dips become closing stock, opening comes from the last saved earlier day, and the dealer types
 * receipts and sales (nothing the app can know). Typed values survive rotation. "Share image" draws the sheet as a PNG.
 */
@Composable
internal fun DaySheetScreen(
    entries: List<StockEntry>, earlier: List<DayReport>, todayKey: String, drop: Color,
    onBack: () -> Unit, onShared: () -> Unit,
) {
    val pal = LocalPal.current
    val ctx = LocalContext.current
    WizBackHandler("sheet", onBack = onBack)
    val edits = rememberSaveable(saver = editsSaver) { mutableStateMapOf<String, String>() }
    val rows = DaySheet.rows(entries, earlier, todayKey, edits)
    val dateLabel = remember { DateFormat.getLongDateFormat(ctx).format(Date()).latinDigits() }

    fun fieldText(r: SheetRow, key: String, value: Double?): String = edits["${r.tankId}|$key"] ?: value?.let { plain.format(it) }.orEmpty()
    fun fillSales() {
        rows.forEach { r ->
            val s = DaySheet.suggestSales(r.opening, r.receipts, r.closing)
            if (s != null) edits["${r.tankId}|sales"] = plain.format(s)
        }
    }

    Column(Modifier.fillMaxSize().backPeek("sheet").background(pal.bg).safeDrawingPadding().imePadding()) {
        ScreenTop(stringResource(R.string.sheet_title), dateLabel, onBack)
        Column(Modifier.widthIn(max = 600.dp).align(Alignment.CenterHorizontally).padding(horizontal = 16.dp)) {
            Text(stringResource(R.string.sheet_hint), color = pal.muted, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(rows, key = { _, r -> r.tankId }, contentType = { _, _ -> "row" }) { i, r ->
                    Column(
                        Modifier.fillMaxWidth().then(if (i < 6) Modifier.enterStagger(i) else Modifier).background(pal.surface, CardShape).border(1.dp, pal.line, CardShape).padding(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProductDot(pal.product(r.product), 10.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(r.product.ifEmpty { stringResource(R.string.sheet_tank) }, color = pal.text, style = DipType.h2, modifier = Modifier.weight(1f), maxLines = 1)
                            Text("${volFmt0.format(r.closing)} L", color = pal.text, style = DipType.mono.copy(fontSize = 18.sp))
                        }
                        Text(r.tankLabel, color = pal.muted, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(bottom = 8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SheetField(stringResource(R.string.col_opening), fieldText(r, "opening", r.opening), Modifier.weight(1f)) { edits["${r.tankId}|opening"] = it }
                            SheetField(stringResource(R.string.col_receipts), fieldText(r, "receipts", r.receipts), Modifier.weight(1f)) { edits["${r.tankId}|receipts"] = it }
                            SheetField(stringResource(R.string.col_sales), fieldText(r, "sales", r.sales), Modifier.weight(1f)) { edits["${r.tankId}|sales"] = it }
                        }
                    }
                }
                item(key = "totals") {
                    val t = DaySheet.totals(rows)
                    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
                        Text(stringResource(R.string.sheet_total), color = pal.muted, style = DipType.h2.copy(fontSize = 15.sp), modifier = Modifier.weight(1f))
                        Text(stringResource(R.string.sheet_totals_line, volFmt0.format(t.receipts), volFmt0.format(t.sales), volFmt0.format(t.closing)), color = pal.text, style = DipType.mono, textAlign = TextAlign.End)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton(stringResource(R.string.sheet_fill_sales), null, true, primary = false, Modifier.weight(1f)) { fillSales() }
                ActionButton(stringResource(R.string.sheet_share), Icons.Default.Share, rows.isNotEmpty(), primary = true, Modifier.weight(1f)) {
                    val bmp = DaySheetImage.render(ctx, dateLabel, rows)
                    DaySheetImage.share(ctx, bmp, ctx.getString(R.string.sheet_share))
                    bmp.recycle()
                    onShared()
                }
            }
        }
    }
}

@Composable
private fun SheetField(label: String, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    val pal = LocalPal.current
    Column(modifier.background(pal.surfaceHi, RoundedCornerShape(14.dp)).padding(horizontal = 10.dp, vertical = 6.dp)) {
        Text(label.uppercase(), color = pal.muted, fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, letterSpacing = 0.5.sp, maxLines = 1)
        BasicTextField(
            value = value,
            onValueChange = { raw -> val new = raw.latinDigits(); if (new.length <= 9 && new.all { it.isDigit() || it == '.' || it == ',' }) onChange(new) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            textStyle = DipType.mono.copy(color = pal.text, fontSize = 18.sp),
            cursorBrush = SolidColor(pal.primary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
            decorationBox = { inner -> Box(Modifier.heightIn(min = 40.dp), contentAlignment = Alignment.CenterStart) { if (value.isEmpty()) Text("0", color = pal.muted.copy(alpha = 0.5f), style = DipType.mono.copy(fontSize = 18.sp)); inner() } },
        )
    }
}
