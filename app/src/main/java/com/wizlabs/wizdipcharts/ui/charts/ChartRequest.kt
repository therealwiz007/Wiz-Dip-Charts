package com.wizlabs.wizdipcharts.ui.charts

import com.wizlabs.wizdipcharts.R
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.wizlabs.wizdipcharts.BuildConfig
import java.util.Locale

/** The one place the contact address lives (chart requests and feedback). */
const val REQUEST_EMAIL = "blazewizofficial@gmail.com"

private fun litres(v: Double): String =
    if (v == Math.rint(v)) String.format(Locale.US, "%.0f", v) else String.format(Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')

/** Subject and body of a chart request. Pure (no Android types) so it is unit-tested. No IDs, no logs. */
fun buildRequestText(kl: Int?, at50: Double?, at100: Double?, appVer: String, androidVer: String, device: String): Pair<String, String> {
    val subject = "Dip chart request: ${if (kl != null) "$kl KL " else ""}tank · Wiz Dip Charts $appVer"
    val body = buildString {
        append("Tank size: ").append(if (kl != null) "$kl KL" else "").append('\n')
        if (at50 != null || at100 != null) {
            val parts = mutableListOf<String>()
            if (at50 != null) parts += "Reading at 50 cm: ${litres(at50)} L"
            if (at100 != null) parts += "at 100 cm: ${litres(at100)} L"
            append(parts.joinToString(" / ")).append('\n')
        }
        append("Diameter × length:\n")
        append("Tank maker:\n")
        append("Pump city, country:\n\n")
        append("Please attach a clear PDF or photo of every page of the calibration chart.\n\n")
        append("--\n")
        append("App: Wiz Dip Charts ").append(appVer).append('\n')
        append("Android: ").append(androidVer).append('\n')
        append("Device: ").append(device).append('\n')
    }
    return subject to body
}

/** Feedback mail (S6): version, Android and device only. */
fun buildFeedbackText(appVer: String, androidVer: String, device: String): Pair<String, String> {
    val subject = "Wiz Dip Charts $appVer feedback"
    val body = "\n\n--\nApp: Wiz Dip Charts $appVer\nAndroid: $androidVer\nDevice: $device\n"
    return subject to body
}

private fun appVer() = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
private fun androidVer() = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
private fun device() = "${Build.MANUFACTURER} ${Build.MODEL}".trim()

/**
 * Mail intents for a chart request, best first. With a PDF/photo: ACTION_SEND + mail selector, then
 * ACTION_SENDTO + EXTRA_STREAM (some mail apps refuse a typed SEND with a selector), then plain ACTION_SEND.
 */
fun chartRequestIntents(ctx: Context, file: Uri?, kl: Int?, at50: Double?, at100: Double?): List<Intent> {
    val (subject, body) = buildRequestText(kl, at50, at100, appVer(), androidVer(), device())
    return mailIntents(ctx, subject, body, file)
}

/** "Send feedback" mail intents: no attachment. */
fun feedbackIntents(ctx: Context): List<Intent> {
    val (subject, body) = buildFeedbackText(appVer(), androidVer(), device())
    return mailIntents(ctx, subject, body, null)
}

private fun mailIntents(ctx: Context, subject: String, body: String, file: Uri?): List<Intent> {
    val mailto = Uri.parse("mailto:")
    fun Intent.fill(): Intent = apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(REQUEST_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    if (file == null) return listOf(Intent(Intent.ACTION_SENDTO, mailto).fill())
    val mime = ctx.contentResolver.getType(file)?.takeIf { it == "application/pdf" || it.startsWith("image/") } ?: "application/pdf"
    fun Intent.attach(): Intent = apply {
        putExtra(Intent.EXTRA_STREAM, file)
        clipData = ClipData.newRawUri("chart", file)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    return listOf(
        Intent(Intent.ACTION_SEND).apply { type = mime; fill(); attach(); selector = Intent(Intent.ACTION_SENDTO, mailto) },
        Intent(Intent.ACTION_SENDTO, mailto).fill().attach(),
        Intent(Intent.ACTION_SEND).apply { type = mime; fill(); attach() },
    )
}

/** Opens the first mail intent a mail app accepts; with none, copies [REQUEST_EMAIL] and reports it through [onCopied]. */
fun startMailOrCopy(ctx: Context, intents: List<Intent>, onCopied: (String) -> Unit) {
    for (intent in intents) {
        try { ctx.startActivity(intent); return } catch (e: ActivityNotFoundException) { /* try the next */ } catch (e: SecurityException) { /* try the next */ }
    }
    copyEmail(ctx, onCopied)
}

private fun copyEmail(ctx: Context, onCopied: (String) -> Unit) {
    (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.setPrimaryClip(ClipData.newPlainText("email", REQUEST_EMAIL))
    onCopied(ctx.getString(R.string.email_copied, REQUEST_EMAIL))
}
