package com.example.tabletenniscalendar.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tabletenniscalendar.R
import com.example.tabletenniscalendar.data.AppLanguage
import com.example.tabletenniscalendar.data.CalendarDate
import com.example.tabletenniscalendar.data.Competition
import com.example.tabletenniscalendar.data.MatchNote
import com.example.tabletenniscalendar.data.MatchPlayerRole
import com.example.tabletenniscalendar.data.player

@Composable
fun MatchSummaryScreen(
    matchesByEvent: Map<String, List<MatchNote>>,
    competitions: List<Competition>,
    selectedLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    val sessionsById = remember(competitions) {
        competitions.flatMap { competition ->
            competition.sessions.map { session ->
                session.id to (competition.title.resolve(selectedLanguage) to session)
            }
        }.toMap()
    }
    val items = remember(matchesByEvent, sessionsById, selectedLanguage) {
        matchesByEvent.flatMap { (eventId, matches) ->
            matches.map { match ->
                val event = sessionsById[eventId]
                MatchSummaryItem(
                    eventTitle = event?.first,
                    date = event?.second?.formattedDateRange(selectedLanguage.locale),
                    sortDate = event?.second?.date,
                    match = match
                )
            }
        }.sortedWith(
            compareBy<MatchSummaryItem> { it.sortDate == null }
                .thenBy { it.sortDate }
                .thenBy { it.match.opponentName.lowercase() }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Text(
                text = stringResource(R.string.match_summary_title),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    ) { innerPadding ->
        if (items.isEmpty()) {
            Text(
                text = stringResource(R.string.match_summary_empty),
                modifier = Modifier.padding(innerPadding).padding(20.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.match.id }) { item ->
                    MatchSummaryCard(item = item)
                }
            }
        }
    }
}

@Composable
private fun MatchSummaryCard(item: MatchSummaryItem) {
    val completedGames = item.match.scores.mapNotNull { score ->
        val player = score.player.toIntOrNull()
        val opponent = score.opponent.toIntOrNull()
        if (player == null || opponent == null) null else player to opponent
    }
    val wins = completedGames.count { (player, opponent) -> player > opponent }
    val losses = completedGames.count { (player, opponent) -> player < opponent }
    val gamesToWin = item.match.format.gamesCount / 2 + 1
    val result = when {
        wins >= gamesToWin -> stringResource(R.string.match_result_win)
        losses >= gamesToWin -> stringResource(R.string.match_result_loss)
        completedGames.isNotEmpty() -> stringResource(R.string.match_result_in_progress)
        else -> null
    }
    val resultColor = when {
        wins >= gamesToWin -> MaterialTheme.colorScheme.primary
        losses >= gamesToWin -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = item.date ?: stringResource(R.string.match_summary_date_unknown),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                result?.let {
                    Text(
                        text = it,
                        color = resultColor,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            item.eventTitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val displayedOpponent = if (item.match.isDoubles) {
                stringResource(
                    R.string.match_summary_doubles_opponents,
                    listOf(
                        item.match.opponentFirstName.trim(),
                        item.match.opponentName.trim()
                    )
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                        .ifBlank { stringResource(R.string.match_summary_unknown_opponent) },
                    item.match.player(MatchPlayerRole.SECOND_OPPONENT).displayName().ifBlank {
                        stringResource(R.string.match_summary_unknown_opponent)
                    }
                )
            } else {
                item.match.player(MatchPlayerRole.OPPONENT).displayName().ifBlank {
                    stringResource(R.string.match_summary_unknown_opponent)
                }
            }
            Text(
                text = displayedOpponent,
                style = MaterialTheme.typography.bodyLarge
            )
            val partnerName = item.match.player(MatchPlayerRole.PARTNER).displayName()
            if (item.match.isDoubles && partnerName.isNotBlank()) {
                Text(
                    text = stringResource(
                        R.string.match_summary_partner,
                        partnerName
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            val scores = item.match.scores.mapNotNull { score ->
                if (score.player.isBlank() && score.opponent.isBlank()) {
                    null
                } else {
                    "${score.player.ifBlank { "—" }}-${score.opponent.ifBlank { "—" }}"
                }
            }
            if (scores.isNotEmpty()) {
                Text(
                    text = stringResource(
                        R.string.match_summary_score,
                        scores.joinToString(", ")
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private data class MatchSummaryItem(
    val eventTitle: String?,
    val date: String?,
    val sortDate: CalendarDate?,
    val match: MatchNote
)
