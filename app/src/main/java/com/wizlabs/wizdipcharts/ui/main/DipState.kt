package com.wizlabs.wizdipcharts.ui.main

import android.content.Context
import android.text.format.DateUtils
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wizlabs.wizdipcharts.Calibration
import com.wizlabs.wizdipcharts.DipResult
import com.wizlabs.wizdipcharts.Tank
import com.wizlabs.wizdipcharts.data.StockEntry
import com.wizlabs.wizdipcharts.engine.Favourites
import com.wizlabs.wizdipcharts.engine.WidgetRow
import com.wizlabs.wizdipcharts.widget.StockWidget

// Preference keys are unchanged since 1.x so upgrading users keep their tanks, products and dips.
internal const val PREFS = "tankdip_prefs"
private const val KEY_LAST_TANK = "last_chart_id"
private const val KEY_MY_CHARTS = "my_chart_ids"
private const val KEY_MY_CHARTS_CONFIGURED = "my_charts_configured"
private const val KEY_LAST_DIP = "last_dip_cm"          // pre-1.5 single dip, migrated to the last tank
private const val KEY_PRODUCT_PREFIX = "product_name_"
private const val KEY_DIP_PREFIX = "dip_"               // per-tank dip text
private const val KEY_DIP_AT_PREFIX = "dip_at_"         // per-tank dip time (epoch ms)
// New in 2.0.0
private const val KEY_FIRST_RUN_DONE = "first_run_done"
private const val KEY_BIG_NUMBERS = "big_numbers"
private const val KEY_THEME = "theme_mode"
private const val KEY_LAST_SEEN_DAY = "last_seen_day"
// New in 2.2.0
private const val KEY_FAVOURITES = "favourite_chart_ids"

/** All persisted app state, backed by SharedPreferences, observable by Compose. */
class DipState(context: Context, val tanks: List<Tank>) {
    private val appCtx = context.applicationContext
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    val selectedIds = mutableStateListOf<String>().apply { addAll(prefs.getStringSet(KEY_MY_CHARTS, emptySet()) ?: emptySet()) }
    val productNames = mutableStateMapOf<String, String>().apply {
        tanks.forEach { t -> put(t.id, prefs.getString(KEY_PRODUCT_PREFIX + t.id, "") ?: "") }
    }
    /** Starred tanks, shown first on the main screen, in Manage charts and in Find my chart. Stored in order of starring. */
    val favouriteIds = mutableStateListOf<String>().apply {
        addAll(Favourites.pruned((prefs.getString(KEY_FAVOURITES, "") ?: "").split(',').filter { it.isNotEmpty() }, tanks.map { it.id }.toSet()))
    }
    var chartsConfigured by mutableStateOf(prefs.getBoolean(KEY_MY_CHARTS_CONFIGURED, false))
        private set
    var firstRunDone by mutableStateOf(prefs.getBoolean(KEY_FIRST_RUN_DONE, chartsConfigured))
        private set
    var bigNumbers by mutableStateOf(prefs.getBoolean(KEY_BIG_NUMBERS, false))
        private set
    var themeMode by mutableIntStateOf(prefs.getInt(KEY_THEME, 0))
        private set
    var selectedChartId by mutableStateOf(prefs.getString(KEY_LAST_TANK, null) ?: tanks.first().id)
        private set

    val dips = mutableStateMapOf<String, String>().apply {
        tanks.forEach { t -> prefs.getString(KEY_DIP_PREFIX + t.id, null)?.let { put(t.id, it) } }
        val legacy = prefs.getString(KEY_LAST_DIP, "").orEmpty()
        val lastId = prefs.getString(KEY_LAST_TANK, null)
        if (legacy.isNotBlank() && lastId != null && !containsKey(lastId)) put(lastId, legacy)
    }
    val dipTimes = mutableStateMapOf<String, Long>().apply {
        tanks.forEach { t -> prefs.getLong(KEY_DIP_AT_PREFIX + t.id, 0L).takeIf { it > 0 }?.let { put(t.id, it) } }
    }

    /** Charts shown on the main screen: "my charts" when configured, otherwise all of them. */
    val visibleTanks: List<Tank>
        get() {
            val filtered = if (chartsConfigured && selectedIds.isNotEmpty()) tanks.filter { it.id in selectedIds } else tanks
            return Favourites.favouritesFirst(filtered.ifEmpty { tanks }, { it.id }, favouriteIds)
        }
    val tank: Tank get() = visibleTanks.firstOrNull { it.id == selectedChartId } ?: visibleTanks.first()

    fun isFavourite(t: Tank) = t.id in favouriteIds
    fun toggleFavourite(t: Tank) {
        val next = Favourites.toggled(favouriteIds.toList(), t.id)
        favouriteIds.clear(); favouriteIds.addAll(next)
        prefs.edit().putString(KEY_FAVOURITES, next.joinToString(",")).apply()
        publishWidget()
    }

    fun productOf(t: Tank) = productNames[t.id]?.trim().orEmpty()
    fun isSaved(t: Tank) = chartsConfigured && t.id in selectedIds

    fun selectTank(t: Tank) {
        selectedChartId = t.id
        prefs.edit().putString(KEY_LAST_TANK, t.id).apply()
    }

    fun setDip(t: Tank, new: String) {
        dips[t.id] = new
        val now = System.currentTimeMillis()
        val edit = prefs.edit().putString(KEY_DIP_PREFIX + t.id, new)
        if (new.isBlank()) { dipTimes.remove(t.id); edit.remove(KEY_DIP_AT_PREFIX + t.id) }
        else { dipTimes[t.id] = now; edit.putLong(KEY_DIP_AT_PREFIX + t.id, now) }
        edit.apply()
        publishWidget()
    }

    fun setProduct(id: String, name: String) {
        productNames[id] = name.trim()
        prefs.edit().putString(KEY_PRODUCT_PREFIX + id, name.trim()).apply()
        publishWidget()
    }

    /** "My charts" Save: [ids] become the visible tanks, product names are stored as typed. */
    fun saveCharts(ids: List<String>) {
        selectedIds.clear(); selectedIds.addAll(ids)
        chartsConfigured = true
        val edit = prefs.edit().putStringSet(KEY_MY_CHARTS, ids.toSet()).putBoolean(KEY_MY_CHARTS_CONFIGURED, true)
        productNames.forEach { (id, name) -> edit.putString(KEY_PRODUCT_PREFIX + id, name.trim()) }
        edit.apply()
        val next = tanks.firstOrNull { it.id == selectedChartId && (ids.isEmpty() || it.id in ids) }
            ?: tanks.firstOrNull { ids.isEmpty() || it.id in ids } ?: tanks.first()
        selectTank(next)
    }

    /** Find my chart: add one chart to "my charts" and select it. */
    fun addChart(t: Tank) {
        if (!isSaved(t)) {
            if (!chartsConfigured) selectedIds.clear()
            selectedIds.add(t.id)
        }
        chartsConfigured = true
        prefs.edit().putStringSet(KEY_MY_CHARTS, selectedIds.toSet()).putBoolean(KEY_MY_CHARTS_CONFIGURED, true).putString(KEY_LAST_TANK, t.id).apply()
        selectedChartId = t.id
    }

    fun finishFirstRun() { firstRunDone = true; prefs.edit().putBoolean(KEY_FIRST_RUN_DONE, true).apply() }
    fun applyBigNumbers(on: Boolean) { bigNumbers = on; prefs.edit().putBoolean(KEY_BIG_NUMBERS, on).apply() }
    fun setTheme(mode: Int) { themeMode = mode; prefs.edit().putInt(KEY_THEME, mode).apply() }

    /** Day key (yyyy-MM-dd) the app last opened on, to greet "Yesterday's stock is saved" once per day. */
    var lastSeenDay: String
        get() = prefs.getString(KEY_LAST_SEEN_DAY, "").orEmpty()
        set(v) { prefs.edit().putString(KEY_LAST_SEEN_DAY, v).apply() }

    /** Last valid reading of every tank (any day), for the home-screen widget. */
    fun lastReadings(): List<WidgetRow> = tanks.mapNotNull { t ->
        val at = dipTimes[t.id] ?: return@mapNotNull null
        val r = Calibration.compute(t, dips[t.id].orEmpty()) as? DipResult.Ok ?: return@mapNotNull null
        WidgetRow(t.id, productOf(t), t.kl, r.netVolume, at)
    }

    private fun publishWidget() = StockWidget.publish(appCtx, lastReadings(), favouriteIds.toList())

    init { publishWidget() }

    /** Tanks dipped today with a valid reading, in chip order. */
    fun stockToday(): List<StockEntry> = visibleTanks.mapNotNull { t ->
        val at = dipTimes[t.id] ?: return@mapNotNull null
        if (!DateUtils.isToday(at)) return@mapNotNull null
        val text = dips[t.id].orEmpty()
        val r = Calibration.compute(t, text) as? DipResult.Ok ?: return@mapNotNull null
        StockEntry(t.id, t.label, productOf(t), text.trim().replace(',', '.').toDouble(), r.netVolume, t.volumes[t.maxDipCm], at)
    }
}
