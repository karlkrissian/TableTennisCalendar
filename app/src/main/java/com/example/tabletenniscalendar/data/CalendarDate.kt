package com.example.tabletenniscalendar.data

import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

/**
 * Lightweight immutable calendar date (1-indexed month: 1 = January .. 12 = December).
 * Uses [Calendar] internally so it stays compatible with minSdk 24 without core library desugaring.
 */
data class CalendarDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<CalendarDate> {

    init {
        require(month in 1..12) { "Month must be in 1..12, got $month" }
        require(day in 1..31) { "Day must be in 1..31, got $day" }
    }

    val yearMonth: CalendarYearMonth
        get() = CalendarYearMonth(year, month)

    override fun compareTo(other: CalendarDate): Int {
        return compareValuesBy(this, other, CalendarDate::year, CalendarDate::month, CalendarDate::day)
    }

    fun plusDays(days: Int): CalendarDate {
        val cal = toJavaCalendar()
        cal.add(Calendar.DAY_OF_MONTH, days)
        return cal.toCalendarDate()
    }

    fun formatShort(locale: Locale = AppLanguage.DEFAULT.locale): String {
        val monthShort = DateFormatSymbols(locale).shortMonths[month - 1]
        return if (locale.language == "fr") {
            "$day $monthShort"
        } else {
            val capitalized = monthShort.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(locale) else it.toString()
            }
            "$capitalized $day"
        }
    }

    fun formatFull(locale: Locale = AppLanguage.DEFAULT.locale): String {
        val symbols = DateFormatSymbols(locale)
        val cal = toJavaCalendar()
        val weekday = symbols.weekdays[cal.get(Calendar.DAY_OF_WEEK)]
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
        val monthName = symbols.months[month - 1]
        return if (locale.language == "fr") {
            "$weekday $day $monthName $year"
        } else {
            val capitalizedMonth = monthName.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(locale) else it.toString()
            }
            "$weekday, $capitalizedMonth $day, $year"
        }
    }

    private fun toJavaCalendar(): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, 12, 0, 0)
        }
    }

    companion object {
        fun today(): CalendarDate = Calendar.getInstance().toCalendarDate()

        private fun Calendar.toCalendarDate(): CalendarDate = CalendarDate(
            year = get(Calendar.YEAR),
            month = get(Calendar.MONTH) + 1,
            day = get(Calendar.DAY_OF_MONTH)
        )
    }
}

/**
 * Immutable year-month pair (1-indexed month: 1 = January .. 12 = December).
 */
data class CalendarYearMonth(
    val year: Int,
    val month: Int
) : Comparable<CalendarYearMonth> {

    init {
        require(month in 1..12) { "Month must be in 1..12, got $month" }
    }

    override fun compareTo(other: CalendarYearMonth): Int {
        return compareValuesBy(this, other, CalendarYearMonth::year, CalendarYearMonth::month)
    }

    fun plusMonths(months: Int): CalendarYearMonth {
        val totalMonths = (year * 12) + (month - 1) + months
        val newYear = Math.floorDiv(totalMonths, 12)
        val newMonth = Math.floorMod(totalMonths, 12) + 1
        return CalendarYearMonth(newYear, newMonth)
    }

    fun daysInMonth(): Int {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, 1, 12, 0, 0)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /**
     * Day-of-week offset for the 1st of this month using Monday = 0 .. Sunday = 6.
     */
    fun firstDayOffsetMondayFirst(): Int {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, 1, 12, 0, 0)
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun format(locale: Locale = AppLanguage.DEFAULT.locale): String {
        val monthName = DateFormatSymbols(locale).months[month - 1]
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
        return "$monthName $year"
    }

    companion object {
        fun from(date: CalendarDate): CalendarYearMonth = CalendarYearMonth(date.year, date.month)
    }
}
