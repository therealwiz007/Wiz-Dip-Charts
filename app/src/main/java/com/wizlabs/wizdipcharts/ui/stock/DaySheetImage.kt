package com.wizlabs.wizdipcharts.ui.stock

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.engine.SheetRow
import com.wizlabs.wizdipcharts.engine.SheetTotals
import com.wizlabs.wizdipcharts.engine.DaySheet
import java.io.File
import java.text.DecimalFormat

/** Referrer-tagged Play link used on every share card (PLAN 12.6). */
internal const val SHEET_PLAY_LINK =
    "https://play.google.com/store/apps/details?id=com.wizlabs.wizdipcharts&referrer=utm_source%3Dshare%26utm_medium%3Ddipcharts"

/**
 * Draws the day-end sheet as a 1080 px wide PNG with plain android.graphics (no extra dependency, nothing decoded).
 * The card is white on purpose: it is read on other phones and printed. No ads, no personal data, no location.
 */
internal object DaySheetImage {
    private const val W = 1080
    private const val M = 48f
    private val INK = Color.parseColor("#0F141B")
    private val MUTED = Color.parseColor("#4F5B6B")
    private val LINE = Color.parseColor("#D9DEE6")
    private val ORANGE = Color.parseColor("#E86A00")
    private val DEEP_ORANGE = Color.parseColor("#B34E00")
    private val SOFT = Color.parseColor("#F4F5F7")

    fun render(ctx: Context, dateLabel: String, rows: List<SheetRow>): Bitmap {
        val bold = ResourcesCompat.getFont(ctx, R.font.barlow_bold) ?: Typeface.DEFAULT_BOLD
        val semi = ResourcesCompat.getFont(ctx, R.font.barlow_semibold) ?: Typeface.DEFAULT_BOLD
        fun tp(size: Float, color: Int, face: Typeface) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = size; this.color = color; typeface = face }
        val n = DecimalFormat("#,##0")
        fun v(x: Double?) = if (x == null) "\u2013" else n.format(x)
        val dash = ctx.getString(R.string.sheet_tank)

        val title = tp(54f, INK, bold); val date = tp(34f, INK, semi)
        val prod = tp(40f, INK, bold); val sub = tp(27f, MUTED, semi); val cap = tp(24f, MUTED, semi)
        val num = tp(38f, INK, bold); val foot = tp(26f, MUTED, semi); val brand = tp(32f, INK, bold)
        val colW = (W - 2 * M) / 4f

        val perProduct = DaySheet.productTotals(rows).filter { (name, _) -> rows.count { it.product.equals(name, true) } >= 2 }
        val footerText = ctx.getString(R.string.sheet_disclaimer) + "\n" + ctx.getString(R.string.sheet_not_affiliated)
        val footLayout = StaticLayout.Builder.obtain(footerText, 0, footerText.length, foot, (W - 2 * M).toInt()).setLineSpacing(4f, 1f).build()

        val headerH = 190f; val rowH = 214f; val totalH = 178f
        val extraTotals = perProduct.size + (if (rows.size > 1) 1 else 0)
        val h = (headerH + 40f + rows.size * rowH + 20f + extraTotals * totalH + 30f + footLayout.height + 150f).toInt()

        val bmp = Bitmap.createBitmap(W, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = ORANGE; c.drawRect(0f, 0f, W.toFloat(), headerH, p)
        c.drawText(ctx.getString(R.string.sheet_title), M, 84f, title)
        c.drawText(dateLabel, M, 140f, date)

        var y = headerH + 40f
        fun numberCell(label: String, value: String, x: Float, yy: Float, emphasise: Boolean = false) {
            c.drawText(label.uppercase(), x, yy, cap)
            c.drawText(value, x, yy + 46f, if (emphasise) tp(42f, DEEP_ORANGE, bold) else num)
        }
        rows.forEach { r ->
            p.color = SOFT; c.drawRoundRect(RectF(M - 12f, y, W - M + 12f, y + rowH - 24f), 22f, 22f, p)
            val name = r.product.ifEmpty { dash }
            c.drawText(TextUtils.ellipsize(name, prod, W - 2 * M - 24f, TextUtils.TruncateAt.END).toString(), M + 4f, y + 52f, prod)
            c.drawText(TextUtils.ellipsize(r.tankLabel, sub, W - 2 * M - 24f, TextUtils.TruncateAt.END).toString(), M + 4f, y + 90f, sub)
            val yy = y + 142f
            numberCell(ctx.getString(R.string.col_opening), v(r.opening), M + 4f, yy)
            numberCell(ctx.getString(R.string.col_receipts), v(r.receipts), M + 4f + colW, yy)
            numberCell(ctx.getString(R.string.col_sales), v(r.sales), M + 4f + 2 * colW, yy)
            numberCell(ctx.getString(R.string.col_closing), v(r.closing), M + 4f + 3 * colW, yy, emphasise = true)
            y += rowH
        }
        y += 20f
        fun totalRow(label: String, t: SheetTotals, hasOpening: Boolean) {
            p.color = LINE; c.drawRect(M, y, W - M, y + 3f, p)
            c.drawText(label, M + 4f, y + 60f, prod)
            val yy = y + 118f
            numberCell(ctx.getString(R.string.col_opening), if (hasOpening) n.format(t.opening) else "\u2013", M + 4f, yy)
            numberCell(ctx.getString(R.string.col_receipts), n.format(t.receipts), M + 4f + colW, yy)
            numberCell(ctx.getString(R.string.col_sales), n.format(t.sales), M + 4f + 2 * colW, yy)
            numberCell(ctx.getString(R.string.col_closing), n.format(t.closing), M + 4f + 3 * colW, yy, emphasise = true)
            y += totalH
        }
        perProduct.forEach { (name, t) -> totalRow(ctx.getString(R.string.sheet_total_of, name), t, rows.filter { it.product.equals(name, true) }.all { it.opening != null }) }
        if (rows.size > 1) totalRow(ctx.getString(R.string.sheet_total), DaySheet.totals(rows), rows.all { it.opening != null })
        y += 30f

        c.save(); c.translate(M, y); footLayout.draw(c); c.restore()
        y += footLayout.height + 70f
        p.color = LINE; c.drawRect(M, y - 40f, W - M, y - 37f, p)
        c.drawText(ctx.getString(R.string.sheet_made), M, y + 10f, brand)
        c.drawText("play.google.com  \u00B7  Wiz Dip Charts", M, y + 52f, foot)
        return bmp
    }

    /** Writes the PNG to the cache share folder and opens the system share sheet for it (FileProvider, read grant only). */
    fun share(ctx: Context, bmp: Bitmap, chooserTitle: String) {
        val dir = File(ctx.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, "day-end-sheet.png")
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, ctx.getString(R.string.sheet_made) + "\n" + SHEET_PLAY_LINK)
            putExtra(Intent.EXTRA_SUBJECT, ctx.getString(R.string.sheet_title))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = android.content.ClipData.newRawUri("sheet", uri)
        }
        ctx.startActivity(Intent.createChooser(send, chooserTitle).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }
}
