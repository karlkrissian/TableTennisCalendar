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

        if (CompetitionType.CLUB_NATIONAL in types) {
            result += buildNationalClubTournaments(countryCode)
        }

        if (CompetitionType.ILE_DE_FRANCE in types) {
            result += buildIleDeFranceTournaments(countryCode)
        }

        if (CompetitionType.CORPORATE in types && departmentCode == "92") {
            result += buildCorporateCompetitions(countryCode)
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

    private fun buildCorporateCompetitions(countryCode: String): List<Competition> {
        val next = referenceDate.yearMonth.plusMonths(1)
        val next2 = referenceDate.yearMonth.plusMonths(2)
        val sessions = { prefix: String ->
            listOf(
                CompetitionSession(
                    id = "${prefix}_j1",
                    label = LocalizedText("Journée 1", "Matchday 1"),
                    date = dayIn(next, 8),
                    startTime = "19:30",
                    location = "Gymnase départemental des Hauts-de-Seine"
                ),
                CompetitionSession(
                    id = "${prefix}_j2",
                    label = LocalizedText("Journée 2", "Matchday 2"),
                    date = dayIn(next2, 12),
                    startTime = "19:30",
                    location = "Gymnase départemental des Hauts-de-Seine"
                )
            )
        }

        fun competition(
            id: String,
            titleFr: String,
            titleEn: String,
            gender: CompetitionGender,
            descriptionFr: String,
            descriptionEn: String
        ) = Competition(
            id = id,
            sport = Sport.TABLE_TENNIS,
            type = CompetitionType.CORPORATE,
            ageCategories = setOf(AgeCategory.ALL_AGES),
            countryCode = countryCode,
            departmentCode = "92",
            leagueName = "Corpo Tennis de Table des Hauts-de-Seine",
            title = LocalizedText(titleFr, titleEn),
            format = LocalizedText("Équipes • 2 journées", "Teams • 2 matchdays"),
            level = LocalizedText("Corpo 92", "Hauts-de-Seine corporate league"),
            description = LocalizedText(descriptionFr, descriptionEn),
            isIndividual = false,
            sessions = sessions(id),
            gender = gender
        )

        return listOf(
            competition(
                id = "corpo_92_men",
                titleFr = "Championnat Corpo 92 — Masculin",
                titleEn = "Hauts-de-Seine Corporate League — Men",
                gender = CompetitionGender.MEN,
                descriptionFr = "Compétition corpo départementale réservée aux équipes masculines.",
                descriptionEn = "Departmental corporate competition for men's teams."
            ),
            competition(
                id = "corpo_92_women",
                titleFr = "Championnat Corpo 92 — Féminin",
                titleEn = "Hauts-de-Seine Corporate League — Women",
                gender = CompetitionGender.WOMEN,
                descriptionFr = "Compétition corpo départementale réservée aux équipes féminines.",
                descriptionEn = "Departmental corporate competition for women's teams."
            ),
            competition(
                id = "corpo_92_mixed",
                titleFr = "Championnat Corpo 92 — Mixte",
                titleEn = "Hauts-de-Seine Corporate League — Mixed",
                gender = CompetitionGender.MIXED,
                descriptionFr = "Compétition corpo départementale ouverte aux équipes mixtes.",
                descriptionEn = "Departmental corporate competition for mixed teams."
            )
        )
    }

    private fun buildNationalClubTournaments(countryCode: String): List<Competition> {
        // Static snapshot based on the FFTT tournament search page:
        // https://monclub.fftt.com/tournaments/search
        val next = referenceDate.yearMonth.plusMonths(1)
        val next2 = referenceDate.yearMonth.plusMonths(2)
        val next3 = referenceDate.yearMonth.plusMonths(3)

        data class ClubTournament(
            val id: String,
            val titleFr: String,
            val titleEn: String,
            val club: String,
            val departmentCode: String,
            val location: String,
            val date: CalendarDate,
            val endDate: CalendarDate,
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
                date = dayIn(next, 6),
                endDate = dayIn(next, 7),
                url = "https://www.levallois-sporting-club.fr/"
            ),
            ClubTournament(
                id = "club_nat_acbb",
                titleFr = "Tournoi National de Boulogne-Billancourt",
                titleEn = "Boulogne-Billancourt National Tournament",
                club = "ACBB Tennis de Table",
                departmentCode = "92",
                location = "Gymnase Paul-Bert, Boulogne-Billancourt",
                date = dayIn(next2, 17),
                endDate = dayIn(next2, 18),
                url = "https://www.acbb.fr/"
            ),
            ClubTournament(
                id = "club_nat_saint_maur",
                titleFr = "Tournoi National de Saint-Maur",
                titleEn = "Saint-Maur National Tournament",
                club = "VGA Saint-Maur Tennis de Table",
                departmentCode = "94",
                location = "Complexe sportif Brossolette, Saint-Maur-des-Fossés",
                date = dayIn(next3, 10),
                endDate = dayIn(next3, 11),
                url = "https://www.vga.fr/"
            )
        )

        return tournaments.map { tournament ->
            Competition(
                id = tournament.id,
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.CLUB_NATIONAL,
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
        val next = referenceDate.yearMonth.plusMonths(1)
        val next2 = referenceDate.yearMonth.plusMonths(2)
        val next3 = referenceDate.yearMonth.plusMonths(3)
        val ffttTournamentSearchUrl = "https://monclub.fftt.com/tournaments/search"

        data class RegionalTournament(
            val id: String,
            val titleFr: String,
            val titleEn: String,
            val club: String,
            val departmentCode: String,
            val location: String,
            val date: CalendarDate,
            val endDate: CalendarDate,
            val url: String
        )

        val tournaments = listOf(
            RegionalTournament(
                id = "idf_tournament_sceaux",
                titleFr = "Tournoi de Sceaux 2027",
                titleEn = "Sceaux 2027 Tournament",
                club = "Club de Sceaux Tennis de Table",
                departmentCode = "92",
                location = "Sceaux (Hauts-de-Seine)",
                date = CalendarDate(2027, 2, 20),
                endDate = CalendarDate(2027, 2, 21),
                url = ffttTournamentSearchUrl
            ),
            RegionalTournament(
                id = "idf_tournament_levallois",
                titleFr = "Tournoi de Levallois",
                titleEn = "Levallois Tournament",
                club = "Levallois Sporting Club",
                departmentCode = "92",
                location = "Levallois-Perret (Hauts-de-Seine)",
                date = dayIn(next, 6),
                endDate = dayIn(next, 7),
                url = "https://www.levallois-sporting-club.fr/"
            ),
            RegionalTournament(
                id = "idf_tournament_acbb",
                titleFr = "Tournoi de Boulogne-Billancourt",
                titleEn = "Boulogne-Billancourt Tournament",
                club = "ACBB Tennis de Table",
                departmentCode = "92",
                location = "Boulogne-Billancourt (Hauts-de-Seine)",
                date = dayIn(next2, 17),
                endDate = dayIn(next2, 18),
                url = "https://www.acbb.fr/"
            ),
            RegionalTournament(
                id = "idf_tournament_saint_maur",
                titleFr = "Tournoi de Saint-Maur",
                titleEn = "Saint-Maur Tournament",
                club = "VGA Saint-Maur Tennis de Table",
                departmentCode = "94",
                location = "Saint-Maur-des-Fossés (Val-de-Marne)",
                date = dayIn(next3, 10),
                endDate = dayIn(next3, 11),
                url = "https://www.vga.fr/"
            )
        )

        return tournaments.map { tournament ->
            Competition(
                id = tournament.id,
                sport = Sport.TABLE_TENNIS,
                type = CompetitionType.ILE_DE_FRANCE,
                countryCode = countryCode,
                departmentCode = tournament.departmentCode,
                leagueName = tournament.club,
                title = LocalizedText(tournament.titleFr, tournament.titleEn),
                format = LocalizedText(
                    "Individuel • tournoi sur 2 jours",
                    "Individual • 2-day tournament"
                ),
                level = LocalizedText("Île-de-France", "Île-de-France"),
                description = LocalizedText(
                    "Tournoi organisé par un club francilien. Utilisez Participer pour l’ajouter au calendrier ou Suivre pour recevoir ses dates.",
                    "Tournament organized by an Île-de-France club. Use Participate to add it to the calendar or Follow to track its dates."
                ),
                isIndividual = true,
                sessions = listOf(
                    CompetitionSession(
                        id = "${tournament.id}_main",
                        label = LocalizedText("Tournoi", "Tournament"),
                        date = tournament.date,
                        endDate = tournament.endDate,
                        startTime = "08:30",
                        location = tournament.location
                    )
                ),
                officialUrl = tournament.url
            )
        }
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
