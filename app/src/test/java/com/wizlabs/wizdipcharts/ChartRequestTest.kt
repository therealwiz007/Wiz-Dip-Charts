package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.ui.charts.REQUEST_EMAIL
import com.wizlabs.wizdipcharts.ui.charts.buildFeedbackText
import com.wizlabs.wizdipcharts.ui.charts.buildRequestText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ChartRequestTest {
    private val ver = "2.1.0 (11)"

    @Test fun subjectWithKl() {
        val (s, _) = buildRequestText(30, null, null, ver, "Android 15", "Google Pixel")
        assertEquals("Dip chart request: 30 KL tank · Wiz Dip Charts 2.1.0 (11)", s)
    }

    @Test fun subjectWithoutKl() {
        val (s, _) = buildRequestText(null, null, null, ver, "Android 15", "Google Pixel")
        assertEquals("Dip chart request: tank · Wiz Dip Charts 2.1.0 (11)", s)
    }

    @Test fun readingsOnlyWhenGiven() {
        val none = buildRequestText(20, null, null, ver, "A", "D").second
        assertFalse(none.contains("Reading at 50 cm"))
        val both = buildRequestText(20, 1234.5, 4000.0, ver, "A", "D").second
        assertTrue(both.contains("Reading at 50 cm: 1234.5 L / at 100 cm: 4000 L"))
        assertTrue(both.contains("Tank size: 20 KL"))
    }

    @Test fun bodyHasBlanksAndAsk() {
        val b = buildRequestText(10, 1.0, 2.0, ver, "Android 15", "Google Pixel").second
        listOf("Diameter × length:", "Tank maker:", "Pump city, country:", "Please attach a clear PDF or photo of every page of the calibration chart.", "--\n", "App: Wiz Dip Charts $ver", "Android: Android 15", "Device: Google Pixel")
            .forEach { assertTrue(it, b.contains(it)) }
    }

    @Test fun noIdentifiers() {
        val all = buildRequestText(10, 1.0, 2.0, ver, "Android 15", "Google Pixel").toList() + buildFeedbackText(ver, "Android 15", "Google Pixel").toList()
        all.forEach { assertFalse(it.contains("ANDROID_ID", true) || it.contains("serial", true) || it.contains("imei", true)) }
        val src = File("src/main/java/com/wizlabs/wizdipcharts/ui/charts/ChartRequest.kt").readText()
        assertFalse(src.contains("ANDROID_ID") || src.contains("Build.SERIAL") || src.contains("getSerial"))
    }

    @Test fun feedbackFormat() {
        val (s, b) = buildFeedbackText(ver, "Android 15", "Google Pixel")
        assertEquals("Wiz Dip Charts 2.1.0 (11) feedback", s)
        assertTrue(b.contains("App: Wiz Dip Charts $ver") && b.contains("Android: Android 15") && b.contains("Device: Google Pixel"))
    }

    @Test fun emailIsSingleSource() {
        assertEquals("blazewizofficial@gmail.com", REQUEST_EMAIL)
        val dir = File("src/main/java")
        val hits = dir.walkTopDown().filter { it.extension == "kt" && it.readText().contains("blazewizofficial") }.map { it.name }.toList()
        assertEquals(listOf("ChartRequest.kt"), hits)
    }
}
