package com.wizlabs.wizdipcharts.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.ui.res.stringResource
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.ui.mascot.text
import com.wizlabs.wizdipcharts.ui.main.tanksText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.engine.DipsyBrain
import com.wizlabs.wizdipcharts.engine.DipsyEvent
import com.wizlabs.wizdipcharts.ui.main.ActionButton
import com.wizlabs.wizdipcharts.ui.main.Wordmark
import com.wizlabs.wizdipcharts.ui.mascot.Dipsy
import com.wizlabs.wizdipcharts.ui.motion.WizBackHandler
import com.wizlabs.wizdipcharts.ui.motion.backPeek
import com.wizlabs.wizdipcharts.ui.motion.enterStagger
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal

/**
 * First run (handoff 12.1): Dipsy says hello, then the user finds their chart or picks from the list and names
 * the products in Manage charts. Skipping keeps all 21 charts.
 */
@Composable
internal fun FirstRunScreen(addedCount: Int, drop: Color, onFind: () -> Unit, onPick: () -> Unit, onDone: () -> Unit) {
    val pal = LocalPal.current
    WizBackHandler("firstrun", onBack = onDone)
    val mood = DipsyBrain.react(DipsyEvent.FirstRun)
    Column(Modifier.fillMaxSize().backPeek("firstrun").background(pal.bg).safeDrawingPadding().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 480.dp).padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(32.dp))
            Box140(mood, drop)
            Spacer(Modifier.height(8.dp))
            Wordmark(size = 24.sp)
            Spacer(Modifier.height(16.dp))
            Text(mood.text(), color = pal.muted, fontSize = 15.sp, textAlign = TextAlign.Center, modifier = Modifier.enterStagger(0))
            Text(stringResource(R.string.first_which), color = pal.text, style = DipType.h1.copy(fontSize = 26.sp, lineHeight = 32.sp), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp).enterStagger(1))
            Text(
                stringResource(R.string.first_body),
                color = pal.muted, fontSize = 15.sp, lineHeight = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp).enterStagger(2),
            )
            Spacer(Modifier.height(24.dp))
            Column(Modifier.fillMaxWidth().enterStagger(3), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionButton(stringResource(R.string.menu_find), Icons.Default.Search, true, primary = true, Modifier.fillMaxWidth(), onFind)
                ActionButton(stringResource(R.string.first_pick), Icons.Default.List, true, primary = false, Modifier.fillMaxWidth(), onPick)
            }
            Spacer(Modifier.height(14.dp))
            if (addedCount > 0) {
                Text(tanksText(R.plurals.tanks_added, addedCount), color = pal.good, style = DipType.h2.copy(fontSize = 15.sp))
            }
            Spacer(Modifier.height(6.dp))
            ActionButton(if (addedCount > 0) stringResource(R.string.done) else stringResource(R.string.skip), null, true, primary = addedCount > 0, Modifier.fillMaxWidth(), onDone)
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Box140(mood: com.wizlabs.wizdipcharts.engine.DipsyMood, drop: Color) {
    Dipsy(mood.expression, drop, mood.action, 140.dp)
}
