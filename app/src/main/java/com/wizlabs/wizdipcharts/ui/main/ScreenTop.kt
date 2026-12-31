package com.wizlabs.wizdipcharts.ui.main

import androidx.compose.foundation.layout.Row
import androidx.compose.ui.res.stringResource
import com.wizlabs.wizdipcharts.R
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal

/** Top bar of every sub-screen: back arrow, title, optional subtitle and trailing actions. */
@Composable
internal fun ScreenTop(title: String, subtitle: String?, onBack: () -> Unit, trailing: @Composable RowScope.() -> Unit = {}) {
    val pal = LocalPal.current
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.nav_back), tint = pal.text) }
        Column(Modifier.weight(1f).padding(start = 4.dp)) {
            Text(title, color = pal.text, style = DipType.h1)
            if (subtitle != null) Text(subtitle, color = pal.muted, fontSize = 13.sp)
        }
        trailing()
    }
}
