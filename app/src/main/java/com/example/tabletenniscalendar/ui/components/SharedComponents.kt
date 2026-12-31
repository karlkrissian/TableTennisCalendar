package com.example.tabletenniscalendar.ui.components

import android.graphics.BitmapFactory
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.tabletenniscalendar.R
import com.example.tabletenniscalendar.data.AppLanguage
import com.example.tabletenniscalendar.data.BacksideVariant
import com.example.tabletenniscalendar.data.Competition
import com.example.tabletenniscalendar.data.CompetitionSession
import com.example.tabletenniscalendar.data.CompetitionType
import com.example.tabletenniscalendar.data.EventLink
import com.example.tabletenniscalendar.data.GeographyCatalog
import com.example.tabletenniscalendar.data.GameScore
import com.example.tabletenniscalendar.data.MatchFormat
import com.example.tabletenniscalendar.data.MatchNote
import com.example.tabletenniscalendar.data.MatchPlayerDetails
import com.example.tabletenniscalendar.data.MatchPhotoStorage
import com.example.tabletenniscalendar.data.OpponentProfile
import com.example.tabletenniscalendar.data.OpponentProfilesPreferences
import com.example.tabletenniscalendar.data.OpponentHandedness
import com.example.tabletenniscalendar.data.RacketGrip
import com.example.tabletenniscalendar.data.RubberSpecification
import com.example.tabletenniscalendar.data.RubberType
import com.example.tabletenniscalendar.data.applyTo
import com.example.tabletenniscalendar.data.toOpponentProfile
import java.io.File
import java.util.UUID

@Composable
fun LanguageMenuButton(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_language),
                contentDescription = stringResource(R.string.language_button_desc)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            AppLanguage.entries.forEach { language ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = language.nativeLabel,
                            fontWeight = if (language == selectedLanguage) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    },
                    trailingIcon = if (language == selectedLanguage) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check_circle),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onLanguageSelected(language)
                    }
                )
            }
        }
    }
}

@Composable
fun typeAccentColor(type: CompetitionType): Color {
    return when (type) {
        CompetitionType.INTERNATIONAL -> MaterialTheme.colorScheme.error
        CompetitionType.DEPARTMENTAL -> MaterialTheme.colorScheme.primary
        CompetitionType.CORPORATE -> MaterialTheme.colorScheme.secondary
        CompetitionType.REGIONAL -> MaterialTheme.colorScheme.tertiary
        CompetitionType.NATIONAL -> MaterialTheme.colorScheme.secondary
        CompetitionType.CLUB_NATIONAL -> MaterialTheme.colorScheme.tertiary
        CompetitionType.ILE_DE_FRANCE -> MaterialTheme.colorScheme.primary
        CompetitionType.FRIENDLY -> MaterialTheme.colorScheme.outline
    }
}

@Composable
fun CompetitionTypeBadge(type: CompetitionType) {
    val (containerColor, contentColor) = when (type) {
        CompetitionType.INTERNATIONAL ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        CompetitionType.DEPARTMENTAL ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        CompetitionType.CORPORATE ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        CompetitionType.REGIONAL ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        CompetitionType.NATIONAL ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        CompetitionType.CLUB_NATIONAL ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        CompetitionType.ILE_DE_FRANCE ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        CompetitionType.FRIENDLY ->
            MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = stringResource(type.labelRes),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CompetitionFormatBadge(isIndividual: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = stringResource(
                if (isIndividual) R.string.badge_individual else R.string.badge_team
            ),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CompetitionDetailSheetContent(
    competition: Competition,
    language: AppLanguage,
    isSelected: Boolean,
    onToggleParticipation: () -> Unit,
    isFollowed: Boolean,
    onToggleFollow: () -> Unit,
    eventNotes: Map<String, String>,
    onEventNoteChanged: (String, String) -> Unit,
    eventLinks: Map<String, List<EventLink>>,
    onEventLinksChanged: (String, List<EventLink>) -> Unit,
    matchNotes: Map<String, List<MatchNote>>,
    onMatchNotesChanged: (String, List<MatchNote>) -> Unit,
    onClose: () -> Unit
) {
    val sessions = remember(competition) { competition.sortedSessions() }
    val locale = language.locale

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompetitionTypeBadge(competition.type)
            CompetitionFormatBadge(competition.isIndividual)
        }

        Text(
            text = competition.title.resolve(language),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DetailRow(
                label = stringResource(R.string.detail_league),
                value = competition.leagueName
            )
            competition.departmentCode?.let { departmentCode ->
                DetailRow(
                    label = stringResource(R.string.detail_department),
                    value = GeographyCatalog.findDepartment(
                        competition.countryCode,
                        departmentCode
                    )?.displayName ?: departmentCode
                )
            }
            DetailRow(
                label = stringResource(R.string.detail_format),
                value = competition.format.resolve(language)
            )
            DetailRow(
                label = stringResource(R.string.detail_level),
                value = competition.level.resolve(language)
            )
            DetailRow(
                label = stringResource(R.string.detail_coefficient),
                value = competition.rankingCoefficient?.toString()
                    ?: stringResource(R.string.coefficient_unknown)
            )
        }

        Text(
            text = competition.description.resolve(language),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        competition.officialUrl?.let { officialUrl ->
            val context = androidx.compose.ui.platform.LocalContext.current
            TextButton(
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(officialUrl)))
                }
            ) {
                Text(text = stringResource(R.string.action_open_official_page))
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
            text = stringResource(R.string.detail_dates, sessions.size),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sessions.forEach { session ->
                SessionDetailRow(
                    session = session,
                    language = language,
                    formattedDate = session.formattedDateRange(locale),
                    note = eventNotes[session.id].orEmpty(),
                    onNoteChanged = { note -> onEventNoteChanged(session.id, note) },
                    links = eventLinks[session.id].orEmpty(),
                    onLinksChanged = { links -> onEventLinksChanged(session.id, links) },
                    matches = matchNotes[session.id].orEmpty(),
                    onMatchesChanged = { matches -> onMatchNotesChanged(session.id, matches) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.action_close))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isFollowed) {
                    Button(
                        onClick = onToggleFollow,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    ) {
                        Text(text = stringResource(R.string.action_following))
                    }
                } else {
                    OutlinedButton(
                        onClick = onToggleFollow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = stringResource(R.string.action_follow))
                    }
                }
                if (isSelected) {
                    Button(
                        onClick = onToggleParticipation,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Text(text = stringResource(R.string.action_remove_participation))
                    }
                } else {
                    Button(
                        onClick = onToggleParticipation,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = stringResource(R.string.action_participate))
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionDetailRow(
    session: CompetitionSession,
    language: AppLanguage,
    formattedDate: String,
    note: String,
    onNoteChanged: (String) -> Unit,
    links: List<EventLink>,
    onLinksChanged: (List<EventLink>) -> Unit,
    matches: List<MatchNote>,
    onMatchesChanged: (List<MatchNote>) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = session.label.resolve(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "$formattedDate • ${session.startTime}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_location_on),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = session.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FullscreenNoteField(
                note = note,
                onNoteChanged = onNoteChanged,
                matches = matches,
                onMatchesChanged = onMatchesChanged,
                modifier = Modifier.fillMaxWidth()
            )
            EventLinksEditor(
                links = links,
                onLinksChanged = onLinksChanged
            )
        }
    }
}

@Composable
fun FullscreenNoteField(
    note: String,
    onNoteChanged: (String) -> Unit,
    matches: List<MatchNote>,
    onMatchesChanged: (List<MatchNote>) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditorOpen by remember { mutableStateOf(false) }
    var draftMatches by remember(matches) { mutableStateOf(matches) }
    val matchSummary = matchSummaryText(matches)
    val displayedNote = listOf(note.takeIf { it.isNotBlank() }, matchSummary)
        .filterNotNull()
        .joinToString("\n\n")

    OutlinedButton(
        onClick = { isEditorOpen = true },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.event_note_label),
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = stringResource(R.string.action_edit_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = displayedNote.ifBlank { stringResource(R.string.event_note_hint) },
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                color = if (note.isBlank()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (isEditorOpen) {
        var showMatches by remember { mutableStateOf(matches.isNotEmpty()) }
        Dialog(
            onDismissRequest = { isEditorOpen = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.event_note_label),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { isEditorOpen = false }) {
                            Text(text = stringResource(R.string.action_done))
                        }
                    }
                    TabRow(selectedTabIndex = if (showMatches) 1 else 0) {
                        Tab(
                            selected = !showMatches,
                            onClick = { showMatches = false },
                            text = { Text(text = stringResource(R.string.match_editor_notes)) }
                        )
                        Tab(
                            selected = showMatches,
                            onClick = { showMatches = true },
                            text = {
                                Text(text = stringResource(R.string.match_editor_matches, draftMatches.size))
                            }
                        )
                    }
                    if (showMatches) {
                        MatchNotesEditor(
                            matches = draftMatches,
                            onMatchesChanged = { updated ->
                                draftMatches = updated
                                onMatchesChanged(updated)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        OutlinedTextField(
                            value = note,
                            onValueChange = onNoteChanged,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            placeholder = {
                                Text(text = stringResource(R.string.event_note_hint))
                            },
                            supportingText = {
                                Text(text = stringResource(R.string.event_note_fullscreen_hint))
                            }
                        )
                    }
                }
            }

        }
    }
}

@Composable
private fun matchSummaryText(matches: List<MatchNote>): String {
    if (matches.isEmpty()) return ""

    return buildString {
        append(stringResource(R.string.match_summary_header))
        matches.forEachIndexed { index, match ->
            append("\n")
            val opponentLabel = if (match.isDoubles) {
                stringResource(
                    R.string.match_summary_doubles_opponents,
                    listOf(match.opponentFirstName.trim(), match.opponentName.trim())
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                        .ifBlank { stringResource(R.string.match_summary_unknown_opponent) },
                    match.secondOpponentName.ifBlank {
                        stringResource(R.string.match_summary_unknown_opponent)
                    }
                )
            } else {
                match.opponentName.trim().ifBlank {
                    stringResource(R.string.match_summary_unknown_opponent)
                }
            }
            val ranking = match.opponentRanking.trim()
            val rankedOpponentLabel = if (ranking.isBlank() || match.isDoubles) {
                opponentLabel
            } else {
                "$opponentLabel (${stringResource(R.string.match_summary_ranking, ranking)})"
            }
            append(stringResource(R.string.match_summary_match, index + 1, rankedOpponentLabel))
            if (match.isDoubles && match.partnerName.isNotBlank()) {
                append("\n")
                append(stringResource(R.string.match_summary_partner, match.partnerName))
            }

            val scores = match.scores
                .mapNotNull { score ->
                    val player = score.player.trim()
                    val opponentScore = score.opponent.trim()
                    if (player.isBlank() && opponentScore.isBlank()) {
                        null
                    } else {
                        "$player-$opponentScore"
                    }
                }
            if (scores.isNotEmpty()) {
                append(" • ")
                append(stringResource(R.string.match_summary_score, scores.joinToString(", ")))
            }

            @Composable
            fun rubberSummary(label: String, rubber: RubberSpecification): String? {
                val details = buildList {
                    rubber.type?.let { add(stringResource(it.labelRes)) }
                    if (rubber.type == RubberType.BACKSIDE) {
                        rubber.backsideVariant?.let { add(stringResource(it.labelRes)) }
                    }
                    rubber.spongeThicknessMm.trim().takeIf { it.isNotBlank() }?.let {
                        add("$it mm")
                    }
                    rubber.brand.trim().takeIf { it.isNotBlank() }?.let(::add)
                    rubber.model.trim().takeIf { it.isNotBlank() }?.let(::add)
                }
                return details.takeIf { it.isNotEmpty() }
                    ?.let { "$label: ${it.joinToString(", ")}" }
            }

            @Composable
            fun playerCharacteristics(details: MatchPlayerDetails): List<String> = buildList {
                details.ranking.trim().takeIf { it.isNotBlank() }
                    ?.let { add(stringResource(R.string.match_summary_ranking, it)) }
                details.racketType.trim().takeIf { it.isNotBlank() }?.let(::add)
                rubberSummary(stringResource(R.string.match_forehand), details.forehandRubber)?.let(::add)
                rubberSummary(stringResource(R.string.match_backhand), details.backhandRubber)?.let(::add)
                details.handedness?.let { add(stringResource(it.labelRes)) }
                details.grip?.let { add(stringResource(it.labelRes)) }
            }
            val firstDetails = MatchPlayerDetails(
                ranking = if (match.isDoubles) match.opponentRanking else "",
                racketType = match.racketType,
                forehandRubber = match.forehandRubber,
                backhandRubber = match.backhandRubber,
                handedness = match.handedness,
                grip = match.grip
            )
            val firstCharacteristics = playerCharacteristics(firstDetails) +
                listOfNotNull(match.rubberType.trim().takeIf { it.isNotBlank() })
            if (firstCharacteristics.isNotEmpty()) {
                if (match.isDoubles) {
                    append("\n")
                    append(stringResource(R.string.match_first_opponent_details))
                    append(": ")
                    append(firstCharacteristics.joinToString(", "))
                } else {
                    append(" • ")
                    append(
                        stringResource(
                            R.string.match_summary_characteristics,
                            firstCharacteristics.joinToString(", ")
                        )
                    )
                }
            }
            if (match.isDoubles) {
                val secondCharacteristics = playerCharacteristics(match.secondOpponentDetails)
                if (secondCharacteristics.isNotEmpty()) {
                    append("\n")
                    append(stringResource(R.string.match_second_opponent_details))
                    append(": ")
                    append(secondCharacteristics.joinToString(", "))
                }
                val partnerCharacteristics = playerCharacteristics(match.partnerDetails)
                if (partnerCharacteristics.isNotEmpty()) {
                    append("\n")
                    append(stringResource(R.string.match_partner_details))
                    append(": ")
                    append(partnerCharacteristics.joinToString(", "))
                }
            }
        }
    }
}

@Composable
private fun MatchNotesEditor(
    matches: List<MatchNote>,
    onMatchesChanged: (List<MatchNote>) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedMatchId by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (matches.isEmpty()) {
            Text(
                text = stringResource(R.string.match_no_matches),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        matches.forEachIndexed { index, match ->
            key(match.id) {
                MatchNoteEditor(
                    index = index,
                    match = match,
                    expanded = expandedMatchId == match.id,
                    onToggleExpanded = {
                        expandedMatchId = if (expandedMatchId == match.id) null else match.id
                    },
                    onChanged = { updated ->
                        onMatchesChanged(matches.toMutableList().apply { set(index, updated) })
                    },
                    onRemove = {
                        expandedMatchId = null
                        onMatchesChanged(matches.toMutableList().apply { removeAt(index) })
                    }
                )
            }
        }
        Button(
            onClick = {
                val newMatch = MatchNote()
                expandedMatchId = newMatch.id
                onMatchesChanged(matches + newMatch)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.match_add))
        }
    }
}

@Composable
private fun MatchNoteEditor(
    index: Int,
    match: MatchNote,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onChanged: (MatchNote) -> Unit,
    onRemove: () -> Unit
) {
    var formatExpanded by remember { mutableStateOf(false) }
    var handednessExpanded by remember { mutableStateOf(false) }
    var gripExpanded by remember { mutableStateOf(false) }
    var photosExpanded by remember { mutableStateOf(false) }
    var equipmentExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var opponentProfiles by remember {
        mutableStateOf(OpponentProfilesPreferences.load(context))
    }
    var opponentProfileMenuOpen by remember { mutableStateOf(false) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        val copiedPaths = uris.mapNotNull {
            MatchPhotoStorage.copyFromUri(context, match.id, it)
        }
        if (copiedPaths.size < uris.size) {
            Toast.makeText(
                context,
                context.getString(R.string.match_photo_import_failed),
                Toast.LENGTH_SHORT
            ).show()
        }
        if (copiedPaths.isNotEmpty()) {
            onChanged(match.copy(photoPaths = match.photoPaths + copiedPaths))
        }
    }
    var pendingCameraCapture by remember { mutableStateOf<Pair<File, Uri>?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val cameraCapture = pendingCameraCapture
        pendingCameraCapture = null
        if (cameraCapture != null) {
            val (cameraFile, cameraUri) = cameraCapture
            if (success) {
                val copiedPath = MatchPhotoStorage.copyFromUri(
                    context,
                    match.id,
                    cameraUri
                )
                if (copiedPath != null) {
                    onChanged(match.copy(photoPaths = match.photoPaths + copiedPath))
                } else {
                    Toast.makeText(
                        context,
                        context.getString(R.string.match_photo_import_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            cameraFile.delete()
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.match_title, index + 1) + " · " +
                            stringResource(
                                if (match.isDoubles) R.string.match_type_doubles
                                else R.string.match_type_singles
                            ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    val opponent = listOf(match.opponentFirstName, match.opponentName)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                        .ifBlank { stringResource(R.string.match_summary_unknown_opponent) }
                    val names = if (match.isDoubles && match.secondOpponentName.isNotBlank()) {
                        stringResource(R.string.match_summary_doubles_opponents, opponent, match.secondOpponentName)
                    } else {
                        opponent
                    }
                    val score = match.scores.mapNotNull {
                        if (it.player.isBlank() && it.opponent.isBlank()) null
                        else "${it.player.ifBlank { "–" }}-${it.opponent.ifBlank { "–" }}"
                    }.joinToString(", ")
                    Text(
                        text = if (score.isBlank()) names else "$names · $score",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(onClick = onToggleExpanded) {
                    Text(
                        text = stringResource(
                            if (expanded) R.string.match_editor_collapse
                            else R.string.match_editor_expand
                        )
                    )
                }
            }
            if (expanded) {
                TextButton(
                    onClick = {
                        match.photoPaths.forEach(MatchPhotoStorage::delete)
                        onRemove()
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(R.string.match_remove))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !match.isDoubles,
                        onClick = { onChanged(match.copy(isDoubles = false)) },
                        label = { Text(text = stringResource(R.string.match_type_singles)) }
                    )
                    FilterChip(
                        selected = match.isDoubles,
                        onClick = { onChanged(match.copy(isDoubles = true)) },
                        label = { Text(text = stringResource(R.string.match_type_doubles)) }
                    )
                }
                if (opponentProfiles.isNotEmpty()) {
                    Box {
                        OutlinedButton(
                            onClick = { opponentProfileMenuOpen = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = stringResource(R.string.match_favorite_opponent_select))
                        }
                        DropdownMenu(
                            expanded = opponentProfileMenuOpen,
                            onDismissRequest = { opponentProfileMenuOpen = false }
                        ) {
                            opponentProfiles.forEach { profile ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = profile.name +
                                                profile.firstName.takeIf { it.isNotBlank() }
                                                    ?.let { " $it" }.orEmpty() +
                                                profile.ranking.takeIf { it.isNotBlank() }
                                                    ?.let { " ($it)" }.orEmpty()
                                        )
                                    },
                                    onClick = {
                                        opponentProfileMenuOpen = false
                                        onChanged(profile.applyTo(match))
                                    }
                                )
                            }
                        }
                    }
                }
                if (match.opponentName.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                val profile = match.toOpponentProfile()
                                opponentProfiles =
                                    OpponentProfilesPreferences.upsert(context, profile)
                                onChanged(match.copy(opponentProfileId = profile.id))
                            }
                        ) {
                            Text(
                                text = stringResource(
                                    if (match.opponentProfileId == null) {
                                        R.string.match_favorite_opponent_add
                                    } else {
                                        R.string.match_favorite_opponent_update
                                    }
                                )
                            )
                        }
                        match.opponentProfileId?.let { profileId ->
                            TextButton(
                                onClick = {
                                    opponentProfiles =
                                        OpponentProfilesPreferences.remove(context, profileId)
                                    onChanged(match.copy(opponentProfileId = null))
                                }
                            ) {
                                Text(text = stringResource(R.string.match_favorite_opponent_remove))
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = match.opponentName,
                    onValueChange = { onChanged(match.copy(opponentName = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(
                            text = stringResource(
                                if (match.isDoubles) {
                                    R.string.match_first_opponent_name
                                } else {
                                    R.string.match_opponent_name
                                }
                            )
                        )
                    },
                    singleLine = true
                )
                OutlinedTextField(
                    value = match.opponentFirstName,
                    onValueChange = { onChanged(match.copy(opponentFirstName = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.match_opponent_first_name)) },
                    singleLine = true
                )
                if (match.isDoubles) {
                    OutlinedTextField(
                        value = match.secondOpponentName,
                        onValueChange = { onChanged(match.copy(secondOpponentName = it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = stringResource(R.string.match_second_opponent_name)) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = match.partnerName,
                        onValueChange = { onChanged(match.copy(partnerName = it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = stringResource(R.string.match_partner_name)) },
                        singleLine = true
                    )
                }
                if (match.opponentName.isNotBlank() || match.opponentFirstName.isNotBlank()) {
                    TextButton(
                        onClick = {
                            val searchUri = Uri.Builder()
                                .scheme("https")
                                .authority("malicence.fftt.com")
                                .path("/consultation/classements/national")
                                .appendQueryParameter("name", match.opponentName.trim())
                                .appendQueryParameter("firstName", match.opponentFirstName.trim())
                                .build()
                            context.startActivity(Intent(Intent.ACTION_VIEW, searchUri))
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(text = stringResource(R.string.match_search_fftt))
                    }
                }
                OutlinedTextField(
                    value = match.opponentRanking,
                    onValueChange = { onChanged(match.copy(opponentRanking = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(
                            text = stringResource(
                                if (match.isDoubles) R.string.match_first_opponent_ranking
                                else R.string.match_opponent_ranking
                            )
                        )
                    },
                    singleLine = true
                )
                Box {
                    OutlinedButton(
                        onClick = { formatExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.match_format) + ": " +
                                stringResource(match.format.labelRes)
                        )
                    }
                    DropdownMenu(
                        expanded = formatExpanded,
                        onDismissRequest = { formatExpanded = false }
                    ) {
                        MatchFormat.entries.forEach { format ->
                            DropdownMenuItem(
                                text = { Text(text = stringResource(format.labelRes)) },
                                onClick = {
                                    formatExpanded = false
                                    onChanged(
                                        match.copy(
                                            format = format,
                                            scores = List(format.gamesCount) { index ->
                                                match.scores.getOrNull(index) ?: GameScore()
                                            }
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(
                        if (match.isDoubles) R.string.match_editor_team_scores
                        else R.string.match_editor_scores
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                match.scores.forEachIndexed { gameIndex, score ->
                    val playerScore = score.player.toIntOrNull()
                    val opponentScore = score.opponent.toIntOrNull()
                    val gameColor = when {
                        playerScore == null || opponentScore == null -> MaterialTheme.colorScheme.surface
                        playerScore > opponentScore -> Color(0xFFE8F5E9)
                        else -> Color(0xFFFFEBEE)
                    }
                    val gameContentColor = when {
                        playerScore == null || opponentScore == null ->
                            MaterialTheme.colorScheme.onSurface
                        playerScore > opponentScore -> Color(0xFF1B5E20)
                        else -> Color(0xFFB71C1C)
                    }
                    val gameIndicator = when {
                        playerScore == null || opponentScore == null -> ""
                        playerScore > opponentScore -> "✓ "
                        else -> "✕ "
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = gameColor,
                        contentColor = gameContentColor
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = gameIndicator + stringResource(R.string.match_game, gameIndex + 1),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            ScoreDropdown(
                                label = stringResource(
                                    if (match.isDoubles) {
                                        R.string.match_our_team_score
                                    } else {
                                        R.string.match_player_score
                                    }
                                ),
                                value = score.player,
                                options = possibleTableTennisScores(opponentScore),
                                onValueSelected = { selected ->
                                    val updatedScores = match.scores.toMutableList()
                                    updatedScores[gameIndex] = score.copy(
                                        player = selected?.toString().orEmpty(),
                                        opponent = if (selected == null) {
                                            score.opponent
                                        } else {
                                            val allowedOpponentScores =
                                                possibleTableTennisScores(selected)
                                            score.opponent.toIntOrNull()
                                                ?.takeIf { it in allowedOpponentScores }
                                                ?.toString()
                                                ?: allowedOpponentScores.singleOrNull()
                                                    ?.toString().orEmpty()
                                        }
                                    )
                                    onChanged(match.copy(scores = updatedScores))
                                },
                                contentColor = gameContentColor,
                                modifier = Modifier.weight(1f)
                            )
                            ScoreDropdown(
                                label = stringResource(
                                    if (match.isDoubles) {
                                        R.string.match_opponent_team_score
                                    } else {
                                        R.string.match_opponent_score
                                    }
                                ),
                                value = score.opponent,
                                options = possibleTableTennisScores(playerScore),
                                onValueSelected = { selected ->
                                    val updatedScores = match.scores.toMutableList()
                                    updatedScores[gameIndex] = score.copy(
                                        player = if (selected == null) {
                                            score.player
                                        } else {
                                            val allowedPlayerScores =
                                                possibleTableTennisScores(selected)
                                            score.player.toIntOrNull()
                                                ?.takeIf { it in allowedPlayerScores }
                                                ?.toString()
                                                ?: allowedPlayerScores.singleOrNull()
                                                    ?.toString().orEmpty()
                                        },
                                        opponent = selected?.toString().orEmpty()
                                    )
                                    onChanged(match.copy(scores = updatedScores))
                                },
                                contentColor = gameContentColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                val playerGamesWon = match.scores.count {
                    val playerScore = it.player.toIntOrNull()
                    val opponentScore = it.opponent.toIntOrNull()
                    playerScore != null && opponentScore != null && playerScore > opponentScore
                }
                val opponentGamesWon = match.scores.count {
                    val playerScore = it.player.toIntOrNull()
                    val opponentScore = it.opponent.toIntOrNull()
                    playerScore != null && opponentScore != null && opponentScore > playerScore
                }
                val gamesToWin = match.format.gamesCount / 2 + 1
                if (playerGamesWon > 0 || opponentGamesWon > 0) {
                    val resultText = when {
                        playerGamesWon >= gamesToWin ->
                            stringResource(R.string.match_result_win)
                        opponentGamesWon >= gamesToWin ->
                            stringResource(R.string.match_result_loss)
                        else ->
                            stringResource(R.string.match_result_in_progress)
                    }
                    val resultColor = when {
                        playerGamesWon >= gamesToWin -> Color(0xFFE8F5E9)
                        opponentGamesWon >= gamesToWin -> Color(0xFFFFEBEE)
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    }
                    val resultContentColor = when {
                        playerGamesWon >= gamesToWin -> Color(0xFF1B5E20)
                        opponentGamesWon >= gamesToWin -> Color(0xFFB71C1C)
                        else -> MaterialTheme.colorScheme.onSecondaryContainer
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = resultColor,
                        contentColor = resultContentColor
                    ) {
                        Text(
                            text = resultText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                OutlinedButton(
                    onClick = { photosExpanded = !photosExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.match_editor_photos, match.photoPaths.size) +
                            if (photosExpanded) " ▴" else " ▾"
                    )
                }
                if (photosExpanded) {
                    MatchPhotosEditor(
                        photoPaths = match.photoPaths,
                        onAddPhoto = { photoPickerLauncher.launch("image/*") },
                        onTakePhoto = {
                            val cameraFile = File(
                                context.cacheDir,
                                "match_capture_${UUID.randomUUID()}.jpg"
                            )
                            val cameraUri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    cameraFile
                            )
                            pendingCameraCapture = cameraFile to cameraUri
                            cameraLauncher.launch(cameraUri)
                        },
                        onRemovePhoto = { path ->
                            MatchPhotoStorage.delete(path)
                            onChanged(match.copy(photoPaths = match.photoPaths - path))
                        }
                    )
                }
                OutlinedButton(
                    onClick = { equipmentExpanded = !equipmentExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val hasEquipmentDetails = match.racketType.isNotBlank() ||
                        match.rubberType.isNotBlank() ||
                        match.forehandRubber != RubberSpecification() ||
                        match.backhandRubber != RubberSpecification() ||
                        match.handedness != null || match.grip != null
                    Text(
                        text = stringResource(
                            if (match.isDoubles) R.string.match_first_opponent_equipment
                            else R.string.match_equipment_section
                        ) +
                            (if (hasEquipmentDetails) " •" else "") +
                            if (equipmentExpanded) " ▴" else " ▾"
                    )
                }
                if (equipmentExpanded) {
                    OutlinedTextField(
                        value = match.racketType,
                        onValueChange = { onChanged(match.copy(racketType = it)) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = stringResource(R.string.match_racket_type)) },
                        singleLine = true
                    )
                    RubberSpecificationEditor(
                        label = stringResource(R.string.match_forehand),
                        specification = match.forehandRubber,
                        onChanged = { onChanged(match.copy(forehandRubber = it)) }
                    )
                    RubberSpecificationEditor(
                        label = stringResource(R.string.match_backhand),
                        specification = match.backhandRubber,
                        onChanged = { onChanged(match.copy(backhandRubber = it)) }
                    )
                    Box {
                        OutlinedButton(
                            onClick = { handednessExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.match_handedness) + ": " +
                                    (match.handedness?.let { stringResource(it.labelRes) } ?: "—")
                            )
                        }
                        DropdownMenu(
                            expanded = handednessExpanded,
                            onDismissRequest = { handednessExpanded = false }
                        ) {
                            OpponentHandedness.entries.forEach { handedness ->
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(handedness.labelRes)) },
                                    onClick = {
                                        handednessExpanded = false
                                        onChanged(match.copy(handedness = handedness))
                                    }
                                )
                            }
                        }
                    }
                    Box {
                        OutlinedButton(
                            onClick = { gripExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.match_grip) + ": " +
                                    (match.grip?.let { stringResource(it.labelRes) } ?: "—")
                            )
                        }
                        DropdownMenu(
                            expanded = gripExpanded,
                            onDismissRequest = { gripExpanded = false }
                        ) {
                            RacketGrip.entries.forEach { grip ->
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(grip.labelRes)) },
                                    onClick = {
                                        gripExpanded = false
                                        onChanged(match.copy(grip = grip))
                                    }
                                )
                            }
                        }
                    }
                }
                if (match.isDoubles) {
                    MatchPlayerDetailsEditor(
                        title = stringResource(R.string.match_second_opponent_details),
                        details = match.secondOpponentDetails,
                        onChanged = { onChanged(match.copy(secondOpponentDetails = it)) }
                    )
                    MatchPlayerDetailsEditor(
                        title = stringResource(R.string.match_partner_details),
                        details = match.partnerDetails,
                        onChanged = { onChanged(match.copy(partnerDetails = it)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchPlayerDetailsEditor(
    title: String,
    details: MatchPlayerDetails,
    onChanged: (MatchPlayerDetails) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var handednessExpanded by remember { mutableStateOf(false) }
    var gripExpanded by remember { mutableStateOf(false) }
    OutlinedButton(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(title + (if (details != MatchPlayerDetails()) " •" else "") +
            if (expanded) " ▴" else " ▾")
    }
    if (expanded) {
        OutlinedTextField(
            value = details.ranking,
            onValueChange = { onChanged(details.copy(ranking = it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.match_player_ranking)) },
            singleLine = true
        )
        OutlinedTextField(
            value = details.racketType,
            onValueChange = { onChanged(details.copy(racketType = it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.match_racket_type)) },
            singleLine = true
        )
        RubberSpecificationEditor(
            label = stringResource(R.string.match_forehand),
            specification = details.forehandRubber,
            onChanged = { onChanged(details.copy(forehandRubber = it)) }
        )
        RubberSpecificationEditor(
            label = stringResource(R.string.match_backhand),
            specification = details.backhandRubber,
            onChanged = { onChanged(details.copy(backhandRubber = it)) }
        )
        Box {
            OutlinedButton(
                onClick = { handednessExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(R.string.match_handedness) + ": " +
                        (details.handedness?.let { stringResource(it.labelRes) } ?: "—")
                )
            }
            DropdownMenu(expanded = handednessExpanded, onDismissRequest = { handednessExpanded = false }) {
                OpponentHandedness.entries.forEach { handedness ->
                    DropdownMenuItem(
                        text = { Text(stringResource(handedness.labelRes)) },
                        onClick = {
                            handednessExpanded = false
                            onChanged(details.copy(handedness = handedness))
                        }
                    )
                }
            }
        }
        Box {
            OutlinedButton(onClick = { gripExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(
                    stringResource(R.string.match_grip) + ": " +
                        (details.grip?.let { stringResource(it.labelRes) } ?: "—")
                )
            }
            DropdownMenu(expanded = gripExpanded, onDismissRequest = { gripExpanded = false }) {
                RacketGrip.entries.forEach { grip ->
                    DropdownMenuItem(
                        text = { Text(stringResource(grip.labelRes)) },
                        onClick = {
                            gripExpanded = false
                            onChanged(details.copy(grip = grip))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchPhotosEditor(
    photoPaths: List<String>,
    onAddPhoto: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemovePhoto: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onAddPhoto) {
                Text(text = stringResource(R.string.match_add_photo))
            }
            OutlinedButton(onClick = onTakePhoto) {
                Text(text = stringResource(R.string.match_take_photo))
            }
        }
        if (photoPaths.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                photoPaths.forEach { path ->
                    val bitmap = remember(path) {
                        BitmapFactory.decodeFile(path)
                    }
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.match_photo_unavailable),
                                modifier = Modifier.padding(8.dp),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        TextButton(
                            onClick = { onRemovePhoto(path) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Text(text = "×")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RubberSpecificationEditor(
    label: String,
    specification: RubberSpecification,
    onChanged: (RubberSpecification) -> Unit
) {
    var typeExpanded by remember { mutableStateOf(false) }
    var variantExpanded by remember { mutableStateOf(false) }
    var thicknessExpanded by remember { mutableStateOf(false) }
    val thicknessOptions = listOf("", "0.5", "0.7", "1.0", "1.5", "1.8", "2.0", "2.1", "2.2")

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Box {
            OutlinedButton(
                onClick = { typeExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.match_rubber_type) + ": " +
                        (specification.type?.let { stringResource(it.labelRes) }
                            ?: stringResource(R.string.match_not_specified))
                )
            }
            DropdownMenu(
                expanded = typeExpanded,
                onDismissRequest = { typeExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.match_not_specified)) },
                    onClick = {
                        typeExpanded = false
                        onChanged(specification.copy(type = null, backsideVariant = null))
                    }
                )
                RubberType.entries.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(text = stringResource(type.labelRes)) },
                        onClick = {
                            typeExpanded = false
                            onChanged(
                                specification.copy(
                                    type = type,
                                    backsideVariant = if (type == RubberType.BACKSIDE) {
                                        specification.backsideVariant
                                    } else {
                                        null
                                    }
                                )
                            )
                        }
                    )
                }
            }
        }
        if (specification.type == RubberType.BACKSIDE) {
            Box {
                OutlinedButton(
                    onClick = { variantExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.match_backside_variant) + ": " +
                            (specification.backsideVariant?.let {
                                stringResource(it.labelRes)
                            } ?: stringResource(R.string.match_not_specified))
                    )
                }
                DropdownMenu(
                    expanded = variantExpanded,
                    onDismissRequest = { variantExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(text = stringResource(R.string.match_not_specified)) },
                        onClick = {
                            variantExpanded = false
                            onChanged(specification.copy(backsideVariant = null))
                        }
                    )
                    BacksideVariant.entries.forEach { variant ->
                        DropdownMenuItem(
                            text = { Text(text = stringResource(variant.labelRes)) },
                            onClick = {
                                variantExpanded = false
                                onChanged(specification.copy(backsideVariant = variant))
                            }
                        )
                    }
                }
            }
        }
        Box {
            OutlinedButton(
                onClick = { thicknessExpanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.match_sponge_thickness) + ": " +
                        (specification.spongeThicknessMm.ifBlank {
                            stringResource(R.string.match_not_specified)
                        })
                )
            }
            DropdownMenu(
                expanded = thicknessExpanded,
                onDismissRequest = { thicknessExpanded = false }
            ) {
                thicknessOptions.forEach { thickness ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = thickness.ifBlank {
                                    stringResource(R.string.match_not_specified)
                                }
                            )
                        },
                        onClick = {
                            thicknessExpanded = false
                            onChanged(specification.copy(spongeThicknessMm = thickness))
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = specification.brand,
            onValueChange = { onChanged(specification.copy(brand = it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.match_rubber_brand)) },
            singleLine = true
        )
        OutlinedTextField(
            value = specification.model,
            onValueChange = { onChanged(specification.copy(model = it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.match_rubber_model)) },
            singleLine = true
        )
    }
}

@Composable
private fun ScoreDropdown(
    label: String,
    value: String,
    options: List<Int>,
    onValueSelected: (Int?) -> Unit,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.semantics {
            contentDescription = label
        }
    ) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = contentColor
            )
        ) {
            Text(
                text = value.ifBlank { "—" },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.match_clear_score)) },
                onClick = {
                    expanded = false
                    onValueSelected(null)
                }
            )
            options.forEach { score ->
                DropdownMenuItem(
                    text = { Text(text = score.toString()) },
                    onClick = {
                        expanded = false
                        onValueSelected(score)
                    }
                )
            }
        }
    }
}

private fun possibleTableTennisScores(selectedScore: Int?): List<Int> =
    when {
        selectedScore == null -> (0..30).toList()
        selectedScore <= 9 -> listOf(11)
        selectedScore == 10 -> listOf(12)
        selectedScore == 11 -> (0..9).toList() + 13
        else -> listOf(selectedScore - 2, selectedScore + 2)
            .filter { it in 0..30 }
            .distinct()
    }

@Composable
private fun EventLinksEditor(
    links: List<EventLink>,
    onLinksChanged: (List<EventLink>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var urlError by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    Text(
        text = stringResource(R.string.event_links_label),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold
    )

    links.forEachIndexed { index, link ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = link.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = {
                    onLinksChanged(links.toMutableList().apply { removeAt(index) })
                }
            ) {
                Text(text = stringResource(R.string.action_remove))
            }
        }
    }

    OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = stringResource(R.string.event_link_title)) },
        singleLine = true
    )
    OutlinedTextField(
        value = url,
        onValueChange = {
            url = it
            urlError = false
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = stringResource(R.string.event_link_url)) },
        placeholder = { Text(text = "https://…") },
        supportingText = if (urlError) {
            { Text(text = stringResource(R.string.event_link_invalid)) }
        } else {
            null
        },
        isError = urlError,
        singleLine = true
    )
    TextButton(
        onClick = {
            val trimmedUrl = url.trim()
            val scheme = Uri.parse(trimmedUrl).scheme
            if (trimmedUrl.isBlank() || scheme !in setOf("http", "https")) {
                urlError = true
            } else {
                onLinksChanged(
                    links + EventLink(
                        title = title.trim().ifBlank { trimmedUrl },
                        url = trimmedUrl
                    )
                )
                title = ""
                url = ""
                urlError = false
            }
        }
    ) {
        Text(text = stringResource(R.string.action_add_link))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
