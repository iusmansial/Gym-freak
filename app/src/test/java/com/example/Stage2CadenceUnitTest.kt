package com.example

import com.example.core.common.DateUtils
import com.example.core.common.MacroEngine
import com.example.core.database.entity.WeeklyScheduleEntity
import com.example.core.model.ActivityLevel
import com.example.core.model.FitnessGoal
import com.example.domain.WeeklyCadenceUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Stage2CadenceUnitTest {

    @Test
    fun `compassionate streak preserves momentum across scheduled rest days`() {
        // 2026-11-30 is Monday (dow=1). Scheduled Mon(1), Wed(3), Fri(5).
        // Trained prior week Mon(23), Wed(25), Fri(27), rested Sat/Sun, Monday(30) not logged yet.
        val scheduled = setOf(1, 3, 5)
        val completed = setOf("2026-11-23", "2026-11-25", "2026-11-27")

        val streak = WeeklyCadenceUseCase.calculateCompassionateStreak(
            completedDatesIso = completed,
            scheduledWorkoutDays = scheduled,
            todayIso = "2026-11-30"
        )
        assertEquals(3, streak)

        // When Monday(30) is also completed, streak reaches 4 across the weekend rest bridge.
        val updated = WeeklyCadenceUseCase.calculateCompassionateStreak(
            completedDatesIso = completed + "2026-11-30",
            scheduledWorkoutDays = scheduled,
            todayIso = "2026-11-30"
        )
        assertEquals(4, updated)
    }

    @Test
    fun `streak breaks when a scheduled workout day was missed`() {
        // Missed prior Fri(27) even though Wed(25) and Mon(30) completed -> streak resets cleanly to 1.
        val scheduled = setOf(1, 3, 5)
        val completedWithMiss = setOf("2026-11-23", "2026-11-25", "2026-11-30")

        val streak = WeeklyCadenceUseCase.calculateCompassionateStreak(
            completedDatesIso = completedWithMiss,
            scheduledWorkoutDays = scheduled,
            todayIso = "2026-11-30"
        )
        assertEquals(1, streak)
    }

    @Test
    fun `evaluate computes weekly adherence and mon-to-sun cadence slots accurately`() {
        val schedules = (1..7).map { dow ->
            WeeklyScheduleEntity(
                id = "1_$dow",
                planId = 1L,
                dayOfWeek = dow,
                routineId = if (dow in listOf(1, 3, 5)) 10L else null
            )
        }
        val summary = WeeklyCadenceUseCase.evaluate(
            completedDatesIso = setOf("2026-11-30", "2026-12-02"),
            planSchedules = schedules,
            todayIso = "2026-12-03" // Thursday -> Mon & Wed completed, Tue/Thu planned rest
        )
        assertEquals(7, summary.weekDays.size)
        assertEquals(2, summary.weeklyCompletedCount)
        assertEquals(3, summary.weeklyTargetCount)
        assertEquals(67, summary.adherencePercent)
        assertEquals(2, summary.streakDays)
        assertTrue(summary.weekDays.first { it.dow == 4 }.isRestDay)
        assertTrue(summary.statusLine.contains("Scheduled recovery"))
    }

    @Test
    fun `macro engine enforces safe calorie protein and fat bounds cleanly`() {
        val cutFloor = MacroEngine.calculateRecommendedTargets(
            age = 60,
            isMale = false,
            heightCm = 148.0,
            weightKg = 40.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = FitnessGoal.LOSE_FAT
        )
        assertTrue(cutFloor.calories >= 1300)
        assertTrue(cutFloor.proteinG >= 70)
        assertTrue(cutFloor.fatG >= 40)
        assertTrue(cutFloor.carbsG >= 30)

        val highEnd = MacroEngine.calculateRecommendedTargets(
            age = 24,
            isMale = true,
            heightCm = 200.0,
            weightKg = 160.0,
            activityLevel = ActivityLevel.ATHLETE,
            goal = FitnessGoal.BUILD_MUSCLE
        )
        assertTrue(highEnd.calories <= 5000)
        assertTrue(highEnd.proteinG <= 300)
        assertTrue(highEnd.fatG <= 150)

        val slots = DateUtils.weekDaysMonToSun("2026-11-30")
        assertEquals(1, slots.first().dow)
        assertEquals(7, slots.last().dow)
    }
}
