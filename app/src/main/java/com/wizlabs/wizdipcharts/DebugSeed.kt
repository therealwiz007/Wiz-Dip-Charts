package com.wizlabs.wizdipcharts

import android.content.Context
import android.content.Intent
import com.wizlabs.wizdipcharts.data.StockEntry
import com.wizlabs.wizdipcharts.data.StockHistory
import java.util.Calendar

/**
 * Debug builds only (guarded by BuildConfig.DEBUG at the call site, so R8 drops it from release):
 * `adb shell am start -n .../.MainActivity --es seed demo [--es screen stock] [--ez big true] [--ei theme 2]`
 * writes demo tanks, dips and 7 days of history, so store screenshots come from the real running app.
 */
internal object DebugSeed {
    fun apply(context: Context, intent: Intent, tanks: List<Tank>, history: StockHistory): String? {
        if (intent.getStringExtra("seed") != "demo") return null
        val prefs = context.getSharedPreferences("tankdip_prefs", Context.MODE_PRIVATE)
        fun chart(kl: Int, hint: String) = tanks.first { it.kl == kl && it.label.contains(hint) || it.kl == kl }
        val petrol = chart(20, "")
        val diesel = tanks.last { it.kl == 20 }
        val third = chart(15, "")
        val picks = listOf(petrol, diesel, third, tanks.first { it.kl == 50 }).distinctBy { it.id }
        val names = listOf("Petrol", "Diesel", "Premium", "Diesel 2")
        val now = System.currentTimeMillis()
        val morning = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 50) }.timeInMillis
        val e = prefs.edit().clear()
            .putStringSet("my_chart_ids", picks.map { it.id }.toSet()).putBoolean("my_charts_configured", true).putBoolean("first_run_done", true)
            .putString("last_chart_id", petrol.id)
            .putBoolean("big_numbers", intent.getBooleanExtra("big", false)).putInt("theme_mode", intent.getIntExtra("theme", 0))
            .putString("last_seen_day", history.dayKey(now))
        val dips = listOf("142.5", "118", "96.5", "134")
        picks.forEachIndexed { i, t ->
            e.putString("product_name_${t.id}", names[i]).putString("dip_${t.id}", dips[i]).putLong("dip_at_${t.id}", morning - i * 40 * 60_000L)
        }
        e.commit()
        // 7 days of history (not today: today's report is written from the live dips).
        val cal = Calendar.getInstance()
        for (d in 1..7) {
            cal.timeInMillis = now; cal.add(Calendar.DAY_OF_YEAR, -d); cal.set(Calendar.HOUR_OF_DAY, 20); cal.set(Calendar.MINUTE, 5)
            val at = cal.timeInMillis
            val entries = picks.take(if (d % 3 == 0) 2 else picks.size).mapIndexed { i, t ->
                val dip = (90 + (d * 7 + i * 23) % 70).toDouble().coerceAtMost(t.maxDipCm.toDouble())
                StockEntry(t.id, t.label, names[i], dip, Calibration.chartVolume(t, dip), t.volumes[t.maxDipCm], at - i * 600_000L)
            }
            history.save(history.dayKey(at), at, entries)
        }
        return intent.getStringExtra("screen")
    }
}
