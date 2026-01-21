package com.example.calendar.util

import com.example.calendar.data.Event
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

object IcsUtils {
    private val utcFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'", Locale.US)
    private val localFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss", Locale.US)

    fun exportToIcs(events: List<Event>, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCALENDAR")
        sb.appendLine("VERSION:2.0")
        sb.appendLine("PRODID:-//Calendar App//EN")
        sb.appendLine("CALSCALE:GREGORIAN")

        events.forEach { e ->
            val dtStart = formatAsUtc(e.startTime)
            val dtEnd = formatAsUtc(e.endTime)
            sb.appendLine("BEGIN:VEVENT")
            sb.appendLine("UID:${e.id}@calendar-app")
            sb.appendLine("DTSTAMP:${formatAsUtc(System.currentTimeMillis())}")
            sb.appendLine("DTSTART:$dtStart")
            sb.appendLine("DTEND:$dtEnd")
            sb.appendLine("SUMMARY:${escapeText(e.title)}")
            if (e.description.isNotBlank()) {
                sb.appendLine("DESCRIPTION:${escapeText(e.description)}")
            }
            // Non-standard fields (safe to ignore by other apps)
            if (e.reminderMinutes > 0) {
                sb.appendLine("X-CALENDAR-REMINDER-MINUTES:${e.reminderMinutes}")
            }
            sb.appendLine("X-CALENDAR-COLOR:${e.color}")
            sb.appendLine("END:VEVENT")
        }

        sb.appendLine("END:VCALENDAR")
        return sb.toString()
    }

    /**
     * Minimal ICS parser: supports VEVENT with DTSTART/DTEND/SUMMARY/DESCRIPTION.
     * - DTSTART/DTEND formats:
     *   - 20260121T093000Z (UTC)
     *   - 20260121T093000  (local)
     */
    fun importFromIcs(
        icsText: String,
        zoneId: ZoneId = ZoneId.systemDefault(),
        defaultColor: Int = 0xFF6200EE.toInt()
    ): List<Event> {
        val lines = unfoldLines(icsText)
        val events = mutableListOf<Event>()

        var inEvent = false
        var startMillis: Long? = null
        var endMillis: Long? = null
        var title: String? = null
        var description: String = ""
        var reminderMinutes = 0
        var color = defaultColor

        fun flushEvent() {
            val s = startMillis
            val e = endMillis
            val t = title
            if (s != null && e != null && t != null && e >= s) {
                events.add(
                    Event(
                        id = 0,
                        title = t,
                        description = description,
                        startTime = s,
                        endTime = e,
                        reminderMinutes = reminderMinutes,
                        color = color
                    )
                )
            }
            startMillis = null
            endMillis = null
            title = null
            description = ""
            reminderMinutes = 0
            color = defaultColor
        }

        for (raw in lines) {
            val line = raw.trim()
            when {
                line.equals("BEGIN:VEVENT", ignoreCase = true) -> {
                    inEvent = true
                    // reset
                    flushEvent() // safe: clears buffers
                    inEvent = true
                }
                line.equals("END:VEVENT", ignoreCase = true) -> {
                    if (inEvent) flushEvent()
                    inEvent = false
                }
                !inEvent -> Unit
                else -> {
                    val (key, value) = splitKeyValue(line) ?: continue
                    when (key.uppercase(Locale.US)) {
                        "DTSTART" -> startMillis = parseDateTime(value, zoneId)
                        "DTEND" -> endMillis = parseDateTime(value, zoneId)
                        "SUMMARY" -> title = unescapeText(value)
                        "DESCRIPTION" -> description = unescapeText(value)
                        "X-CALENDAR-REMINDER-MINUTES" -> reminderMinutes = value.toIntOrNull() ?: 0
                        "X-CALENDAR-COLOR" -> color = value.toIntOrNull() ?: defaultColor
                    }
                }
            }
        }
        return events
    }

    private fun splitKeyValue(line: String): Pair<String, String>? {
        val idx = line.indexOf(':')
        if (idx <= 0 || idx >= line.length - 1) return null
        val rawKey = line.substring(0, idx)
        val value = line.substring(idx + 1)
        val key = rawKey.substringBefore(';') // ignore parameters like DTSTART;TZID=
        return key to value
    }

    private fun unfoldLines(text: String): List<String> {
        val raw = text.replace("\r\n", "\n").replace("\r", "\n").split('\n')
        val out = mutableListOf<String>()
        for (l in raw) {
            if (l.startsWith(" ") || l.startsWith("\t")) {
                if (out.isNotEmpty()) {
                    out[out.lastIndex] = out.last() + l.trimStart()
                } else {
                    out.add(l.trimStart())
                }
            } else if (l.isNotEmpty()) {
                out.add(l)
            }
        }
        return out
    }

    private fun formatAsUtc(epochMillis: Long): String {
        val instant = Instant.ofEpochMilli(epochMillis)
        val ldt = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"))
        return ldt.format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'", Locale.US))
    }

    private fun parseDateTime(value: String, zoneId: ZoneId): Long? {
        val v = value.trim()
        if (v.isEmpty()) return null
        return try {
            if (v.endsWith("Z")) {
                val ldt = LocalDateTime.parse(v, utcFormatter)
                ldt.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli()
            } else {
                val ldt = LocalDateTime.parse(v, localFormatter)
                ldt.atZone(zoneId).toInstant().toEpochMilli()
            }
        } catch (_: DateTimeParseException) {
            null
        }
    }

    private fun escapeText(text: String): String {
        return text
            .replace("\\", "\\\\")
            .replace("\n", "\\n")
            .replace(";", "\\;")
            .replace(",", "\\,")
    }

    private fun unescapeText(text: String): String {
        return text
            .replace("\\n", "\n")
            .replace("\\,", ",")
            .replace("\\;", ";")
            .replace("\\\\", "\\")
    }
}

