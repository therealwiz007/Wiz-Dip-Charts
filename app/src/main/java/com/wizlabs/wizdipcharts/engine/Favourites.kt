package com.wizlabs.wizdipcharts.engine

/** Favourite tanks (2.2.0). Pure Kotlin so the ordering is unit-tested. */
object Favourites {
    /** Favourites first, everything else after, each group keeping its original order. */
    fun <T> favouritesFirst(items: List<T>, id: (T) -> String, favourites: Collection<String>): List<T> {
        if (favourites.isEmpty()) return items
        val (fav, rest) = items.partition { id(it) in favourites }
        return fav + rest
    }

    /** [ids] with [id] added, or removed when it was already there. */
    fun toggled(ids: List<String>, id: String): List<String> = if (id in ids) ids - id else ids + id

    /** Keeps only favourites that still exist as charts (a chart file change must not leave dead ids). */
    fun pruned(ids: Collection<String>, existing: Set<String>): List<String> = ids.filter { it in existing }
}
