package com.example.tabletenniscalendar.data

import androidx.annotation.StringRes
import com.example.tabletenniscalendar.R

/**
 * Sports supported by the app.
 * Currently only [TABLE_TENNIS] is available; add new entries here as more sports are introduced.
 */
enum class Sport(
    val id: String,
    @param:StringRes val labelRes: Int
) {
    TABLE_TENNIS(
        id = "table_tennis",
        labelRes = R.string.sport_table_tennis
    );

    companion object {
        fun fromId(id: String?): Sport? = entries.firstOrNull { it.id == id }
    }
}
