package com.wizlabs.wizdipcharts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Golden test (handoff section 5): 20 dips and 20 volumes on 3 charts must give exactly the litres/dips that
 * release 1.11 gave. The CSV was produced from the 1.11 interpolation formula; Calibration's maths is untouched.
 */
class GoldenCalibrationTest {
    private fun charts(): Map<String, DoubleArray> {
        val json = File("src/main/assets/charts.json").readText()
        val out = HashMap<String, DoubleArray>()
        Regex("\"id\"\\s*:\\s*\"([^\"]+)\"[\\s\\S]*?\"volumes\"\\s*:\\s*\\[([^\\]]*)]").findAll(json).forEach { m ->
            out[m.groupValues[1]] = m.groupValues[2].split(',').map { it.trim().toDouble() }.toDoubleArray()
        }
        return out
    }

    private fun tank(id: String, v: DoubleArray) = Tank(id, id, 20, 210.0, 600.0, 0, 0, null, v)

    @Test fun all21ChartsLoad() { assertEquals(21, charts().size) }

    @Test fun litresAndDipsMatch1_11() {
        val charts = charts()
        val rows = javaClass.getResource("/golden_calibration.csv")!!.readText().lines().filter { it.isNotBlank() }
        assertEquals(120, rows.size)
        for (r in rows) {
            val (kind, id, input, expected) = r.split(',')
            val t = tank(id, charts.getValue(id))
            if (kind == "F") {
                assertEquals("$id dip $input", expected.toDouble(), Calibration.chartVolume(t, input.toDouble()), 0.0)
                val res = Calibration.compute(t, input) as DipResult.Ok
                assertEquals(expected.toDouble(), res.netVolume, 0.0)
            } else {
                val res = Calibration.dipForVolume(t, input) as DipForVolumeResult.Ok
                assertEquals("$id vol $input", expected.toDouble(), res.dipCm, 0.0)
            }
        }
    }

    @Test fun outOfRangeStillRejected() {
        val (id, v) = charts().entries.first()
        val t = tank(id, v)
        assertTrue(Calibration.compute(t, (t.maxDipCm + 1).toString()) is DipResult.OutOfRange)
        assertTrue(Calibration.compute(t, "") is DipResult.Empty)
        assertTrue(Calibration.compute(t, "abc") is DipResult.Invalid)
    }
}

private operator fun <T> List<T>.component6(): T = this[5]
