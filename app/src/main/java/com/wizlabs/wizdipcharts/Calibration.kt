package com.wizlabs.wizdipcharts

import android.content.Context
import org.json.JSONArray

/** One tank's calibration chart. volumes[d] = chart volume (litres) at dip d cm; volumes[0] = 0. */
class Tank(
    val id: String,
    val name: String,
    val kl: Int,
    val diameterCm: Double,
    val lengthCm: Double,
    val p1Cm: Int,
    val p2Cm: Int,
    /** Null when the source chart does not state a deadwood. */
    val deadwoodLitres: Int?,
    val volumes: DoubleArray,
    /** Optional short tag shown in the label, e.g. the chart's year "2003-04". */
    val tag: String? = null,
    /** Where the chart comes from (e.g. "IOC 2018 revised"), shown on chart cards. */
    val source: String? = null,
) {
    val maxDipCm: Int get() = volumes.size - 1
    /** Display name, e.g. "20 KL - 211×625 DW: 18 L" or "20 KL - 2003-04 · 210×600 DW: N/A" (tag, diameter × length, deadwood). */
    val label: String get() = "$kl KL - ${tag?.let { "$it · " } ?: ""}${fmtCm(diameterCm)}×${fmtCm(lengthCm)} DW: ${deadwoodLitres?.let { "$it L" } ?: "N/A"}"
    val hasDeadwood: Boolean get() = deadwoodLitres != null
    val dimensionsLabel: String get() = "${fmtCm(diameterCm)} × ${fmtCm(lengthCm)} cm"
}

sealed interface DipResult {
    data class Ok(
        val chartVolume: Double,
        val deadwood: Double,
        val netVolume: Double,
    ) : DipResult

    data object Empty : DipResult
    data object Invalid : DipResult
    data class OutOfRange(val maxDipCm: Int) : DipResult
}

sealed interface DipForVolumeResult {
    data class Ok(val dipCm: Double, val chartVolume: Double) : DipForVolumeResult
    data object Empty : DipForVolumeResult
    data object Invalid : DipForVolumeResult
    data class OutOfRange(val maxVolumeLitres: Double) : DipForVolumeResult
}

/** Short source text for chart cards: the sheet name when it is descriptive, else the source file name. */
private fun chartSource(o: org.json.JSONObject): String? {
    fun str(k: String) = if (o.has(k) && !o.isNull(k)) o.getString(k).trim().removeSuffix(".xlsx").ifEmpty { null } else null
    val sheet = str("sourceSheet"); val file = str("source")
    return if (sheet != null && sheet.length >= 10) sheet else file ?: sheet
}

private fun fmtCm(value: Double): String = if (value % 1.0 == 0.0) value.toInt().toString() else value.toString().trimEnd('0').trimEnd('.')

object Calibration {

    /**
     * Linear interpolation between the two whole-cm chart rows around [dip].
     * Dip 10.4 -> V(10) + 0.4 * (V(11) - V(10)).
     */
    fun chartVolume(tank: Tank, dip: Double): Double {
        val max = tank.maxDipCm
        if (dip <= 0.0) return 0.0
        if (dip >= max) return tank.volumes[max]
        val lo = dip.toInt()
        val frac = dip - lo
        val v0 = tank.volumes[lo]
        val v1 = tank.volumes[lo + 1]
        return v0 + frac * (v1 - v0)
    }

    /** The calibration chart value is used directly; deadwood is display metadata only. */
    fun compute(tank: Tank, input: String): DipResult {
        val text = input.trim().replace(',', '.')
        if (text.isEmpty()) return DipResult.Empty
        val dip = text.toDoubleOrNull() ?: return DipResult.Invalid
        if (dip.isNaN() || dip < 0.0) return DipResult.Invalid
        if (dip > tank.maxDipCm) return DipResult.OutOfRange(tank.maxDipCm)
        val chart = chartVolume(tank, dip)
        return DipResult.Ok(chart, 0.0, chart)
    }

    /**
     * Reverse lookup: find the dip (cm) for the entered chart volume (litres).
     * No deadwood adjustment is applied.
     */
    fun dipForVolume(tank: Tank, input: String): DipForVolumeResult {
        val text = input.trim().replace(',', '.')
        if (text.isEmpty()) return DipForVolumeResult.Empty
        val target = text.toDoubleOrNull() ?: return DipForVolumeResult.Invalid
        if (target.isNaN() || target < 0.0) return DipForVolumeResult.Invalid

        val v = tank.volumes
        val max = tank.maxDipCm
        if (target > v[max] + 1e-9) {
            return DipForVolumeResult.OutOfRange(v[max])
        }
        if (target >= v[max]) return DipForVolumeResult.Ok(max.toDouble(), v[max])

        // largest lo in [0, max-1] with v[lo] <= target (v is strictly increasing)
        var lo = 0
        var hi = max - 1
        while (lo < hi) {
            val mid = (lo + hi + 1) / 2
            if (v[mid] <= target) lo = mid else hi = mid - 1
        }
        val dip = lo + (target - v[lo]) / (v[lo + 1] - v[lo])
        return DipForVolumeResult.Ok(dip, target)
    }

    /** One candidate in a "Find my chart" search. [error] is the mean absolute difference in litres. */
    data class ChartMatch(val tank: Tank, val error: Double, val volumes: List<Double>)

    /**
     * Ranks the charts of capacity [kl] by how closely their volumes at [dips] match the
     * dealer's own chart readings [litres]. Charts that do not reach a dip are skipped.
     */
    fun findMatches(tanks: List<Tank>, kl: Int, dips: List<Int>, litres: List<Double>): List<ChartMatch> {
        require(dips.size == litres.size && dips.isNotEmpty())
        return tanks.filter { it.kl == kl && dips.all { d -> d in 0..it.maxDipCm } }
            .map { t ->
                val vols = dips.map { t.volumes[it] }
                ChartMatch(t, vols.indices.sumOf { kotlin.math.abs(vols[it] - litres[it]) } / dips.size, vols)
            }
            .sortedBy { it.error }
    }

    fun load(context: Context): List<Tank> {
        val json = context.assets.open("charts.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(json)
        require(arr.length() > 0) { "No tank calibration charts found." }
        val loaded = List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val v = o.getJSONArray("volumes")
            val values = DoubleArray(v.length()) { v.getDouble(it) }
            val tank = Tank(
                id = o.getString("id"),
                name = o.getString("name"),
                kl = o.getInt("kl"),
                diameterCm = o.getDouble("diameterCm"),
                lengthCm = o.getDouble("lengthCm"),
                p1Cm = o.getInt("p1Cm"),
                p2Cm = o.getInt("p2Cm"),
                deadwoodLitres = if (o.isNull("deadwoodLitres")) null else o.getInt("deadwoodLitres"),
                volumes = values,
                tag = if (o.has("tag") && !o.isNull("tag")) o.getString("tag").trim().ifEmpty { null } else null,
                source = chartSource(o),
            )
            require(tank.kl > 0 && tank.diameterCm > 0 && tank.lengthCm > 0) { "Invalid tank dimensions for ${tank.kl} KL." }
            require(values.size >= 2 && o.optInt("maxDipCm", values.size - 1) == values.size - 1) { "Invalid dip range for ${tank.kl} KL." }
            require(kotlin.math.abs(values.first()) < 1e-9) { "Chart for ${tank.kl} KL must start at zero litres." }
            require(values.all { it.isFinite() && it >= 0.0 }) { "Invalid chart volume in ${tank.kl} KL." }
            require((1 until values.size).all { index -> values[index] > values[index - 1] }) { "Chart for ${tank.kl} KL must be strictly increasing." }
            tank.deadwoodLitres?.let { dw -> require(dw >= 0 && dw < values.last()) { "Invalid deadwood for ${tank.kl} KL." } }
            tank
        }
        require(loaded.map { it.id }.distinct().size == loaded.size) { "Duplicate chart identifiers." }
        return loaded
    }
}
