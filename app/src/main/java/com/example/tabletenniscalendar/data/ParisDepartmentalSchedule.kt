package com.example.tabletenniscalendar.data

private const val PARIS_TT_CALENDAR_ARTICLE_URL =
    "https://www.paristt.com/le-calendrier-2026-2027-est-en-ligne/"
private const val PARIS_FFTT_CALENDAR_URL =
    "https://drive.google.com/file/d/1yI02zdcBpBk-K3EuXcVovWlp_JLNWBHU/view"

/**
 * 2026-2027 Paris departmental championship dates published by the Comité de Paris.
 * Paris committee competitions are shown for department 75. The Championnat de Paris itself
 * is also available to clubs in the other Île-de-France departments.
 */
internal fun buildParisDepartmentalCompetitions(countryCode: String): List<Competition> {
    val sourceNote = LocalizedText(
        fr = "Calendrier officiel du Championnat de Paris 2026-2027. Sources : $PARIS_FFTT_CALENDAR_URL et $PARIS_TT_CALENDAR_ARTICLE_URL",
        en = "Official 2026-2027 Paris Championship calendar. Sources: $PARIS_FFTT_CALENDAR_URL and $PARIS_TT_CALENDAR_ARTICLE_URL"
    )

    fun d(day: Int, month: Int, year: Int = 2026) = CalendarDate(year, month, day)

    fun competitionSession(
        id: String,
        labelFr: String,
        labelEn: String,
        date: CalendarDate
    ) = CompetitionSession(
        id = id,
        label = LocalizedText(labelFr, labelEn),
        date = date,
        startTime = "À confirmer / TBC",
        location = "Paris (lieu à confirmer)"
    )

    fun competition(
        id: String,
        titleFr: String,
        titleEn: String,
        ageCategories: Set<AgeCategory>,
        dates: List<CalendarDate>,
        rankingCoefficient: Double? = null
    ) = Competition(
        id = id,
        sport = Sport.TABLE_TENNIS,
        type = CompetitionType.DEPARTMENTAL,
        ageCategories = ageCategories,
        countryCode = countryCode,
        departmentCode = "75",
        leagueName = "Comité de Paris de Tennis de Table (CD75TT)",
        title = LocalizedText(titleFr, titleEn),
        format = LocalizedText("Équipes • ${dates.size} journées", "Teams • ${dates.size} matchdays"),
        level = LocalizedText("Départemental", "Departmental"),
        rankingCoefficient = rankingCoefficient,
        description = sourceNote,
        isIndividual = false,
        sessions = dates.mapIndexed { index, date ->
            competitionSession(
                id = "${id}_j${index + 1}",
                labelFr = "Journée ${index + 1}",
                labelEn = "Matchday ${index + 1}",
                date = date
            )
        }
    )

    return listOf(
        competition(
            id = "paris_championship",
            titleFr = "Championnat de Paris",
            titleEn = "Paris Championship",
            ageCategories = setOf(AgeCategory.ALL_AGES, AgeCategory.SENIORS),
            dates = listOf(
                d(27, 11), d(8, 1, 2027), d(5, 2, 2027), d(19, 3, 2027),
                d(2, 4, 2027), d(14, 5, 2027), d(4, 6, 2027), d(11, 6, 2027)
            ),
            rankingCoefficient = 0.75
        ),
        competition(
            id = "paris_championship_veterans",
            titleFr = "Championnat de Paris vétéran",
            titleEn = "Paris Veterans Championship",
            ageCategories = setOf(AgeCategory.VETERANS),
            dates = listOf(
                d(8, 10), d(26, 11), d(17, 12), d(4, 3, 2027),
                d(18, 3, 2027), d(25, 3, 2027), d(29, 4, 2027), d(13, 5, 2027)
            )
        ),
        competition(
            id = "paris_championship_youth",
            titleFr = "Championnat de Paris des jeunes",
            titleEn = "Paris Youth Championship",
            ageCategories = setOf(AgeCategory.YOUTH, AgeCategory.JUNIORS),
            dates = listOf(
                d(22, 11), d(13, 12), d(17, 1, 2027), d(28, 2, 2027), d(14, 3, 2027)
            )
        )
    )
}
