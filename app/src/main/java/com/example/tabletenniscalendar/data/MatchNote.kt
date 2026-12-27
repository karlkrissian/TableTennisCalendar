package com.example.tabletenniscalendar.data

import androidx.annotation.StringRes
import com.example.tabletenniscalendar.R
import java.util.UUID

enum class MatchFormat(
    val gamesCount: Int,
    @param:StringRes val labelRes: Int
) {
    BEST_OF_3(3, R.string.match_best_of_3),
    BEST_OF_5(5, R.string.match_best_of_5),
    BEST_OF_7(7, R.string.match_best_of_7);

    companion object {
        fun fromGamesCount(gamesCount: Int): MatchFormat =
            entries.firstOrNull { it.gamesCount == gamesCount } ?: BEST_OF_3
    }
}

enum class OpponentHandedness(@param:StringRes val labelRes: Int) {
    RIGHT(R.string.match_right_handed),
    LEFT(R.string.match_left_handed)
}

enum class RacketGrip(@param:StringRes val labelRes: Int) {
    SHAKEHAND(R.string.match_grip_shakehand),
    PENHOLD(R.string.match_grip_penhold)
}

data class GameScore(
    val player: String = "",
    val opponent: String = ""
)

data class MatchNote(
    val id: String = UUID.randomUUID().toString(),
    val opponentName: String = "",
    val opponentRanking: String = "",
    val format: MatchFormat = MatchFormat.BEST_OF_3,
    val scores: List<GameScore> = List(format.gamesCount) { GameScore() },
    val racketType: String = "",
    val rubberType: String = "",
    val handedness: OpponentHandedness? = null,
    val grip: RacketGrip? = null
)
