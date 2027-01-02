package com.example.tabletenniscalendar.data

import androidx.annotation.StringRes
import com.example.tabletenniscalendar.R
import java.util.Locale

/**
 * Bilingual text holder so sample competition details read naturally in French and English.
 * Replace with backend-localized strings when connecting to a live league API.
 */
data class LocalizedText(
    val fr: String,
    val en: String
) {
    fun resolve(language: AppLanguage): String = when (language) {
        AppLanguage.FRENCH -> fr
        AppLanguage.ENGLISH -> en
    }
}

/**
 * Scope / type of competition a user can choose to participate in.
 * Competitions with [requiresDepartment] = true are sourced from the user's selected department league.
 */
enum class CompetitionType(
    @param:StringRes val labelRes: Int,
    val requiresDepartment: Boolean = false
) {
    INTERNATIONAL(R.string.type_international),
    NATIONAL(R.string.type_national),
    REGIONAL(R.string.type_regional),
    DEPARTMENTAL(R.string.type_departmental, requiresDepartment = true),
    CORPORATE(R.string.type_corporate, requiresDepartment = true),
    CLUB_NATIONAL(R.string.type_club_national),
    ILE_DE_FRANCE(R.string.type_ile_de_france),
    FRIENDLY(R.string.type_friendly);

    companion object {
        fun fromName(name: String?): CompetitionType? =
            entries.firstOrNull { it.name == name }
    }
}

enum class CompetitionGender {
    MEN,
    WOMEN,
    MIXED
}

enum class PlayerGender(@param:StringRes val labelRes: Int) {
    MEN(R.string.gender_men),
    WOMEN(R.string.gender_women);

    companion object {
        fun fromName(name: String?): PlayerGender? =
            entries.firstOrNull { it.name == name }
    }
}

/**
 * Broad age group used to filter competitions and their calendar dates.
 */
enum class AgeCategory(@param:StringRes val labelRes: Int) {
    ALL_AGES(R.string.age_all),
    YOUTH(R.string.age_youth),
    JUNIORS(R.string.age_juniors),
    SENIORS(R.string.age_seniors),
    VETERANS(R.string.age_veterans);

    companion object {
        fun fromName(name: String?): AgeCategory? =
            entries.firstOrNull { it.name == name }
    }
}

/**
 * A single scheduled calendar date (round / matchday) belonging to a [Competition].
 */
data class CompetitionSession(
    val id: String,
    val label: LocalizedText,
    val date: CalendarDate?,
    val endDate: CalendarDate? = null,
    val startTime: String,
    val location: String
) {
    fun occursOn(targetDate: CalendarDate): Boolean {
        val date = date ?: return false
        val lastDate = endDate ?: date
        return targetDate >= date && targetDate <= lastDate
    }

    fun occursIn(yearMonth: CalendarYearMonth): Boolean {
        val date = date ?: return false
        val startYm = date.yearMonth
        val endYm = (endDate ?: date).yearMonth
        return yearMonth >= startYm && yearMonth <= endYm
    }

    fun formattedDateRange(locale: Locale = AppLanguage.DEFAULT.locale): String? {
        val date = date ?: return null
        val last = endDate
        return if (last != null && last != date) {
            "${date.formatShort(locale)} - ${last.formatShort(locale)}"
        } else {
            date.formatShort(locale)
        }
    }
}

/**
 * Represents a table tennis (or future sport) competition that can span multiple [sessions].
 */
data class Competition(
    val id: String,
    val sport: Sport,
    val type: CompetitionType,
    val ageCategories: Set<AgeCategory> = setOf(AgeCategory.ALL_AGES),
    val countryCode: String,
    val departmentCode: String? = null,
    val leagueName: String,
    val title: LocalizedText,
    val format: LocalizedText,
    val level: LocalizedText,
    val rankingCoefficient: Double? = null,
    val description: LocalizedText,
    val isIndividual: Boolean,
    val sessions: List<CompetitionSession>,
    val gender: CompetitionGender = CompetitionGender.MIXED,
    val officialUrl: String? = null,
    val sourceUrl: String? = null,
    val additionalTypes: Set<CompetitionType> = emptySet()
) {
    fun matchesType(selected: CompetitionType): Boolean =
        type == selected || selected in additionalTypes

    fun isVisibleInCatalog(): Boolean = when (type) {
        CompetitionType.CLUB_NATIONAL, CompetitionType.ILE_DE_FRANCE, CompetitionType.FRIENDLY ->
            sessions.any { it.date != null }
        else -> true
    }

    fun sortedSessions(): List<CompetitionSession> =
        sessions.sortedWith(compareBy<CompetitionSession> { it.date == null }
            .thenBy { it.date }.thenBy { it.startTime })

    fun matchesAgeCategory(selected: AgeCategory): Boolean =
        selected == AgeCategory.ALL_AGES ||
            AgeCategory.ALL_AGES in ageCategories ||
            selected in ageCategories

    fun matchesGender(selected: PlayerGender): Boolean =
        gender == CompetitionGender.MIXED ||
            (gender == CompetitionGender.MEN && selected == PlayerGender.MEN) ||
            (gender == CompetitionGender.WOMEN && selected == PlayerGender.WOMEN)
}

/**
 * A single flattened calendar event linking a [CompetitionSession] back to its parent [Competition].
 */
data class CalendarEntry(
    val competition: Competition,
    val session: CompetitionSession
) {
    val date: CalendarDate = requireNotNull(session.date) {
        "Calendar entries require a known date"
    }
}
