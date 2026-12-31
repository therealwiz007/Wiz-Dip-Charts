package com.wizlabs.wizdipcharts.widget

import com.wizlabs.wizdipcharts.engine.latinDigits
import com.wizlabs.wizdipcharts.engine.numberFormat
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Handler
import android.os.Looper
import android.text.format.DateFormat
import android.text.format.DateUtils
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import com.wizlabs.wizdipcharts.MainActivity
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.engine.AppRoute
import com.wizlabs.wizdipcharts.engine.WidgetData
import com.wizlabs.wizdipcharts.engine.WidgetRow
import com.wizlabs.wizdipcharts.ui.theme.DarkPal
import com.wizlabs.wizdipcharts.ui.theme.LightPal
import java.util.Date

/**
 * "Tank stock" widget (RemoteViews, no extra dependency): the last reading of each favourite tank, product, litres, time.
 * It reads only its own small prefs file, written by the app when a reading or a favourite changes, so it never parses the charts.
 * Tap a row to open that tank; tap the header to open the app. No network, no ads.
 */
class StockWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) manager.updateAppWidget(id, build(context))
    }

    companion object {
        private const val FILE = "tankdip_widget"
        private val main = Handler(Looper.getMainLooper())
        private var pending: Runnable? = null
        private val rowIds = intArrayOf(R.id.w_row1, R.id.w_row2, R.id.w_row3)
        private val dotIds = intArrayOf(R.id.w_dot1, R.id.w_dot2, R.id.w_dot3)
        private val nameIds = intArrayOf(R.id.w_name1, R.id.w_name2, R.id.w_name3)
        private val litreIds = intArrayOf(R.id.w_litres1, R.id.w_litres2, R.id.w_litres3)
        private val timeIds = intArrayOf(R.id.w_time1, R.id.w_time2, R.id.w_time3)

        /** Called by the app after a reading, favourite or product name changes: stores the rows and redraws, at most once per 1.5 s. */
        fun publish(context: Context, lastReadings: List<WidgetRow>, favourites: List<String>) {
            val app = context.applicationContext
            val rows = WidgetData.pick(lastReadings, favourites)
            main.removeCallbacksAndMessages(null)
            val job = Runnable {
                app.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString("rows", WidgetData.encode(rows)).apply()
                refresh(app)
            }
            pending = job
            main.postDelayed(job, 1500)
        }

        fun refresh(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, StockWidget::class.java))
            if (ids.isEmpty()) return
            val views = build(context)
            for (id in ids) mgr.updateAppWidget(id, views)
        }

        private fun open(context: Context, route: AppRoute?, code: Int): PendingIntent {
            val i = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                if (route != null) { putExtra("route", route.name); route.tankId?.let { putExtra("tank_id", it) } }
            }
            return PendingIntent.getActivity(context, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        internal fun build(context: Context): RemoteViews {
            val rows = WidgetData.decode(context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString("rows", null))
            val night = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            val pal = if (night) DarkPal else LightPal
            val v = RemoteViews(context.packageName, R.layout.widget_stock)
            v.setOnClickPendingIntent(R.id.w_root, open(context, null, 0))
            val n = numberFormat("#,##0")
            val timeFmt = DateFormat.getTimeFormat(context)
            val dayFmt = DateFormat.getMediumDateFormat(context)
            v.setViewVisibility(R.id.w_empty, if (rows.isEmpty()) View.VISIBLE else View.GONE)
            for (i in rowIds.indices) {
                val r = rows.getOrNull(i)
                if (r == null) { v.setViewVisibility(rowIds[i], View.GONE); continue }
                v.setViewVisibility(rowIds[i], View.VISIBLE)
                v.setInt(dotIds[i], "setColorFilter", pal.product(r.product).toArgb())
                v.setTextViewText(nameIds[i], r.product.ifEmpty { "${r.kl} KL" } + if (r.product.isNotEmpty()) " · ${r.kl} KL" else "")
                v.setTextViewText(litreIds[i], n.format(r.litres) + " L")
                val d = Date(r.at)
                v.setTextViewText(timeIds[i], (if (DateUtils.isToday(r.at)) timeFmt.format(d) else dayFmt.format(d)).latinDigits())
                v.setOnClickPendingIntent(rowIds[i], open(context, AppRoute(AppRoute.TANK, r.tankId), 10 + i))
            }
            return v
        }
    }
}
