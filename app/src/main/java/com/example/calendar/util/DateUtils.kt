package com.example.calendar.util

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Calendar

object DateUtils {
    fun getDaysInMonth(year: Int, month: Int): Int {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, 1)
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    
    fun getFirstDayOfWeek(year: Int, month: Int): Int {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, 1)
        var dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        dayOfWeek = if (dayOfWeek == Calendar.SUNDAY) 7 else dayOfWeek - 1
        return dayOfWeek
    }
    
    fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
    }
    
    fun isToday(calendar: Calendar): Boolean {
        val today = Calendar.getInstance()
        return isSameDay(calendar, today)
    }
    
    fun formatDate(calendar: Calendar): String {
        return "${calendar.get(Calendar.YEAR)}年${calendar.get(Calendar.MONTH) + 1}月${calendar.get(Calendar.DAY_OF_MONTH)}日"
    }
    
    fun formatTime(calendar: Calendar): String {
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        return String.format("%02d:%02d", hour, minute)
    }

    /**
     * Parse a user-entered date time string, e.g.:
     * - 2026-01-21 09:30
     * - 2026/01/21 09:30
     * - 2026-1-2 9:3
     */
    fun parseDateTime(input: String, zoneId: ZoneId = ZoneId.systemDefault()): Calendar? {
        val text = input.trim()
        if (text.isEmpty()) return null

        val candidates = listOf(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
            DateTimeFormatter.ofPattern("yyyy/M/d H:m"),
            DateTimeFormatter.ofPattern("yyyy-M-d H:m"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm")
        )

        for (fmt in candidates) {
            try {
                val ldt = LocalDateTime.parse(text, fmt)
                val instant = ldt.atZone(zoneId).toInstant()
                return Calendar.getInstance().apply { timeInMillis = instant.toEpochMilli() }
            } catch (_: DateTimeParseException) {
                // try next formatter
            }
        }
        return null
    }
    
    fun getWeekStart(calendar: Calendar): Calendar {
        val weekStart = calendar.clone() as Calendar
        val dayOfWeek = weekStart.get(Calendar.DAY_OF_WEEK)
        val offset = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - Calendar.MONDAY
        weekStart.add(Calendar.DAY_OF_MONTH, -offset)
        weekStart.set(Calendar.HOUR_OF_DAY, 0)
        weekStart.set(Calendar.MINUTE, 0)
        weekStart.set(Calendar.SECOND, 0)
        weekStart.set(Calendar.MILLISECOND, 0)
        return weekStart
    }
}

