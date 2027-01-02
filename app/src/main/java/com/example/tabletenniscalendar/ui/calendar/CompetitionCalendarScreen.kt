package com.example.tabletenniscalendar.ui.calendar

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.tabletenniscalendar.R
import com.example.tabletenniscalendar.data.AppLanguage
import com.example.tabletenniscalendar.data.CalendarDate
import com.example.tabletenniscalendar.data.CalendarEntry
import com.example.tabletenniscalendar.data.CalendarYearMonth
import com.example.tabletenniscalendar.data.Competition
import com.example.tabletenniscalendar.data.CompetitionType
import com.example.tabletenniscalendar.data.CustomCalendarEvent
import com.example.tabletenniscalendar.data.CustomEventSuggestionsPreferences
import com.example.tabletenniscalendar.data.EventReminder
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
import java.util.Calendar
import java.util.TimeZone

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
    eventReminders: Map<String, Int>,
    onEventReminderChanged: (String, EventReminder?) -> Unit,
    customEvents: List<CustomCalendarEvent>,
    onAddCustomEvent: (CustomCalendarEvent) -> Unit,
    onUpdateCustomEvent: (CustomCalendarEvent) -> Unit,
    onDeleteCustomEvent: (String) -> Unit,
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
    var isAddEventDialogOpen by remember { mutableStateOf(false) }
    var customEventBeingEdited by remember { mutableStateOf<CustomCalendarEvent?>(null) }
    val customEventsById = remember(customEvents) { customEvents.associateBy { it.id } }
    val seasonMatches = remember(matchNotes) { matchNotes.values.flatten() }

    val allEntries = remember(selectedCompetitions) {
        selectedCompetitions.flatMap { comp ->
            comp.sessions.filter { it.date != null }.map { session -> CalendarEntry(comp, session) }
        }.sortedWith(compareBy<CalendarEntry> { it.date }.thenBy { it.session.startTime })
    }

    val presentTypes = remember(selectedCompetitions) {
        CompetitionType.entries.filter { type -> selectedCompetitions.any { it.matchesType(type) } }
    }

    val filteredEntries = remember(allEntries, activeTypeFilter) {
        val type = activeTypeFilter
        if (type == null) allEntries else allEntries.filter { it.competition.matchesType(type) }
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { isAddEventDialogOpen = true }) {
                            Text(text = stringResource(R.string.action_add_event))
                        }
                        TextButton(
                            onClick = {
                                displayedMonth = today.yearMonth
                                selectedDate = today
                            }
                        ) {
                            Text(text = stringResource(R.string.action_today))
                        }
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
            if (seasonMatches.isNotEmpty()) {
                item(key = "season_match_summary") {
                    SeasonMatchSummaryCard(matches = seasonMatches)
                }
            }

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
                            val count = allEntries.count { it.competition.matchesType(type) }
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
                            reminderMinutesBefore = eventReminders[entry.session.id],
                            onReminderChanged = { minutes ->
                                onEventReminderChanged(
                                    entry.session.id,
                                    minutes?.let {
                                        EventReminder(
                                            eventId = entry.session.id,
                                            title = entry.competition.title.resolve(selectedLanguage),
                                            date = entry.date,
                                            startTime = entry.session.startTime,
                                            location = entry.session.location,
                                            description = entry.competition.description.resolve(
                                                selectedLanguage
                                            ),
                                            minutesBefore = it
                                        )
                                    }
                                )
                            },
                            customEvent = customEventsById[entry.competition.id],
                            onEditCustomEvent = {
                                customEventBeingEdited = customEventsById[entry.competition.id]
                            },
                            onDeleteCustomEvent = {
                                onDeleteCustomEvent(entry.competition.id)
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
                            reminderMinutesBefore = eventReminders[entry.session.id],
                            onReminderChanged = { minutes ->
                                onEventReminderChanged(
                                    entry.session.id,
                                    minutes?.let {
                                        EventReminder(
                                            eventId = entry.session.id,
                                            title = entry.competition.title.resolve(selectedLanguage),
                                            date = entry.date,
                                            startTime = entry.session.startTime,
                                            location = entry.session.location,
                                            description = entry.competition.description.resolve(
                                                selectedLanguage
                                            ),
                                            minutesBefore = it
                                        )
                                    }
                                )
                            },
                            customEvent = customEventsById[entry.competition.id],
                            onEditCustomEvent = {
                                customEventBeingEdited = customEventsById[entry.competition.id]
                            },
                            onDeleteCustomEvent = {
                                onDeleteCustomEvent(entry.competition.id)
                            },
                            onClick = {
                                selectedDate = entry.date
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

    if (isAddEventDialogOpen) {
        CustomCalendarEventDialog(
            selectedLanguage = selectedLanguage,
            initialEvent = null,
            onDismiss = { isAddEventDialogOpen = false },
            onSave = { event ->
                onAddCustomEvent(event)
                displayedMonth = event.date.yearMonth
                selectedDate = event.date
                isAddEventDialogOpen = false
            }
        )
    }

    customEventBeingEdited?.let { event ->
        CustomCalendarEventDialog(
            selectedLanguage = selectedLanguage,
            initialEvent = event,
            onDismiss = { customEventBeingEdited = null },
            onSave = { updatedEvent ->
                onUpdateCustomEvent(updatedEvent)
                displayedMonth = updatedEvent.date.yearMonth
                selectedDate = updatedEvent.date
                customEventBeingEdited = null
            }
        )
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
private fun SuggestionField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    suggestions: List<String>,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenMap: (() -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text(text = label) }
            )
            Box {
                OutlinedButton(onClick = { onMenuExpandedChange(true) }) {
                    Text(text = stringResource(R.string.custom_event_suggestions))
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { onMenuExpandedChange(false) }
                ) {
                    if (suggestions.isEmpty()) {
                        DropdownMenuItem(
                            text = {
                                Text(text = stringResource(R.string.custom_event_no_suggestions))
                            },
                            onClick = { onMenuExpandedChange(false) }
                        )
                    } else {
                        suggestions.forEach { suggestion ->
                            DropdownMenuItem(
                                text = { Text(text = suggestion) },
                                onClick = {
                                    onValueChange(suggestion)
                                    onMenuExpandedChange(false)
                                }
                            )
                        }
                    }
                    if (onOpenMap != null) {
                        OutlinedButton(
                            onClick = onOpenMap,
                            enabled = value.trim().isNotBlank()
                        ) {
                            Text(text = stringResource(R.string.custom_event_open_map))
                        }
                    }
                }
            }
        }
        if (value.trim().isNotBlank()) {
            TextButton(
                onClick = onToggleFavorite,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = stringResource(
                        if (isFavorite) {
                            R.string.custom_event_remove_favorite
                        } else {
                            R.string.custom_event_add_favorite
                        }
                    )
                )
            }
        }
    }
}

private fun openLocationInMaps(context: android.content.Context, location: String) {
    val mapUri = Uri.Builder()
        .scheme("https")
        .authority("www.google.com")
        .path("/maps/search/")
        .appendQueryParameter("api", "1")
        .appendQueryParameter("query", location.trim())
        .build()
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, mapUri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            context.getString(R.string.custom_event_map_unavailable),
            Toast.LENGTH_SHORT
        ).show()
    }
}

@Composable
private fun CustomCalendarEventDialog(
    selectedLanguage: AppLanguage,
    initialEvent: CustomCalendarEvent?,
    onDismiss: () -> Unit,
    onSave: (CustomCalendarEvent) -> Unit
) {
    val locale = selectedLanguage.locale
    val context = LocalContext.current
    var title by remember(initialEvent?.id) { mutableStateOf(initialEvent?.title.orEmpty()) }
    var eventDate by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.date ?: CalendarDate.today())
    }
    var startTime by remember(initialEvent?.id) {
        mutableStateOf(
            initialEvent?.startTime?.takeIf { it.isNotBlank() } ?: defaultEventTime()
        )
    }
    var location by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.location.orEmpty())
    }
    var description by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.description.orEmpty())
    }
    var url by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.url.orEmpty())
    }
    var reminderMinutesBefore by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.reminderMinutesBefore)
    }
    var isDatePickerOpen by remember { mutableStateOf(false) }
    var isTimeMenuOpen by remember { mutableStateOf(false) }
    var isReminderMenuOpen by remember { mutableStateOf(false) }
    var isTitleMenuOpen by remember { mutableStateOf(false) }
    var isLocationMenuOpen by remember { mutableStateOf(false) }
    var favoriteTitles by remember(initialEvent?.id) {
        mutableStateOf(CustomEventSuggestionsPreferences.favoriteTitles(context))
    }
    var favoriteLocations by remember(initialEvent?.id) {
        mutableStateOf(CustomEventSuggestionsPreferences.favoriteLocations(context))
    }
    val recentTitles = remember(initialEvent?.id) {
        CustomEventSuggestionsPreferences.recentTitles(context)
    }
    val recentLocations = remember(initialEvent?.id) {
        CustomEventSuggestionsPreferences.recentLocations(context)
    }
    val timeOptions = remember(startTime) {
        (eventTimeOptions + startTime.takeIf { it.isNotBlank() }).filterNotNull().distinct()
    }

    val validTime = isValidEventTime(startTime)
    val trimmedUrl = url.trim()
    val validUrl = trimmedUrl.isBlank() || isValidEventUrl(trimmedUrl)
    val canSave = title.isNotBlank() &&
        startTime.isNotBlank() &&
        validTime &&
        location.isNotBlank() &&
        validUrl

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(
                        if (initialEvent == null) {
                            R.string.custom_event_title
                        } else {
                            R.string.custom_event_edit_title
                        }
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                SuggestionField(
                    value = title,
                    onValueChange = { title = it },
                    label = stringResource(R.string.custom_event_name),
                    suggestions = (favoriteTitles + recentTitles).distinct(),
                    menuExpanded = isTitleMenuOpen,
                    onMenuExpandedChange = { isTitleMenuOpen = it },
                    isFavorite = title.trim() in favoriteTitles,
                    onToggleFavorite = {
                        val value = title.trim()
                        if (value.isNotBlank()) {
                            CustomEventSuggestionsPreferences.toggleFavoriteTitle(context, value)
                            favoriteTitles =
                                CustomEventSuggestionsPreferences.favoriteTitles(context)
                        }
                    }
                )
                OutlinedButton(
                    onClick = { isDatePickerOpen = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = stringResource(R.string.custom_event_date),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(text = eventDate.formatFull(locale))
                    }
                }
                Box {
                    OutlinedButton(
                        onClick = { isTimeMenuOpen = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = stringResource(R.string.custom_event_time),
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = startTime.ifBlank {
                                    stringResource(R.string.custom_event_time_not_specified)
                                }
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = isTimeMenuOpen,
                        onDismissRequest = { isTimeMenuOpen = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(
                                        R.string.custom_event_time_not_specified
                                    )
                                )
                            },
                            onClick = {
                                startTime = ""
                                isTimeMenuOpen = false
                            }
                        )
                        timeOptions.forEach { time ->
                            DropdownMenuItem(
                                text = { Text(text = time) },
                                onClick = {
                                    startTime = time
                                    isTimeMenuOpen = false
                                }
                            )
                        }
                    }
                }
                SuggestionField(
                    value = location,
                    onValueChange = { location = it },
                    label = stringResource(R.string.custom_event_location),
                    suggestions = (favoriteLocations + recentLocations).distinct(),
                    menuExpanded = isLocationMenuOpen,
                    onMenuExpandedChange = { isLocationMenuOpen = it },
                    isFavorite = location.trim() in favoriteLocations,
                    onToggleFavorite = {
                        val value = location.trim()
                        if (value.isNotBlank()) {
                            CustomEventSuggestionsPreferences.toggleFavoriteLocation(
                                context,
                                value
                            )
                            favoriteLocations =
                                CustomEventSuggestionsPreferences.favoriteLocations(context)
                        }
                    },
                    onOpenMap = {
                        openLocationInMaps(context, location)
                    }
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    label = {
                        Text(text = stringResource(R.string.custom_event_description))
                    }
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(text = stringResource(R.string.custom_event_url)) },
                    isError = trimmedUrl.isNotBlank() && !validUrl,
                    supportingText = if (trimmedUrl.isNotBlank() && !validUrl) {
                        { Text(text = stringResource(R.string.custom_event_invalid_url)) }
                    } else {
                        null
                    }
                )
                Box {
                    OutlinedButton(
                        onClick = { isReminderMenuOpen = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = stringResource(R.string.custom_event_reminder),
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = stringResource(
                                    reminderLabelRes(reminderMinutesBefore)
                                )
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = isReminderMenuOpen,
                        onDismissRequest = { isReminderMenuOpen = false }
                    ) {
                        reminderOptions.forEach { minutes ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(reminderLabelRes(minutes))
                                    )
                                },
                                onClick = {
                                    reminderMinutesBefore = minutes
                                    isReminderMenuOpen = false
                                }
                            )
                        }
                    }
                }
                if (!canSave) {
                    Text(
                        text = stringResource(R.string.custom_event_required),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = stringResource(R.string.custom_event_cancel))
                    }
                    Button(
                        onClick = {
                            CustomEventSuggestionsPreferences.record(
                                context,
                                title,
                                location
                            )
                            onSave(
                                CustomCalendarEvent(
                                    title = title.trim(),
                                    date = eventDate,
                                    startTime = startTime.trim(),
                                    location = location.trim(),
                                    description = description.trim(),
                                    url = trimmedUrl.takeIf { it.isNotBlank() },
                                    reminderMinutesBefore = reminderMinutesBefore
                                ).let { edited ->
                                    initialEvent?.copy(
                                        title = edited.title,
                                        date = edited.date,
                                        startTime = edited.startTime,
                                        location = edited.location,
                                        description = edited.description,
                                        url = edited.url,
                                        reminderMinutesBefore = edited.reminderMinutesBefore
                                    ) ?: edited
                                }
                            )
                        },
                        enabled = canSave
                    ) {
                        Text(
                            text = stringResource(
                                if (initialEvent == null) {
                                    R.string.custom_event_save
                                } else {
                                    R.string.custom_event_save_changes
                                }
                            )
                        )
                    }
                }
            }
        }
    }

    if (isDatePickerOpen) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = eventDate.toUtcMillis()
        )
        DatePickerDialog(
            onDismissRequest = { isDatePickerOpen = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            eventDate = it.toCalendarDate()
                        }
                        isDatePickerOpen = false
                    }
                ) {
                    Text(text = stringResource(R.string.action_done))
                }
            },
            dismissButton = {
                TextButton(onClick = { isDatePickerOpen = false }) {
                    Text(text = stringResource(R.string.custom_event_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun isValidEventTime(value: String): Boolean {
    val parts = value.trim().split(":")
    if (parts.size != 2) return false
    val hour = parts[0].toIntOrNull() ?: return false
    val minute = parts[1].toIntOrNull() ?: return false
    return hour in 0..23 && minute in 0..59 && parts[0].length == 2 && parts[1].length == 2
}

private fun defaultEventTime(): String {
    val now = Calendar.getInstance()
    var hour = now.get(Calendar.HOUR_OF_DAY)
    var minute = ((now.get(Calendar.MINUTE) + 14) / 15) * 15
    if (minute == 60) {
        minute = 0
        hour = (hour + 1) % 24
    }
    return String.format(Locale.ROOT, "%02d:%02d", hour, minute)
}

private fun isValidEventUrl(value: String): Boolean =
    value.startsWith("https://") || value.startsWith("http://")

private val reminderOptions = listOf<Int?>(null, 5, 15, 60, 1440, 10080)

private val eventTimeOptions = (0..23).flatMap { hour ->
    (0..45 step 15).map { minute ->
        String.format(Locale.ROOT, "%02d:%02d", hour, minute)
    }
}

private fun reminderLabelRes(minutes: Int?): Int = when (minutes) {
    5 -> R.string.custom_event_reminder_5
    15 -> R.string.custom_event_reminder_15
    60 -> R.string.custom_event_reminder_60
    1440 -> R.string.custom_event_reminder_1440
    10080 -> R.string.custom_event_reminder_10080
    else -> R.string.custom_event_no_reminder
}

private fun CalendarDate.toUtcMillis(): Long =
    Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(year, month - 1, day, 0, 0, 0)
    }.timeInMillis

private fun Long.toCalendarDate(): CalendarDate =
    Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = this@toCalendarDate
    }.let {
        CalendarDate(
            year = it.get(Calendar.YEAR),
            month = it.get(Calendar.MONTH) + 1,
            day = it.get(Calendar.DAY_OF_MONTH)
        )
    }

@Composable
private fun EventReminderSelector(
    reminderMinutesBefore: Int?,
    onReminderChanged: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    var isMenuOpen by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { isMenuOpen = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.custom_event_reminder))
                Text(
                    text = stringResource(reminderLabelRes(reminderMinutesBefore)),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        DropdownMenu(
            expanded = isMenuOpen,
            onDismissRequest = { isMenuOpen = false }
        ) {
            reminderOptions.forEach { minutes ->
                DropdownMenuItem(
                    text = {
                        Text(text = stringResource(reminderLabelRes(minutes)))
                    },
                    onClick = {
                        isMenuOpen = false
                        onReminderChanged(minutes)
                    }
                )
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
    customEvent: CustomCalendarEvent?,
    note: String,
    onNoteChanged: (String) -> Unit,
    matches: List<MatchNote>,
    onMatchesChanged: (List<MatchNote>) -> Unit,
    reminderMinutesBefore: Int?,
    onReminderChanged: (Int?) -> Unit,
    onEditCustomEvent: () -> Unit,
    onDeleteCustomEvent: () -> Unit,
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
                    text = "${session.formattedDateRange(locale)} • " +
                        session.startTime.ifBlank { stringResource(R.string.competition_time_unknown) },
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
                if (customEvent != null) {
                    competition.description.resolve(language)
                        .takeIf { it.isNotBlank() }
                        ?.let { description ->
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    competition.officialUrl?.let { url ->
                        val context = LocalContext.current
                        TextButton(
                            onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                )
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(text = stringResource(R.string.custom_event_open_url))
                        }
                    }
                    TextButton(
                        onClick = onEditCustomEvent,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(text = stringResource(R.string.custom_event_edit))
                    }
                    var showDeleteConfirmation by remember { mutableStateOf(false) }
                    TextButton(
                        onClick = { showDeleteConfirmation = true },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(text = stringResource(R.string.custom_event_delete))
                    }
                    if (showDeleteConfirmation) {
                        AlertDialog(
                            onDismissRequest = { showDeleteConfirmation = false },
                            title = {
                                Text(text = stringResource(R.string.custom_event_delete))
                            },
                            text = {
                                Text(
                                    text = stringResource(
                                        R.string.custom_event_delete_confirmation
                                    )
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showDeleteConfirmation = false
                                        onDeleteCustomEvent()
                                    }
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.custom_event_delete_confirm
                                        )
                                    )
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { showDeleteConfirmation = false }
                                ) {
                                    Text(text = stringResource(R.string.custom_event_cancel))
                                }
                            }
                        )
                    }
                } else if (isValidEventTime(session.startTime)) {
                    EventReminderSelector(
                        reminderMinutesBefore = reminderMinutesBefore,
                        onReminderChanged = onReminderChanged,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = stringResource(R.string.competition_reminder_time_unknown),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (reminderMinutesBefore != null) {
                        TextButton(onClick = { onReminderChanged(null) }) {
                            Text(text = stringResource(R.string.custom_event_no_reminder))
                        }
                    }
                }
                FullscreenNoteField(
                    note = note,
                    onNoteChanged = onNoteChanged,
                    matches = matches,
                    onMatchesChanged = onMatchesChanged,
                    modifier = Modifier.fillMaxWidth()
                )
                if (customEvent == null) {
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
}

@Preview(name = "Calendar French (Default)", locale = "fr", showBackground = true)
@Composable
private fun CompetitionCalendarFrenchPreview() {
    val sampleToday = CalendarDate(2026, 12, 23)
    val selection = UserSelection()
    val all = FakeLeagueCompetitionRepository().getCompetitions(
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
            eventReminders = emptyMap(),
            onEventReminderChanged = { _, _ -> },
            customEvents = emptyList(),
            onAddCustomEvent = {},
            onUpdateCustomEvent = {},
            onDeleteCustomEvent = {},
            onBrowseCompetitions = {},
            today = sampleToday
        )
    }
}

@Composable
private fun SeasonMatchSummaryCard(matches: List<MatchNote>) {
    fun completedGames(match: MatchNote): List<Pair<Int, Int>> =
        match.scores.mapNotNull { score ->
            val player = score.player.toIntOrNull()
            val opponent = score.opponent.toIntOrNull()
            if (player == null || opponent == null) null else player to opponent
        }

    val matchesWithScores = matches.map { match -> match to completedGames(match) }
        .filter { (_, games) -> games.isNotEmpty() }
    val gamesWon = matchesWithScores.sumOf { (_, games) ->
        games.count { (player, opponent) -> player > opponent }
    }
    val gamesLost = matchesWithScores.sumOf { (_, games) ->
        games.count { (player, opponent) -> player < opponent }
    }
    val gamesToWin = { match: MatchNote -> match.format.gamesCount / 2 + 1 }
    val matchWins = matchesWithScores.count { (match, games) ->
        games.count { (player, opponent) -> player > opponent } >= gamesToWin(match)
    }
    val matchLosses = matchesWithScores.count { (match, games) ->
        games.count { (player, opponent) -> player < opponent } >= gamesToWin(match)
    }
    val matchesInProgress = matchesWithScores.size - matchWins - matchLosses

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.match_season_summary),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(
                    R.string.match_season_matches,
                    matches.size,
                    matchesWithScores.size
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SeasonSummaryStat(
                    value = matchWins,
                    label = stringResource(R.string.match_season_wins)
                )
                SeasonSummaryStat(
                    value = matchLosses,
                    label = stringResource(R.string.match_season_losses)
                )
                SeasonSummaryStat(
                    value = matchesInProgress,
                    label = stringResource(R.string.match_season_in_progress)
                )
                SeasonSummaryStat(
                    value = gamesWon,
                    label = stringResource(R.string.match_season_games_won)
                )
                SeasonSummaryStat(
                    value = gamesLost,
                    label = stringResource(R.string.match_season_games_lost)
                )
            }
        }
    }
}

@Composable
private fun SeasonSummaryStat(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center
        )
    }
}
