package com.wizlabs.wizdipcharts.data

import com.wizlabs.wizdipcharts.engine.latinDigits
import java.io.File
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** One tank's entry in a day's stock report. Pure data, no Android types. */
data class StockEntry(
    val tankId: String,
    val tankLabel: String,
    val product: String,
    val dip: Double,
    val volume: Double,
    val capacity: Double,
    val at: Long,
)

data class DayReport(val day: String, val savedAt: Long, val entries: List<StockEntry>)

/** Words in the share text. English by default; the UI passes the user's language. */
class ReportLabels(val title: String = "Tank stock", val total: (String) -> String = { "Total $it" })

/** Report text. The layout is the same as release 1.x: people paste it into WhatsApp groups and registers. */
object StockFormat {
    fun totals(stock: List<StockEntry>): List<Pair<String, Double>> {
        if (stock.size < 2) return emptyList()
        return stock.filter { it.product.isNotEmpty() }
            .groupBy { it.product.lowercase(Locale.ROOT) }
            .map { (_, list) -> list.first().product to list.sumOf { it.volume } }
    }

    fun report(stock: List<StockEntry>, at: Long, locale: Locale = Locale.getDefault(), tz: TimeZone = TimeZone.getDefault(), labels: ReportLabels = ReportLabels()): String {
        val vol = DecimalFormat("#,##0.0", DecimalFormatSymbols(locale))
        val dip = DecimalFormat("0.0", DecimalFormatSymbols(locale))
        val date = SimpleDateFormat("d MMM yyyy, h:mm a", locale).apply { timeZone = tz }
        return buildString {
            append(labels.title).append(" · ").append(date.format(Date(at))).append('\n')
            stock.forEach { e ->
                val name = if (e.product.isNotEmpty()) "${e.product} (${e.tankLabel})" else e.tankLabel
                append(name).append(": ").append(dip.format(e.dip)).append(" cm = ").append(vol.format(e.volume)).append(" L\n")
            }
            val totals = totals(stock)
            if (totals.isNotEmpty()) {
                append('\n')
                totals.forEach { (p, l) -> append(labels.total(p)).append(": ").append(vol.format(l)).append(" L\n") }
            }
            append("\nWiz Dip Charts")
        }.latinDigits()
    }
}

/**
 * Daily stock reports, one small text file per day in [dir] (local only, never uploaded).
 * Older than [KEEP_DAYS] days are deleted by [prune]; the UI lists the last [SHOWN_DAYS].
 */
class StockHistory(private val dir: File, private val tz: TimeZone = TimeZone.getDefault()) {
    companion object {
        const val KEEP_DAYS = 30
        const val SHOWN_DAYS = 7
        private fun clean(s: String) = s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ')
    }

    fun dayKey(millis: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }.format(Date(millis))

    private fun file(day: String) = File(dir, "$day.txt")

    /** Writes the day's report; an empty list removes the file. */
    fun save(day: String, savedAt: Long, entries: List<StockEntry>) {
        if (entries.isEmpty()) { file(day).delete(); return }
        dir.mkdirs()
        val text = buildString {
            append("v1\t").append(savedAt).append('\n')
            entries.forEach { e ->
                append(clean(e.tankId)).append('\t').append(clean(e.tankLabel)).append('\t').append(clean(e.product)).append('\t')
                    .append(e.dip).append('\t').append(e.volume).append('\t').append(e.capacity).append('\t').append(e.at).append('\n')
            }
        }
        val tmp = File(dir, "$day.tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(file(day))) { file(day).writeText(text); tmp.delete() }
    }

    fun load(day: String): DayReport? = runCatching {
        val f = file(day)
        if (!f.exists()) return null
        val lines = f.readLines().filter { it.isNotBlank() }
        val head = lines.first().split('\t')
        if (head[0] != "v1") return null
        val entries = lines.drop(1).map {
            val p = it.split('\t')
            StockEntry(p[0], p[1], p[2], p[3].toDouble(), p[4].toDouble(), p[5].toDouble(), p[6].toLong())
        }
        DayReport(day, head[1].toLong(), entries)
    }.getOrNull()

    /** Saved day keys, newest first. */
    fun days(): List<String> =
        (dir.listFiles { f -> f.name.matches(Regex("\\d{4}-\\d{2}-\\d{2}\\.txt")) } ?: emptyArray())
            .map { it.name.removeSuffix(".txt") }.sortedDescending()

    fun recent(n: Int = SHOWN_DAYS): List<DayReport> = days().take(n).mapNotNull(::load)

    /** Deletes reports older than [KEEP_DAYS] days before [now]. */
    fun prune(now: Long) {
        val cal = Calendar.getInstance(tz).apply { timeInMillis = now; add(Calendar.DAY_OF_YEAR, -KEEP_DAYS) }
        val cutoff = dayKey(cal.timeInMillis)
        days().filter { it < cutoff }.forEach { file(it).delete() }
    }
}
