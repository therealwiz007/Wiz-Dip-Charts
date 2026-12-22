package com.wizlabs.wizdipcharts

import android.content.Intent
import android.os.Bundle
import com.wizlabs.wizdipcharts.engine.AppRoute
import android.view.MotionEvent
import androidx.compose.runtime.CompositionLocalProvider
import com.wizlabs.wizdipcharts.ui.motion.LocalWizFeel
import com.wizlabs.wizdipcharts.ui.motion.WizFeel
import com.wizlabs.wizdipcharts.ui.motion.WizSettings
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.wizlabs.wizdipcharts.ui.main.DipSkeleton
import com.wizlabs.wizdipcharts.ui.mascot.DipsyWake
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.wizlabs.ads.WizAds
import com.wizlabs.update.WizUpdate
import com.wizlabs.wizdipcharts.data.StockHistory
import com.wizlabs.wizdipcharts.ui.main.DipRoot
import com.wizlabs.wizdipcharts.ui.main.DipState
import java.io.File

/** Parsed charts + app state, built off the main thread and kept across rotation. */
internal class Loaded(val state: DipState, val start: String?)

class MainActivity : ComponentActivity() {
    private companion object {
        val loaded = MutableStateFlow<Loaded?>(null)
        /** A launcher shortcut or widget tap waiting to be shown by the app shell. */
        val route = MutableStateFlow<AppRoute?>(null)
    }

    private fun handleRoute(i: Intent?) {
        AppRoute.parse(i?.getStringExtra("route"), i?.getStringExtra("tank_id"))?.let { route.value = it }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleRoute(intent)
    }

    private var update: WizUpdate? = null
    private var feel: WizFeel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge to edge before any content; DipRoot re-applies it with the app theme's bar icon colours.
        WizEdgeToEdge.apply(this, (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES)
        feel = WizFeel(this) { window.decorView }
        if (savedInstanceState == null) handleRoute(intent)
        AdsSetup.debug = BuildConfig.DEBUG
        WizAds.install(this, AdsSetup.config())
        val history = StockHistory(File(filesDir, "stock"))
        // The shell shows at once; the 115 KB chart file is parsed on an IO thread and the screens swap in when it is ready.
        val app = applicationContext
        val launchIntent = intent
        loaded.value?.let { /* rotation: reuse the parsed charts */ } ?: CoroutineScope(Dispatchers.IO).launch {
            WizSettings.load(app)
            val tanks = Calibration.load(app)
            val start = if (BuildConfig.DEBUG) DebugSeed.apply(app, launchIntent, tanks, history) else null
            loaded.value = Loaded(DipState(app, tanks), start)
        }
        setContent {
            val data by loaded.collectAsState()
            val d = data
            val pendingRoute by route.collectAsState()
            if (d == null) DipSkeleton() else CompositionLocalProvider(LocalWizFeel provides feel) { DipRoot(d.state, history, this, d.start, pendingRoute, { route.value = null }) }
        }
        update = createWizUpdate(this)
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        DipsyWake.poke()
        return super.dispatchTouchEvent(ev)
    }

    override fun onStart() {
        super.onStart()
        WizAds.onActivityStart(this)
    }

    override fun onResume() {
        super.onResume()
        update?.onResume()
        // First resume after a share sheet closes: the task is finished, a good moment for the review card.
        if (DipUi.reviewAfterShare) { DipUi.reviewAfterShare = false; askForReview(this) }
    }

    override fun onPause() {
        update?.onPause()
        super.onPause()
    }

    override fun onStop() {
        feel?.release()
        WizAds.onActivityStop()
        super.onStop()
    }

    override fun onDestroy() {
        update?.onDestroy()
        update = null
        super.onDestroy()
    }
}
