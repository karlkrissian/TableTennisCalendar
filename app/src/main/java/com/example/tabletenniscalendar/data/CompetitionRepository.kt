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

internal fun isUndatedExampleSession(eventId: String): Boolean =
    eventId.matches(Regex("dept_[^_]+_(criterium_r[1-4]|eq_j[1-4]|coupe_[qf])")) ||
        eventId in setOf(
            "reg_criterium_r1", "reg_criterium_r2", "reg_criterium_r3",
            "nat_open_s1", "nat_open_s2",
            "club_nat_levallois_main", "club_nat_acbb_main", "club_nat_saint_maur_main",
            "idf_tournament_levallois_main", "idf_tournament_acbb_main",
            "idf_tournament_saint_maur_main",
            "friendly_night_1", "friendly_night_2"
        )

private val dateOnlyTournamentSessionIds: Set<String> by lazy {
    FakeLeagueCompetitionRepository().getCompetitions(
        sports = setOf(Sport.TABLE_TENNIS),
        types = setOf(CompetitionType.ILE_DE_FRANCE, CompetitionType.CLUB_NATIONAL),
        countryCode = "FR",
        departmentCode = null
    ).flatMap { it.sessions }
        .filter { it.date != null && it.startTime.isBlank() }
        .map { it.id }
        .toSet()
}

internal fun isDateOnlyTournamentSession(eventId: String): Boolean =
    eventId in dateOnlyTournamentSessionIds

/**
 * Bundled competition data. Dates without a verified source are left unknown.
 */
class FakeLeagueCompetitionRepository : CompetitionRepository {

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

        if (types.any { it in setOf(CompetitionType.CLUB_NATIONAL, CompetitionType.NATIONAL, CompetitionType.REGIONAL) }) {
            result += (buildNationalClubTournaments(countryCode) + buildFfttTournaments2027(countryCode))
                .filter { tournament -> types.any(tournament::matchesType) }
        }

        if (types.any { it in setOf(CompetitionType.ILE_DE_FRANCE, CompetitionType.NATIONAL, CompetitionType.REGIONAL) }) {
            result += buildIleDeFranceTournaments(countryCode)
                .filter { tournament -> types.any(tournament::matchesType) }
        }

        if (
            CompetitionType.CORPORATE in types &&
            departmentCode != null &&
            GeographyCatalog.isIleDeFranceDepartment(departmentCode)
        ) {
            result += buildCorporateCompetitions(countryCode, departmentCode)
        }

        if (CompetitionType.FRIENDLY in types) {
            result += buildFriendlyCompetitions(countryCode, departmentCode)
        }

        return result
    }

    private fun buildInternationalCompetitions(countryCode: String): List<Competition> {
        data class WttEvent(
            val id: String,
            val title: String,
            val start: CalendarDate,
            val end: CalendarDate,
            val location: String,
            val url: String
        )

        val events = listOf(
            WttEvent("wtt_champions_shanghai", "WTT Champions Shanghai", CalendarDate(2027, 1, 19), CalendarDate(2027, 1, 24), "Shanghai, Chine", "https://worldtabletennis.com/eventInfo?eventId=3518"),
            WttEvent("wtt_contender_lille", "WTT Contender Lille", CalendarDate(2027, 2, 2), CalendarDate(2027, 2, 7), "France", "https://worldtabletennis.com/eventInfo?eventId=3532"),
            WttEvent("wtt_contender_india", "WTT Contender India", CalendarDate(2027, 2, 9), CalendarDate(2027, 2, 14), "Inde", "https://worldtabletennis.com/eventInfo?eventId=3533"),
            WttEvent("singapore_smash", "Singapore Smash", CalendarDate(2027, 2, 18), CalendarDate(2027, 2, 28), "Singapour", "https://worldtabletennis.com/eventInfo?eventId=3519"),
            WttEvent("wtt_contender_taiyuan", "WTT Contender Taiyuan", CalendarDate(2027, 3, 2), CalendarDate(2027, 3, 7), "Taiyuan, Chine", "https://worldtabletennis.com/eventInfo?eventId=3534"),
            WttEvent("wtt_champions_chongqing", "WTT Champions Chongqing", CalendarDate(2027, 3, 9), CalendarDate(2027, 3, 14), "Chongqing, Chine", "https://worldtabletennis.com/eventInfo?eventId=3520"),
            WttEvent("wtt_contender_skopje", "WTT Contender Skopje", CalendarDate(2027, 6, 1), CalendarDate(2027, 6, 6), "Skopje, Macédoine du Nord", "https://worldtabletennis.com/eventInfo?eventId=3535"),
            WttEvent("wtt_star_contender_ljubljana", "WTT Star Contender Ljubljana", CalendarDate(2027, 6, 8), CalendarDate(2027, 6, 13), "Ljubljana, Slovénie", "https://worldtabletennis.com/eventInfo?eventId=3536"),
            WttEvent("united_states_smash", "United States Smash", CalendarDate(2027, 6, 25), CalendarDate(2027, 7, 4), "États-Unis", "https://worldtabletennis.com/eventInfo?eventId=3521"),
            WttEvent("wtt_star_contender_brazil", "WTT Star Contender Brazil", CalendarDate(2027, 7, 6), CalendarDate(2027, 7, 11), "São José dos Campos, Brésil", "https://worldtabletennis.com/eventInfo?eventId=3537"),
            WttEvent("wtt_contender_lagos", "WTT Contender Lagos", CalendarDate(2027, 7, 20), CalendarDate(2027, 7, 25), "Lagos, Nigéria", "https://worldtabletennis.com/eventInfo?eventId=3538"),
            WttEvent("europe_smash", "Europe Smash", CalendarDate(2027, 8, 5), CalendarDate(2027, 8, 15), "Lieu à confirmer", "https://worldtabletennis.com/eventInfo?eventId=3522"),
            WttEvent("wtt_contender_zagreb", "WTT Contender Zagreb", CalendarDate(2027, 8, 17), CalendarDate(2027, 8, 22), "Zagreb, Croatie", "https://worldtabletennis.com/eventInfo?eventId=3539"),
            WttEvent("wtt_champions_astana", "WTT Champions Astana", CalendarDate(2027, 8, 24), CalendarDate(2027, 8, 29), "Kazakhstan", "https://worldtabletennis.com/eventInfo?eventId=3523"),
            WttEvent("wtt_contender_panagyurishte", "WTT Contender Panagyurishte", CalendarDate(2027, 8, 30), CalendarDate(2027, 9, 4), "Panagyurishte, Bulgarie", "https://worldtabletennis.com/eventInfo?eventId=3541"),
            WttEvent("wtt_champions_japan", "WTT Champions Japan", CalendarDate(2027, 8, 31), CalendarDate(2027, 9, 5), "Japon", "https://worldtabletennis.com/eventInfo?eventId=3524"),
            WttEvent("wtt_contender_almaty", "WTT Contender Almaty", CalendarDate(2027, 9, 7), CalendarDate(2027, 9, 12), "Almaty, Kazakhstan", "https://worldtabletennis.com/eventInfo?eventId=3542"),
            WttEvent("wtt_champions_asia", "WTT Champions Asia", CalendarDate(2027, 9, 14), CalendarDate(2027, 9, 19), "Lieu à confirmer", "https://worldtabletennis.com/eventInfo?eventId=3525"),
            WttEvent("china_smash", "China Smash", CalendarDate(2027, 9, 30), CalendarDate(2027, 10, 10), "Pékin, Chine", "https://worldtabletennis.com/eventInfo?eventId=3526"),
            WttEvent("wtt_star_contender_asia", "WTT Star Contender Asia", CalendarDate(2027, 10, 26), CalendarDate(2027, 10, 31), "Lieu à confirmer", "https://worldtabletennis.com/eventInfo?eventId=3557"),
            WttEvent("wtt_champions_france", "WTT Champions France", CalendarDate(2027, 11, 2), CalendarDate(2027, 11, 7), "France", "https://worldtabletennis.com/eventInfo?eventId=3528"),
            WttEvent("wtt_star_contender_germany", "WTT Star Contender Germany", CalendarDate(2027, 11, 9), CalendarDate(2027, 11, 14), "Allemagne", "https://worldtabletennis.com/eventInfo?eventId=3543"),
            WttEvent("wtt_contender_istanbul", "WTT Contender Istanbul", CalendarDate(2027, 11, 16), CalendarDate(2027, 11, 21), "Istanbul, Turquie", "https://worldtabletennis.com/eventInfo?eventId=3544"),
            WttEvent("wtt_finals_hong_kong", "WTT Finals Hong Kong", CalendarDate(2027, 12, 7), CalendarDate(2027, 12, 12), "Hong Kong", "https://worldtabletennis.com/eventInfo?eventId=3529")
        )

        return events.map { event ->
            Competition(
                id = event.id,
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.INTERNATIONAL,
                countryCode = countryCode,
                leagueName = "World Table Tennis",
                title = LocalizedText(event.title, event.title),
                format = LocalizedText("Évènement international WTT", "International WTT event"),
                level = LocalizedText("International", "International"),
                description = LocalizedText(
                    "Évènement officiel du circuit World Table Tennis.",
                    "Official World Table Tennis circuit event."
                ),
                isIndividual = true,
                sessions = listOf(
                    CompetitionSession(
                        id = "${event.id}_session",
                        label = LocalizedText("Épreuve", "Event"),
                        date = event.start,
                        endDate = event.end.takeIf { it != event.start },
                        startTime = "08:30",
                        location = event.location
                    )
                ),
                officialUrl = event.url
            )
        }
    }

    private fun buildDepartmentalCompetitions(
        countryCode: String,
        department: Department
    ): List<Competition> {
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
                        date = null,
                        startTime = "09:00",
                        location = venue1
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_criterium_r2",
                        label = LocalizedText(fr = "Tour 2", en = "Round 2"),
                        date = null,
                        startTime = "09:00",
                        location = venue2
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_criterium_r3",
                        label = LocalizedText(fr = "Tour 3", en = "Round 3"),
                        date = null,
                        startTime = "09:00",
                        location = venue3
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_criterium_r4",
                        label = LocalizedText(fr = "Tour 4", en = "Round 4"),
                        date = null,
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
                        date = null,
                        startTime = "19:30",
                        location = venue2
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_eq_j2",
                        label = LocalizedText(fr = "Journée 2", en = "Matchday 2"),
                        date = null,
                        startTime = "19:30",
                        location = venue1
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_eq_j3",
                        label = LocalizedText(fr = "Journée 3", en = "Matchday 3"),
                        date = null,
                        startTime = "19:30",
                        location = venue3
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_eq_j4",
                        label = LocalizedText(fr = "Journée 4", en = "Matchday 4"),
                        date = null,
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
                        date = null,
                        startTime = "10:00",
                        location = venue3
                    ),
                    CompetitionSession(
                        id = "dept_${deptCode}_coupe_f",
                        label = LocalizedText(fr = "Finales", en = "Finals"),
                        date = null,
                        startTime = "09:30",
                        location = venue1
                    )
                )
            )
        )
    }

    private fun buildRegionalCompetitions(countryCode: String): List<Competition> {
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
                        date = null,
                        startTime = "09:00",
                        location = "Institut National du Sport, Paris"
                    ),
                    CompetitionSession(
                        id = "reg_criterium_r2",
                        label = LocalizedText(fr = "Tour 2", en = "Round 2"),
                        date = null,
                        startTime = "09:00",
                        location = "Palais des Sports de Créteil"
                    ),
                    CompetitionSession(
                        id = "reg_criterium_r3",
                        label = LocalizedText(fr = "Tour 3", en = "Round 3"),
                        date = null,
                        startTime = "09:00",
                        location = "Aréna Cergy-Pontoise"
                    )
                )
            )
        )
    }

    private fun buildNationalCompetitions(countryCode: String): List<Competition> {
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
                        date = null,
                        startTime = "08:30",
                        location = "Halle Georges-Carpentier, Paris"
                    ),
                    CompetitionSession(
                        id = "nat_open_s2",
                        label = LocalizedText(fr = "Phase finale", en = "Finals stage"),
                        date = null,
                        startTime = "08:30",
                        location = "Palais des Sports de Lyon"
                    )
                )
            )
        )
    }

    private fun buildCorporateCompetitions(
        countryCode: String,
        departmentCode: String
    ): List<Competition> {
        // Static season snapshot from the Commission Corporative calendar:
        // http://idf.corpo.free.fr/Calcomp.pdf
        val sourceUrl = "http://idf.corpo.free.fr/Calcomp.pdf"
        val location = "Île-de-France (lieu à confirmer)"
        val startTime = "À confirmer / TBC"

        fun date(year: Int, month: Int, day: Int) = CalendarDate(year, month, day)

        fun session(
            competitionId: String,
            round: String,
            date: CalendarDate
        ) = CompetitionSession(
            id = "${competitionId}_$round",
            label = LocalizedText(round.replace('_', ' '), round.replace('_', ' ')),
            date = date,
            startTime = startTime,
            location = location
        )

        fun competition(
            id: String,
            titleFr: String,
            titleEn: String,
            formatFr: String,
            formatEn: String,
            gender: CompetitionGender,
            isIndividual: Boolean,
            sessions: List<CompetitionSession>,
            ageCategories: Set<AgeCategory> = setOf(AgeCategory.ALL_AGES)
        ) = Competition(
            id = id,
            sport = Sport.TABLE_TENNIS,
            type = CompetitionType.CORPORATE,
            ageCategories = ageCategories,
            countryCode = countryCode,
            departmentCode = departmentCode,
            leagueName = "Commission Corporative — Ligue Île-de-France",
            title = LocalizedText(titleFr, titleEn),
            format = LocalizedText(formatFr, formatEn),
            level = LocalizedText("Corpo Île-de-France", "Île-de-France corporate"),
            description = LocalizedText(
                "Calendrier officiel des épreuves corporatives d'Île-de-France pour la saison 2026-2027.",
                "Official Île-de-France corporate competition calendar for the 2026-2027 season."
            ),
            isIndividual = isIndividual,
            sessions = sessions,
            gender = gender,
            officialUrl = sourceUrl
        )

        val challengeLeclêt = "corpo_idf_challenge_leclet"
        val threePlayers = "corpo_idf_three_players"
        val sixPlayers = "corpo_idf_six_players"
        val coupe = "corpo_idf_coupe_and"
        val women = "corpo_idf_women"
        val veterans = "corpo_idf_veterans"
        val mixed = "corpo_idf_mixed"

        return listOf(
            competition(
                id = challengeLeclêt,
                titleFr = "Challenge LECLET",
                titleEn = "LECLET Challenge",
                formatFr = "Équipes • 6 journées",
                formatEn = "Teams • 6 matchdays",
                gender = CompetitionGender.MIXED,
                isIndividual = false,
                sessions = listOf(
                    session(challengeLeclêt, "J 1", date(2026, 11, 9)),
                    session(challengeLeclêt, "J 2", date(2027, 1, 4)),
                    session(challengeLeclêt, "J 3", date(2027, 2, 22)),
                    session(challengeLeclêt, "J 4", date(2027, 3, 8)),
                    session(challengeLeclêt, "J 5", date(2027, 4, 26)),
                    session(challengeLeclêt, "J 6 (Finales)", date(2027, 6, 7))
                )
            ),
            competition(
                id = threePlayers,
                titleFr = "Championnat à 3 joueurs",
                titleEn = "Three-player Championship",
                formatFr = "Équipes • 14 journées",
                formatEn = "Teams • 14 matchdays",
                gender = CompetitionGender.MIXED,
                isIndividual = false,
                sessions = listOf(
                    session(threePlayers, "J 01", date(2026, 9, 23)),
                    session(threePlayers, "J 02", date(2026, 9, 30)),
                    session(threePlayers, "J 03", date(2026, 10, 14)),
                    session(threePlayers, "J 04", date(2026, 11, 4)),
                    session(threePlayers, "J 05", date(2026, 11, 18)),
                    session(threePlayers, "J 06", date(2026, 12, 2)),
                    session(threePlayers, "J 07", date(2026, 12, 16)),
                    session(threePlayers, "J 08", date(2027, 1, 20)),
                    session(threePlayers, "J 09", date(2027, 2, 3)),
                    session(threePlayers, "J 10", date(2027, 3, 3)),
                    session(threePlayers, "J 11", date(2027, 3, 17)),
                    session(threePlayers, "J 12", date(2027, 3, 31)),
                    session(threePlayers, "J 13", date(2027, 4, 21)),
                    session(threePlayers, "J 14", date(2027, 5, 12))
                )
            ),
            competition(
                id = sixPlayers,
                titleFr = "Championnat à 6 joueurs",
                titleEn = "Six-player Championship",
                formatFr = "Équipes • 14 journées",
                formatEn = "Teams • 14 matchdays",
                gender = CompetitionGender.MIXED,
                isIndividual = false,
                sessions = listOf(
                    session(sixPlayers, "J 01", date(2026, 9, 22)),
                    session(sixPlayers, "J 02", date(2026, 9, 29)),
                    session(sixPlayers, "J 03", date(2026, 10, 13)),
                    session(sixPlayers, "J 04", date(2026, 11, 3)),
                    session(sixPlayers, "J 05", date(2026, 11, 17)),
                    session(sixPlayers, "J 06", date(2026, 12, 1)),
                    session(sixPlayers, "J 07", date(2026, 12, 15)),
                    session(sixPlayers, "J 08", date(2027, 1, 19)),
                    session(sixPlayers, "J 09", date(2027, 2, 2)),
                    session(sixPlayers, "J 10", date(2027, 3, 2)),
                    session(sixPlayers, "J 11", date(2027, 3, 16)),
                    session(sixPlayers, "J 12", date(2027, 3, 30)),
                    session(sixPlayers, "J 13", date(2027, 4, 20)),
                    session(sixPlayers, "J 14", date(2027, 5, 11))
                )
            ),
            competition(
                id = coupe,
                titleFr = "Coupe IdF Corpo AND",
                titleEn = "Île-de-France Corpo AND Cup",
                formatFr = "Équipes • 7 journées",
                formatEn = "Teams • 7 matchdays",
                gender = CompetitionGender.MIXED,
                isIndividual = false,
                sessions = listOf(
                    session(coupe, "J 1 mardi", date(2026, 10, 20)),
                    session(coupe, "J 1 mercredi", date(2026, 10, 21)),
                    session(coupe, "J 2 mardi", date(2026, 11, 10)),
                    session(coupe, "J 2 mercredi", date(2026, 11, 11)),
                    session(coupe, "J 3 mardi", date(2027, 1, 5)),
                    session(coupe, "J 3 mercredi", date(2027, 1, 6)),
                    session(coupe, "J 4 mardi", date(2027, 3, 9)),
                    session(coupe, "J 4 mercredi", date(2027, 3, 10)),
                    session(coupe, "J 5 mardi", date(2027, 5, 18)),
                    session(coupe, "J 5 mercredi", date(2027, 5, 19)),
                    session(coupe, "J 6 mardi", date(2027, 6, 1)),
                    session(coupe, "J 6 mercredi", date(2027, 6, 2)),
                    session(coupe, "J 7 mardi", date(2027, 6, 15)),
                    session(coupe, "J 7 mercredi", date(2027, 6, 16))
                )
            ),
            competition(
                id = women,
                titleFr = "Individuels féminins",
                titleEn = "Women's Individual Championship",
                formatFr = "Individuel • 8 journées",
                formatEn = "Individual • 8 rounds",
                gender = CompetitionGender.WOMEN,
                isIndividual = true,
                sessions = listOf(
                    session(women, "J 1", date(2026, 10, 8)),
                    session(women, "J 2", date(2026, 11, 19)),
                    session(women, "J 3", date(2026, 12, 10)),
                    session(women, "J 4 (1/2 finales)", date(2026, 12, 17)),
                    session(women, "J 5 (1/2 finales)", date(2027, 1, 14)),
                    session(women, "J 6", date(2027, 1, 28)),
                    session(women, "J 7", date(2027, 2, 25)),
                    session(women, "J 8", date(2027, 3, 11))
                )
            ),
            competition(
                id = veterans,
                titleFr = "Individuels vétérans, mixtes",
                titleEn = "Veterans Mixed Individuals",
                formatFr = "Individuel • 4 journées",
                formatEn = "Individual • 4 rounds",
                gender = CompetitionGender.MIXED,
                isIndividual = true,
                ageCategories = setOf(AgeCategory.VETERANS),
                sessions = listOf(
                    session(veterans, "J 1 lundi", date(2026, 10, 5)),
                    session(veterans, "J 1 mardi", date(2026, 10, 6)),
                    session(veterans, "J 2 lundi", date(2026, 12, 7)),
                    session(veterans, "J 2 mardi", date(2026, 12, 8)),
                    session(veterans, "J 3 lundi", date(2027, 1, 25)),
                    session(veterans, "J 3 mardi", date(2027, 1, 26)),
                    session(veterans, "J 4 lundi", date(2027, 4, 26)),
                    session(veterans, "J 4 mardi", date(2027, 4, 27))
                )
            ),
            competition(
                id = mixed,
                titleFr = "Individuels, mixtes",
                titleEn = "Mixed Individuals",
                formatFr = "Individuel • 4 journées et finales",
                formatEn = "Individual • 4 rounds and finals",
                gender = CompetitionGender.MIXED,
                isIndividual = true,
                sessions = listOf(
                    session(mixed, "J 1 lundi", date(2026, 11, 23)),
                    session(mixed, "J 1 mardi", date(2026, 11, 24)),
                    session(mixed, "J 2 lundi", date(2027, 1, 11)),
                    session(mixed, "J 2 mardi", date(2027, 1, 12)),
                    session(mixed, "J 3 lundi", date(2027, 3, 22)),
                    session(mixed, "J 3 mardi", date(2027, 3, 23)),
                    session(mixed, "J 4 lundi", date(2027, 5, 3)),
                    session(mixed, "J 4 mardi", date(2027, 5, 4)),
                    session(mixed, "Finales", date(2027, 5, 24))
                )
            )
        )
    }

    private fun buildNationalClubTournaments(countryCode: String): List<Competition> {
        data class ClubTournament(
            val id: String,
            val titleFr: String,
            val titleEn: String,
            val club: String,
            val departmentCode: String,
            val location: String,
            val date: CalendarDate?,
            val endDate: CalendarDate?,
            val url: String?
        )

        val tournaments = listOf(
            ClubTournament(
                id = "club_nat_levallois",
                titleFr = "Tournoi National de Levallois",
                titleEn = "Levallois National Tournament",
                club = "Levallois Sporting Club",
                departmentCode = "92",
                location = "Palais des sports Marcel-Cerdan, Levallois-Perret",
                date = null,
                endDate = null,
                url = "https://www.levallois-sporting-club.fr/"
            ),
            ClubTournament(
                id = "club_nat_acbb",
                titleFr = "Tournoi National de Boulogne-Billancourt",
                titleEn = "Boulogne-Billancourt National Tournament",
                club = "ACBB Tennis de Table",
                departmentCode = "92",
                location = "Gymnase Paul-Bert, Boulogne-Billancourt",
                date = null,
                endDate = null,
                url = "https://www.acbb.fr/"
            ),
            ClubTournament(
                id = "club_nat_saint_maur",
                titleFr = "Tournoi National de Saint-Maur",
                titleEn = "Saint-Maur National Tournament",
                club = "VGA Saint-Maur Tennis de Table",
                departmentCode = "94",
                location = "Complexe sportif Brossolette, Saint-Maur-des-Fossés",
                date = null,
                endDate = null,
                url = "https://www.vga.fr/"
            )
        )

        return tournaments.map { tournament ->
            Competition(
                id = tournament.id,
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.CLUB_NATIONAL,
                additionalTypes = setOf(CompetitionType.NATIONAL),
                countryCode = countryCode,
                departmentCode = tournament.departmentCode,
                leagueName = tournament.club,
                title = LocalizedText(tournament.titleFr, tournament.titleEn),
                format = LocalizedText(
                    "Individuel • tournoi sur 2 jours",
                    "Individual • 2-day tournament"
                ),
                level = LocalizedText("National", "National"),
                description = LocalizedText(
                    "Tournoi national organisé par un club. Utilisez Participer pour l'ajouter à votre calendrier ou Suivre pour recevoir ses dates sans vous y inscrire.",
                    "National tournament organized by a club. Use Participate to add it to your calendar or Follow to track its dates without joining."
                ),
                isIndividual = true,
                officialUrl = tournament.url,
                sessions = listOf(
                    CompetitionSession(
                        id = "${tournament.id}_main",
                        label = LocalizedText("Tournoi", "Tournament"),
                        date = tournament.date,
                        endDate = tournament.endDate,
                        startTime = "08:30",
                        location = tournament.location
                    )
                )
            )
        }
    }

    private fun buildIleDeFranceTournaments(countryCode: String): List<Competition> {
        data class RegionalTournament(
            val id: String,
            val titleFr: String,
            val titleEn: String,
            val club: String,
            val departmentCode: String,
            val location: String,
            val date: CalendarDate?,
            val endDate: CalendarDate?,
            val url: String? = null,
            val sourceUrl: String? = null,
            val level: String = "Île-de-France",
            val pendingApproval: Boolean = false
        )

        // Snapshot of the tournaments listed by tournois-ping.fr on 2 January 2027.
        val tournaments = listOf(
            RegionalTournament(
                id = "idf_tournament_saint_germain_2027",
                titleFr = "Tournoi régional de Saint-Germain-lès-Corbeil",
                titleEn = "Saint-Germain-lès-Corbeil regional tournament",
                club = "Saint-Germain-lès-Corbeil Tennis de Table",
                departmentCode = "91",
                location = "Gymnase Michael d'Almeida, chemin de Brie, 91250 Saint-Germain-lès-Corbeil",
                date = CalendarDate(2027, 1, 9),
                endDate = CalendarDate(2027, 1, 10),
                sourceUrl = "https://www.tournois-ping.fr/tournoi/3642-2-eme-tournoi-regional-saint-germain-les-corbeil",
                level = "Régional"
            ),
            RegionalTournament(
                id = "idf_tournament_noisy_2027",
                titleFr = "Tournoi national de Noisy-le-Grand",
                titleEn = "Noisy-le-Grand national tournament",
                club = "Noisy-le-Grand Tennis de Table",
                departmentCode = "93",
                location = "Gymnase Louison Bobet, 7 rue de l'Université, 93160 Noisy-le-Grand",
                date = CalendarDate(2027, 1, 9),
                endDate = CalendarDate(2027, 1, 10),
                sourceUrl = "https://www.tournois-ping.fr/tournoi/3703-tournoi-national-de-noisy-le-grand-tennis-de-table-2027",
                level = "National B"
            ),
            RegionalTournament(
                id = "idf_tournament_pontault_2027",
                titleFr = "Tournoi national Élisabeth Nunes Hippel de Pontault-Combault",
                titleEn = "Pontault-Combault Élisabeth Nunes Hippel national tournament",
                club = "UMS TT Pontault-Combault",
                departmentCode = "77",
                location = "Gymnase Boisramé, 85 avenue Charles Rouxel, 77340 Pontault-Combault",
                date = CalendarDate(2027, 1, 9),
                endDate = CalendarDate(2027, 1, 10),
                sourceUrl = "https://www.tournois-ping.fr/tournoi/3718-tournoi-national-b-elisabeth-nunes-hippel-de-l-ums-tt-pontault-combault",
                level = "National B"
            ),
            RegionalTournament(
                id = "idf_tournament_cd93_2027",
                titleFr = "Tournoi national du CD93TT",
                titleEn = "CD93TT national tournament",
                club = "Comité départemental de Seine-Saint-Denis",
                departmentCode = "93",
                location = "Salle La Raquette, parc des Sports Auguste-Delaune, 93200 Saint-Denis",
                date = CalendarDate(2027, 2, 13),
                endDate = CalendarDate(2027, 2, 14),
                sourceUrl = "https://www.tournois-ping.fr/tournoi/3738-tournoi-national-b-du-cd93tt",
                level = "National B"
            ),
            RegionalTournament(
                id = "idf_tournament_villiers_2027",
                titleFr = "Tournoi national de Villiers-sur-Marne",
                titleEn = "Villiers-sur-Marne national tournament",
                club = "ES Villiers Tennis de Table",
                departmentCode = "94",
                location = "Gymnase Yves Querlier, chemin des Rompus, 94350 Villiers-sur-Marne",
                date = CalendarDate(2027, 2, 20),
                endDate = CalendarDate(2027, 2, 21),
                sourceUrl = "https://www.tournois-ping.fr/tournoi/3693-tournoi-national-es-villiers-tennis-de-table",
                level = "National B"
            ),
            RegionalTournament(
                id = "idf_tournament_chelles_2027",
                titleFr = "Tournoi national de Chelles",
                titleEn = "Chelles national tournament",
                club = "Chelles Tennis de Table",
                departmentCode = "77",
                location = "Gymnase Julien Marquay, avenue du Grand Cerf, 77500 Chelles",
                date = CalendarDate(2027, 2, 20),
                endDate = CalendarDate(2027, 2, 21),
                sourceUrl = "https://www.tournois-ping.fr/tournoi/3698-chelles-tennis-de-table",
                level = "National B"
            ),
            RegionalTournament(
                id = "idf_tournament_sceaux",
                titleFr = "Tournoi de Sceaux 2027",
                titleEn = "Sceaux 2027 Tournament",
                club = "Club de Sceaux Tennis de Table",
                departmentCode = "92",
                location = "Gymnase des Blagis, 26 bis avenue Jean-Jaurès, 92330 Sceaux",
                date = CalendarDate(2027, 2, 20),
                endDate = CalendarDate(2027, 2, 21),
                sourceUrl = "https://www.tournois-ping.fr/tournoi/1000001-1er-tournoi-national-b-de-sceaux-t-t",
                level = "National B",
                pendingApproval = true
            ),
            RegionalTournament(
                id = "idf_tournament_pussay_2027",
                titleFr = "Tournoi national de Pussay",
                titleEn = "Pussay national tournament",
                club = "Angerville-Pussay Tennis de Table",
                departmentCode = "91",
                location = "Gymnase Gaston Pommereau, 12 chemin de Monnerville, 91740 Pussay",
                date = CalendarDate(2027, 3, 20),
                endDate = CalendarDate(2027, 3, 21),
                sourceUrl = "https://www.tournois-ping.fr/tournoi/3673-tournoi-national-b-pussay",
                level = "National B"
            ),
            RegionalTournament(
                id = "idf_tournament_levallois",
                titleFr = "Tournoi de Levallois",
                titleEn = "Levallois Tournament",
                club = "Levallois Sporting Club",
                departmentCode = "92",
                location = "Levallois-Perret (Hauts-de-Seine)",
                date = null,
                endDate = null,
                url = "https://www.levallois-sporting-club.fr/"
            ),
            RegionalTournament(
                id = "idf_tournament_acbb",
                titleFr = "Tournoi de Boulogne-Billancourt",
                titleEn = "Boulogne-Billancourt Tournament",
                club = "ACBB Tennis de Table",
                departmentCode = "92",
                location = "Boulogne-Billancourt (Hauts-de-Seine)",
                date = null,
                endDate = null,
                url = "https://www.acbb.fr/"
            ),
            RegionalTournament(
                id = "idf_tournament_saint_maur",
                titleFr = "Tournoi de Saint-Maur",
                titleEn = "Saint-Maur Tournament",
                club = "VGA Saint-Maur Tennis de Table",
                departmentCode = "94",
                location = "Saint-Maur-des-Fossés (Val-de-Marne)",
                date = null,
                endDate = null,
                url = "https://www.vga.fr/"
            )
        )

        val ffttApprovals = mapOf(
            "idf_tournament_saint_germain_2027" to "2596/2026-R",
            "idf_tournament_noisy_2027" to "2653/2026-B",
            "idf_tournament_pontault_2027" to "2656/2026-B",
            "idf_tournament_cd93_2027" to "2680/2026-B",
            "idf_tournament_villiers_2027" to "2662/2026-B",
            "idf_tournament_chelles_2027" to "2667/2026-B",
            "idf_tournament_pussay_2027" to "2684/2026-B"
        )
        return tournaments.map { tournament ->
            val ffttApproval = ffttApprovals[tournament.id]
            Competition(
                id = tournament.id,
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.ILE_DE_FRANCE,
                additionalTypes = when (tournament.level) {
                    "National B" -> setOf(CompetitionType.NATIONAL)
                    "Régional" -> setOf(CompetitionType.REGIONAL)
                    else -> emptySet()
                },
                countryCode = countryCode,
                departmentCode = tournament.departmentCode,
                leagueName = tournament.club,
                title = LocalizedText(tournament.titleFr, tournament.titleEn),
                format = LocalizedText(
                    "Individuel • tournoi sur 2 jours",
                    "Individual • 2-day tournament"
                ),
                level = if (tournament.level == "Régional") {
                    LocalizedText("Régional", "Regional")
                } else {
                    LocalizedText(tournament.level, tournament.level)
                },
                description = if (ffttApproval != null) {
                    LocalizedText(
                        "Homologation FFTT : $ffttApproval. Vérifiez les informations auprès de l'organisateur.",
                        "FFTT approval: $ffttApproval. Check the details with the organizer."
                    )
                } else if (tournament.pendingApproval) {
                    LocalizedText(
                        "Homologation à confirmer. Consultez la source pour les informations à jour.",
                        "Approval pending. Check the source for up-to-date information."
                    )
                } else {
                    LocalizedText(
                        "Consultez la source pour les informations à jour.",
                        "Check the source for up-to-date information."
                    )
                },
                isIndividual = true,
                sessions = listOf(
                    CompetitionSession(
                        id = "${tournament.id}_main",
                        label = LocalizedText("Tournoi", "Tournament"),
                        date = tournament.date,
                        endDate = tournament.endDate,
                        startTime = if (tournament.sourceUrl != null) "" else "08:30",
                        location = tournament.location
                    )
                ),
                officialUrl = tournament.url ?: ffttApproval?.let { "https://malicence.fftt.com/consultation/tournois" },
                sourceUrl = tournament.sourceUrl
            )
        }
    }

    private fun buildFriendlyCompetitions(
        countryCode: String,
        departmentCode: String?
    ): List<Competition> {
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
                        date = null,
                        startTime = "20:00",
                        location = clubLabel
                    ),
                    CompetitionSession(
                        id = "friendly_night_2",
                        label = LocalizedText(fr = "Soirée 2", en = "Evening 2"),
                        date = null,
                        startTime = "20:00",
                        location = clubLabel
                    )
                )
            )
        )
    }
}
