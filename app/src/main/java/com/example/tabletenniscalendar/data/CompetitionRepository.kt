package com.example.tabletenniscalendar.data

/**
 * Contract for fetching competitions published by departmental, regional, or national leagues.
 * Swap [FakeLeagueCompetitionRepository] with a real API / Room database when league feeds are ready.
 */
interface CompetitionRepository {
    fun getCompetitions(
        sports: Set<Sport>,
        types: Set<CompetitionType>,
        countryCode: String,
        departmentCode: String?
    ): List<Competition>
}

/**
 * Sample repository returning realistic multi-date table tennis competitions anchored around
 * [referenceDate]. Departmental competitions are linked to the chosen department's league
 * (e.g., CD92TT for 92 — Hauts-de-Seine).
 */
class FakeLeagueCompetitionRepository(
    private val referenceDate: CalendarDate = CalendarDate.today()
) : CompetitionRepository {

    override fun getCompetitions(
        sports: Set<Sport>,
        types: Set<CompetitionType>,
        countryCode: String,
        departmentCode: String?
    ): List<Competition> {
        if (Sport.TABLE_TENNIS !in sports || types.isEmpty()) {
            return emptyList()
        }

        val result = mutableListOf<Competition>()

        if (CompetitionType.INTERNATIONAL in types) {
            result += buildInternationalCompetitions(countryCode)
        }

        if (CompetitionType.DEPARTMENTAL in types && departmentCode != null) {
            val department = GeographyCatalog.findDepartment(countryCode, departmentCode)
            if (department != null) {
                result += when (department.code) {
                    "75" -> buildParisDepartmentalCompetitions(countryCode)
                    "92" -> buildPing92DepartmentalCompetitions(countryCode, department) +
                        buildParisDepartmentalCompetitions(countryCode)
                            .filter { it.id == "paris_championship" }
                    else -> buildDepartmentalCompetitions(countryCode, department) +
                        if (GeographyCatalog.isIleDeFranceDepartment(department.code)) {
                            buildParisDepartmentalCompetitions(countryCode)
                                .filter { it.id == "paris_championship" }
                        } else {
                            emptyList()
                        }
                }
            }
        }

        if (CompetitionType.REGIONAL in types) {
            result += buildRegionalCompetitions(countryCode)
        }

        if (CompetitionType.NATIONAL in types) {
            result += buildNationalCompetitions(countryCode)
        }

        if (CompetitionType.FRIENDLY in types) {
            result += buildFriendlyCompetitions(countryCode, departmentCode)
        }

        return result
    }

    private fun dayIn(ym: CalendarYearMonth, desiredDay: Int): CalendarDate {
        return CalendarDate(ym.year, ym.month, desiredDay.coerceIn(1, ym.daysInMonth()))
    }

    private fun buildInternationalCompetitions(countryCode: String): List<Competition> {
        val next = referenceDate.yearMonth.plusMonths(1)
        val next2 = referenceDate.yearMonth.plusMonths(2)
        fun session(id: String, labelFr: String, labelEn: String, date: CalendarDate) =
            CompetitionSession(
                id = id,
                label = LocalizedText(labelFr, labelEn),
                date = date,
                startTime = "08:30",
                location = "International venue"
            )

        return listOf(
            Competition(
                id = "international_wtt_series",
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.INTERNATIONAL,
                countryCode = countryCode,
                leagueName = "World Table Tennis",
                title = LocalizedText("Circuit international WTT", "International WTT Series"),
                format = LocalizedText("Individuel • 3 étapes", "Individual • 3 stages"),
                level = LocalizedText("International", "International"),
                description = LocalizedText(
                    "Étapes internationales de tennis de table.",
                    "International table tennis events."
                ),
                isIndividual = true,
                sessions = listOf(
                    session("international_wtt_1", "Étape 1", "Stage 1", referenceDate.plusDays(7)),
                    session("international_wtt_2", "Étape 2", "Stage 2", dayIn(next, 12)),
                    session("international_wtt_3", "Étape 3", "Stage 3", dayIn(next2, 18))
                )
            )
        )
    }

    private fun buildDepartmentalCompetitions(
        countryCode: String,
        department: Department
    ): List<Competition> {
        val prev = referenceDate.yearMonth.plusMonths(-1)
        val next = referenceDate.yearMonth.plusMonths(1)
        val next2 = referenceDate.yearMonth.plusMonths(2)

        val deptCode = department.code
        val deptName = department.name
        val league = department.leagueName

        val venue1: String
        val venue2: String
        val venue3: String
        if (deptCode == "92") {
            venue1 = "Complexe Sportif de Boulogne-Billancourt"
            venue2 = "Gymnase Paul-Bert, Issy-les-Moulineaux"
            venue3 = "Palais des Sports, Nanterre"
        } else {
            venue1 = "Gymnase Départemental ($deptName)"
            venue2 = "Complexe Sportif Central ($deptName)"
            venue3 = "Palais des Sports ($deptName)"
        }

        return listOf(
            Competition(
                id = "dept_${deptCode}_criterium",
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.DEPARTMENTAL,
                countryCode = countryCode,
                departmentCode = deptCode,
                leagueName = league,
                title = LocalizedText(
                    fr = "Critérium Fédéral Départemental $deptCode",
                    en = "Departmental Federal Criterium $deptCode"
                ),
                format = LocalizedText(
                    fr = "Individuel • 4 tours",
                    en = "Individual • 4 rounds"
                ),
                level = LocalizedText(
                    fr = "Départemental 1 à 3",
                    en = "Departmental Div. 1 to 3"
                ),
                rankingCoefficient = 1.5,
                description = LocalizedText(
                    fr = "Compétition individuelle officielle sur 4 tours avec montées et descentes entre divisions.",
                    en = "Official individual competition across 4 rounds with promotion and relegation between divisions."
                ),
                isIndividual = true,
                sessions = listOf(
                    CompetitionSession(
                        id = "dept_${deptCode}_criterium_r1",
                        label = LocalizedText(fr = "Tour 1", en = "Round 1"),
                        date = dayIn(prev, 22),
                        startTime = "09:00",
                        location = venue1
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_criterium_r2",
                        label = LocalizedText(fr = "Tour 2", en = "Round 2"),
                        date = referenceDate,
                        startTime = "09:00",
                        location = venue2
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_criterium_r3",
                        label = LocalizedText(fr = "Tour 3", en = "Round 3"),
                        date = dayIn(next, 17),
                        startTime = "09:00",
                        location = venue3
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_criterium_r4",
                        label = LocalizedText(fr = "Tour 4", en = "Round 4"),
                        date = dayIn(next2, 14),
                        startTime = "09:00",
                        location = venue1
                    )
                )
            ),
            Competition(
                id = "dept_${deptCode}_equipes",
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.DEPARTMENTAL,
                countryCode = countryCode,
                departmentCode = deptCode,
                leagueName = league,
                title = LocalizedText(
                    fr = "Championnat par Équipes $deptCode",
                    en = "Departmental Team League $deptCode"
                ),
                format = LocalizedText(
                    fr = "Équipes de 4 • 4 journées",
                    en = "Teams of 4 • 4 matchdays"
                ),
                level = LocalizedText(
                    fr = "D1 / D2 / D3",
                    en = "Div. 1 / 2 / 3"
                ),
                rankingCoefficient = 1.0,
                description = LocalizedText(
                    fr = "Phase aller du championnat départemental par équipes disputée le vendredi soir.",
                    en = "First phase of the departmental team championship played on Friday evenings."
                ),
                isIndividual = false,
                sessions = listOf(
                    CompetitionSession(
                        id = "dept_${deptCode}_eq_j1",
                        label = LocalizedText(fr = "Journée 1", en = "Matchday 1"),
                        date = referenceDate.plusDays(2),
                        startTime = "19:30",
                        location = venue2
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_eq_j2",
                        label = LocalizedText(fr = "Journée 2", en = "Matchday 2"),
                        date = dayIn(next, 9),
                        startTime = "19:30",
                        location = venue1
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_eq_j3",
                        label = LocalizedText(fr = "Journée 3", en = "Matchday 3"),
                        date = dayIn(next, 23),
                        startTime = "19:30",
                        location = venue3
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_eq_j4",
                        label = LocalizedText(fr = "Journée 4", en = "Matchday 4"),
                        date = dayIn(next2, 6),
                        startTime = "19:30",
                        location = venue2
                    )
                )
            ),
            Competition(
                id = "dept_${deptCode}_coupe",
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.DEPARTMENTAL,
                countryCode = countryCode,
                departmentCode = deptCode,
                leagueName = league,
                title = LocalizedText(
                    fr = "Coupe Individuelle $deptName",
                    en = "$deptName Individual Cup"
                ),
                format = LocalizedText(
                    fr = "Individuel • 2 dates",
                    en = "Individual • 2 dates"
                ),
                level = LocalizedText(
                    fr = "Toutes catégories",
                    en = "All categories"
                ),
                description = LocalizedText(
                    fr = "Tournoi à élimination directe avec tableau de qualifications puis journée des finales.",
                    en = "Knockout tournament with a qualification day followed by finals day."
                ),
                isIndividual = true,
                sessions = listOf(
                    CompetitionSession(
                        id = "dept_${deptCode}_coupe_q",
                        label = LocalizedText(fr = "Qualifications", en = "Qualifiers"),
                        date = referenceDate.plusDays(5),
                        startTime = "10:00",
                        location = venue3
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_coupe_f",
                        label = LocalizedText(fr = "Finales", en = "Finals"),
                        date = dayIn(next, 31),
                        startTime = "09:30",
                        location = venue1
                    )
                )
            )
        )
    }

    private fun buildRegionalCompetitions(countryCode: String): List<Competition> {
        val curr = referenceDate.yearMonth
        val next = curr.plusMonths(1)
        val next2 = curr.plusMonths(2)

        return listOf(
            Competition(
                id = "reg_criterium",
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.REGIONAL,
                countryCode = countryCode,
                leagueName = "Ligue Régionale Île-de-France de Tennis de Table",
                title = LocalizedText(
                    fr = "Critérium Régional Individuel",
                    en = "Regional Individual Criterium"
                ),
                format = LocalizedText(
                    fr = "Individuel • 3 tours",
                    en = "Individual • 3 rounds"
                ),
                level = LocalizedText(
                    fr = "Régionale 1 & 2",
                    en = "Regional 1 & 2"
                ),
                rankingCoefficient = 1.5,
                description = LocalizedText(
                    fr = "Circuit régional qualificatif pour les championnats de France.",
                    en = "Regional circuit qualifying players for national championships."
                ),
                isIndividual = true,
                sessions = listOf(
                    CompetitionSession(
                        id = "reg_criterium_r1",
                        label = LocalizedText(fr = "Tour 1", en = "Round 1"),
                        date = referenceDate.plusDays(4),
                        endDate = referenceDate.plusDays(5),
                        startTime = "09:00",
                        location = "Institut National du Sport, Paris"
                    ),
                    CompetitionSession(
                        id = "reg_criterium_r2",
                        label = LocalizedText(fr = "Tour 2", en = "Round 2"),
                        date = dayIn(next, 24),
                        startTime = "09:00",
                        location = "Palais des Sports de Créteil"
                    ),
                    CompetitionSession(
                        id = "reg_criterium_r3",
                        label = LocalizedText(fr = "Tour 3", en = "Round 3"),
                        date = dayIn(next2, 21),
                        startTime = "09:00",
                        location = "Aréna Cergy-Pontoise"
                    )
                )
            )
        )
    }

    private fun buildNationalCompetitions(countryCode: String): List<Competition> {
        val next = referenceDate.yearMonth.plusMonths(1)
        val next2 = referenceDate.yearMonth.plusMonths(2)

        return listOf(
            Competition(
                id = "nat_open_tour",
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.NATIONAL,
                countryCode = countryCode,
                leagueName = "Fédération Française de Tennis de Table (FFTT)",
                title = LocalizedText(
                    fr = "Championnat de France — Étapes",
                    en = "French National Championships — Stages"
                ),
                format = LocalizedText(
                    fr = "Individuel • 2 étapes",
                    en = "Individual • 2 stages"
                ),
                level = LocalizedText(
                    fr = "National",
                    en = "National"
                ),
                description = LocalizedText(
                    fr = "Compétition nationale sur deux grands week-ends avec phase de poules et tableau final.",
                    en = "National competition held over two major weekends with group stage and knockout bracket."
                ),
                isIndividual = true,
                sessions = listOf(
                    CompetitionSession(
                        id = "nat_open_s1",
                        label = LocalizedText(fr = "Étape 1", en = "Stage 1"),
                        date = dayIn(next, 10),
                        endDate = dayIn(next, 11),
                        startTime = "08:30",
                        location = "Halle Georges-Carpentier, Paris"
                    ),
                    CompetitionSession(
                        id = "nat_open_s2",
                        label = LocalizedText(fr = "Phase finale", en = "Finals stage"),
                        date = dayIn(next2, 27),
                        endDate = dayIn(next2, 28),
                        startTime = "08:30",
                        location = "Palais des Sports de Lyon"
                    )
                )
            )
        )
    }

    private fun buildFriendlyCompetitions(
        countryCode: String,
        departmentCode: String?
    ): List<Competition> {
        val curr = referenceDate.yearMonth
        val next = curr.plusMonths(1)
        val clubLabel = if (departmentCode == "92") {
            "ACBB Tennis de Table (Boulogne)"
        } else {
            "Club Inter-Comités"
        }

        return listOf(
            Competition(
                id = "friendly_night_series",
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.FRIENDLY,
                countryCode = countryCode,
                departmentCode = departmentCode,
                leagueName = clubLabel,
                title = LocalizedText(
                    fr = "Tournois Amicaux Nocturnes",
                    en = "Friendly Evening Series"
                ),
                format = LocalizedText(
                    fr = "Individuel • 2 soirées",
                    en = "Individual • 2 evenings"
                ),
                level = LocalizedText(
                    fr = "Tous niveaux",
                    en = "All levels"
                ),
                description = LocalizedText(
                    fr = "Soirées amicales ouvertes à tous les joueurs licenciés et loisirs.",
                    en = "Friendly evening sessions open to licensed and recreational players."
                ),
                isIndividual = true,
                sessions = listOf(
                    CompetitionSession(
                        id = "friendly_night_1",
                        label = LocalizedText(fr = "Soirée 1", en = "Evening 1"),
                        date = referenceDate,
                        startTime = "20:00",
                        location = clubLabel
                    ),
                    CompetitionSession(
                        id = "friendly_night_2",
                        label = LocalizedText(fr = "Soirée 2", en = "Evening 2"),
                        date = dayIn(next, 15),
                        startTime = "20:00",
                        location = clubLabel
                    )
                )
            )
        )
    }
}
