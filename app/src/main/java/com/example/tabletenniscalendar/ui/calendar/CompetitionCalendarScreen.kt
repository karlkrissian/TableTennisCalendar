package com.example.tabletenniscalendar.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tabletenniscalendar.R
import com.example.tabletenniscalendar.data.AppLanguage
import com.example.tabletenniscalendar.data.CalendarDate
import com.example.tabletenniscalendar.data.CalendarEntry
import com.example.tabletenniscalendar.data.CalendarYearMonth
import com.example.tabletenniscalendar.data.Competition
import com.example.tabletenniscalendar.data.CompetitionType
import com.example.tabletenniscalendar.data.EventLink
import com.example.tabletenniscalendar.data.MatchNote
import com.example.tabletenniscalendar.data.FakeLeagueCompetitionRepository
import com.example.tabletenniscalendar.data.UserSelection
import com.example.tabletenniscalendar.ui.components.CompetitionDetailSheetContent
import com.example.tabletenniscalendar.ui.components.CompetitionFormatBadge
import com.example.tabletenniscalendar.ui.components.CompetitionTypeBadge
import com.example.tabletenniscalendar.ui.components.FullscreenNoteField
import com.example.tabletenniscalendar.ui.components.LanguageMenuButton
import com.example.tabletenniscalendar.ui.components.typeAccentColor
import com.example.tabletenniscalendar.ui.theme.TableTennisCalendarTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompetitionCalendarScreen(
    selectedCompetitions: List<Competition>,
    participatingCompetitionIds: Set<String>,
    followedCompetitionIds: Set<String>,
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
    onBrowseCompetitions: () -> Unit,
    modifier: Modifier = Modifier,
    today: CalendarDate = remember { CalendarDate.today() }
) {
    val locale = selectedLanguage.locale
    var displayedMonth by remember(today) { mutableStateOf(today.yearMonth) }
    var selectedDate by remember(today) { mutableStateOf(today) }
    var activeTypeFilter by remember { mutableStateOf<CompetitionType?>(null) }
    var inspectedCompetitionId by remember { mutableStateOf<String?>(null) }
    var expandedEventId by remember { mutableStateOf<String?>(null) }

    val allEntries = remember(selectedCompetitions) {
        selectedCompetitions.flatMap { comp ->
            comp.sessions.map { session -> CalendarEntry(comp, session) }
        }.sortedWith(compareBy<CalendarEntry> { it.session.date }.thenBy { it.session.startTime })
    }

    val presentTypes = remember(selectedCompetitions) {
        CompetitionType.entries.filter { type -> selectedCompetitions.any { it.type == type } }
    }

    val filteredEntries = remember(allEntries, activeTypeFilter) {
        val type = activeTypeFilter
        if (type == null) allEntries else allEntries.filter { it.competition.type == type }
    }

    val selectedDayEntries = remember(filteredEntries, selectedDate) {
        filteredEntries.filter { it.session.occursOn(selectedDate) }
    }

    val otherMonthEntries = remember(filteredEntries, displayedMonth, selectedDate) {
        filteredEntries.filter {
            it.session.occursIn(displayedMonth) && !it.session.occursOn(selectedDate)
        }
    }

    val inspectedCompetition = remember(selectedCompetitions, inspectedCompetitionId) {
        inspectedCompetitionId?.let { id -> selectedCompetitions.find { it.id == id } }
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
                            text = stringResource(R.string.calendar_title),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            displayedMonth = today.yearMonth
                            selectedDate = today
                        }
                    ) {
                        Text(text = stringResource(R.string.action_today))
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
            if (presentTypes.size > 1) {
                item(key = "filter_row") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = activeTypeFilter == null,
                            onClick = { activeTypeFilter = null },
                            label = {
                                Text(text = "${stringResource(R.string.filter_all)} (${allEntries.size})")
                            }
                        )
                        presentTypes.forEach { type ->
                            val count = allEntries.count { it.competition.type == type }
                            FilterChip(
                                selected = activeTypeFilter == type,
                                onClick = {
                                    activeTypeFilter = if (activeTypeFilter == type) null else type
                                },
                                label = {
                                    Text(text = "${stringResource(type.labelRes)} ($count)")
                                }
                            )
                        }
                    }
                }
            }

            item(key = "month_calendar") {
                MonthCalendarCard(
                    displayedMonth = displayedMonth,
                    selectedDate = selectedDate,
                    today = today,
                    locale = locale,
                    entries = filteredEntries,
                    presentTypes = presentTypes,
                    onPreviousMonth = { displayedMonth = displayedMonth.plusMonths(-1) },
                    onNextMonth = { displayedMonth = displayedMonth.plusMonths(1) },
                    onDateSelected = { selectedDate = it }
                )
            }

            if (selectedCompetitions.isEmpty()) {
                item(key = "no_selected_competitions") {
                    NoCompetitionsSelectedCard(onBrowseCompetitions = onBrowseCompetitions)
                }
            } else {
                item(key = "selected_day_header") {
                    SectionHeader(
                        title = selectedDate.formatFull(locale),
                        count = selectedDayEntries.size
                    )
                }

                if (selectedDayEntries.isEmpty()) {
                    item(key = "empty_day") {
                        EmptyDayCard(hasOtherInMonth = otherMonthEntries.isNotEmpty())
                    }
                } else {
                    items(
                        items = selectedDayEntries,
                        key = { "day_${it.session.id}" }
                    ) { entry ->
                        CalendarEntryCard(
                            entry = entry,
                            language = selectedLanguage,
                            isExpanded = expandedEventId == entry.session.id,
                            isFollowed = entry.competition.id in followedCompetitionIds &&
                                entry.competition.id !in participatingCompetitionIds,
                            note = eventNotes[entry.session.id].orEmpty(),
                            onNoteChanged = { note ->
                                onEventNoteChanged(entry.session.id, note)
                            },
                            matches = matchNotes[entry.session.id].orEmpty(),
                            onMatchesChanged = { matches ->
                                onMatchNotesChanged(entry.session.id, matches)
                            },
                            onClick = {
                                expandedEventId = if (expandedEventId == entry.session.id) {
                                    null
                                } else {
                                    entry.session.id
                                }
                            },
                            onDetailsClick = { inspectedCompetitionId = entry.competition.id }
                        )
                    }
                }

                if (otherMonthEntries.isNotEmpty()) {
                    item(key = "month_header") {
                        Spacer(modifier = Modifier.height(4.dp))
                        SectionHeader(
                            title = stringResource(
                                R.string.other_in_month_header,
                                displayedMonth.format(locale)
                            ),
                            count = otherMonthEntries.size
                        )
                    }

                    items(
                        items = otherMonthEntries,
                        key = { "month_${it.session.id}" }
                    ) { entry ->
                        CalendarEntryCard(
                            entry = entry,
                            language = selectedLanguage,
                            isExpanded = expandedEventId == entry.session.id,
                            isFollowed = entry.competition.id in followedCompetitionIds &&
                                entry.competition.id !in participatingCompetitionIds,
                            note = eventNotes[entry.session.id].orEmpty(),
                            onNoteChanged = { note ->
                                onEventNoteChanged(entry.session.id, note)
                            },
                            matches = matchNotes[entry.session.id].orEmpty(),
                            onMatchesChanged = { matches ->
                                onMatchNotesChanged(entry.session.id, matches)
                            },
                            onClick = {
                                selectedDate = entry.session.date
                                expandedEventId = if (expandedEventId == entry.session.id) {
                                    null
                                } else {
                                    entry.session.id
                                }
                            },
                            onDetailsClick = { inspectedCompetitionId = entry.competition.id }
                        )
                    }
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
                isSelected = inspectedCompetition.id in participatingCompetitionIds,
                onToggleParticipation = {
                    val id = inspectedCompetition.id
                    inspectedCompetitionId = null
                    onToggleParticipation(id)
                },
                isFollowed = inspectedCompetition.id in followedCompetitionIds,
                onToggleFollow = {
                    onToggleFollow(inspectedCompetition.id)
                },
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
private fun MonthCalendarCard(
    displayedMonth: CalendarYearMonth,
    selectedDate: CalendarDate,
    today: CalendarDate,
    locale: Locale,
    entries: List<CalendarEntry>,
    presentTypes: List<CompetitionType>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (CalendarDate) -> Unit
) {
    val weekDayLabels = listOf(
        stringResource(R.string.weekday_mon),
        stringResource(R.string.weekday_tue),
        stringResource(R.string.weekday_wed),
        stringResource(R.string.weekday_thu),
        stringResource(R.string.weekday_fri),
        stringResource(R.string.weekday_sat),
        stringResource(R.string.weekday_sun)
    )

    val firstOffset = remember(displayedMonth) { displayedMonth.firstDayOffsetMondayFirst() }
    val daysCount = remember(displayedMonth) { displayedMonth.daysInMonth() }
    val totalCells = remember(firstOffset, daysCount) {
        val used = firstOffset + daysCount
        ((used + 6) / 7) * 7
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.78f)
        )
    ) {
        Box {
            Image(
                painter = painterResource(R.drawable.bg_table_tennis),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.75f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .align(Alignment.TopCenter)
            )
            Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_left),
                        contentDescription = stringResource(R.string.previous_month)
                    )
                }
                Text(
                    text = displayedMonth.format(locale),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onNextMonth) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = stringResource(R.string.next_month)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                weekDayLabels.forEach { dayName ->
                    Text(
                        text = dayName,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val rowCount = totalCells / 7
            for (row in 0 until rowCount) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNumber = cellIndex - firstOffset + 1
                        if (dayNumber in 1..daysCount) {
                            val date = CalendarDate(
                                displayedMonth.year,
                                displayedMonth.month,
                                dayNumber
                            )
                            val dayEntries = entries.filter { it.session.occursOn(date) }
                            CalendarDayCell(
                                date = date,
                                locale = locale,
                                isSelected = date == selectedDate,
                                isToday = date == today,
                                dayEntries = dayEntries,
                                onClick = { onDateSelected(date) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        }
                    }
                }
            }

            if (presentTypes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    presentTypes.forEach { type ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(typeAccentColor(type))
                            )
                            Text(
                                text = stringResource(type.labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
private fun CalendarDayCell(
    date: CalendarDate,
    locale: Locale,
    isSelected: Boolean,
    isToday: Boolean,
    dayEntries: List<CalendarEntry>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val borderModifier = if (isToday && !isSelected) {
        Modifier.border(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary,
            shape = CircleShape
        )
    } else {
        Modifier
    }

    val summary = when (dayEntries.size) {
        0 -> ""
        1 -> ", " + stringResource(R.string.competition_count_one, 1)
        else -> ", " + stringResource(R.string.competition_count_many, dayEntries.size)
    }
    val accessibilityLabel = "${date.formatFull(locale)}$summary"

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(borderModifier)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                selected = isSelected
                contentDescription = accessibilityLabel
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = date.day.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected || isToday || dayEntries.isNotEmpty()) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                },
                color = textColor
            )
            Box(
                modifier = Modifier.height(7.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (dayEntries.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dayEntries.take(3).forEach { entry ->
                            val dotColor = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                typeAccentColor(entry.competition.type)
                            }
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun EmptyDayCard(hasOtherInMonth: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_table_tennis),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.no_events_today),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (hasOtherInMonth) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.no_events_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun NoCompetitionsSelectedCard(onBrowseCompetitions: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_table_tennis),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = stringResource(R.string.no_selected_competitions_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.no_selected_competitions_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Button(onClick = onBrowseCompetitions) {
                Text(text = stringResource(R.string.action_browse_competitions))
            }
        }
    }
}

@Composable
private fun CalendarEntryCard(
    entry: CalendarEntry,
    language: AppLanguage,
    isExpanded: Boolean,
    isFollowed: Boolean,
    note: String,
    onNoteChanged: (String) -> Unit,
    matches: List<MatchNote>,
    onMatchesChanged: (List<MatchNote>) -> Unit,
    onClick: () -> Unit,
    onDetailsClick: () -> Unit
) {
    val competition = entry.competition
    val session = entry.session
    val locale = language.locale

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFollowed) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = session.label.resolve(language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = competition.title.resolve(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_schedule),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${session.formattedDateRange(locale)} • ${session.startTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = session.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = competition.leagueName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (isFollowed) {
                Text(
                    text = stringResource(R.string.status_followed),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (isExpanded) {
                FullscreenNoteField(
                    note = note,
                    onNoteChanged = onNoteChanged,
                    matches = matches,
                    onMatchesChanged = onMatchesChanged,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = onDetailsClick,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(R.string.action_details))
                }
            }
        }
    }
}

@Preview(name = "Calendar French (Default)", locale = "fr", showBackground = true)
@Composable
private fun CompetitionCalendarFrenchPreview() {
    val sampleToday = CalendarDate(2026, 12, 23)
    val selection = UserSelection()
    val all = FakeLeagueCompetitionRepository(sampleToday).getCompetitions(
        sports = selection.selectedSports,
        types = selection.selectedTypes,
        countryCode = selection.countryCode,
        departmentCode = selection.departmentCode
    )
    TableTennisCalendarTheme(dynamicColor = false) {
        CompetitionCalendarScreen(
            selectedCompetitions = all.filter { it.id in selection.selectedCompetitionIds },
            participatingCompetitionIds = selection.selectedCompetitionIds,
            followedCompetitionIds = selection.followedCompetitionIds,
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
            onBrowseCompetitions = {},
            today = sampleToday
        )
    }
}
