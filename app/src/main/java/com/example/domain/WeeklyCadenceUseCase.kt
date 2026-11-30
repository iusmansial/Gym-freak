package com.example.domain

import androidx.compose.runtime.Immutable
import com.example.core.common.DateUtils
import com.example.core.database.entity.WeeklyScheduleEntity
import java.util.Calendar
import kotlin.math.roundToInt

@Immutable
data class WeekCadenceDay(
    val dow: Int,
    val iso: String,
    val dayOfMonth: String,
    val shortLabel: String,
    val isToday: Boolean,
    val isCompleted: Boolean,
    val isRestDay: Boolean
)

@Immutable
data class WeeklyCadenceSummary(
    val streakDays: Int = 0,
    val weeklyCompletedCount: Int = 0,
    val weeklyTargetCount: Int = 0,
    val adherencePercent: Int = 0,
    val weekDays: List<WeekCadenceDay> = emptyList(),
    val statusLine: String = "Ready to start"
)

/**
 * Compassionate cadence and streak engine.
 * Respects scheduled rest days (`WeeklyScheduleEntity.routineId == null`) so planned recovery
 * bridges active training streaks rather than resetting momentum punitively.
 */
object WeeklyCadenceUseCase {

    fun evaluate(
        completedDatesIso: Set<String>,
        planSchedules: List<WeeklyScheduleEntity>,
        todayIso: String = DateUtils.todayIso()
    ): WeeklyCadenceSummary {
        val scheduledWorkoutDays = planSchedules
            .filter { it.routineId != null }
            .mapTo(HashSet()) { it.dayOfWeek }

        val slots = DateUtils.weekDaysMonToSun(todayIso)
        val weekDays = slots.map { slot ->
            WeekCadenceDay(
                dow = slot.dow,
                iso = slot.iso,
                dayOfMonth = slot.dayOfMonth,
                shortLabel = slot.shortLabel,
                isToday = slot.iso == todayIso,
                isCompleted = slot.iso in completedDatesIso,
                isRestDay = scheduledWorkoutDays.isNotEmpty() && slot.dow !in scheduledWorkoutDays
            )
        }

        val completedThisWeek = weekDays.count { it.isCompleted }
        val targetThisWeek = if (scheduledWorkoutDays.isNotEmpty()) {
            scheduledWorkoutDays.size
        } else {
            completedThisWeek.coerceAtLeast(3)
        }
        val adherence = if (targetThisWeek > 0) {
            ((completedThisWeek.toDouble() / targetThisWeek.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        } else {
            0
        }
        val streak = calculateCompassionateStreak(
            completedDatesIso = completedDatesIso,
            scheduledWorkoutDays = scheduledWorkoutDays,
            todayIso = todayIso
        )
        val statusLine = when {
            completedDatesIso.contains(todayIso) -> "Session banked today"
            scheduledWorkoutDays.isNotEmpty() &&
                DateUtils.dayOfWeekMon1(Calendar.getInstance().apply {
                    time = DateUtils.parseIso(todayIso) ?: time
                }) !in scheduledWorkoutDays -> "Scheduled recovery • Streak protected"
            streak > 0 -> "$streak-day streak active"
            completedThisWeek > 0 -> "$completedThisWeek/$targetThisWeek complete this week"
            else -> "Ready for session 1"
        }

        return WeeklyCadenceSummary(
            streakDays = streak,
            weeklyCompletedCount = completedThisWeek,
            weeklyTargetCount = targetThisWeek,
            adherencePercent = adherence,
            weekDays = weekDays,
            statusLine = statusLine
        )
    }

    /**
     * Walks backward up to 365 days from [todayIso]:
     * - Completed days increment the streak.
     * - Uncompleted [todayIso] does not prematurely break an active streak.
     * - Planned rest days (outside [scheduledWorkoutDays], when a schedule exists) bridge the streak cleanly.
     */
    fun calculateCompassionateStreak(
        completedDatesIso: Set<String>,
        scheduledWorkoutDays: Set<Int>,
        todayIso: String = DateUtils.todayIso()
    ): Int {
        if (completedDatesIso.isEmpty()) return 0
        val todayDate = DateUtils.parseIso(todayIso) ?: return 0
        val cal = Calendar.getInstance().apply { time = todayDate }
        var streak = 0

        for (offset in 0 until 365) {
            val iso = DateUtils.formatIso(cal.time)
            val dow = DateUtils.dayOfWeekMon1(cal)
            when {
                iso in completedDatesIso -> streak++
                offset == 0 -> Unit // Today not over yet; keep yesterday's momentum intact
                scheduledWorkoutDays.isNotEmpty() && dow !in scheduledWorkoutDays -> Unit // Planned rest preserves streak
                else -> break
            }
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }
}
