package com.wizlabs.wizdipcharts.engine

/** Station colour code shared with Wiz Fuel Density: MS = light orange, HSD = blue. Pure Kotlin. */
enum class ProductKind {
    PETROL, DIESEL, CUSTOM;

    companion object {
        private val petrol = setOf("petrol", "ms", "premium", "power", "xp", "xp95", "xp100", "gasoline", "gas", "speed")
        private val diesel = setOf("diesel", "hsd", "xg", "hsdo")

        fun of(name: String): ProductKind {
            val words = name.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
            return when {
                words.any { it in diesel } -> DIESEL
                words.any { it in petrol } -> PETROL
                else -> CUSTOM
            }
        }
    }
}
