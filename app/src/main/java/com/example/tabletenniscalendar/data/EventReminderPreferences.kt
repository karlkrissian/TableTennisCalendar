package com.example.tabletenniscalendar.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

data class EventReminder(
    val eventId: String,
    val title: String,
    val date: CalendarDate,
    val startTime: String,
    val location: String,
    val description: String,
    val minutesBefore: Int
)

object EventReminderPreferences {
    private const val PREFS_NAME = "event_reminders"
    private const val KEY_REMINDERS = "reminders"

    fun load(context: Context): List<EventReminder> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_REMINDERS, null)
            ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                array.optJSONObject(index)?.toReminder()
            }
        }.getOrElse { emptyList() }
    }

    fun save(context: Context, reminders: List<EventReminder>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_REMINDERS, JSONArray(reminders.map { it.toJson() }).toString())
        }
    }

    private fun EventReminder.toJson(): JSONObject =
        JSONObject()
            .put("eventId", eventId)
            .put("title", title)
            .put("year", date.year)
            .put("month", date.month)
            .put("day", date.day)
            .put("startTime", startTime)
            .put("location", location)
            .put("description", description)
            .put("minutesBefore", minutesBefore)

    private fun JSONObject.toReminder(): EventReminder? {
        val eventId = optString("eventId").trim()
        val title = optString("title").trim()
        val year = optInt("year", 0)
        val month = optInt("month", 0)
        val day = optInt("day", 0)
        val minutesBefore = optInt("minutesBefore", 0)
        if (
            eventId.isBlank() ||
            title.isBlank() ||
            year == 0 ||
            month == 0 ||
            day == 0 ||
            minutesBefore <= 0
        ) {
            return null
        }

        return runCatching {
            EventReminder(
                eventId = eventId,
                title = title,
                date = CalendarDate(year, month, day),
                startTime = optString("startTime"),
                location = optString("location"),
                description = optString("description"),
                minutesBefore = minutesBefore
            )
        }.getOrNull()
    }
}
