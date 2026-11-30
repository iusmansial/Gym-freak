package com.example.core.common

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class WeekDaySlot(
    val dow: Int,
    val iso: String,
    val dayOfMonth: String,
    val shortLabel: String
)

/** Thread-safe Locale.US ISO-8601 calendar and weekday formatting helpers. */
object DateUtils {
    private val isoFormat = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    }
    private val headerDateFormat = ThreadLocal.withInitial {
        SimpleDateFormat("EEE, MMM d", Locale.US)
    }
    private val dayOfMonthFormat = ThreadLocal.withInitial {
        SimpleDateFormat("d", Locale.US)
    }

    private fun formatter(): SimpleDateFormat = requireNotNull(isoFormat.get())

    fun formatIso(date: Date): String = formatter().format(date)

    fun parseIso(dateIso: String): Date? = runCatching { formatter().parse(dateIso) }.getOrNull()

    fun todayIso(): String = formatIso(Date())

    fun formatHeaderDate(dateIso: String = todayIso()): String {
        val parsed = parseIso(dateIso) ?: Date()
        return requireNotNull(headerDateFormat.get()).format(parsed).uppercase(Locale.US)
    }

    fun greetingForHour(hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String = when {
        hourOfDay < 12 -> "Good morning"
        hourOfDay < 17 -> "Good afternoon"
        else -> "Good evening"
    }

    fun dateIsoOffset(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return formatIso(cal.time)
    }

    fun dayOfWeekMon1(cal: Calendar): Int = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        Calendar.SATURDAY -> 6
        Calendar.SUNDAY -> 7
        else -> 1
    }

    fun todayDayOfWeekMon1(): Int = dayOfWeekMon1(Calendar.getInstance())

    fun weekDaysMonToSun(referenceIso: String = todayIso()): List<WeekDaySlot> {
        val baseDate = parseIso(referenceIso) ?: Date()
        val cal = Calendar.getInstance().apply { time = baseDate }
        val offsetFromMonday = dayOfWeekMon1(cal) - 1
        cal.add(Calendar.DAY_OF_YEAR, -offsetFromMonday)
        val domFmt = requireNotNull(dayOfMonthFormat.get())
        return (1..7).map { dow ->
            val slot = WeekDaySlot(
                dow = dow,
                iso = formatIso(cal.time),
                dayOfMonth = domFmt.format(cal.time),
                shortLabel = dayNameShort(dow)
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            slot
        }
    }

    fun dayNameShort(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        6 -> "Sat"
        7 -> "Sun"
        else -> "Day"
    }

    fun dayNameFull(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Monday"
        2 -> "Tuesday"
        3 -> "Wednesday"
        4 -> "Thursday"
        5 -> "Friday"
        6 -> "Saturday"
        7 -> "Sunday"
        else -> "Day"
    }

    fun formatDurationMmSs(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600L
        val mins = (safe % 3600L) / 60L
        val secs = safe % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }
}
