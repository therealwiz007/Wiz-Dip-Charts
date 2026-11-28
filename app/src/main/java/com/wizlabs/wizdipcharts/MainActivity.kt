package com.wizlabs.wizdipcharts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.wizlabs.ads.WizAds
import com.wizlabs.update.WizUpdate
import com.wizlabs.wizdipcharts.data.StockHistory
import com.wizlabs.wizdipcharts.ui.main.DipRoot
import com.wizlabs.wizdipcharts.ui.main.DipState
import java.io.File

class MainActivity : ComponentActivity() {
    private var update: WizUpdate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge to edge before any content; DipRoot re-applies it with the app theme's bar icon colours.
        enableEdgeToEdge()
        AdsSetup.debug = BuildConfig.DEBUG
        WizAds.install(this, AdsSetup.config())
        val history = StockHistory(File(filesDir, "stock"))
        val tanks = Calibration.load(this)
        val start = if (BuildConfig.DEBUG) DebugSeed.apply(this, intent, tanks, history) else null
        val state = DipState(this, tanks)
        setContent { DipRoot(state, history, this, start) }
        update = createWizUpdate(this)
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
        WizAds.onActivityStop()
        super.onStop()
    }

    override fun onDestroy() {
        update?.onDestroy()
        update = null
        super.onDestroy()
    }
}
