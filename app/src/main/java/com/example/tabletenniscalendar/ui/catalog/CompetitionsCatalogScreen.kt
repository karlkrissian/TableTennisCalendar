package com.example.tabletenniscalendar.ui.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tabletenniscalendar.R
import com.example.tabletenniscalendar.data.AppLanguage
import com.example.tabletenniscalendar.data.Competition
import com.example.tabletenniscalendar.data.CompetitionType
import com.example.tabletenniscalendar.data.EventLink
import com.example.tabletenniscalendar.data.MatchNote
import com.example.tabletenniscalendar.data.FakeLeagueCompetitionRepository
import com.example.tabletenniscalendar.data.GeographyCatalog
import com.example.tabletenniscalendar.data.UserSelection
import com.example.tabletenniscalendar.ui.components.CompetitionDetailSheetContent
import com.example.tabletenniscalendar.ui.components.CompetitionFormatBadge
import com.example.tabletenniscalendar.ui.components.CompetitionTypeBadge
import com.example.tabletenniscalendar.ui.components.LanguageMenuButton
import com.example.tabletenniscalendar.ui.theme.TableTennisCalendarTheme

private enum class CatalogFilter {
    ALL,
    SELECTED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompetitionsCatalogScreen(
    competitions: List<Competition>,
    selection: UserSelection,
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onToggleParticipation: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    eventNotes: Map<String, String>,
    onEventNoteChanged: (String, String) -> Unit,
    eventLinks: Map<String, List<EventLink>>,
    onEventLinksChanged: (String, List<EventLink>) -> Unit,
    matchNotes: Map<String, List<MatchNote>>,
    onMatchNotesChanged: (String, List<MatchNote>) -> Unit,
    onEditPreferences: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableStateOf(CatalogFilter.ALL) }
    var listedTypeFilter by remember { mutableStateOf<CompetitionType?>(null) }
    var inspectedCompetitionId by remember { mutableStateOf<String?>(null) }

    val selectedCompetitions = remember(competitions, selection.selectedCompetitionIds) {
        competitions.filter { it.id in selection.selectedCompetitionIds }
    }
    val selectedDatesCount = remember(selectedCompetitions) {
        selectedCompetitions.sumOf { competition -> competition.sessions.count { it.date != null } }
    }
    val typeFilteredCompetitions = remember(competitions, listedTypeFilter) {
        listedTypeFilter?.let { type -> competitions.filter { it.matchesType(type) } } ?: competitions
    }
    val typeFilteredSelectedCompetitions = remember(
        typeFilteredCompetitions,
        selection.selectedCompetitionIds
    ) {
        typeFilteredCompetitions.filter { it.id in selection.selectedCompetitionIds }
    }
    val displayedCompetitions = remember(
        typeFilteredCompetitions,
        typeFilteredSelectedCompetitions,
        activeFilter
    ) {
        when (activeFilter) {
            CatalogFilter.ALL -> typeFilteredCompetitions
            CatalogFilter.SELECTED -> typeFilteredSelectedCompetitions
        }
    }
    val inspectedCompetition = remember(competitions, inspectedCompetitionId) {
        inspectedCompetitionId?.let { id -> competitions.find { it.id == id } }
    }

    val department = remember(selection.countryCode, selection.departmentCode) {
        GeographyCatalog.findDepartment(selection.countryCode, selection.departmentCode)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    LanguageMenuButton(
                        selectedLanguage = selectedLanguage,
                        onLanguageSelected = onLanguageSelected
                    )
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_table_tennis),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.competitions_title),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .paint(
                    painter = painterResource(R.drawable.bg_table_tennis),
                    contentScale = ContentScale.Crop,
                    alpha = 0.42f
                ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "scope_banner") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val showDept = selection.selectedTypes.any { it.requiresDepartment }
                            val sportNames = selection.selectedSports
                                .map { stringResource(it.labelRes) }
                                .joinToString(", ")
                            val deptPart = if (showDept && department != null) {
                                " • ${department.code}"
                            } else {
                                ""
                            }
                            Text(
                                text = sportNames + deptPart,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = stringResource(
                                    R.string.catalog_scope_summary,
                                    selectedCompetitions.size,
                                    selectedDatesCount
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        TextButton(onClick = onEditPreferences) {
                            Text(text = stringResource(R.string.action_edit_preferences))
                        }
                    }
                }
            }

            item(key = "filter_row") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = activeFilter == CatalogFilter.ALL,
                            onClick = { activeFilter = CatalogFilter.ALL },
                            label = {
                                Text(
                                    text = "${stringResource(R.string.filter_all)} (${typeFilteredCompetitions.size})"
                                )
                            }
                        )
                        FilterChip(
                            selected = activeFilter == CatalogFilter.SELECTED,
                            onClick = { activeFilter = CatalogFilter.SELECTED },
                            label = {
                                Text(
                                    text = "${stringResource(R.string.filter_selected)} " +
                                        "(${typeFilteredSelectedCompetitions.size})"
                                )
                            }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.catalog_type_filter),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FilterChip(
                            selected = listedTypeFilter == null,
                            onClick = { listedTypeFilter = null },
                            label = { Text(text = stringResource(R.string.filter_all_types)) }
                        )
                        CompetitionType.entries.forEach { type ->
                            FilterChip(
                                selected = listedTypeFilter == type,
                                onClick = { listedTypeFilter = type },
                                label = { Text(text = stringResource(type.labelRes)) }
                            )
                        }
                    }
                }
            }

            if (displayedCompetitions.isEmpty()) {
                item(key = "empty_catalog") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.no_catalog_competitions),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                items(displayedCompetitions, key = { it.id }) { competition ->
                    CatalogCompetitionCard(
                        competition = competition,
                        language = selectedLanguage,
                        isSelected = competition.id in selection.selectedCompetitionIds,
                        onToggleParticipation = { onToggleParticipation(competition.id) },
                        isFollowed = competition.id in selection.followedCompetitionIds,
                        onToggleFollow = { onToggleFollow(competition.id) },
                        onClick = { inspectedCompetitionId = competition.id }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (inspectedCompetition != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { inspectedCompetitionId = null },
            sheetState = sheetState
        ) {
            CompetitionDetailSheetContent(
                competition = inspectedCompetition,
                language = selectedLanguage,
                isSelected = inspectedCompetition.id in selection.selectedCompetitionIds,
                onToggleParticipation = { onToggleParticipation(inspectedCompetition.id) },
                isFollowed = inspectedCompetition.id in selection.followedCompetitionIds,
                onToggleFollow = { onToggleFollow(inspectedCompetition.id) },
                eventNotes = eventNotes,
                onEventNoteChanged = onEventNoteChanged,
                eventLinks = eventLinks,
                onEventLinksChanged = onEventLinksChanged,
                matchNotes = matchNotes,
                onMatchNotesChanged = onMatchNotesChanged,
                onClose = { inspectedCompetitionId = null }
            )
        }
    }
}

@Composable
private fun CatalogCompetitionCard(
    competition: Competition,
    language: AppLanguage,
    isSelected: Boolean,
    onToggleParticipation: () -> Unit,
    isFollowed: Boolean,
    onToggleFollow: () -> Unit,
    onClick: () -> Unit
) {
    val sessions = remember(competition) { competition.sortedSessions() }
    val locale = language.locale
    val department = remember(competition.countryCode, competition.departmentCode) {
        competition.departmentCode?.let {
            GeographyCatalog.findDepartment(competition.countryCode, it)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompetitionTypeBadge(competition.type)
                    CompetitionFormatBadge(competition.isIndividual)
                }
                Text(
                    text = if (sessions.isNotEmpty() && sessions.all { it.date == null }) {
                        stringResource(R.string.competition_dates_unknown)
                    } else if (sessions.count { it.date != null } == 1) {
                        stringResource(R.string.dates_count_one, 1)
                    } else {
                        stringResource(R.string.dates_count_many, sessions.count { it.date != null })
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = competition.title.resolve(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = competition.leagueName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                department?.let {
                    Text(
                        text = it.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${stringResource(R.string.detail_coefficient)} : " +
                        (competition.rankingCoefficient?.toString()
                            ?: stringResource(R.string.coefficient_unknown)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Multi-date preview strip showing all rounds/dates for this competition
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sessions.forEach { session ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "${session.label.resolve(language)} • " +
                                (session.formattedDateRange(locale)
                                    ?: stringResource(R.string.competition_date_unknown)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = competition.format.resolve(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isFollowed) {
                        Button(
                            onClick = onToggleFollow,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = stringResource(R.string.action_following))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onToggleFollow,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = stringResource(R.string.action_follow))
                        }
                    }
                    if (isSelected) {
                        Button(
                            onClick = onToggleParticipation,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = stringResource(R.string.action_participating))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onToggleParticipation,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = stringResource(R.string.action_participate))
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Catalog French", locale = "fr", showBackground = true)
@Composable
private fun CompetitionsCatalogFrenchPreview() {
    val selection = UserSelection(
        selectedTypes = setOf(CompetitionType.DEPARTMENTAL, CompetitionType.REGIONAL)
    )
    val data = FakeLeagueCompetitionRepository().getCompetitions(
        sports = selection.selectedSports,
        types = selection.selectedTypes,
        countryCode = selection.countryCode,
        departmentCode = selection.departmentCode
    )
    TableTennisCalendarTheme(dynamicColor = false) {
        CompetitionsCatalogScreen(
            competitions = data,
            selection = selection,
            selectedLanguage = AppLanguage.FRENCH,
            onLanguageSelected = {},
            onToggleParticipation = {},
            onToggleFollow = {},
            eventNotes = emptyMap(),
            onEventNoteChanged = { _, _ -> },
            eventLinks = emptyMap(),
            onEventLinksChanged = { _, _ -> },
            matchNotes = emptyMap(),
            onMatchNotesChanged = { _, _ -> },
            onEditPreferences = {}
        )
    }
}
