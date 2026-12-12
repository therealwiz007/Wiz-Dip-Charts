package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.engine.AppRoute
import com.wizlabs.wizdipcharts.engine.WidgetData
import com.wizlabs.wizdipcharts.engine.WidgetRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetDataTest {
    private fun r(id: String, at: Long) = WidgetRow(id, "P-$id", 20, 1000.0 + at, at)
    private val all = listOf(r("a", 10), r("b", 50), r("c", 30), r("d", 40), r("e", 20))

    @Test fun favouritesAreShownInFavouriteOrder() {
        assertEquals(listOf("c", "a"), WidgetData.pick(all, listOf("c", "a", "zz")).map { it.tankId })
    }
    @Test fun noFavouriteReadingFallsBackToTheMostRecent() {
        assertEquals(listOf("b", "d", "c"), WidgetData.pick(all, emptyList()).map { it.tankId })
        assertEquals(listOf("b", "d", "c"), WidgetData.pick(all, listOf("zz")).map { it.tankId })
    }
    @Test fun neverMoreThanThreeRows() { assertEquals(3, WidgetData.pick(all, listOf("a", "b", "c", "d", "e")).size) }
    @Test fun encodeDecodeRoundTrips() {
        val rows = listOf(WidgetRow("t1", "Petrol\tX", 20, 14123.5, 99L), r("b", 5))
        val back = WidgetData.decode(WidgetData.encode(rows))
        assertEquals(2, back.size); assertEquals("Petrol X", back[0].product); assertEquals(14123.5, back[0].litres, 0.0)
    }
    @Test fun badLinesAreSkipped() { assertEquals(0, WidgetData.decode("garbage\n\t\t").size); assertEquals(0, WidgetData.decode(null).size) }
    @Test fun routesParse() {
        assertEquals(AppRoute("dip", null), AppRoute.parse("dip", "ignored"))
        assertEquals(AppRoute("stock", null), AppRoute.parse("stock", null))
        assertEquals(AppRoute("tank", "x"), AppRoute.parse("tank", "x"))
        assertNull(AppRoute.parse("tank", " ")); assertNull(AppRoute.parse("nope", "x")); assertNull(AppRoute.parse(null, null))
    }
}
