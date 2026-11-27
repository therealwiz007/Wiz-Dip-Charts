package com.wizlabs.wizdipcharts

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wizlabs.ads.AdsConfig
import com.wizlabs.ads.compose.WizBannerAd

/**
 * Dip Charts ad slots (handoff 16A). Ads are OFF and SDK-free in this build (wiz-ads 0.3 --no-sdk): every slot
 * renders nothing, takes zero height and emits no layout node. The later AdMob release re-syncs wiz-ads without
 * --no-sdk, adds the SDK and flips [ENABLED].
 */
object AdsSetup {
    const val ENABLED = false

    const val MAIN = "main"
    const val FIRST_RUN = "first_run"
    const val FIND = "find"
    const val MANAGE = "manage"
    const val STOCK = "stock"
    const val HISTORY = "history"
    const val ABOUT = "about"
    const val DIALOG = "dialog"
    const val KEYBOARD = "keyboard"
    /** The "Remove ads" dialog that hosts the rewarded row (a later release). */
    const val ADFREE = "adfree"

    val allScreens: Set<String> = setOf(MAIN, FIRST_RUN, FIND, MANAGE, STOCK, HISTORY, ABOUT, DIALOG, KEYBOARD, ADFREE)

    /** Nothing may load or show here: first run, Find chart, Manage charts, Today's stock, Stock history, any dialog, keyboard open. */
    val noAdScreens: Set<String> = setOf(FIRST_RUN, FIND, MANAGE, STOCK, HISTORY, DIALOG, KEYBOARD)

    enum class Format { BANNER, REWARDED }
    data class Slot(val id: String, val format: Format, val screen: String)

    val slots: List<Slot> = listOf(
        Slot("main", Format.BANNER, MAIN),
        Slot("adfree", Format.REWARDED, ADFREE),
    )

    val adScreens: Set<String> = slots.map { it.screen }.toSet()

    /** Set from the app's debuggable flag in MainActivity. Debug builds fail loudly on a misplaced slot. */
    @Volatile var debug = false

    fun config() = AdsConfig(enabled = ENABLED, noAdScreens = noAdScreens, adScreens = adScreens, debug = debug)

    /** Debug guard: throws when a slot is placed on a no-ad screen. A no-op in release builds. */
    fun guard(screen: String, debug: Boolean = this.debug) {
        if (debug && screen in noAdScreens) throw IllegalStateException("Ad slot placed on no-ad screen '$screen'")
    }

    /** Bottom banner of the main screen: nothing at all while ads are off. */
    @Composable
    fun BannerSlot(screen: String, modifier: Modifier = Modifier) {
        guard(screen)
        if (!ENABLED) return
        WizBannerAd(screen, modifier)
    }

    /** "Watch 1 ad, 24 h without ads" row in the Remove-ads dialog (later release). Zero height now. */
    @Composable
    fun AdFreeRow() {
        guard(ADFREE)
        if (!ENABLED) return
    }
}
