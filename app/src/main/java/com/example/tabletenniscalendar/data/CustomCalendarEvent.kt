package com.example.tabletenniscalendar.data

import java.util.UUID

data class CustomCalendarEvent(
    val id: String = "custom_${UUID.randomUUID()}",
    val title: String,
    val date: CalendarDate,
    val startTime: String,
    val location: String,
    val description: String = "",
    val url: String? = null,
    val reminderMinutesBefore: Int? = null
) {
    fun asCompetition(): Competition = Competition(
        id = id,
        sport = Sport.TABLE_TENNIS,
        type = CompetitionType.FRIENDLY,
        countryCode = "FR",
        leagueName = "Personal event",
        title = LocalizedText(title, title),
        format = LocalizedText("Personal event", "Personal event"),
        level = LocalizedText("Personal", "Personal"),
        description = LocalizedText(description, description),
        isIndividual = false,
        sessions = listOf(
            CompetitionSession(
                id = "${id}_session",
                label = LocalizedText("Évènement", "Event"),
                date = date,
                startTime = startTime,
                location = location
            )
        ),
        officialUrl = url
    )
}
