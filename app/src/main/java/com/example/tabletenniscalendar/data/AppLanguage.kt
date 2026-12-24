package com.example.tabletenniscalendar.data

import android.content.Context
import android.content.res.Configuration
import androidx.core.content.edit
import java.util.Locale

/**
 * Supported in-app languages.
 * To add another language in the future:
 * 1. Add a new entry here with its BCP-47 tag and native display name.
 * 2. Add matching translated resources in `res/values-<code>/strings.xml`.
 */
enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val locale: Locale
) {
    FRENCH(
        code = "fr",
        nativeLabel = "Français",
        locale = Locale.FRENCH
    ),
    ENGLISH(
        code = "en",
        nativeLabel = "English",
        locale = Locale.ENGLISH
    );

    companion object {
        val DEFAULT: AppLanguage = FRENCH

        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DEFAULT
        }
    }
}

/**
 * Simple persistent store for the user's selected [AppLanguage].
 * Uses [android.content.SharedPreferences] so it works synchronously without extra dependencies.
 */
object LanguagePreferences {
    private const val PREFS_NAME = "app_language_prefs"
    private const val KEY_LANGUAGE_CODE = "selected_language_code"

    fun load(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE_CODE, null))
    }

    fun save(context: Context, language: AppLanguage) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_LANGUAGE_CODE, language.code)
        }
    }
}

/**
 * Returns a [Context] whose [Configuration] and resources resolve strings for [language].
 */
fun Context.withLanguage(language: AppLanguage): Context {
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(language.locale)
    return createConfigurationContext(configuration)
}
