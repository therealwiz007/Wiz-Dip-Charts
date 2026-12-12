package com.wizlabs.wizdipcharts

import android.app.Activity
import androidx.compose.ui.graphics.toArgb
import com.wizlabs.update.UpdatePalette
import com.wizlabs.update.WizReview
import com.wizlabs.update.WizUpdate
import com.wizlabs.wizdipcharts.ui.theme.DarkPal
import com.wizlabs.wizdipcharts.ui.theme.LightPal

/** Small bits of UI state the activity reads outside Compose (set from the app shell). */
internal object DipUi {
    /** True while a sub-screen is open, a field has focus, or a dialog is up: the update popup waits. */
    @Volatile var busy = false
    /** Set when a share sheet opens; the next onResume may ask for a review. */
    @Volatile var reviewAfterShare = false
    /** Effective theme (system or the user's pick), for the update dialog colours. */
    @Volatile var dark = false
    /** Bumped by the "New dip reading" shortcut: the dip box takes focus and the keyboard opens. */
    val focusDip = androidx.compose.runtime.mutableIntStateOf(0)
}

/** This app's tokens for the update dialog and restart bar. */
internal fun dipUpdatePalette(): UpdatePalette {
    val p = if (DipUi.dark) DarkPal else LightPal
    return UpdatePalette(
        p.surface.toArgb(), p.line.toArgb(), p.text.toArgb(), p.muted.toArgb(),
        p.primary.toArgb(), p.onPrimary.toArgb(), 24,
    )
}

internal fun createWizUpdate(activity: Activity): WizUpdate = WizUpdate(activity, object : WizUpdate.Host {
    override fun palette() = dipUpdatePalette()
    override fun mayPromptNow() = !DipUi.busy
    override fun appName() = "Wiz Dip Charts"
    override fun restartNote(): String? = null
}, BuildConfig.DEBUG)

/** Review card rules for Dip Charts (now-and-then tier, PLAN section 10): 2 results on 3 or more active days. Success = a finished reading. */
internal fun askForReview(activity: Activity) =
    WizReview.maybeAsk(activity, 2, 3, WizUpdate.wasShownThisProcess())
