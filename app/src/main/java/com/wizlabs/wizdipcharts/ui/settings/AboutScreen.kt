package com.wizlabs.wizdipcharts.ui.settings

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Menu
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.ui.family.WizFamily
import com.wizlabs.wizdipcharts.ui.motion.WizSettings
import com.wizlabs.wizdipcharts.ui.motion.rememberWizFeel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.wizlabs.wizdipcharts.AdsSetup
import com.wizlabs.wizdipcharts.BuildConfig
import com.wizlabs.wizdipcharts.ui.main.AppMark
import com.wizlabs.wizdipcharts.ui.main.DipState
import com.wizlabs.wizdipcharts.ui.main.HLine
import com.wizlabs.wizdipcharts.ui.main.ScreenTop
import com.wizlabs.wizdipcharts.ui.main.SegmentedControl
import com.wizlabs.wizdipcharts.ui.main.Wordmark
import com.wizlabs.wizdipcharts.ui.motion.WizBackHandler
import com.wizlabs.wizdipcharts.ui.motion.backPeek
import com.wizlabs.wizdipcharts.ui.motion.pressClick
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal

/** Settings and About (handoff 12.6): big numbers, theme, privacy, rate, share, version. */
@Composable
internal fun AboutScreen(state: DipState, onBack: () -> Unit, onPrivacy: () -> Unit, onRate: () -> Unit, onFeedback: () -> Unit, onRequestChart: () -> Unit, onShareApp: () -> Unit, onMore: () -> Unit) {
    val feel = rememberWizFeel()
    val ctx = LocalContext.current
    val pal = LocalPal.current
    WizBackHandler("about", onBack = onBack)
    Column(Modifier.fillMaxSize().backPeek("about").background(pal.bg).safeDrawingPadding()) {
        ScreenTop(stringResource(R.string.menu_about), null, onBack)
        Column(
            Modifier.widthIn(max = 600.dp).align(Alignment.CenterHorizontally).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(22.dp)).border(1.dp, pal.line, RoundedCornerShape(22.dp))) {
                Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.menu_big), color = pal.text, style = DipType.h2)
                        Text(stringResource(R.string.about_big_sub), color = pal.muted, fontSize = 13.sp)
                    }
                    Switch(
                        state.bigNumbers, { state.applyBigNumbers(it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = pal.primary, checkedThumbColor = pal.onPrimary, uncheckedTrackColor = pal.surfaceHi, uncheckedThumbColor = pal.steel, uncheckedBorderColor = pal.steel),
                    )
                }
                HLine(inset = 16.dp)
                SwitchRow(stringResource(R.string.settings_sounds), stringResource(R.string.settings_sounds_sub), WizSettings.sounds) { on ->
                    WizSettings.setSounds(ctx, on); feel.toggle(on)
                }
                HLine(inset = 16.dp)
                SwitchRow(stringResource(R.string.settings_vibration), stringResource(R.string.settings_vibration_sub), WizSettings.vibration) { on ->
                    WizSettings.setVibration(ctx, on); if (on) feel.toggle(true)
                }
                HLine(inset = 16.dp)
                SwitchRow(stringResource(R.string.settings_dipsy), stringResource(R.string.settings_dipsy_sub), WizSettings.showDipsy) { on ->
                    WizSettings.setShowDipsy(ctx, on); feel.toggle(on)
                }
                HLine(inset = 16.dp)
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(stringResource(R.string.about_theme), color = pal.text, style = DipType.h2)
                    Spacer(Modifier.height(10.dp))
                    SegmentedControl(listOf(stringResource(R.string.theme_system), stringResource(R.string.theme_light), stringResource(R.string.theme_dark)), state.themeMode) { state.setTheme(it) }
                }
            }
            Column(Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(22.dp)).border(1.dp, pal.line, RoundedCornerShape(22.dp))) {
                LinkRow(Icons.Default.Lock, stringResource(R.string.privacy_policy), onPrivacy)
                HLine(inset = 16.dp)
                LinkRow(Icons.Default.Star, stringResource(R.string.rate_this_app), onRate)
                HLine(inset = 16.dp)
                LinkRow(Icons.Default.Email, stringResource(R.string.send_feedback), onFeedback)
                HLine(inset = 16.dp)
                LinkRow(Icons.Default.Search, stringResource(R.string.request_chart), onRequestChart)
                HLine(inset = 16.dp)
                LinkRow(Icons.Default.Share, stringResource(R.string.share_this_app), onShareApp)
            }
            Column(Modifier.fillMaxWidth().background(pal.surface, RoundedCornerShape(22.dp)).border(1.dp, pal.line, RoundedCornerShape(22.dp))) {
                LinkRow(Icons.Default.PlayArrow, stringResource(R.string.also_by_fuel)) { WizFamily.open(ctx, "com.wizlabs.fueldensity") }
                HLine(inset = 16.dp)
                LinkRow(Icons.Default.Menu, stringResource(R.string.more_wiz_apps), onMore)
            }
            // Zero height while ads are off; the "remove ads" row arrives with the ads release.
            AdsSetup.AdFreeRow()
            Column(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                AppMark(56.dp)
                Spacer(Modifier.height(10.dp))
                Wordmark(size = 22.sp)
                Text(stringResource(R.string.about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE), color = pal.muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                Text(stringResource(R.string.about_disclaimer) + " " + stringResource(R.string.sheet_not_affiliated), color = pal.muted, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 10.dp))
            }
        }
    }
}

@Composable
private fun SwitchRow(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val pal = LocalPal.current
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = pal.text, style = DipType.h2)
            Text(sub, color = pal.muted, fontSize = 13.sp)
        }
        Switch(
            checked, onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = pal.primary, checkedThumbColor = pal.onPrimary, uncheckedTrackColor = pal.surfaceHi, uncheckedThumbColor = pal.steel, uncheckedBorderColor = pal.steel),
        )
    }
}

@Composable
private fun LinkRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    val pal = LocalPal.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).pressClick(0.98f, onClick = onClick).semantics { role = Role.Button }.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = pal.primaryInk, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, color = pal.text, style = DipType.h2.copy(fontSize = 16.sp))
    }
}

/** The bundled privacy policy, shown in a WebView with scripts and network switched off. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun PrivacyScreen(onBack: () -> Unit) {
    val pal = LocalPal.current
    WizBackHandler("privacy", onBack = onBack)
    Column(Modifier.fillMaxSize().backPeek("privacy").background(pal.bg).safeDrawingPadding()) {
        ScreenTop(stringResource(R.string.privacy_policy), null, onBack)
        Box(Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = false
                        settings.blockNetworkLoads = true
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        loadUrl("file:///android_asset/privacy-policy.html")
                    }
                },
                onRelease = { it.destroy() },
            )
        }
    }
}
