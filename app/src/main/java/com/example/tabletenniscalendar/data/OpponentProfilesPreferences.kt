package com.example.tabletenniscalendar.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

object OpponentProfilesPreferences {
    private const val PREFS_NAME = "opponent_profiles"
    private const val KEY_PROFILES = "profiles"

    fun load(context: Context): List<OpponentProfile> {
        val value = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PROFILES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(value)
            (0 until array.length()).mapNotNull { index ->
                array.optJSONObject(index)?.toOpponentProfile()
            }
        }.getOrDefault(emptyList())
    }

    fun upsert(context: Context, profile: OpponentProfile): List<OpponentProfile> {
        val profiles = load(context).toMutableList()
        val index = profiles.indexOfFirst { it.id == profile.id }
        if (index >= 0) {
            profiles[index] = profile
        } else {
            profiles.add(profile)
        }
        save(context, profiles)
        return profiles
    }

    fun remove(context: Context, profileId: String): List<OpponentProfile> {
        val profiles = load(context).filterNot { it.id == profileId }
        save(context, profiles)
        return profiles
    }

    private fun save(context: Context, profiles: List<OpponentProfile>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_PROFILES, JSONArray(profiles.map { it.toJson() }).toString())
        }
    }

    private fun OpponentProfile.toJson(): JSONObject =
        JSONObject()
            .put("id", id)
            .put("name", name)
            .put("firstName", firstName)
            .put("ranking", ranking)
            .put("racketType", racketType)
            .put("forehandRubber", forehandRubber.toJson())
            .put("backhandRubber", backhandRubber.toJson())
            .put("handedness", handedness?.name)
            .put("grip", grip?.name)

    private fun JSONObject.toOpponentProfile(): OpponentProfile =
        OpponentProfile(
            id = optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
            name = optString("name"),
            firstName = optString("firstName"),
            ranking = optString("ranking"),
            racketType = optString("racketType"),
            forehandRubber = optJSONObject("forehandRubber")?.toRubberSpecification()
                ?: RubberSpecification(),
            backhandRubber = optJSONObject("backhandRubber")?.toRubberSpecification()
                ?: RubberSpecification(),
            handedness = optString("handedness")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { OpponentHandedness.valueOf(it) }.getOrNull() },
            grip = optString("grip")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { RacketGrip.valueOf(it) }.getOrNull() }
        )

    private fun RubberSpecification.toJson(): JSONObject =
        JSONObject()
            .put("type", type?.name)
            .put("backsideVariant", backsideVariant?.name)
            .put("spongeThicknessMm", spongeThicknessMm)
            .put("brand", brand)
            .put("model", model)

    private fun JSONObject.toRubberSpecification(): RubberSpecification =
        RubberSpecification(
            type = optString("type")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { RubberType.valueOf(it) }.getOrNull() },
            backsideVariant = optString("backsideVariant")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { BacksideVariant.valueOf(it) }.getOrNull() },
            spongeThicknessMm = optString("spongeThicknessMm"),
            brand = optString("brand"),
            model = optString("model")
        )
}
