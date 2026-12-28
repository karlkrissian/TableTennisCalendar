package com.example.tabletenniscalendar.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

object CustomCalendarEventPreferences {
    private const val PREFS_NAME = "custom_calendar_events"
    private const val KEY_EVENTS = "events"

    fun load(context: Context): List<CustomCalendarEvent> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_EVENTS, null)
            ?: return emptyList()

        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                array.optJSONObject(index)?.toCustomEvent()
            }
        }.getOrElse { emptyList() }
    }

    fun save(context: Context, events: List<CustomCalendarEvent>) {
        val json = JSONArray(events.map { it.toJson() }).toString()
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_EVENTS, json)
        }
    }

    private fun CustomCalendarEvent.toJson(): JSONObject =
        JSONObject()
            .put("id", id)
            .put("title", title)
            .put("year", date.year)
            .put("month", date.month)
            .put("day", date.day)
            .put("startTime", startTime)
            .put("location", location)
            .put("description", description)
            .put("url", url)
            .put("reminderMinutesBefore", reminderMinutesBefore)

    private fun JSONObject.toCustomEvent(): CustomCalendarEvent? {
        val title = optString("title").trim()
        val location = optString("location").trim()
        val year = optInt("year", 0)
        val month = optInt("month", 0)
        val day = optInt("day", 0)
        if (title.isBlank() || location.isBlank() || year == 0 || month == 0 || day == 0) {
            return null
        }

        return runCatching {
            CustomCalendarEvent(
                id = optString("id").ifBlank { "custom_${java.util.UUID.randomUUID()}" },
                title = title,
                date = CalendarDate(year, month, day),
                startTime = optString("startTime"),
                location = location,
                description = optString("description"),
                url = optString("url").trim().takeIf { it.isNotBlank() },
                reminderMinutesBefore = optInt("reminderMinutesBefore", 0)
                    .takeIf { it > 0 }
            )
        }.getOrNull()
    }
}
