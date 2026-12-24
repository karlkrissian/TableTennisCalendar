package com.example.tabletenniscalendar.data

private const val PING92_CALENDAR_URL =
    "https://www.ping92.com/docman/sportif/3280-calendrier-departemental-26-27-v10-12-2026/file/"

/**
 * Official departmental events published in the CD92 2026-2027 calendar.
 * Source: [PING92_CALENDAR_URL]. Locations and times are intentionally marked as to be confirmed
 * because the source calendar publishes dates, not venue assignments or start times.
 */
internal fun buildPing92DepartmentalCompetitions(
    countryCode: String,
    department: Department
): List<Competition> {
    val sourceNote = LocalizedText(
        fr = "Calendrier officiel CD92 2026-2027. Lieux et horaires à confirmer. Source : $PING92_CALENDAR_URL",
        en = "Official CD92 2026-2027 calendar. Venues and times to be confirmed. Source: $PING92_CALENDAR_URL"
    )

    fun session(id: String, labelFr: String, labelEn: String, date: CalendarDate) =
        CompetitionSession(
            id = id,
            label = LocalizedText(labelFr, labelEn),
            date = date,
            startTime = "À confirmer / TBC",
            location = "Hauts-de-Seine (lieu à confirmer)"
        )

    fun d(day: Int, month: Int, year: Int = 2026) = CalendarDate(year, month, day)

    val teamSchedules = listOf(
        Triple("dept_92_thursday", "Championnat du Jeudi", "Thursday Championship" to listOf(
            d(17, 9), d(1, 10), d(15, 10), d(5, 11), d(19, 11), d(3, 12), d(10, 12),
            d(14, 1, 2027), d(21, 1, 2027), d(25, 2, 2027), d(11, 3, 2027),
            d(22, 4, 2027), d(20, 5, 2027), d(27, 5, 2027)
        )),
        Triple("dept_92_pr", "Championnat PR masculin", "Men's PR Championship" to listOf(
            d(18, 9), d(2, 10), d(16, 10), d(6, 11), d(20, 11), d(4, 12), d(11, 12),
            d(15, 1, 2027), d(22, 1, 2027), d(26, 2, 2027), d(12, 3, 2027),
            d(23, 4, 2027), d(21, 5, 2027), d(28, 5, 2027)
        )),
        Triple("dept_92_d1", "Championnat D1 masculin", "Men's D1 Championship" to listOf(
            d(18, 9), d(2, 10), d(16, 10), d(6, 11), d(20, 11), d(4, 12), d(11, 12),
            d(15, 1, 2027), d(22, 1, 2027), d(26, 2, 2027), d(12, 3, 2027),
            d(23, 4, 2027), d(21, 5, 2027), d(28, 5, 2027)
        )),
        Triple("dept_92_d2", "Championnat D2 masculin", "Men's D2 Championship" to listOf(
            d(18, 9), d(2, 10), d(16, 10), d(6, 11), d(20, 11), d(4, 12), d(11, 12),
            d(15, 1, 2027), d(22, 1, 2027), d(26, 2, 2027), d(12, 3, 2027),
            d(23, 4, 2027), d(21, 5, 2027), d(28, 5, 2027)
        )),
        Triple("dept_92_d3", "Championnat D3 masculin", "Men's D3 Championship" to listOf(
            d(15, 1, 2027), d(22, 1, 2027), d(26, 2, 2027), d(12, 3, 2027),
            d(23, 4, 2027), d(21, 5, 2027), d(28, 5, 2027)
        )),
        Triple("dept_92_womens_pr", "Championnat PR féminin", "Women's PR Championship" to listOf(
            d(19, 9), d(3, 10), d(17, 10), d(7, 11), d(21, 11), d(5, 12), d(12, 12),
            d(16, 1, 2027), d(23, 1, 2027), d(27, 2, 2027), d(13, 3, 2027),
            d(24, 4, 2027), d(22, 5, 2027), d(29, 5, 2027)
        )),
        Triple("dept_92_sunday", "Championnat du dimanche matin", "Sunday Morning Championship" to listOf(
            d(20, 9), d(4, 10), d(18, 10), d(8, 11), d(22, 11), d(6, 12), d(13, 12),
            d(17, 1, 2027), d(24, 1, 2027), d(28, 2, 2027), d(14, 3, 2027),
            d(25, 4, 2027), d(23, 5, 2027), d(30, 5, 2027)
        ))
    ).map { (id, titleFr, titleAndDates) ->
        val (titleEn, dates) = titleAndDates
        Competition(
            id = id,
            sport = Sport.TABLE_TENNIS,
            type = CompetitionType.DEPARTMENTAL,
            ageCategories = setOf(AgeCategory.ALL_AGES, AgeCategory.SENIORS),
            countryCode = countryCode,
            departmentCode = department.code,
            leagueName = department.leagueName,
            title = LocalizedText(titleFr, titleEn),
            format = LocalizedText("Équipes • 14 journées", "Teams • 14 matchdays"),
            level = LocalizedText("PR / D1 / D2 / D3", "PR / D1 / D2 / D3"),
            rankingCoefficient = 1.0,
            description = sourceNote,
            isIndividual = false,
            sessions = dates.mapIndexed { round, date ->
                session(
                    id = "${id}_r${round + 1}",
                    labelFr = "$titleFr - journée ${round + 1}",
                    labelEn = "$titleEn - matchday ${round + 1}",
                    date = date
                )
            }
        )
    }.toTypedArray()

    val criteriumDates = listOf(
        d(10, 10), d(11, 10), d(14, 11), d(15, 11),
        d(30, 1, 2027), d(31, 1, 2027), d(6, 3, 2027), d(7, 3, 2027)
    )
    val criteriumSessions = criteriumDates.mapIndexed { index, date ->
        val round = index / 2 + 1
        val category = if (index % 2 == 0) "Jeunes" to "Youth" else "M19 & Élites" to "M19 & Elites"
        session(
            id = "dept_92_criterium_r${round}_${index % 2}",
            labelFr = "Critérium fédéral départemental - tour $round ${category.first}",
            labelEn = "Departmental federal criterium - round $round ${category.second}",
            date = date
        )
    }

    val youthDates = listOf(d(8, 11), d(13, 12), d(17, 1, 2027), d(14, 3, 2027), d(23, 5, 2027), d(20, 6, 2027))
    val youthSessions = youthDates.mapIndexed { index, date ->
        session(
            id = "dept_92_youth_${index + 1}",
            labelFr = if (index == youthDates.lastIndex) "Championnat des Jeunes - finale" else "Championnat des Jeunes - journée ${index + 1}",
            labelEn = if (index == youthDates.lastIndex) "Youth Championship - final" else "Youth Championship - matchday ${index + 1}",
            date = date
        )
    }

    val openDates = listOf(
        Triple(d(6, 12), "Tournoi Découverte n°1", "Discovery Tournament 1"),
        Triple(d(6, 12), "Rencontre Ping Café Copines", "Ping Café Copines meetup"),
        Triple(d(25, 4, 2027), "Ping Park 92", "Ping Park 92"),
        Triple(d(30, 5, 2027), "Tournoi Découverte n°2", "Discovery Tournament 2")
    )
    val openSessions = openDates.mapIndexed { index, (date, labelFr, labelEn) ->
        session("dept_92_open_${index + 1}", labelFr, labelEn, date)
    }

    return listOf(
        Competition(
            id = "dept_92_criterium",
            sport = Sport.TABLE_TENNIS,
            type = CompetitionType.DEPARTMENTAL,
            ageCategories = setOf(
                AgeCategory.ALL_AGES,
                AgeCategory.YOUTH,
                AgeCategory.JUNIORS,
                AgeCategory.SENIORS,
                AgeCategory.VETERANS
            ),
            countryCode = countryCode,
            departmentCode = department.code,
            leagueName = department.leagueName,
            title = LocalizedText("Critérium fédéral départemental 2026-2027", "Departmental Federal Criterium 2026-2027"),
            format = LocalizedText("Individuel • 4 tours", "Individual • 4 rounds"),
            level = LocalizedText("Jeunes, M19 et Élites", "Youth, M19 and Elites"),
            rankingCoefficient = 1.5,
            description = sourceNote,
            isIndividual = true,
            sessions = criteriumSessions
        ),
        *teamSchedules,
        Competition(
            id = "dept_92_jeunes",
            sport = Sport.TABLE_TENNIS,
            type = CompetitionType.DEPARTMENTAL,
            ageCategories = setOf(AgeCategory.YOUTH, AgeCategory.JUNIORS),
            countryCode = countryCode,
            departmentCode = department.code,
            leagueName = department.leagueName,
            title = LocalizedText("Championnat des Jeunes 2026-2027", "Youth Championship 2026-2027"),
            format = LocalizedText("Jeunes • 6 journées", "Youth • 6 matchdays"),
            level = LocalizedText("Départemental", "Departmental"),
            rankingCoefficient = 1.0,
            description = sourceNote,
            isIndividual = false,
            sessions = youthSessions
        ),
        Competition(
            id = "dept_92_coupe",
            sport = Sport.TABLE_TENNIS,
            type = CompetitionType.DEPARTMENTAL,
            countryCode = countryCode,
            departmentCode = department.code,
            leagueName = department.leagueName,
            title = LocalizedText("Tournois et rencontres départementaux", "Departmental Tournaments and Meetups"),
            format = LocalizedText("Ouvert • 4 dates", "Open • 4 dates"),
            level = LocalizedText("Tous publics", "All players"),
            description = sourceNote,
            isIndividual = true,
            sessions = openSessions
        )
    )
}
