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
            .put("opponentName", opponentName)
            .put("opponentRanking", opponentRanking)
            .put("gamesCount", format.gamesCount)
            .put("racketType", racketType)
            .put("rubberType", rubberType)
            .put("handedness", handedness?.name)
            .put("grip", grip?.name)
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
            opponentName = optString("opponentName"),
            opponentRanking = optString("opponentRanking"),
            format = format,
            scores = scores,
            racketType = optString("racketType"),
            rubberType = optString("rubberType"),
            handedness = optString("handedness")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { OpponentHandedness.valueOf(it) }.getOrNull() },
            grip = optString("grip")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { RacketGrip.valueOf(it) }.getOrNull() }
        )
    }
}
