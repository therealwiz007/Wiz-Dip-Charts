package com.wizlabs.wizdipcharts.ui.main

import android.app.Activity
import androidx.compose.ui.res.stringResource
import com.wizlabs.wizdipcharts.R
import com.wizlabs.wizdipcharts.ui.mascot.text
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizlabs.update.WizReview
import com.wizlabs.wizdipcharts.DipForVolumeResult
import com.wizlabs.wizdipcharts.DipResult
import com.wizlabs.wizdipcharts.Calibration
import com.wizlabs.wizdipcharts.DipUi
import com.wizlabs.wizdipcharts.Tank
import com.wizlabs.wizdipcharts.askForReview
import com.wizlabs.wizdipcharts.data.StockHistory
import com.wizlabs.wizdipcharts.engine.AppRoute
import com.wizlabs.wizdipcharts.engine.DipsyBrain
import com.wizlabs.wizdipcharts.engine.DipsyEvent
import com.wizlabs.wizdipcharts.engine.Slot
import com.wizlabs.wizdipcharts.ui.motion.motionAllowed
import com.wizlabs.wizdipcharts.ui.motion.rememberWizFeel
import com.wizlabs.wizdipcharts.ui.charts.FindChartScreen
import com.wizlabs.wizdipcharts.ui.charts.ChartRequestSeed
import com.wizlabs.wizdipcharts.ui.charts.ManageChartsScreen
import com.wizlabs.wizdipcharts.ui.charts.RequestChartSheet
import com.wizlabs.wizdipcharts.ui.charts.feedbackIntents
import com.wizlabs.wizdipcharts.ui.charts.startMailOrCopy
import com.wizlabs.wizdipcharts.ui.family.MoreWizAppsScreen
import com.wizlabs.wizdipcharts.ui.mascot.Dipsy
import com.wizlabs.wizdipcharts.ui.motion.BackPeek
import com.wizlabs.wizdipcharts.ui.motion.LocalBackPeek
import com.wizlabs.wizdipcharts.ui.motion.pressClick
import com.wizlabs.wizdipcharts.ui.onboarding.FirstRunScreen
import com.wizlabs.wizdipcharts.ui.settings.AboutScreen
import com.wizlabs.wizdipcharts.ui.settings.PrivacyScreen
import com.wizlabs.wizdipcharts.ui.stock.DaySheetScreen
import com.wizlabs.wizdipcharts.ui.stock.HistoryScreen
import com.wizlabs.wizdipcharts.ui.stock.StockScreen
import com.wizlabs.wizdipcharts.ui.theme.DipTheme
import com.wizlabs.wizdipcharts.ui.theme.DipType
import com.wizlabs.wizdipcharts.ui.theme.LocalPal
import com.wizlabs.wizdipcharts.ui.theme.isDipDark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val APP_ID = "com.wizlabs.wizdipcharts"
private const val SHARE_LINK = "https://play.google.com/store/apps/details?id=$APP_ID"
private const val SHARE_APP_LINK = "$SHARE_LINK&referrer=utm_source%3Dshare%26utm_medium%3Ddipcharts"
private const val SHARE_APP_TEXT =
    "Wiz Dip Charts: tank dip chart on your phone. Dip (cm) to litres for 10-70 KL tanks. टैंक डिप चार्ट ऐप। $SHARE_APP_LINK"

/** Screens, as saved strings so the stack survives rotation. */
private object S { const val MAIN = "main"; const val STOCK = "stock"; const val HISTORY = "history"; const val SHEET = "sheet"; const val MORE = "more"; const val MANAGE = "manage"
    const val FIND = "find"; const val ABOUT = "about"; const val PRIVACY = "privacy"; const val FIRST = "first" }

/** Caps system font scale at 2.0 (the app is usable at 200 %; big numbers shrink to fit). */
@Composable
internal fun CappedFontScale(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, minOf(d.fontScale, 2f)), content = content)
}

/** First frame while the charts load: the app's own background and wordmark, so the splash hands over without a flash. */
@Composable
internal fun DipSkeleton() {
    DipTheme(0) {
        val pal = LocalPal.current
        Box(Modifier.fillMaxSize().background(pal.bg).safeDrawingPadding().padding(16.dp)) {
            Row(Modifier.heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) { AppMark(); Spacer(Modifier.width(10.dp)); Wordmark(size = 20.sp) }
        }
    }
}

@Composable
internal fun DipRoot(state: DipState, history: StockHistory, activity: ComponentActivity, startScreen: String?, route: AppRoute?, onRouteHandled: () -> Unit) {
    DipTheme(state.themeMode) {
        val dark = isDipDark(state.themeMode)
        SideEffect { DipUi.dark = dark }
        // Bar icon colours follow the app theme (system or the user's pick); bars stay transparent edge to edge.
        DisposableEffect(dark) {
            activity.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
            )
            onDispose { }
        }
        CappedFontScale {
            CompositionLocalProvider(LocalBackPeek provides remember { BackPeek() }) { DipApp(state, history, startScreen, route, onRouteHandled) }
        }
    }
}

@Composable
private fun DipApp(state: DipState, history: StockHistory, startScreen: String?, route: AppRoute?, onRouteHandled: () -> Unit) {
    val context = LocalContext.current
    val pal = LocalPal.current
    val feel = rememberWizFeel()
    val motionOk = motionAllowed()
    SideEffect { feel.reduceMotion = !motionOk }
    val clipboard = LocalClipboardManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val tanks = state.tanks

    var stackText by rememberSaveable { mutableStateOf(startScreen ?: if (state.firstRunDone) S.MAIN else S.FIRST) }
    val stack = stackText.split(',')
    val top = stack.last()
    fun push(s: String) { stackText = "$stackText,$s" }
    fun pop() { if (stack.size > 1) stackText = stack.dropLast(1).joinToString(",") }
    fun reset(s: String) { stackText = s }

    // Launcher shortcuts and widget taps: "New dip reading" focuses the dip box, "Stock" opens today's stock, a widget row opens its tank.
    LaunchedEffect(route) {
        val r = route ?: return@LaunchedEffect
        if (state.firstRunDone) {
            r.tankId?.let { id -> tanks.firstOrNull { it.id == id }?.let(state::selectTank) }
            reset(S.MAIN)
            if (r.name == AppRoute.STOCK) push(S.STOCK) else if (r.name == AppRoute.DIP) DipUi.focusDip.intValue++
        }
        onRouteHandled()
    }

    var volumeText by rememberSaveable { mutableStateOf("") }
    var reverse by rememberSaveable { mutableStateOf(false) }
    var inputFocused by remember { mutableStateOf(false) }
    var renameId by remember { mutableStateOf<String?>(null) }
    var renameValue by remember { mutableStateOf("") }
    var toast by remember { mutableStateOf<String?>(null) }
    var toastKey by remember { mutableStateOf(0) }
    var bannerDismissed by rememberSaveable { mutableStateOf(false) }
    var requestSeed by remember { mutableStateOf<ChartRequestSeed?>(null) }

    val stock = state.stockToday()
    val tank = state.tank

    // The main screen has its data: tell the system the app is fully drawn (startup vitals).
    LaunchedEffect(Unit) { androidx.compose.runtime.withFrameNanos { }; (context as? Activity)?.reportFullyDrawn() }

    // The update popup waits while the user is busy; ad slots (off now) learn the current screen name.
    SideEffect { DipUi.busy = top != S.MAIN || inputFocused || renameId != null || requestSeed != null }

    // Stock history: save today's report a moment after it changes (local file, off the main thread).
    LaunchedEffect(stock) {
        delay(800)
        val now = System.currentTimeMillis()
        withContext(Dispatchers.IO) { history.save(history.dayKey(now), now, stock) }
    }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { history.prune(System.currentTimeMillis()) }
    }
    // "Yesterday's stock is saved": once per new day, when an earlier day exists in history.
    val todayKey = remember { history.dayKey(System.currentTimeMillis()) }
    val showYesterday = remember {
        val firstOpenToday = state.lastSeenDay != todayKey
        val hasEarlier = history.days().any { it < todayKey }
        state.lastSeenDay = todayKey
        firstOpenToday && hasEarlier
    }

    val validResult = if (reverse) Calibration.dipForVolume(tank, volumeText) is DipForVolumeResult.Ok
    else Calibration.compute(tank, state.dips[tank.id].orEmpty()) is DipResult.Ok
    // Reading done: a short "tock + ting" a moment after the digits stop changing; not on tank switches or first show.
    val lastTank = remember { arrayOf<String?>(null) }
    val lastValue = remember { arrayOf<String?>(null) }
    val valueNow = if (reverse) volumeText else state.dips[tank.id].orEmpty()
    LaunchedEffect(tank.id, reverse, valueNow, validResult) {
        val slot = tank.id + reverse
        val changedInPlace = lastTank[0] == slot && lastValue[0] != null && lastValue[0] != valueNow
        lastTank[0] = slot; lastValue[0] = valueNow
        if (changedInPlace && validResult) { delay(700); feel.play(Slot.READING_DONE) }
    }
    LaunchedEffect(tank.id, reverse, state.dips[tank.id], volumeText, validResult) {
        if (validResult) { delay(1500); WizReview.event(context, "tank:" + tank.id) }
    }

    fun shareText(title: String, text: String) {
        feel.tick()
        DipUi.reviewAfterShare = true
        shareIntent(context, title, text)
    }
    fun copy(text: String) {
        clipboard.setText(AnnotatedString(text))
        feel.play(Slot.POP)
        toast = context.getString(R.string.line_copied); toastKey++
        (context as? Activity)?.let(::askForReview)
    }
    LaunchedEffect(toastKey) { if (toast != null) { delay(1500); toast = null } }

    val actions = remember(state) {
        MainActions(
            onOpenStock = { push(S.STOCK) }, onOpenManage = { push(S.MANAGE) }, onOpenFind = { push(S.FIND) }, onOpenAbout = { push(S.ABOUT) },
            onOpenHistory = { push(S.HISTORY) }, onShareApp = { shareIntent(context, context.getString(R.string.menu_share_app), SHARE_APP_TEXT) }, onRate = { rateApp(context) },
            onRename = { t -> renameId = t.id; renameValue = state.productOf(t) },
            onCopy = ::copy, onShare = ::shareText,
            onHaptic = { feel.tick() },
            onDipsyTap = { feel.mascotTap() },
            onHideKeyboard = { keyboard?.hide() },
            onFocusChange = { inputFocused = it },
        )
    }

    val prevSize = remember { intArrayOf(stack.size) }
    SideEffect { prevSize[0] = stack.size }
    val drop = pal.product(state.productOf(tank))

    Box(Modifier.fillMaxSize().background(pal.bg)) {
        AnimatedContent(
            targetState = top,
            transitionSpec = {
                val fwd = stack.size >= prevSize[0]
                val dir = if (fwd) 1 else -1
                ContentTransform(
                    targetContentEnter = slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { (dir * it * 0.12f).toInt() } + fadeIn(tween(320)),
                    initialContentExit = fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.97f),
                    targetContentZIndex = if (fwd) 1f else 0f,
                    sizeTransform = null,
                )
            },
            label = "screens",
        ) { screen ->
            when (screen) {
                S.MAIN -> Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                    MainScreen(
                        state, volumeText, { volumeText = it }, reverse, { reverse = it }, stock,
                        yesterdayBanner = showYesterday && !bannerDismissed, onDismissBanner = { bannerDismissed = true },
                        keyboardOpen = inputFocused, actions = actions,
                    )
                }
                S.STOCK -> StockScreen(stock, drop, ::pop, { push(S.HISTORY) }, { push(S.SHEET) }, ::copy, ::shareText)
                S.SHEET -> DaySheetScreen(stock, remember(top) { history.recent(StockHistory.KEEP_DAYS) }, todayKey, drop, ::pop) {
                    feel.play(Slot.SUCCESS); DipUi.reviewAfterShare = true
                }
                S.HISTORY -> HistoryScreen(history, remember(top, stock) { history.recent() }, drop, ::pop, ::copy, ::shareText)
                S.MANAGE -> ManageChartsScreen(
                    tanks, state.selectedIds.toList(), state.productNames, state.favouriteIds.toList(), { t -> feel.play(Slot.POP); state.toggleFavourite(t) }, onDismiss = ::pop,
                    onFind = { push(S.FIND) },
                    onRequest = { kl -> requestSeed = ChartRequestSeed(kl, null, null) },
                    onSave = { ids -> state.saveCharts(ids); feel.play(Slot.SUCCESS); if (!state.firstRunDone) state.finishFirstRun(); reset(S.MAIN) },
                )
                S.FIND -> FindChartScreen(tanks, drop, isSaved = state::isSaved, favourites = state.favouriteIds.toList(), onDismiss = ::pop, onRequest = { kl, a, b -> requestSeed = ChartRequestSeed(kl, a, b) }) { t ->
                    state.addChart(t); feel.play(Slot.SUCCESS)
                }
                S.ABOUT -> AboutScreen(state, ::pop, { push(S.PRIVACY) }, { rateApp(context) },
                    { startMailOrCopy(context, feedbackIntents(context)) { toast = it; toastKey++ } },
                    { requestSeed = ChartRequestSeed(null, null, null) },
                    { shareIntent(context, context.getString(R.string.menu_share_app), SHARE_APP_TEXT) }, { push(S.MORE) })
                S.MORE -> MoreWizAppsScreen(::pop)
                S.PRIVACY -> PrivacyScreen(::pop)
                "emotions" -> EmotionSheet(drop)  // reachable only from the debug seed (`--es screen emotions`)
                else -> FirstRunScreen(
                    addedCount = if (state.chartsConfigured) state.selectedIds.size else 0, drop = drop,
                    onFind = { push(S.FIND) }, onPick = { push(S.MANAGE) },
                    onDone = { state.finishFirstRun(); reset(S.MAIN) },
                )
            }
        }

        // Copy toast: Dipsy proud (40 dp) with "Copied." for 1.5 s.
        Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 24.dp)) {
            AnimatedVisibility(
                toast != null,
                enter = fadeIn(tween(160)) + slideInVertically(tween(220)) { it / 2 },
                exit = fadeOut(tween(160)) + slideOutVertically(tween(160)) { it / 2 },
            ) {
                val mood = remember { DipsyBrain.react(DipsyEvent.Copied) }
                Row(
                    Modifier.clip(CircleShape).background(if (pal.dark) pal.surfaceHi else pal.text).padding(start = 8.dp, end = 20.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Dipsy(mood.expression, drop, mood.action, 40.dp, playKey = toastKey)
                    Spacer(Modifier.width(8.dp))
                    Text(toast ?: mood.text(), color = if (pal.dark) pal.text else pal.bg, style = DipType.h2.copy(fontSize = 16.sp))
                }
            }
        }
    }

    requestSeed?.let { seed ->
        RequestChartSheet(seed, onDismiss = { requestSeed = null }, onCopied = { toast = it; toastKey++ })
    }

    renameId?.let { id ->
        val chart = tanks.firstOrNull { it.id == id }
        AlertDialog(
            onDismissRequest = { renameId = null },
            containerColor = pal.surface, tonalElevation = 0.dp, shape = RoundedCornerShape(26.dp),
            title = { Text(if (state.productNames[id].isNullOrBlank()) stringResource(R.string.name_product) else stringResource(R.string.edit_product_name), color = pal.text, style = DipType.h2.copy(fontSize = 19.sp)) },
            text = {
                Column {
                    Text(chart?.label ?: stringResource(R.string.selected_tank), color = pal.muted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    BasicTextField(
                        value = renameValue, onValueChange = { renameValue = it.take(32) }, singleLine = true,
                        textStyle = TextStyle(color = pal.text, fontSize = 17.sp), cursorBrush = SolidColor(pal.primary),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).background(pal.surfaceHi, RoundedCornerShape(14.dp)).padding(14.dp),
                        decorationBox = { inner -> Box { if (renameValue.isEmpty()) Text(stringResource(R.string.rename_hint), color = pal.muted, fontSize = 17.sp); inner() } },
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Petrol", "Diesel", "Premium").forEach { s ->
                            val on = renameValue.trim().equals(s, ignoreCase = true)
                            val bg by animateColorAsState(if (on) pal.primary else pal.surfaceHi, label = "suggest")
                            Row(
                                Modifier.heightIn(min = 48.dp).clip(CircleShape).background(bg).pressClick { renameValue = s }.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (!on) { ProductDot(pal.product(s), 9.dp); Spacer(Modifier.width(6.dp)) }
                                Text(s, color = if (on) pal.onPrimary else pal.text, fontSize = 14.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    state.setProduct(id, renameValue)
                    feel.tick()
                    renameId = null
                }, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.save), color = pal.primaryInk, style = DipType.h2) }
            },
            dismissButton = { TextButton(onClick = { renameId = null }, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.later), color = pal.muted) } },
        )
    }
}

private fun rateApp(context: Context) {
    val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$APP_ID"))
    try { context.startActivity(market) } catch (e: ActivityNotFoundException) { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(SHARE_LINK))) }
}

private fun shareIntent(context: Context, title: String, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Wiz Dip Charts")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, title))
}

/** All Dipsy emotions side by side (QA evidence sheet). */
@Composable
private fun EmotionSheet(drop: androidx.compose.ui.graphics.Color) {
    val pal = LocalPal.current
    val all = com.wizlabs.wizdipcharts.engine.DipsyExpression.values().toList()
    Column(Modifier.fillMaxSize().background(pal.bg).safeDrawingPadding().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Dipsy emotions", color = pal.text, style = DipType.h1)
        all.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { e ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Dipsy(e, drop, com.wizlabs.wizdipcharts.engine.DipsyAction.NONE, 112.dp)
                        Text(e.name.lowercase(), color = pal.muted, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
