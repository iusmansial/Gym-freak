package com.example.core.common

import com.example.core.model.UnitSystem
import java.util.Locale

/** Locale-safe unit formatting and Metric/Imperial conversions (always uses Locale.US). */
object UnitConverter {
    const val KG_TO_LB = 2.20462
    const val CM_TO_IN = 0.393701
    const val ML_TO_OZ = 0.033814

    fun formatWeight(kg: Double, unitSystem: UnitSystem): String {
        return if (unitSystem == UnitSystem.METRIC) {
            val formatted = if (kg % 1.0 == 0.0) {
                kg.toInt().toString()
            } else {
                String.format(Locale.US, "%.1f", kg)
            }
            "$formatted kg"
        } else {
            val lb = kg * KG_TO_LB
            val formatted = String.format(Locale.US, "%.1f", lb)
            "$formatted lb"
        }
    }

    fun formatWeightCompact(kg: Double, unitSystem: UnitSystem): String {
        val value = displayWeightValue(kg, unitSystem)
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", value)
        }
    }

    fun displayWeightValue(kg: Double, unitSystem: UnitSystem): Double {
        return if (unitSystem == UnitSystem.METRIC) kg else (kg * KG_TO_LB)
    }

    fun toKg(displayValue: Double, unitSystem: UnitSystem): Double {
        return if (unitSystem == UnitSystem.METRIC) displayValue else (displayValue / KG_TO_LB)
    }

    fun formatLength(cm: Double, unitSystem: UnitSystem): String {
        return if (unitSystem == UnitSystem.METRIC) {
            "${String.format(Locale.US, "%.1f", cm)} cm"
        } else {
            "${String.format(Locale.US, "%.1f", cm * CM_TO_IN)} in"
        }
    }

    fun toCm(displayValue: Double, unitSystem: UnitSystem): Double {
        return if (unitSystem == UnitSystem.METRIC) displayValue else (displayValue / CM_TO_IN)
    }

    fun formatWater(ml: Int, unitSystem: UnitSystem): String {
        return if (unitSystem == UnitSystem.METRIC) {
            if (ml >= 1000) "${String.format(Locale.US, "%.2f", ml / 1000.0)} L" else "$ml ml"
        } else {
            "${String.format(Locale.US, "%.1f", ml * ML_TO_OZ)} oz"
        }
    }

    fun parseDecimalOrNull(raw: String): Double? =
        raw.trim().replace(',', '.').toDoubleOrNull()
}
