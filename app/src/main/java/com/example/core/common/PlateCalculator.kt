package com.example.core.common

/** Pure barbell plate loading calculator shared by Live Workout and tests. */
object PlateCalculator {
    val MetricPlatesKg = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
    val ImperialPlatesLb = listOf(45.0, 35.0, 25.0, 10.0, 5.0, 2.5)

    /**
     * Computes greedy per-side plate breakdown for a target barbell load.
     * Returns descending `(plateWeight, countPerSide)` pairs.
     */
    fun calculatePlatesPerSide(
        targetWeight: Double,
        barWeight: Double,
        availablePlates: List<Double>
    ): List<Pair<Double, Int>> {
        if (targetWeight <= barWeight) return emptyList()
        var remaining = (targetWeight - barWeight) / 2.0
        val sortedPlates = availablePlates.filter { it > 0.0 }.distinct().sortedDescending()
        val result = mutableListOf<Pair<Double, Int>>()
        for (plate in sortedPlates) {
            if (remaining + 1e-4 >= plate) {
                val count = ((remaining + 1e-4) / plate).toInt()
                if (count > 0) {
                    result.add(plate to count)
                    remaining -= plate * count
                }
            }
        }
        return result
    }
}
