package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.data.StockEntry
import com.wizlabs.wizdipcharts.data.StockFormat
import com.wizlabs.wizdipcharts.data.StockHistory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class StockHistoryTest {
    @get:Rule val tmp = TemporaryFolder()
    private val tz = TimeZone.getTimeZone("Asia/Kolkata")
    private fun at(y: Int, m: Int, d: Int, h: Int = 20): Long = Calendar.getInstance(tz).apply { clear(); set(y, m - 1, d, h, 5) }.timeInMillis
    private fun e(id: String, product: String, dip: Double, vol: Double, t: Long) = StockEntry(id, "20 KL - 211×625 DW: 18 L", product, dip, vol, 20000.0, t)

    @Test fun saveLoadRoundTrip() {
        val h = StockHistory(tmp.newFolder(), tz)
        val t = at(2026, 11, 20)
        val list = listOf(e("a", "Petrol", 142.5, 12480.25, t), e("b", "", 90.0, 8000.0, t))
        h.save("2026-11-20", t, list)
        val r = h.load("2026-11-20")!!
        assertEquals(list, r.entries); assertEquals(t, r.savedAt)
    }

    @Test fun emptyListRemovesTheDay() {
        val h = StockHistory(tmp.newFolder(), tz)
        h.save("2026-11-20", 1L, listOf(e("a", "P", 1.0, 2.0, 1L)))
        h.save("2026-11-20", 2L, emptyList())
        assertNull(h.load("2026-11-20")); assertTrue(h.days().isEmpty())
    }

    @Test fun recentShowsSevenNewestFirst() {
        val h = StockHistory(tmp.newFolder(), tz)
        for (d in 1..10) h.save("2026-11-%02d".format(d), 1L, listOf(e("a", "P", 1.0, 2.0, 1L)))
        assertEquals((10 downTo 4).map { "2026-11-%02d".format(it) }, h.recent().map { it.day })
    }

    @Test fun pruneDeletesAfter30Days() {
        val h = StockHistory(tmp.newFolder(), tz)
        val now = at(2026, 11, 27)
        for (day in listOf("2026-10-20", "2026-10-27", "2026-10-28", "2026-11-26")) h.save(day, 1L, listOf(e("a", "P", 1.0, 2.0, 1L)))
        h.prune(now)
        assertEquals(listOf("2026-11-26", "2026-10-28"), h.days())
    }

    @Test fun dayKeyUsesLocalZone() {
        val h = StockHistory(tmp.newFolder(), tz)
        assertEquals("2026-11-27", h.dayKey(at(2026, 11, 27, 23)))
        assertEquals("2026-11-27", h.dayKey(at(2026, 11, 27, 0)))
    }

    @Test fun reportTextKeepsThe1xLayout() {
        val t = at(2026, 11, 27, 18)
        val list = listOf(e("a", "Petrol", 142.5, 12480.25, t), e("b", "Petrol", 100.0, 5000.0, t), e("c", "Diesel", 90.0, 8000.0, t))
        val text = StockFormat.report(list, t, Locale.US, tz)
        val expected = "Tank stock · 27 Nov 2026, 6:05 PM\n" +
            "Petrol (20 KL - 211×625 DW: 18 L): 142.5 cm = 12,480.2 L\n" +
            "Petrol (20 KL - 211×625 DW: 18 L): 100.0 cm = 5,000.0 L\n" +
            "Diesel (20 KL - 211×625 DW: 18 L): 90.0 cm = 8,000.0 L\n" +
            "\nTotal Petrol: 17,480.2 L\nTotal Diesel: 8,000.0 L\n" +
            "\nWiz Dip Charts"
        assertEquals(expected, text)
    }

    @Test fun singleTankHasNoTotals() {
        val t = at(2026, 11, 27, 9)
        val text = StockFormat.report(listOf(e("a", "", 10.0, 100.0, t)), t, Locale.US, tz)
        assertEquals("Tank stock · 27 Nov 2026, 9:05 AM\n20 KL - 211×625 DW: 18 L: 10.0 cm = 100.0 L\n\nWiz Dip Charts", text)
    }
}
