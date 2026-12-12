package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.data.DayReport
import com.wizlabs.wizdipcharts.data.StockEntry
import com.wizlabs.wizdipcharts.engine.DaySheet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DaySheetTest {
    private fun e(id: String, product: String, vol: Double) = StockEntry(id, "$id label", product, 100.0, vol, 20000.0, 1L)
    private val yesterday = DayReport("2026-12-11", 1L, listOf(e("a", "Petrol", 9000.0), e("b", "Diesel", 12000.0)))
    private val older = DayReport("2026-12-10", 1L, listOf(e("a", "Petrol", 5000.0)))
    private val today = listOf(e("a", "Petrol", 7000.0), e("b", "Diesel", 10000.0), e("c", "Diesel", 4000.0))

    @Test fun openingIsLastEarlierClosing() {
        val rows = DaySheet.rows(today, listOf(yesterday, older), "2026-12-12")
        assertEquals(9000.0, rows[0].opening!!, 0.0)
        assertEquals(12000.0, rows[1].opening!!, 0.0)
        assertNull(rows[2].opening)   // tank c was never saved before
    }
    @Test fun todayIsNeverItsOwnOpening() {
        val self = DayReport("2026-12-12", 1L, listOf(e("a", "Petrol", 7000.0)))
        assertNull(DaySheet.openingFor("a", listOf(self), "2026-12-12"))
    }
    @Test fun typedValuesWin() {
        val rows = DaySheet.rows(today, listOf(yesterday), "2026-12-12", mapOf("a|opening" to "9500", "a|receipts" to "1,5", "a|sales" to "x"))
        assertEquals(9500.0, rows[0].opening!!, 0.0)
        assertEquals(1.5, rows[0].receipts!!, 0.0)
        assertNull(rows[0].sales)     // junk is ignored
    }
    @Test fun salesSuggestionIsOpeningPlusReceiptsMinusClosing() {
        assertEquals(2000.0, DaySheet.suggestSales(9000.0, 0.0, 7000.0)!!, 0.0)
        assertEquals(7000.0, DaySheet.suggestSales(9000.0, 5000.0, 7000.0)!!, 0.0)
        assertNull(DaySheet.suggestSales(null, 5000.0, 7000.0))
        assertNull(DaySheet.suggestSales(1000.0, null, 7000.0))   // would be negative
    }
    @Test fun totalsAddUpPerProductAndOverall() {
        val rows = DaySheet.rows(today, listOf(yesterday), "2026-12-12", mapOf("b|receipts" to "3000", "b|sales" to "5000"))
        val t = DaySheet.totals(rows)
        assertEquals(21000.0, t.closing, 0.0)
        assertEquals(21000.0, t.opening, 0.0)   // 9000 + 12000, c has none
        assertEquals(3000.0, t.receipts, 0.0)
        assertEquals(5000.0, t.sales, 0.0)
        val byProduct = DaySheet.productTotals(rows).toMap()
        assertEquals(14000.0, byProduct["Diesel"]!!.closing, 0.0)
        assertNull(byProduct["Petrol"])   // one tank: no duplicate subtotal
    }
    @Test fun parseRejectsNegativeAndBlank() {
        assertNull(DaySheet.parse("")); assertNull(DaySheet.parse("-3")); assertEquals(12.5, DaySheet.parse(" 12,5 ")!!, 0.0)
    }
    @Test fun totalsGroupByProductKindNotTankName() {
        val rows = DaySheet.rows(listOf(e("a", "Petrol", 100.0), e("b", "Premium", 50.0), e("c", "Diesel", 10.0), e("d", "Diesel 2", 20.0), e("e", "HSD", 5.0)), emptyList(), "2026-12-12")
        val g = DaySheet.productTotals(rows)
        assertEquals(listOf("Diesel"), g.map { it.first })
        assertEquals(35.0, g[0].second.closing, 0.0)
        assertEquals("Premium", DaySheet.groupOf("XP95")); assertEquals("Petrol", DaySheet.groupOf("MS")); assertEquals("Foo", DaySheet.groupOf(" Foo "))
    }
}
