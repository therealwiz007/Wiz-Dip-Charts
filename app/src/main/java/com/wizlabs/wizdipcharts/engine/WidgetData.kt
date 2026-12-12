package com.wizlabs.wizdipcharts.engine

/** One tank's last reading, as shown by the "Tank stock" widget. Pure data, no Android types. */
data class WidgetRow(val tankId: String, val product: String, val kl: Int, val litres: Double, val at: Long)

/** Which readings the widget shows and how they are stored in its own small prefs file. Unit-tested. */
object WidgetData {
    const val MAX_ROWS = 3

    /**
     * Last reading of each favourite tank, in favourite order. With no favourite reading yet, the most recent readings of any tank.
     * [all] holds at most one row per tank (its last reading).
     */
    fun pick(all: List<WidgetRow>, favourites: List<String>): List<WidgetRow> {
        val fav = favourites.mapNotNull { id -> all.firstOrNull { it.tankId == id } }
        val chosen = if (fav.isNotEmpty()) fav else all.sortedByDescending { it.at }
        return chosen.take(MAX_ROWS)
    }

    private fun clean(s: String) = s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ')

    fun encode(rows: List<WidgetRow>): String =
        rows.joinToString("\n") { "${clean(it.tankId)}\t${clean(it.product)}\t${it.kl}\t${it.litres}\t${it.at}" }

    fun decode(text: String?): List<WidgetRow> {
        if (text.isNullOrBlank()) return emptyList()
        return text.lines().filter { it.isNotBlank() }.mapNotNull { line ->
            runCatching {
                val p = line.split('\t')
                WidgetRow(p[0], p[1], p[2].toInt(), p[3].toDouble(), p[4].toLong())
            }.getOrNull()
        }
    }
}

/** Where a launcher shortcut or a widget tap sends the app. Pure parsing so it is unit-tested. */
data class AppRoute(val name: String, val tankId: String?) {
    companion object {
        const val DIP = "dip"
        const val STOCK = "stock"
        const val TANK = "tank"

        fun parse(route: String?, tankId: String?): AppRoute? = when (route) {
            DIP, STOCK -> AppRoute(route, null)
            TANK -> if (tankId.isNullOrBlank()) null else AppRoute(TANK, tankId)
            else -> null
        }
    }
}
