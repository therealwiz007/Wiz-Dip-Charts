package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.engine.Favourites
import org.junit.Assert.assertEquals
import org.junit.Test

class FavouritesTest {
    private val ids = listOf("a", "b", "c", "d")

    @Test fun favouritesLeadAndKeepTheirOrder() {
        assertEquals(listOf("a", "c", "b", "d"), Favourites.favouritesFirst(ids, { it }, setOf("c", "a")))
    }
    @Test fun noFavouritesLeavesOrderAlone() { assertEquals(ids, Favourites.favouritesFirst(ids, { it }, emptyList())) }
    @Test fun toggleAddsThenRemoves() {
        val on = Favourites.toggled(emptyList(), "b")
        assertEquals(listOf("b"), on)
        assertEquals(emptyList<String>(), Favourites.toggled(on, "b"))
    }
    @Test fun prunedDropsUnknownIds() { assertEquals(listOf("a"), Favourites.pruned(listOf("a", "zz"), setOf("a", "b"))) }
}
