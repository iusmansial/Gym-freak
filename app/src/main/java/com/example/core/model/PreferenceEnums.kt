package com.example.core.model

/**
 * Dual-Polarity v3 theme setting.
 * Retires legacy rainbow presets (`OBSIDIAN_VOLT`, `CARBON_EMBER`, `ARCTIC_MINT`, `MIDNIGHT_COBALT`)
 * by cleanly normalizing any legacy dark string to [DARK].
 */
enum class ThemePolarity(val label: String, val subtitle: String) {
    DARK("Obsidian Dark", "OLED canvas & Signal Orange hardware accent"),
    LIGHT("Warm Paper Light", "Crisp warm paper & high-contrast ink"),
    SYSTEM("System", "Match Android device dark/light mode");

    companion object {
        fun fromStored(raw: String?): ThemePolarity {
            if (raw.isNullOrBlank()) return DARK
            return when (raw.trim().uppercase(java.util.Locale.ROOT)) {
                "LIGHT" -> LIGHT
                "SYSTEM" -> SYSTEM
                else -> DARK
            }
        }
    }
}

/** Display and input measurement system; database always stores canonical metric values. */
enum class UnitSystem(
    val label: String,
    val weightUnit: String,
    val lengthUnit: String,
    val volumeUnit: String
) {
    METRIC("Metric (kg, cm, ml)", "kg", "cm", "ml"),
    IMPERIAL("Imperial (lb, in, oz)", "lb", "in", "oz");

    companion object {
        fun fromStored(raw: String?): UnitSystem =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: METRIC
    }
}
