package com.example.tabletenniscalendar.data

import java.util.UUID

data class OpponentProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val firstName: String = "",
    val ranking: String = "",
    val racketType: String = "",
    val forehandRubber: RubberSpecification = RubberSpecification(),
    val backhandRubber: RubberSpecification = RubberSpecification(),
    val handedness: OpponentHandedness? = null,
    val grip: RacketGrip? = null
)

fun MatchNote.toOpponentProfile(id: String = opponentProfileId ?: UUID.randomUUID().toString()) =
    OpponentProfile(
        id = id,
        name = opponentName,
        firstName = opponentFirstName,
        ranking = opponentRanking,
        racketType = racketType,
        forehandRubber = forehandRubber,
        backhandRubber = backhandRubber,
        handedness = handedness,
        grip = grip
    )

fun OpponentProfile.applyTo(match: MatchNote): MatchNote =
    match.copy(
        opponentProfileId = id,
        opponentName = name,
        opponentFirstName = firstName,
        opponentRanking = ranking,
        racketType = racketType,
        forehandRubber = forehandRubber,
        backhandRubber = backhandRubber,
        handedness = handedness,
        grip = grip
    )
