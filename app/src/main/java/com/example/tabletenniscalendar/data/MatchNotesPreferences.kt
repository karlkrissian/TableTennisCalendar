package com.example.tabletenniscalendar.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

object MatchNotesPreferences {
    private const val PREFS_NAME = "competition_match_notes"
    private const val KEY_PREFIX = "matches_"

    fun load(context: Context): Map<String, List<MatchNote>> {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .all
            .mapNotNull { (key, value) ->
                if (!key.startsWith(KEY_PREFIX) || value !is String) {
                    return@mapNotNull null
                }
                runCatching {
                    val matches = JSONArray(value).let { array ->
                        (0 until array.length()).mapNotNull { index ->
                            array.optJSONObject(index)?.toMatchNote()
                        }
                    }
                    key.removePrefix(KEY_PREFIX) to matches
                }.getOrNull()
            }
            .filter { it.second.isNotEmpty() }
            .toMap()
    }

    fun save(context: Context, matchesByEvent: Map<String, List<MatchNote>>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            clear()
            matchesByEvent.forEach { (eventId, matches) ->
                if (matches.isNotEmpty()) {
                    putString(
                        "$KEY_PREFIX$eventId",
                        JSONArray(matches.map { it.toJson() }).toString()
                    )
                }
            }
        }
    }

    private fun MatchNote.toJson(): JSONObject =
        JSONObject()
            .put("id", id)
            .put("isDoubles", isDoubles)
            .put("partnerName", partnerName)
            .put("partnerFirstName", partnerFirstName)
            .put("partnerProfileId", partnerProfileId)
            .put("partnerDetails", partnerDetails.toJson())
            .put("opponentProfileId", opponentProfileId)
            .put("opponentName", opponentName)
            .put("opponentFirstName", opponentFirstName)
            .put("secondOpponentName", secondOpponentName)
            .put("secondOpponentFirstName", secondOpponentFirstName)
            .put("secondOpponentProfileId", secondOpponentProfileId)
            .put("secondOpponentDetails", secondOpponentDetails.toJson())
            .put("opponentRanking", opponentRanking)
            .put("gamesCount", format.gamesCount)
            .put("racketType", racketType)
            .put("rubberType", rubberType)
            .put("forehandRubber", forehandRubber.toJson())
            .put("backhandRubber", backhandRubber.toJson())
            .put("handedness", handedness?.name)
            .put("grip", grip?.name)
            .put("photoPaths", JSONArray(photoPaths))
            .put(
                "scores",
                JSONArray(scores.map { score ->
                    JSONObject()
                        .put("player", score.player)
                        .put("opponent", score.opponent)
                })
            )

    private fun JSONObject.toMatchNote(): MatchNote {
        val format = MatchFormat.fromGamesCount(optInt("gamesCount", 3))
        val scoreArray = optJSONArray("scores") ?: JSONArray()
        val scores = List(format.gamesCount) { index ->
            val score = scoreArray.optJSONObject(index)
            GameScore(
                player = score?.optString("player").orEmpty(),
                opponent = score?.optString("opponent").orEmpty()
            )
        }
        return MatchNote(
            id = optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
            isDoubles = optBoolean("isDoubles", false),
            partnerName = optString("partnerName"),
            partnerFirstName = optString("partnerFirstName"),
            partnerProfileId = optString("partnerProfileId").takeIf { it.isNotBlank() },
            partnerDetails = optJSONObject("partnerDetails")?.toMatchPlayerDetails()
                ?: MatchPlayerDetails(),
            opponentProfileId = optString("opponentProfileId")
                .takeIf { it.isNotBlank() },
            opponentName = optString("opponentName"),
            opponentFirstName = optString("opponentFirstName"),
            secondOpponentName = optString("secondOpponentName"),
            secondOpponentFirstName = optString("secondOpponentFirstName"),
            secondOpponentProfileId = optString("secondOpponentProfileId").takeIf { it.isNotBlank() },
            secondOpponentDetails = optJSONObject("secondOpponentDetails")?.toMatchPlayerDetails()
                ?: MatchPlayerDetails(),
            opponentRanking = optString("opponentRanking"),
            format = format,
            scores = scores,
            racketType = optString("racketType"),
            rubberType = optString("rubberType"),
            forehandRubber = optJSONObject("forehandRubber")?.toRubberSpecification()
                ?: legacyRubberSpecification(),
            backhandRubber = optJSONObject("backhandRubber")?.toRubberSpecification()
                ?: legacyRubberSpecification(),
            photoPaths = optJSONArray("photoPaths")?.let { photos ->
                (0 until photos.length()).mapNotNull { index ->
                    photos.optString(index).takeIf { it.isNotBlank() }
                }
            }.orEmpty(),
            handedness = optString("handedness")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { OpponentHandedness.valueOf(it) }.getOrNull() },
            grip = optString("grip")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { RacketGrip.valueOf(it) }.getOrNull() }
        )
    }

    private fun MatchPlayerDetails.toJson(): JSONObject =
        JSONObject()
            .put("ranking", ranking)
            .put("racketType", racketType)
            .put("forehandRubber", forehandRubber.toJson())
            .put("backhandRubber", backhandRubber.toJson())
            .put("handedness", handedness?.name)
            .put("grip", grip?.name)

    private fun JSONObject.toMatchPlayerDetails(): MatchPlayerDetails =
        MatchPlayerDetails(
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

    private fun JSONObject.legacyRubberSpecification(): RubberSpecification {
        val legacyValue = optString("rubberType").trim()
        return if (legacyValue.isBlank()) {
            RubberSpecification()
        } else {
            RubberSpecification(model = legacyValue)
        }
    }
}
