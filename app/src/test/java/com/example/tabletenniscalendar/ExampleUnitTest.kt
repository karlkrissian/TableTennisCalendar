package com.example.tabletenniscalendar

import com.example.tabletenniscalendar.data.CalendarDate
import com.example.tabletenniscalendar.data.CompetitionType
import com.example.tabletenniscalendar.data.FakeLeagueCompetitionRepository
import com.example.tabletenniscalendar.data.GameScore
import com.example.tabletenniscalendar.data.MatchNote
import com.example.tabletenniscalendar.data.MatchPlayer
import com.example.tabletenniscalendar.data.MatchPlayerDetails
import com.example.tabletenniscalendar.data.MatchPlayerRole
import com.example.tabletenniscalendar.data.OpponentHandedness
import com.example.tabletenniscalendar.data.Sport
import com.example.tabletenniscalendar.data.isDateOnlyTournamentSession
import com.example.tabletenniscalendar.data.isUndatedExampleSession
import com.example.tabletenniscalendar.data.player
import com.example.tabletenniscalendar.data.toMatchPlayer
import com.example.tabletenniscalendar.data.withPlayer
import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }
}

class MatchPlayerTest {
    @Test
    fun favoriteCanBeAppliedToEachRoleWithoutChangingOtherPlayers() {
        val original = MatchNote(
            isDoubles = true,
            opponentName = "Martin",
            opponentFirstName = "Paul",
            opponentRanking = "12",
            secondOpponentName = "Durand",
            partnerName = "Bernard",
            rubberType = "legacy",
            scores = listOf(GameScore("11", "5"))
        )
        val favorite = MatchPlayer(
            profileId = "favorite",
            name = "Dupont",
            firstName = "Camille",
            details = MatchPlayerDetails(ranking = "14", handedness = OpponentHandedness.LEFT)
        )
        assertEquals(favorite, favorite.toProfile().toMatchPlayer())
        assertEquals("Camille Dupont", favorite.displayName())

        MatchPlayerRole.entries.forEach { role ->
            val updated = original.withPlayer(role, favorite)
            assertEquals(favorite, updated.player(role))
            MatchPlayerRole.entries.filter { it != role }.forEach { other ->
                assertEquals(original.player(other), updated.player(other))
            }
            assertEquals(original.scores, updated.scores)
            assertEquals("legacy", updated.rubberType)
        }
    }
}

class UnknownCompetitionDatesTest {
    private val repository = FakeLeagueCompetitionRepository()

    @Test
    fun exampleSessionsKeepTheirIdsButHaveNoCalendarDates() {
        val competitions = repository.getCompetitions(
            sports = setOf(Sport.TABLE_TENNIS),
            types = CompetitionType.entries.toSet(),
            countryCode = "FR",
            departmentCode = "94"
        )
        val unknown = competitions.flatMap { it.sessions }.filter { it.date == null }
        val expected = setOf(
            "dept_94_criterium_r1", "dept_94_criterium_r2", "dept_94_criterium_r3", "dept_94_criterium_r4",
            "dept_94_eq_j1", "dept_94_eq_j2", "dept_94_eq_j3", "dept_94_eq_j4",
            "dept_94_coupe_q", "dept_94_coupe_f",
            "reg_criterium_r1", "reg_criterium_r2", "reg_criterium_r3",
            "nat_open_s1", "nat_open_s2",
            "club_nat_levallois_main", "club_nat_acbb_main", "club_nat_saint_maur_main",
            "idf_tournament_levallois_main", "idf_tournament_acbb_main", "idf_tournament_saint_maur_main",
            "friendly_night_1", "friendly_night_2"
        )
        assertEquals(expected, unknown.map { it.id }.toSet())
        val date = CalendarDate(2027, 2, 6)
        unknown.forEach {
            assertNull(it.endDate)
            assertNull(it.formattedDateRange())
            assertFalse(it.occursOn(date))
            assertFalse(it.occursIn(date.yearMonth))
            assertTrue(isUndatedExampleSession(it.id))
        }
        val sceaux = competitions.single { it.id == "idf_tournament_sceaux" }.sessions.single()
        assertEquals(CalendarDate(2027, 2, 20), sceaux.date)
        assertFalse(isUndatedExampleSession(sceaux.id))
    }

    @Test
    fun undatedTournamentsAreHiddenWithoutRemovingTheirData() {
        val competitions = repository.getCompetitions(
            sports = setOf(Sport.TABLE_TENNIS),
            types = CompetitionType.entries.toSet(),
            countryCode = "FR",
            departmentCode = "94"
        )
        val hidden = competitions.filterNot { it.isVisibleInCatalog() }
        assertEquals(
            setOf(
                "club_nat_levallois", "club_nat_acbb", "club_nat_saint_maur",
                "idf_tournament_levallois", "idf_tournament_acbb", "idf_tournament_saint_maur",
                "friendly_night_series"
            ),
            hidden.map { it.id }.toSet()
        )
        val tournament = hidden.first()
        assertTrue(tournament.sessions.isNotEmpty())
        assertTrue(
            tournament.copy(
                sessions = listOf(tournament.sessions.first().copy(date = CalendarDate(2027, 5, 1)))
            ).isVisibleInCatalog()
        )
        assertTrue(competitions.single { it.id == "idf_tournament_sceaux" }.isVisibleInCatalog())
        assertTrue(competitions.single { it.id == "reg_criterium" }.isVisibleInCatalog())
    }

    @Test
    fun fixedDepartmentalDatesAreKeptAndTheirRemindersAreNotBlocked() {
        for (department in listOf("75", "92")) {
            val competitions = repository.getCompetitions(
                sports = setOf(Sport.TABLE_TENNIS),
                types = setOf(CompetitionType.DEPARTMENTAL),
                countryCode = "FR",
                departmentCode = department
            )
            val sessions = competitions.flatMap { it.sessions }
            assertTrue(sessions.isNotEmpty())
            assertTrue(sessions.all { it.date != null })
            assertTrue(sessions.none { isUndatedExampleSession(it.id) })
        }
    }

    @Test
    fun nationalAndRegionalSelectionsIncludeMatchingTournamentsWithoutDuplicates() {
        fun competitions(vararg types: CompetitionType) = repository.getCompetitions(
            sports = setOf(Sport.TABLE_TENNIS),
            types = types.toSet(),
            countryCode = "FR",
            departmentCode = null
        )

        val national = competitions(CompetitionType.NATIONAL).associateBy { it.id }
        val regional = competitions(CompetitionType.REGIONAL).associateBy { it.id }
        val nationalClub = national.getValue("fftt_2027_2643_2026_b")
        val nationalIdf = national.getValue("idf_tournament_noisy_2027")
        val regionalClub = regional.getValue("fftt_2027_2609_2026_r")
        val regionalIdf = regional.getValue("idf_tournament_saint_germain_2027")
        assertTrue(nationalClub.matchesType(CompetitionType.CLUB_NATIONAL))
        assertTrue(nationalIdf.matchesType(CompetitionType.ILE_DE_FRANCE))
        assertTrue(regionalClub.matchesType(CompetitionType.CLUB_NATIONAL))
        assertTrue(regionalIdf.matchesType(CompetitionType.ILE_DE_FRANCE))
        assertTrue(national.getValue("idf_tournament_sceaux").matchesType(CompetitionType.NATIONAL))
        assertFalse(nationalClub.matchesType(CompetitionType.REGIONAL))
        assertFalse(regionalIdf.matchesType(CompetitionType.NATIONAL))
        assertFalse("fftt_2027_2659_2026_i" in national)
        assertFalse("fftt_2027_2677_2026_d" in regional)
        assertFalse("idf_tournament_levallois" in national)

        val allTypes = competitions(
            CompetitionType.NATIONAL, CompetitionType.REGIONAL,
            CompetitionType.CLUB_NATIONAL, CompetitionType.ILE_DE_FRANCE
        )
        assertEquals(allTypes.size, allTypes.map { it.id }.toSet().size)
        allTypes.filter { it.matchesType(CompetitionType.NATIONAL) }.forEach { assertEquals(it, national[it.id]) }
        allTypes.filter { it.matchesType(CompetitionType.REGIONAL) }.forEach { assertEquals(it, regional[it.id]) }
        assertEquals(nationalClub, allTypes.single { it.id == nationalClub.id })
        assertEquals(regionalIdf, allTypes.single { it.id == regionalIdf.id })
        assertEquals(nationalIdf.sessions.single().id, allTypes.single { it.id == nationalIdf.id }.sessions.single().id)
        assertFalse(allTypes.single { it.id == "fftt_2027_2659_2026_i" }.matchesType(CompetitionType.NATIONAL))
        assertFalse(allTypes.single { it.id == "fftt_2027_2677_2026_d" }.matchesType(CompetitionType.REGIONAL))
    }

    @Test
    fun ffttExportIsIncludedWithoutDuplicatingIleDeFranceTournaments() {
        val competitions = repository.getCompetitions(
            sports = setOf(Sport.TABLE_TENNIS),
            types = setOf(CompetitionType.CLUB_NATIONAL, CompetitionType.ILE_DE_FRANCE),
            countryCode = "FR",
            departmentCode = null
        )
        val fftt = competitions.filter { it.description.fr.startsWith("Homologation FFTT : ") }
        val codes = fftt.map { it.description.fr.substringAfter("Homologation FFTT : ").substringBefore('.') }
        val expectedCodes = setOf(
            "2643/2026-B", "2644/2026-B", "2609/2026-R", "2619/2026-R", "2686/2026-R",
            "2631/2026-B", "2613/2026-B", "2679/2026-B", "2652/2026-B", "2645/2026-B",
            "2646/2026-B", "2653/2026-B", "2656/2026-B", "2678/2026-B", "2510/2025-R",
            "2596/2026-R", "2649/2026-R", "2507/2025-R", "2654/2026-B", "2639/2026-B",
            "2680/2026-B", "2678/2026-R", "2677/2026-D", "2661/2026-B", "2659/2026-I",
            "2681/2026-B", "2662/2026-B", "2667/2026-B", "2673/2026-B", "2660/2026-B",
            "2663/2026-B", "2676/2026-B", "2674/2026-B", "2675/2026-B", "2624/2026-R",
            "2632/2026-R", "2687/2026-R", "2665/2026-B", "2664/2026-B", "2669/2026-B",
            "2682/2026-B", "2683/2026-B", "2625/2026-R", "2672/2026-R", "2684/2026-B",
            "2648/2026-R", "2685/2026-B", "2677/2026-I", "2582/2026-R", "2670/2026-R",
            "2557/2026-R", "2595/2026-R"
        )
        assertEquals(expectedCodes, codes.toSet())
        assertEquals(expectedCodes.size, codes.size)
        assertEquals(competitions.size, competitions.map { it.id }.toSet().size)
        assertEquals(competitions.flatMap { it.sessions }.size, competitions.flatMap { it.sessions }.map { it.id }.toSet().size)
        fftt.forEach { competition ->
            val session = competition.sessions.single()
            assertNotNull(session.date)
            assertTrue(session.startTime.isBlank())
            assertTrue(isDateOnlyTournamentSession(session.id))
            assertTrue(competition.isVisibleInCatalog())
            val code = competition.description.fr.substringAfter("Homologation FFTT : ").substringBefore('.')
            assertEquals(code.endsWith("-B"), competition.matchesType(CompetitionType.NATIONAL))
            assertEquals(code.endsWith("-R"), competition.matchesType(CompetitionType.REGIONAL))
        }
        val byCode = fftt.associateBy { it.description.fr.substringAfter("Homologation FFTT : ").substringBefore('.') }
        assertEquals("Départemental", byCode.getValue("2677/2026-D").level.fr)
        assertEquals("International", byCode.getValue("2659/2026-I").level.fr)
        assertEquals("Régional", byCode.getValue("2510/2025-R").level.fr)
        val cognac = byCode.getValue("2677/2026-I").sessions.single()
        assertEquals(CalendarDate(2027, 3, 27), cognac.date)
        assertEquals(CalendarDate(2027, 3, 29), cognac.endDate)
        val cirieres = byCode.getValue("2677/2026-D").sessions.single()
        assertEquals(CalendarDate(2027, 2, 19), cirieres.date)
        assertNull(cirieres.endDate)
        assertEquals("idf_tournament_chelles_2027", byCode.getValue("2667/2026-B").id)
        assertEquals("idf_tournament_pussay_2027", byCode.getValue("2684/2026-B").id)
    }

    @Test
    fun announcedIleDeFranceTournamentsHaveSourcedDatesAndNoInventedTimes() {
        val competitions = repository.getCompetitions(
            sports = setOf(Sport.TABLE_TENNIS),
            types = setOf(CompetitionType.ILE_DE_FRANCE),
            countryCode = "FR",
            departmentCode = null
        )
        val expected = mapOf(
            "idf_tournament_saint_germain_2027" to Triple("91", CalendarDate(2027, 1, 9), CalendarDate(2027, 1, 10)),
            "idf_tournament_noisy_2027" to Triple("93", CalendarDate(2027, 1, 9), CalendarDate(2027, 1, 10)),
            "idf_tournament_pontault_2027" to Triple("77", CalendarDate(2027, 1, 9), CalendarDate(2027, 1, 10)),
            "idf_tournament_cd93_2027" to Triple("93", CalendarDate(2027, 2, 13), CalendarDate(2027, 2, 14)),
            "idf_tournament_villiers_2027" to Triple("94", CalendarDate(2027, 2, 20), CalendarDate(2027, 2, 21)),
            "idf_tournament_chelles_2027" to Triple("77", CalendarDate(2027, 2, 20), CalendarDate(2027, 2, 21)),
            "idf_tournament_sceaux" to Triple("92", CalendarDate(2027, 2, 20), CalendarDate(2027, 2, 21)),
            "idf_tournament_pussay_2027" to Triple("91", CalendarDate(2027, 3, 20), CalendarDate(2027, 3, 21))
        )
        val sourced = competitions.filter { it.sourceUrl != null }.associateBy { it.id }
        assertEquals(expected.keys, sourced.keys)
        expected.forEach { (id, details) ->
            val competition = sourced.getValue(id)
            val session = competition.sessions.single()
            assertEquals(details.first, competition.departmentCode)
            assertEquals(details.second, session.date)
            assertEquals(details.third, session.endDate)
            assertTrue(session.occursOn(details.second))
            assertTrue(session.occursOn(details.third))
            assertTrue(session.startTime.isBlank())
            assertTrue(competition.sourceUrl.orEmpty().startsWith("https://www.tournois-ping.fr/tournoi/"))
            assertTrue(isDateOnlyTournamentSession(session.id))
            assertFalse(isUndatedExampleSession(session.id))
        }
        assertEquals("idf_tournament_sceaux_main", sourced.getValue("idf_tournament_sceaux").sessions.single().id)
        assertFalse(isDateOnlyTournamentSession("dept_92_criterium_r1_0"))
        assertTrue(sourced.getValue("idf_tournament_sceaux").description.fr.contains("Homologation à confirmer"))
        for (id in listOf("idf_tournament_chelles_2027", "idf_tournament_pussay_2027")) {
            assertTrue(sourced.getValue(id).description.fr.contains("Homologation FFTT :"))
            assertEquals("https://malicence.fftt.com/consultation/tournois", sourced.getValue(id).officialUrl)
        }
    }
}