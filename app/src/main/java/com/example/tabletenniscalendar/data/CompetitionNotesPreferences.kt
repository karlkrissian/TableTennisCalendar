package com.example.tabletenniscalendar.data

import android.content.Context
import androidx.core.content.edit

/**
 * Stores one free-form note per competition on the device.
 */
object CompetitionNotesPreferences {
    private const val PREFS_NAME = "competition_notes"
    private const val KEY_PREFIX = "note_"

    fun load(context: Context): Map<String, String> {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .all
            .mapNotNull { (key, value) ->
                if (key.startsWith(KEY_PREFIX) && value is String && value.isNotBlank()) {
                    key.removePrefix(KEY_PREFIX) to value
                } else {
                    null
                }
            }
            .toMap()
    }

    fun save(context: Context, notes: Map<String, String>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            clear()
            notes.forEach { (competitionId, note) ->
                if (note.isNotBlank()) {
                    putString("$KEY_PREFIX$competitionId", note)
                }
            }
        }
    }
}
