package com.wizlabs.wizdipcharts.ui.mascot

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.engine.DipsyMood

/** DipsyBrain keeps its lines in English (so the pure-Kotlin tests stay simple); the UI shows them in the user's language. */
private val lineIds = mapOf(
    "Let's set up your tanks." to R.string.line_setup,
    "That dip is above this tank's max." to R.string.line_out,
    "Copied." to R.string.line_copied,
    "No dips yet today." to R.string.line_no_dips,
    "Match the tank size from your chart sheet." to R.string.line_find_help,
    "No chart matches those readings." to R.string.line_no_match,
    "Yesterday's stock is saved." to R.string.line_yesterday,
)

fun DipsyMood.text(ctx: Context): String = lineIds[line]?.let(ctx::getString) ?: line

@Composable
fun DipsyMood.text(): String = text(LocalContext.current)
