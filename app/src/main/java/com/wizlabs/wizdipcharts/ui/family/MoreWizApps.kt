package com.wizlabs.wizdipcharts.ui.family

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.ui.main.CardShape
import com.wizlabs.wizdipcharts.ui.main.ScreenTop
import com.wizlabs.wizdipcharts.ui.motion.WizBackHandler
import com.wizlabs.wizdipcharts.ui.motion.backPeek
import com.wizlabs.wizdipcharts.ui.motion.enterStagger
import com.wizlabs.wizdipcharts.ui.motion.pressClick
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal

/** A live Wiz Labs app (house link, not an ad). Dip Charts itself is never listed. */
data class WizApp(val pkg: String, val name: String, @StringRes val line: Int, @DrawableRes val icon: Int)

/** The live Wiz Labs apps shown here, Fuel Density first (own packages only). Keep in step with WIZAPPS_PUBLISHED.md. */
object WizFamily {
    val apps = listOf(
        WizApp("com.wizlabs.fueldensity", "Wiz Fuel Density", R.string.fam_fuel, R.drawable.family_fuel),
        WizApp("com.wizlabs.billbox", "Wiz Bill Box", R.string.fam_bill, R.drawable.family_bill),
        WizApp("com.wizlabs.gpscamera", "Wiz GPS Camera", R.string.fam_gpscam, R.drawable.family_gpscam),
        WizApp("com.wizlabs.pdfmaster", "Wiz PDF Master", R.string.fam_pdf, R.drawable.family_pdf),
        WizApp("com.wizlabs.photofit", "Wiz Photo Fit", R.string.fam_photofit, R.drawable.family_photofit),
    )

    fun marketUri(pkg: String) = "market://details?id=$pkg"
    fun webUri(pkg: String) = "https://play.google.com/store/apps/details?id=$pkg"

    /** Opens the app's Play page: the Play app first, the browser if there is none. */
    fun open(ctx: Context, pkg: String) {
        try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(marketUri(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webUri(pkg))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
    }
}

/** One family row: icon, name, one line, opens Play. */
@Composable
internal fun FamilyRow(a: WizApp, modifier: Modifier = Modifier) {
    val pal = LocalPal.current
    val ctx = LocalContext.current
    Row(
        modifier.fillMaxWidth().heightIn(min = 72.dp).clip(CardShape).background(pal.surface).border(1.dp, pal.line, CardShape)
            .pressClick(0.98f) { WizFamily.open(ctx, a.pkg) }.semantics { role = Role.Button }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(a.icon), null, Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, pal.line, RoundedCornerShape(12.dp)))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(a.name, color = pal.text, style = DipType.h2)
            Text(stringResource(a.line), color = pal.muted, fontSize = 13.sp)
        }
        Text(stringResource(R.string.open_play), color = pal.primaryInk, style = DipType.h2.copy(fontSize = 15.sp))
    }
}

/** "More Wiz apps": no ads, no tracking, just links to the other Wiz Labs apps on Google Play. */
@Composable
internal fun MoreWizAppsScreen(onBack: () -> Unit) {
    val pal = LocalPal.current
    WizBackHandler("more", onBack = onBack)
    Column(Modifier.fillMaxSize().backPeek("more").background(pal.bg).safeDrawingPadding()) {
        ScreenTop(stringResource(R.string.more_wiz_apps), stringResource(R.string.more_wiz_sub), onBack)
        Column(
            Modifier.widthIn(max = 600.dp).align(Alignment.CenterHorizontally).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            WizFamily.apps.forEachIndexed { i, a -> FamilyRow(a, Modifier.enterStagger(i)) }
        }
    }
}
