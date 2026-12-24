package com.example.tabletenniscalendar.data

import android.content.Context
import androidx.core.content.edit

/**
 * Persisted configuration describing the user's sports, competition types,
 * country/department scope, and selected competitions.
 */
data class UserSelection(
    val selectedSports: Set<Sport> = setOf(Sport.TABLE_TENNIS),
    val selectedTypes: Set<CompetitionType> = setOf(CompetitionType.DEPARTMENTAL),
    val selectedAgeCategory: AgeCategory = AgeCategory.ALL_AGES,
    val selectedGender: PlayerGender = PlayerGender.MEN,
    val countryCode: String = GeographyCatalog.DEFAULT_COUNTRY_CODE,
    val departmentCode: String = GeographyCatalog.DEFAULT_DEPARTMENT_CODE,
    val clubName: String = "",
    val selectedCompetitionIds: Set<String> = DEFAULT_SELECTED_COMPETITIONS,
    val followedCompetitionIds: Set<String> = emptySet()
) {
    companion object {
        val DEFAULT_SELECTED_COMPETITIONS: Set<String> = setOf(
            "dept_92_criterium",
            "dept_92_coupe"
        )
    }
}

object UserSelectionPreferences {
    private const val PREFS_NAME = "user_competition_prefs"
    private const val KEY_SPORTS = "selected_sports"
    private const val KEY_TYPES = "selected_types"
    private const val KEY_AGE_CATEGORY = "selected_age_category"
    private const val KEY_GENDER = "selected_gender"
    private const val KEY_COUNTRY = "country_code"
    private const val KEY_DEPARTMENT = "department_code"
    private const val KEY_CLUB = "club_name"
    private const val KEY_SELECTED_COMPETITIONS = "selected_competition_ids"
    private const val KEY_FOLLOWED_COMPETITIONS = "followed_competition_ids"

    fun load(context: Context): UserSelection {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val sports = prefs.getStringSet(KEY_SPORTS, null)
            ?.mapNotNull { Sport.fromId(it) }
            ?.toSet()
            ?.takeIf { it.isNotEmpty() }
            ?: setOf(Sport.TABLE_TENNIS)

        val types = prefs.getStringSet(KEY_TYPES, null)
            ?.mapNotNull { CompetitionType.fromName(it) }
            ?.toSet()
            ?: setOf(CompetitionType.DEPARTMENTAL)

        val ageCategory = AgeCategory.fromName(prefs.getString(KEY_AGE_CATEGORY, null))
            ?: AgeCategory.ALL_AGES
        val gender = PlayerGender.fromName(prefs.getString(KEY_GENDER, null))
            ?: PlayerGender.MEN

        val countryCode = prefs.getString(KEY_COUNTRY, null)
            ?.takeIf { it.isNotBlank() }
            ?: GeographyCatalog.DEFAULT_COUNTRY_CODE

        val departmentCode = prefs.getString(KEY_DEPARTMENT, null)
            ?.takeIf { it.isNotBlank() }
            ?: GeographyCatalog.DEFAULT_DEPARTMENT_CODE

        val clubName = prefs.getString(KEY_CLUB, "").orEmpty()

        val selectedCompetitionIds = prefs.getStringSet(KEY_SELECTED_COMPETITIONS, null)
            ?.toSet()
            ?: UserSelection.DEFAULT_SELECTED_COMPETITIONS
        val followedCompetitionIds = prefs.getStringSet(KEY_FOLLOWED_COMPETITIONS, null)
            ?.toSet()
            ?: emptySet()

        return UserSelection(
            selectedSports = sports,
            selectedTypes = types,
            selectedAgeCategory = ageCategory,
            selectedGender = gender,
            countryCode = countryCode,
            departmentCode = departmentCode,
            clubName = clubName,
            selectedCompetitionIds = selectedCompetitionIds,
            followedCompetitionIds = followedCompetitionIds
        )
    }

    fun save(context: Context, selection: UserSelection) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putStringSet(KEY_SPORTS, selection.selectedSports.map { it.id }.toSet())
            putStringSet(KEY_TYPES, selection.selectedTypes.map { it.name }.toSet())
            putString(KEY_AGE_CATEGORY, selection.selectedAgeCategory.name)
            putString(KEY_GENDER, selection.selectedGender.name)
            putString(KEY_COUNTRY, selection.countryCode)
            putString(KEY_DEPARTMENT, selection.departmentCode)
            putString(KEY_CLUB, selection.clubName)
            putStringSet(KEY_SELECTED_COMPETITIONS, selection.selectedCompetitionIds)
            putStringSet(KEY_FOLLOWED_COMPETITIONS, selection.followedCompetitionIds)
        }
    }
}
