package com.example.tabletenniscalendar.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray

object CustomEventSuggestionsPreferences {
    private const val PREFS_NAME = "custom_event_suggestions"
    private const val RECENT_TITLES_KEY = "recent_titles"
    private const val RECENT_LOCATIONS_KEY = "recent_locations"
    private const val FAVORITE_TITLES_KEY = "favorite_titles"
    private const val FAVORITE_LOCATIONS_KEY = "favorite_locations"
    private const val MAX_RECENT_ITEMS = 10

    fun recentTitles(context: Context): List<String> =
        read(context, RECENT_TITLES_KEY)

    fun recentLocations(context: Context): List<String> =
        read(context, RECENT_LOCATIONS_KEY)

    fun favoriteTitles(context: Context): List<String> =
        read(context, FAVORITE_TITLES_KEY)

    fun favoriteLocations(context: Context): List<String> =
        read(context, FAVORITE_LOCATIONS_KEY)

    fun toggleFavoriteTitle(context: Context, value: String) =
        toggle(context, FAVORITE_TITLES_KEY, value)

    fun toggleFavoriteLocation(context: Context, value: String) =
        toggle(context, FAVORITE_LOCATIONS_KEY, value)

    fun updateFavoriteTitle(context: Context, current: String, replacement: String): List<String> =
        updateFavorite(context, FAVORITE_TITLES_KEY, current, replacement)

    fun updateFavoriteLocation(context: Context, current: String, replacement: String): List<String> =
        updateFavorite(context, FAVORITE_LOCATIONS_KEY, current, replacement)

    fun removeFavoriteTitle(context: Context, value: String): List<String> =
        removeFavorite(context, FAVORITE_TITLES_KEY, value)

    fun removeFavoriteLocation(context: Context, value: String): List<String> =
        removeFavorite(context, FAVORITE_LOCATIONS_KEY, value)

    fun record(context: Context, title: String, location: String) {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        preferences.edit {
            putString(
                RECENT_TITLES_KEY,
                JSONArray(updatedRecent(read(preferences, RECENT_TITLES_KEY, title))).toString()
            )
            putString(
                RECENT_LOCATIONS_KEY,
                JSONArray(updatedRecent(read(preferences, RECENT_LOCATIONS_KEY, location))).toString()
            )
        }
    }

    private fun toggle(context: Context, key: String, value: String) {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val values = read(preferences, key, null).toMutableList()
        if (!values.remove(value)) {
            values.add(value)
        }
        preferences.edit {
            putString(key, JSONArray(values.sorted()).toString())
        }
    }

    private fun updateFavorite(
        context: Context,
        key: String,
        current: String,
        replacement: String
    ): List<String> {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val values = read(preferences, key, null).toMutableList()
        values.remove(current)
        replacement.trim().takeIf { it.isNotBlank() }?.let { values.add(it) }
        val updated = values.distinct().sorted()
        preferences.edit { putString(key, JSONArray(updated).toString()) }
        return updated
    }

    private fun removeFavorite(context: Context, key: String, value: String): List<String> =
        updateFavorite(context, key, value, "")

    private fun updatedRecent(values: List<String>): List<String> =
        values.distinct().take(MAX_RECENT_ITEMS)

    private fun read(context: Context, key: String): List<String> =
        read(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE), key, null)

    private fun read(
        preferences: android.content.SharedPreferences,
        key: String,
        valueToAdd: String?
    ): List<String> {
        val values = runCatching {
            val array = JSONArray(preferences.getString(key, "[]"))
            (0 until array.length()).mapNotNull { index ->
                array.optString(index).trim().takeIf { it.isNotBlank() }
            }
        }.getOrDefault(emptyList()).toMutableList()
        valueToAdd?.trim()?.takeIf { it.isNotBlank() }?.let { value ->
            values.remove(value)
            values.add(0, value)
        }
        return values
    }
}
