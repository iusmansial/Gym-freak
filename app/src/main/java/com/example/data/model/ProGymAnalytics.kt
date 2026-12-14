package com.example.data.model

import com.example.data.local.SessionExerciseEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetEntity
import java.util.Locale
import kotlin.math.roundToInt

enum class RecoveryBand(val label: String) {
    FRESH("Fresh"),
    RECOVERING("Recovering"),
    FATIGUED("Fatigued")
}

data class ProgressiveOverloadHint(
    val suggestedWeightKg: Double?,
    val suggestedReps: Int,
    val chipLabel: String,
    val reasonLabel: String
)

data class WarmupSetSpec(
    val weightKg: Double,
    val reps: Int
)

data class MuscleRecoveryStatus(
    val muscleGroup: MuscleGroup,
    val weeklyWorkingSets: Int,
    val recoveryPercent: Int,
    val band: RecoveryBand,
    val lastTrainedIso: String?,
    val hoursSinceTrained: Int?,
    val averageRpe: Double?
)

object ProGymAnalytics {

    val RPE_OPTIONS: List<Double> = listOf(6.0, 6.5, 7.0, 7.5, 8.0, 8.5, 9.0, 9.5, 10.0)
    private val GROUP_LETTERS = listOf("A", "B", "C", "D", "E", "F", "G", "H")

    fun formatRpe(rpe: Double): String {
        val clamped = rpe.coerceIn(6.0, 10.0)
        return if (clamped % 1.0 == 0.0) clamped.toInt().toString()
        else String.format(Locale.US, "%.1f", clamped)
    }

    fun rirFromRpe(rpe: Double): Double = (10.0 - rpe.coerceIn(6.0, 10.0)).coerceAtLeast(0.0)

    fun formatRirShort(rpe: Double): String {
        val rir = rirFromRpe(rpe)
        return if (rir % 1.0 == 0.0) "${rir.toInt()} RIR"
        else String.format(Locale.US, "%.1f RIR", rir)
    }

    fun rpeEffortCue(rpe: Double): String = when {
        rpe <= 6.2 -> "4+ reps left • Crisp & light"
        rpe <= 6.7 -> "3–4 reps left • Controlled speed"
        rpe <= 7.2 -> "3 reps left • Moderate work"
        rpe <= 7.7 -> "2–3 reps left • Strong bar speed"
        rpe <= 8.2 -> "2 reps left • Optimal hypertrophy"
        rpe <= 8.7 -> "1–2 reps left • Challenging"
        rpe <= 9.2 -> "1 rep left • Heavy effort"
        rpe <= 9.7 -> "0–1 rep left • Near max"
        else -> "0 reps left • All-out max effort"
    }

    fun computeOverloadHint(
        recentWorkingSets: List<WorkoutSetEntity>,
        isBodyweight: Boolean,
        unitSystem: UnitSystem
    ): ProgressiveOverloadHint? {
        val completed = recentWorkingSets.filter {
            it.isCompleted && it.setTypeEnum() != SetType.WARMUP && it.actualReps > 0
        }
        if (completed.isEmpty()) return null

        val topSet = completed.maxByOrNull { (it.weightKg ?: 0.0) * 1000.0 + it.actualReps } ?: return null
        val rpeValues = completed.mapNotNull { it.rpe }
        val avgRpe = if (rpeValues.isNotEmpty()) rpeValues.average() else null
        val topKg = topSet.weightKg ?: 0.0

        if (isBodyweight || topKg <= 0.0) {
            return if (avgRpe != null && avgRpe >= 9.5) {
                ProgressiveOverloadHint(
                    suggestedWeightKg = null,
                    suggestedReps = topSet.actualReps,
                    chipLabel = "Hold ${topSet.actualReps} reps",
                    reasonLabel = "Last RPE ${formatRpe(avgRpe)} — consolidate form"
                )
            } else {
                val nextReps = (topSet.actualReps + 1).coerceAtMost(200)
                ProgressiveOverloadHint(
                    suggestedWeightKg = null,
                    suggestedReps = nextReps,
                    chipLabel = "Target: $nextReps reps",
                    reasonLabel = if (avgRpe != null) {
                        "Last RPE ${formatRpe(avgRpe)} — push +1 rep"
                    } else {
                        "Progress +1 rep over last session"
                    }
                )
            }
        }

        val displayWeight = UnitConverter.displayWeightValue(topKg, unitSystem)
        val stepDisplay = when (unitSystem) {
            UnitSystem.METRIC -> if (displayWeight < 20.0) 1.25 else 2.5
            UnitSystem.IMPERIAL -> if (displayWeight < 45.0) 2.5 else 5.0
        }
        val bumpedKg = UnitConverter.toKg(displayWeight + stepDisplay, unitSystem)
        val hitTargetReps = topSet.actualReps >= topSet.targetReps.coerceAtLeast(1)

        return when {
            avgRpe != null && avgRpe >= 9.5 -> {
                ProgressiveOverloadHint(
                    suggestedWeightKg = topKg,
                    suggestedReps = topSet.actualReps,
                    chipLabel = "Hold ${UnitConverter.formatWeight(topKg, unitSystem)} × ${topSet.actualReps}",
                    reasonLabel = "Last RPE ${formatRpe(avgRpe)} — match load cleanly"
                )
            }
            (avgRpe == null && hitTargetReps) || (avgRpe != null && avgRpe <= 8.0 && hitTargetReps) -> {
                val nextReps = topSet.targetReps.coerceAtLeast(1)
                ProgressiveOverloadHint(
                    suggestedWeightKg = bumpedKg,
                    suggestedReps = nextReps,
                    chipLabel = "Target: ${UnitConverter.formatWeight(bumpedKg, unitSystem)} × $nextReps",
                    reasonLabel = if (avgRpe != null) {
                        "Last RPE ${formatRpe(avgRpe)} — ready for +${formatStep(stepDisplay)} ${unitSystem.weightUnit}"
                    } else {
                        "Hit target reps — add +${formatStep(stepDisplay)} ${unitSystem.weightUnit}"
                    }
                )
            }
            else -> {
                val nextReps = (topSet.actualReps + 1).coerceAtMost(200)
                ProgressiveOverloadHint(
                    suggestedWeightKg = topKg,
                    suggestedReps = nextReps,
                    chipLabel = "Target: ${UnitConverter.formatWeight(topKg, unitSystem)} × $nextReps",
                    reasonLabel = if (avgRpe != null) {
                        "Last RPE ${formatRpe(avgRpe)} — add +1 rep before adding load"
                    } else {
                        "Build +1 rep before increasing weight"
                    }
                )
            }
        }
    }

    fun generateWarmupRamp(workingWeightKg: Double, unitSystem: UnitSystem): List<WarmupSetSpec> {
        if (!workingWeightKg.isFinite() || workingWeightKg <= 0.0) return emptyList()
        val workingDisplay = UnitConverter.displayWeightValue(workingWeightKg, unitSystem)
        val step = if (unitSystem == UnitSystem.METRIC) 2.5 else 5.0
        val minDisplay = if (unitSystem == UnitSystem.METRIC) 5.0 else 10.0

        fun roundDisplay(raw: Double): Double {
            val rounded = (raw / step).roundToInt() * step
            return rounded.coerceAtLeast(minDisplay)
        }

        val rawSpecs: List<Pair<Double, Int>> = when {
            workingWeightKg <= 22.5 -> listOf(workingDisplay * 0.60 to 10)
            workingWeightKg <= 60.0 -> listOf(
                workingDisplay * 0.55 to 8,
                workingDisplay * 0.80 to 4
            )
            else -> listOf(
                workingDisplay * 0.50 to 8,
                workingDisplay * 0.70 to 5,
                workingDisplay * 0.85 to 3
            )
        }

        val result = mutableListOf<WarmupSetSpec>()
        val seenKg = mutableSetOf<Int>()
        rawSpecs.forEach { (rawDisp, reps) ->
            val disp = roundDisplay(rawDisp)
            if (disp < workingDisplay - (step * 0.25)) {
                val kg = UnitConverter.toKg(disp, unitSystem)
                val bucket = (kg * 100).roundToInt()
                if (seenKg.add(bucket)) {
                    result += WarmupSetSpec(weightKg = kg, reps = reps)
                }
            }
        }
        return result
    }

    /**
     * Normalizes contiguous superset group tags:
     * - Any isolated item whose group has size 1 is cleared to null.
     * - Contiguous groups of size >= 2 receive clean sequential letters ("A", "B", "C", ...).
     */
    fun normalizeSupersetGroups(groupIds: List<String?>): List<String?> {
        if (groupIds.isEmpty()) return emptyList()
        val out = MutableList<String?>(groupIds.size) { null }
        var letterIdx = 0
        var i = 0
        while (i < groupIds.size) {
            val g = groupIds[i]
            if (g.isNullOrBlank()) {
                i++
                continue
            }
            var j = i + 1
            while (j < groupIds.size && groupIds[j] == g) {
                j++
            }
            if (j - i >= 2) {
                val label = GROUP_LETTERS.getOrElse(letterIdx) { "S${letterIdx + 1}" }
                letterIdx++
                for (k in i until j) {
                    out[k] = label
                }
            }
            i = j
        }
        return out
    }

    /**
     * When completing a set in a superset, finds the next exercise in the same superset round
     * that still needs work. Returns null if the round is complete (so normal rest should trigger).
     */
    fun nextSupersetExerciseInRound(
        orderedSessionExercises: List<SessionExerciseEntity>,
        completedSessionExerciseId: Long,
        setsBySe: Map<Long, List<WorkoutSetEntity>>
    ): SessionExerciseEntity? {
        val active = orderedSessionExercises.filter { !it.isSkipped }.sortedBy { it.orderIndex }
        val currentIdx = active.indexOfFirst { it.id == completedSessionExerciseId }
        if (currentIdx < 0) return null
        val group = active[currentIdx].supersetGroupId ?: return null

        // Determine contiguous bounds of this superset
        var start = currentIdx
        while (start > 0 && active[start - 1].supersetGroupId == group) start--
        var end = currentIdx
        while (end < active.lastIndex && active[end + 1].supersetGroupId == group) end++
        if (end - start < 1) return null

        // Count completed non-warmup sets for the current exercise (post-toggle: assume +1 on current set)
        val currentSets = setsBySe[completedSessionExerciseId].orEmpty()
        val currentCompletedCount = currentSets.count { it.isCompleted && it.setTypeEnum() != SetType.WARMUP } + 1

        // Look ahead in this superset block; finishing the last partner ends the round and triggers rest
        for (idx in (currentIdx + 1)..end) {
            val candidate = active[idx]
            val candidateSets = setsBySe[candidate.id].orEmpty()
            val candidateWorkingCompleted = candidateSets.count { it.isCompleted && it.setTypeEnum() != SetType.WARMUP }
            if (candidateWorkingCompleted < currentCompletedCount &&
                candidateSets.any { !it.isCompleted && it.setTypeEnum() != SetType.WARMUP }
            ) {
                return candidate
            }
        }
        return null
    }

    fun computeMuscleRecoveryMap(
        completedSessions: List<WorkoutSessionEntity>,
        sessionExercises: List<SessionExerciseEntity>,
        allSets: List<WorkoutSetEntity>,
        nowMillis: Long,
        weekStartIso: String
    ): Map<MuscleGroup, MuscleRecoveryStatus> {
        val sessionById = completedSessions.associateBy { it.id }
        val workingSetsBySe = allSets
            .filter { it.isCompleted && it.setTypeEnum() != SetType.WARMUP }
            .groupBy { it.sessionExerciseId }

        val weeklyCounts = HashMap<MuscleGroup, Int>()
        val lastSessionPerMuscle = HashMap<MuscleGroup, MutableList<Pair<WorkoutSessionEntity, List<WorkoutSetEntity>>>>()

        sessionExercises.forEach { se ->
            if (se.isSkipped) return@forEach
            val session = sessionById[se.sessionId] ?: return@forEach
            val sets = workingSetsBySe[se.id].orEmpty()
            if (sets.isEmpty()) return@forEach
            val mg = se.muscleEnum()
            if (session.dateIso >= weekStartIso) {
                weeklyCounts[mg] = (weeklyCounts[mg] ?: 0) + sets.size
            }
            lastSessionPerMuscle.getOrPut(mg) { mutableListOf() }.add(session to sets)
        }

        return MuscleGroup.entries.associateWith { mg ->
            val weeklySets = weeklyCounts[mg] ?: 0
            val entries = lastSessionPerMuscle[mg].orEmpty()
            if (entries.isEmpty()) {
                MuscleRecoveryStatus(
                    muscleGroup = mg,
                    weeklyWorkingSets = weeklySets,
                    recoveryPercent = 100,
                    band = RecoveryBand.FRESH,
                    lastTrainedIso = null,
                    hoursSinceTrained = null,
                    averageRpe = null
                )
            } else {
                val latestTime = entries.maxOf { (s, _) -> s.endTimeMillis ?: s.startTimeMillis }
                val latestSession = entries.maxBy { (s, _) -> s.endTimeMillis ?: s.startTimeMillis }.first
                val latestSessionSets = entries
                    .filter { (s, _) -> s.id == latestSession.id }
                    .flatMap { (_, sets) -> sets }

                val rpes = latestSessionSets.mapNotNull { it.rpe }
                val avgRpe = if (rpes.isNotEmpty()) rpes.average() else null
                val hoursSince = ((nowMillis - latestTime).coerceAtLeast(0L) / 3_600_000L).toInt()

                val baseHours = when (mg) {
                    MuscleGroup.QUADRICEPS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES,
                    MuscleGroup.BACK, MuscleGroup.CHEST, MuscleGroup.FULL_BODY -> 60.0
                    MuscleGroup.CARDIO -> 24.0
                    else -> 42.0
                }
                val volumeExtra = ((latestSessionSets.size - 4).coerceAtLeast(0) * 3.0).coerceAtMost(24.0)
                val rpeModifier = when {
                    avgRpe == null -> 0.0
                    avgRpe >= 9.0 -> 8.0
                    avgRpe <= 7.0 -> -6.0
                    else -> 0.0
                }
                val fullRecoveryHours = (baseHours + volumeExtra + rpeModifier).coerceAtLeast(18.0)
                val pct = ((hoursSince / fullRecoveryHours) * 100.0).roundToInt().coerceIn(5, 100)
                val band = when {
                    pct >= 85 -> RecoveryBand.FRESH
                    pct >= 50 -> RecoveryBand.RECOVERING
                    else -> RecoveryBand.FATIGUED
                }

                MuscleRecoveryStatus(
                    muscleGroup = mg,
                    weeklyWorkingSets = weeklySets,
                    recoveryPercent = pct,
                    band = band,
                    lastTrainedIso = latestSession.dateIso,
                    hoursSinceTrained = hoursSince,
                    averageRpe = avgRpe
                )
            }
        }
    }

    private fun formatStep(v: Double): String =
        if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')
}
