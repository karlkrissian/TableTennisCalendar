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

enum class MatchPlayerRole { OPPONENT, SECOND_OPPONENT, PARTNER }

data class MatchPlayer(
    val profileId: String? = null,
    val name: String = "",
    val firstName: String = "",
    val details: MatchPlayerDetails = MatchPlayerDetails()
) {
    fun displayName(): String = listOf(firstName.trim(), name.trim())
        .filter { it.isNotBlank() }
        .joinToString(" ")

    fun toProfile(): OpponentProfile = OpponentProfile(
        id = profileId ?: UUID.randomUUID().toString(),
        name = name,
        firstName = firstName,
        ranking = details.ranking,
        racketType = details.racketType,
        forehandRubber = details.forehandRubber,
        backhandRubber = details.backhandRubber,
        handedness = details.handedness,
        grip = details.grip
    )
}

fun OpponentProfile.toMatchPlayer(): MatchPlayer = MatchPlayer(
    profileId = id,
    name = name,
    firstName = firstName,
    details = MatchPlayerDetails(
        ranking = ranking,
        racketType = racketType,
        forehandRubber = forehandRubber,
        backhandRubber = backhandRubber,
        handedness = handedness,
        grip = grip
    )
)

fun MatchNote.player(role: MatchPlayerRole): MatchPlayer = when (role) {
    MatchPlayerRole.OPPONENT -> MatchPlayer(
        profileId = opponentProfileId,
        name = opponentName,
        firstName = opponentFirstName,
        details = MatchPlayerDetails(
            ranking = opponentRanking,
            racketType = racketType,
            forehandRubber = forehandRubber,
            backhandRubber = backhandRubber,
            handedness = handedness,
            grip = grip
        )
    )
    MatchPlayerRole.SECOND_OPPONENT -> MatchPlayer(
        secondOpponentProfileId, secondOpponentName, secondOpponentFirstName, secondOpponentDetails
    )
    MatchPlayerRole.PARTNER -> MatchPlayer(partnerProfileId, partnerName, partnerFirstName, partnerDetails)
}

fun MatchNote.withPlayer(role: MatchPlayerRole, player: MatchPlayer): MatchNote = when (role) {
    MatchPlayerRole.OPPONENT -> copy(
        opponentProfileId = player.profileId,
        opponentName = player.name,
        opponentFirstName = player.firstName,
        opponentRanking = player.details.ranking,
        racketType = player.details.racketType,
        forehandRubber = player.details.forehandRubber,
        backhandRubber = player.details.backhandRubber,
        handedness = player.details.handedness,
        grip = player.details.grip
    )
    MatchPlayerRole.SECOND_OPPONENT -> copy(
        secondOpponentProfileId = player.profileId,
        secondOpponentName = player.name,
        secondOpponentFirstName = player.firstName,
        secondOpponentDetails = player.details
    )
    MatchPlayerRole.PARTNER -> copy(
        partnerProfileId = player.profileId,
        partnerName = player.name,
        partnerFirstName = player.firstName,
        partnerDetails = player.details
    )
}

fun MatchNote.toOpponentProfile(id: String = opponentProfileId ?: UUID.randomUUID().toString()) =
    player(MatchPlayerRole.OPPONENT).copy(profileId = id).toProfile()

fun OpponentProfile.applyTo(match: MatchNote): MatchNote =
    match.withPlayer(MatchPlayerRole.OPPONENT, toMatchPlayer())
