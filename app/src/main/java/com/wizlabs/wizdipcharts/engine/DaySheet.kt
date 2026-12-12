package com.wizlabs.wizdipcharts.engine

import com.wizlabs.wizdipcharts.data.DayReport
import com.wizlabs.wizdipcharts.data.StockEntry
import java.util.Locale

/**
 * Day-end stock sheet (2.2.0): per tank the product, opening, receipts, sales and closing litres.
 * Closing comes from today's dips and opening from the last earlier day in history; receipts and sales are not recorded
 * anywhere, so they start blank and the dealer types them on the sheet. Pure Kotlin, unit-tested.
 */
data class SheetRow(
    val tankId: String,
    val product: String,
    val tankLabel: String,
    val opening: Double?,
    val receipts: Double?,
    val sales: Double?,
    val closing: Double,
)

data class SheetTotals(val opening: Double, val receipts: Double, val sales: Double, val closing: Double)

object DaySheet {
    /** Parses what a dealer types ("1,250" is not a thousands group here: the app reads "," as the decimal mark). */
    fun parse(text: String): Double? {
        val t = text.trim().replace(',', '.')
        if (t.isEmpty()) return null
        val v = t.toDoubleOrNull() ?: return null
        return if (v.isNaN() || v.isInfinite() || v < 0.0) null else v
    }

    /** Closing litres of [tankId] on the newest report that is not [todayKey]; reports are newest first. */
    fun openingFor(tankId: String, earlier: List<DayReport>, todayKey: String): Double? =
        earlier.firstOrNull { it.day < todayKey && it.entries.any { e -> e.tankId == tankId } }
            ?.entries?.first { it.tankId == tankId }?.volume

    /** Sheet rows for [today]'s entries; [edits] holds typed values keyed "tankId|opening", "tankId|receipts", "tankId|sales". */
    fun rows(today: List<StockEntry>, earlier: List<DayReport>, todayKey: String, edits: Map<String, String> = emptyMap()): List<SheetRow> =
        today.map { e ->
            val typedOpening = edits["${e.tankId}|opening"]
            SheetRow(
                tankId = e.tankId, product = e.product, tankLabel = e.tankLabel,
                opening = if (typedOpening != null) parse(typedOpening) else openingFor(e.tankId, earlier, todayKey),
                receipts = edits["${e.tankId}|receipts"]?.let(::parse),
                sales = edits["${e.tankId}|sales"]?.let(::parse),
                closing = e.volume,
            )
        }

    /** opening + receipts - closing, when it makes sense (opening known, result not negative). Offered as the sales figure. */
    fun suggestSales(opening: Double?, receipts: Double?, closing: Double): Double? {
        if (opening == null) return null
        val s = opening + (receipts ?: 0.0) - closing
        return if (s < 0.0) null else Math.round(s * 10.0) / 10.0
    }

    fun totals(rows: List<SheetRow>): SheetTotals =
        SheetTotals(rows.sumOf { it.opening ?: 0.0 }, rows.sumOf { it.receipts ?: 0.0 }, rows.sumOf { it.sales ?: 0.0 }, rows.sumOf { it.closing })

    private val premiumWords = setOf("premium", "power", "xp", "xp95", "xp100", "speed")

    /** Group label for a product name: Diesel (incl. "Diesel 2", HSD), Premium, Petrol; other names stay as typed. */
    fun groupOf(product: String): String {
        val words = product.lowercase(Locale.ROOT).split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        return when (ProductKind.of(product)) {
            ProductKind.DIESEL -> "Diesel"
            ProductKind.PETROL -> if (words.any { it in premiumWords }) "Premium" else "Petrol"
            ProductKind.CUSTOM -> product.trim()
        }
    }

    /** Totals per product group (first-seen order). Only groups with 2+ tanks get a subtotal: one tank would repeat its card. */
    fun productTotals(rows: List<SheetRow>): List<Pair<String, SheetTotals>> =
        rows.filter { it.product.isNotEmpty() }.groupBy { groupOf(it.product).lowercase(Locale.ROOT) }
            .filter { it.value.size >= 2 }
            .map { (_, list) -> groupOf(list.first().product) to totals(list) }
}
