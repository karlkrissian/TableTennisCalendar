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

enum class RubberType(@param:StringRes val labelRes: Int) {
    BACKSIDE(R.string.match_rubber_backside),
    SHORT_PIPS(R.string.match_rubber_short_pips),
    LONG_PIPS(R.string.match_rubber_long_pips),
    ANTI_TOPSPIN(R.string.match_rubber_anti_topspin)
}

enum class BacksideVariant(@param:StringRes val labelRes: Int) {
    CLASSIC(R.string.match_backside_classic),
    TENSOR(R.string.match_backside_tensor),
    HYBRID(R.string.match_backside_hybrid)
}

data class RubberSpecification(
    val type: RubberType? = null,
    val backsideVariant: BacksideVariant? = null,
    val spongeThicknessMm: String = "",
    val brand: String = "",
    val model: String = ""
)

data class GameScore(
    val player: String = "",
    val opponent: String = ""
)

data class MatchPlayerDetails(
    val ranking: String = "",
    val racketType: String = "",
    val forehandRubber: RubberSpecification = RubberSpecification(),
    val backhandRubber: RubberSpecification = RubberSpecification(),
    val handedness: OpponentHandedness? = null,
    val grip: RacketGrip? = null
)

data class MatchNote(
    val id: String = UUID.randomUUID().toString(),
    val isDoubles: Boolean = false,
    val partnerName: String = "",
    val partnerDetails: MatchPlayerDetails = MatchPlayerDetails(),
    val opponentProfileId: String? = null,
    val opponentName: String = "",
    val opponentFirstName: String = "",
    val secondOpponentName: String = "",
    val secondOpponentDetails: MatchPlayerDetails = MatchPlayerDetails(),
    val opponentRanking: String = "",
    val format: MatchFormat = MatchFormat.BEST_OF_3,
    val scores: List<GameScore> = List(format.gamesCount) { GameScore() },
    val racketType: String = "",
    val rubberType: String = "",
    val forehandRubber: RubberSpecification = RubberSpecification(),
    val backhandRubber: RubberSpecification = RubberSpecification(),
    val handedness: OpponentHandedness? = null,
    val grip: RacketGrip? = null,
    val photoPaths: List<String> = emptyList(),
    val partnerFirstName: String = "",
    val partnerProfileId: String? = null,
    val secondOpponentFirstName: String = "",
    val secondOpponentProfileId: String? = null
)
