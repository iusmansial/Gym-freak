package com.example.core.backup

import com.example.core.database.KinetiqDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/** RFC-4180 Locale.US CSV exporter for workout history and nutrition logs. */
class CsvExporter(
    private val db: KinetiqDatabase
) {

    suspend fun exportWorkoutsCsv(): String = withContext(Dispatchers.IO) {
        val sessions = db.workoutSessionDao().getAllSessionsOnce().associateBy { it.id }
        val exercisesById = db.exerciseDao().getAllOnce().associateBy { it.id }
        val sessionExercises = db.workoutSessionDao().getAllSessionExercisesOnce().groupBy { it.sessionId }
        val setsBySe = db.workoutSessionDao().getAllSetsOnce().groupBy { it.sessionExerciseId }

        val sb = StringBuilder()
        sb.appendLine(
            "date_iso,routine_name,exercise_name,muscle_group,tracking_mode,superset_group," +
                "set_number,set_type,weight_kg,reps,duration_sec,rpe,volume_kg,session_notes"
        )
        sessions.values.sortedByDescending { it.startTimeMillis }.forEach { s ->
            sessionExercises[s.id].orEmpty().sortedBy { it.orderIndex }.forEach { se ->
                val mode = exercisesById[se.exerciseId]?.trackingMode ?: "WEIGHT_REPS"
                setsBySe[se.id].orEmpty().sortedBy { it.setNumber }.forEach { ws ->
                    val wt = ws.weightKg?.let { String.format(Locale.US, "%.2f", it) } ?: ""
                    val vol = String.format(Locale.US, "%.2f", (ws.weightKg ?: 0.0) * ws.actualReps)
                    val rpe = ws.rpe?.let { String.format(Locale.US, "%.1f", it) } ?: ""
                    sb.appendLine(
                        listOf(
                            csvCell(s.dateIso),
                            csvCell(s.routineName),
                            csvCell(se.exerciseName),
                            csvCell(se.muscleGroup),
                            csvCell(mode),
                            csvCell(se.supersetGroupId ?: ""),
                            ws.setNumber.toString(),
                            csvCell(ws.setType),
                            wt,
                            ws.actualReps.toString(),
                            ws.durationSeconds?.toString() ?: "",
                            rpe,
                            vol,
                            csvCell(s.notes)
                        ).joinToString(",")
                    )
                }
            }
        }
        sb.toString()
    }

    suspend fun exportNutritionCsv(): String = withContext(Dispatchers.IO) {
        val logs = db.nutritionDao().getAllMealLogsOnce()
        val sb = StringBuilder()
        sb.appendLine("date_iso,meal_type,food_name,serving_label,quantity,calories_kcal,protein_g,carbs_g,fat_g")
        logs.forEach { m ->
            sb.appendLine(
                listOf(
                    csvCell(m.dateIso),
                    csvCell(m.mealType),
                    csvCell(m.foodName),
                    csvCell(m.servingLabel),
                    String.format(Locale.US, "%.2f", m.quantity),
                    m.calories.toString(),
                    String.format(Locale.US, "%.1f", m.proteinG),
                    String.format(Locale.US, "%.1f", m.carbsG),
                    String.format(Locale.US, "%.1f", m.fatG)
                ).joinToString(",")
            )
        }
        sb.toString()
    }

    private fun csvCell(raw: String): String {
        val needsQuotes = raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')
        if (!needsQuotes) return raw
        return "\"${raw.replace("\"", "\"\"")}\""
    }
}
