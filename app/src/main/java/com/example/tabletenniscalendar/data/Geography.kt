package com.example.tabletenniscalendar.data

import androidx.annotation.StringRes
import com.example.tabletenniscalendar.R

/**
 * Administrative subdivision (e.g., French department) whose committee/league
 * publishes departmental competitions for a sport.
 */
data class Department(
    val code: String,
    val name: String,
    val leagueName: String
) {
    val displayName: String
        get() = "$code — $name"
}

/**
 * Country holding regional/departmental subdivisions.
 * Default country is [FRANCE]. Add more countries here in the future.
 */
data class Country(
    val code: String,
    @param:StringRes val labelRes: Int,
    val departments: List<Department>
)

object GeographyCatalog {

    val FRANCE: Country = Country(
        code = "FR",
        labelRes = R.string.country_france,
        departments = listOf(
            Department(
                code = "13",
                name = "Bouches-du-Rhône",
                leagueName = "Comité des Bouches-du-Rhône de Tennis de Table (CD13TT)"
            ),
            Department(
                code = "31",
                name = "Haute-Garonne",
                leagueName = "Comité de Haute-Garonne de Tennis de Table (CD31TT)"
            ),
            Department(
                code = "33",
                name = "Gironde",
                leagueName = "Comité de Gironde de Tennis de Table (CD33TT)"
            ),
            Department(
                code = "44",
                name = "Loire-Atlantique",
                leagueName = "Comité de Loire-Atlantique de Tennis de Table (CD44TT)"
            ),
            Department(
                code = "59",
                name = "Nord",
                leagueName = "Comité du Nord de Tennis de Table (CD59TT)"
            ),
            Department(
                code = "69",
                name = "Rhône",
                leagueName = "Comité du Rhône et Métropole de Lyon (CD69TT)"
            ),
            Department(
                code = "75",
                name = "Paris",
                leagueName = "Comité de Paris de Tennis de Table (CD75TT)"
            ),
            Department(
                code = "77",
                name = "Seine-et-Marne",
                leagueName = "Comité de Seine-et-Marne de Tennis de Table (CD77TT)"
            ),
            Department(
                code = "78",
                name = "Yvelines",
                leagueName = "Comité des Yvelines de Tennis de Table (CD78TT)"
            ),
            Department(
                code = "91",
                name = "Essonne",
                leagueName = "Comité de l'Essonne de Tennis de Table (CD91TT)"
            ),
            Department(
                code = "92",
                name = "Hauts-de-Seine",
                leagueName = "Comité des Hauts-de-Seine de Tennis de Table (CD92TT)"
            ),
            Department(
                code = "93",
                name = "Seine-Saint-Denis",
                leagueName = "Comité de Seine-Saint-Denis de Tennis de Table (CD93TT)"
            ),
            Department(
                code = "94",
                name = "Val-de-Marne",
                leagueName = "Comité du Val-de-Marne de Tennis de Table (CD94TT)"
            ),
            Department(
                code = "95",
                name = "Val-d'Oise",
                leagueName = "Comité du Val-d'Oise de Tennis de Table (CD95TT)"
            )
        )
    )

    val countries: List<Country> = listOf(FRANCE)

    const val DEFAULT_COUNTRY_CODE: String = "FR"
    const val DEFAULT_DEPARTMENT_CODE: String = "92"

    private val ILE_DE_FRANCE_DEPARTMENT_CODES = setOf(
        "75", "77", "78", "91", "92", "93", "94", "95"
    )

    fun isIleDeFranceDepartment(departmentCode: String): Boolean =
        departmentCode in ILE_DE_FRANCE_DEPARTMENT_CODES

    fun findCountry(code: String?): Country {
        return countries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FRANCE
    }

    fun findDepartment(countryCode: String?, departmentCode: String?): Department? {
        val country = findCountry(countryCode)
        return country.departments.firstOrNull { it.code == departmentCode }
            ?: country.departments.firstOrNull()
    }
}
