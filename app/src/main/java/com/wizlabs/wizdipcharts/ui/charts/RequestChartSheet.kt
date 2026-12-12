package com.wizlabs.wizdipcharts.ui.charts

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.res.stringResource
import com.wizlabs.wizdipcharts.R
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.ui.motion.pressClick
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal

/** What the request sheet pre-fills (all optional). */
data class ChartRequestSeed(val kl: Int?, val at50: Double?, val at100: Double?)

/**
 * stringResource(R.string.req_title): pick a PDF or photo (system picker, no permission) and the mail app opens
 * with it attached; or email without a file. [onCopied] receives the toast text when no mail app exists.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RequestChartSheet(seed: ChartRequestSeed, onDismiss: () -> Unit, onCopied: (String) -> Unit) {
    val pal = LocalPal.current
    val ctx = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            startMailOrCopy(ctx, chartRequestIntents(ctx, uri, seed.kl, seed.at50, seed.at100), onCopied)
            onDismiss()
        }
    }
    val chooseDesc = stringResource(R.string.req_choose_desc)
    val noFileDesc = stringResource(R.string.req_no_file)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = pal.surface,
        contentColor = pal.text,
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 24.dp).padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.req_title), color = pal.text, style = DipType.h1, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
            Text(
                stringResource(R.string.req_body),
                color = pal.muted, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center,
            )
            Box(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(CircleShape).background(pal.primary)
                    .pressClick { picker.launch(arrayOf("application/pdf", "image/*")) }
                    .semantics { role = Role.Button; contentDescription = chooseDesc },
                contentAlignment = Alignment.Center,
            ) { Text(stringResource(R.string.req_choose), color = pal.onPrimary, style = DipType.h2.copy(fontSize = 17.sp)) }
            Box(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(CircleShape)
                    .clickable(role = Role.Button) {
                        startMailOrCopy(ctx, chartRequestIntents(ctx, null, seed.kl, seed.at50, seed.at100), onCopied)
                        onDismiss()
                    }
                    .semantics { contentDescription = noFileDesc },
                contentAlignment = Alignment.Center,
            ) { Text(stringResource(R.string.req_no_file), color = pal.primaryInk, style = DipType.h2.copy(fontSize = 16.sp)) }
            Text(
                stringResource(R.string.req_privacy),
                color = pal.muted, fontSize = 12.sp, lineHeight = 17.sp, textAlign = TextAlign.Center,
            )
        }
    }
}
