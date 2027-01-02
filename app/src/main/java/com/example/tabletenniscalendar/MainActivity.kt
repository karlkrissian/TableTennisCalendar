package com.example.tabletenniscalendar

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.tabletenniscalendar.data.AgeCategory
import com.example.tabletenniscalendar.data.CompetitionRepository
import com.example.tabletenniscalendar.data.CompetitionNotesPreferences
import com.example.tabletenniscalendar.data.CustomCalendarEvent
import com.example.tabletenniscalendar.data.CustomCalendarEventPreferences
import com.example.tabletenniscalendar.data.CustomEventReminderScheduler
import com.example.tabletenniscalendar.data.EventReminder
import com.example.tabletenniscalendar.data.EventReminderPreferences
import com.example.tabletenniscalendar.data.EventLink
import com.example.tabletenniscalendar.data.EventLinksPreferences
import com.example.tabletenniscalendar.data.FakeLeagueCompetitionRepository
import com.example.tabletenniscalendar.data.PlayerGender
import com.example.tabletenniscalendar.data.LanguagePreferences
import com.example.tabletenniscalendar.data.MatchNote
import com.example.tabletenniscalendar.data.MatchNotesPreferences
import com.example.tabletenniscalendar.data.UserSelectionPreferences
import com.example.tabletenniscalendar.data.withLanguage
import com.example.tabletenniscalendar.ui.calendar.CompetitionCalendarScreen
import com.example.tabletenniscalendar.ui.catalog.CompetitionsCatalogScreen
import com.example.tabletenniscalendar.ui.setup.PreferencesScreen
import com.example.tabletenniscalendar.ui.summary.MatchSummaryScreen
import com.example.tabletenniscalendar.ui.theme.TableTennisCalendarTheme

private enum class AppTab(
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int
) {
    CALENDAR(R.string.nav_calendar, R.drawable.ic_calendar_month),
    COMPETITIONS(R.string.nav_competitions, R.drawable.ic_list_alt),
    MATCH_SUMMARY(R.string.nav_match_summary, R.drawable.ic_table_tennis),
    PREFERENCES(R.string.nav_setup, R.drawable.ic_tune)
}

private fun MainActivity.requestNotificationPermissionIfNeeded() {
    if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
        android.content.pm.PackageManager.PERMISSION_GRANTED
    ) {
        requestPermissions(
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            NOTIFICATION_PERMISSION_REQUEST_CODE
        )
    }
}

private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 2001

class MainActivity : ComponentActivity() {

    private val competitionRepository: CompetitionRepository = FakeLeagueCompetitionRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val baseContext = LocalContext.current
            var selectedLanguage by remember {
                mutableStateOf(LanguagePreferences.load(baseContext))
            }
            var userSelection by remember {
                mutableStateOf(UserSelectionPreferences.load(baseContext))
            }
            var competitionNotes by remember {
                mutableStateOf(CompetitionNotesPreferences.load(baseContext))
            }
            var eventLinks by remember {
                mutableStateOf(EventLinksPreferences.load(baseContext))
            }
            var matchNotes by remember {
                mutableStateOf(MatchNotesPreferences.load(baseContext))
            }
            var customEvents by remember {
                mutableStateOf(CustomCalendarEventPreferences.load(baseContext))
            }
            var eventReminders by remember {
                mutableStateOf(EventReminderPreferences.load(baseContext))
            }
            LaunchedEffect(Unit) {
                CustomEventReminderScheduler.scheduleAll(baseContext, customEvents)
                CustomEventReminderScheduler.scheduleAllReminders(baseContext, eventReminders)
            }
            var activeTab by remember { mutableStateOf(AppTab.CALENDAR) }

            val localizedContext = remember(baseContext, selectedLanguage) {
                baseContext.withLanguage(selectedLanguage)
            }

            fun updateSelection(newSelection: com.example.tabletenniscalendar.data.UserSelection) {
                userSelection = newSelection
                UserSelectionPreferences.save(baseContext, newSelection)
            }

            fun updateCompetitionNote(competitionId: String, note: String) {
                val updatedNotes = competitionNotes.toMutableMap().apply {
                    if (note.isBlank()) {
                        remove(competitionId)
                    } else {
                        put(competitionId, note)
                    }
                }

                competitionNotes = updatedNotes
                CompetitionNotesPreferences.save(baseContext, updatedNotes)
            }

            fun updateEventLinks(eventId: String, links: List<EventLink>) {
                val updatedLinks = eventLinks.toMutableMap().apply {
                    if (links.isEmpty()) {
                        remove(eventId)
                    } else {
                        put(eventId, links)
                    }
                }
                eventLinks = updatedLinks
                EventLinksPreferences.save(baseContext, updatedLinks)
            }

            fun updateMatchNotes(eventId: String, matches: List<MatchNote>) {
                val updatedMatches = matchNotes.toMutableMap().apply {
                    if (matches.isEmpty()) remove(eventId) else put(eventId, matches)
                }
                matchNotes = updatedMatches
                MatchNotesPreferences.save(baseContext, updatedMatches)
            }

            fun addCustomEvent(event: CustomCalendarEvent) {
                val updatedEvents = customEvents + event
                customEvents = updatedEvents
                CustomCalendarEventPreferences.save(baseContext, updatedEvents)
                CustomEventReminderScheduler.schedule(baseContext, event)
                if (event.reminderMinutesBefore != null) {
                    requestNotificationPermissionIfNeeded()
                }
            }

            fun updateCustomEvent(event: CustomCalendarEvent) {
                val updatedEvents = customEvents.map { current ->
                    if (current.id == event.id) event else current
                }
                customEvents = updatedEvents
                CustomCalendarEventPreferences.save(baseContext, updatedEvents)
                CustomEventReminderScheduler.schedule(baseContext, event)
                if (event.reminderMinutesBefore != null) {
                    requestNotificationPermissionIfNeeded()
                }
            }

            fun removeCustomEvent(eventId: String) {
                val updatedEvents = customEvents.filterNot { it.id == eventId }
                customEvents = updatedEvents
                CustomCalendarEventPreferences.save(baseContext, updatedEvents)
                CustomEventReminderScheduler.cancel(baseContext, eventId)
            }

            fun updateEventReminder(eventId: String, reminder: EventReminder?) {
                val updatedReminders = eventReminders.toMutableList().apply {
                    reminder?.let { updated ->
                        removeAll { it.eventId == updated.eventId }
                        add(updated)
                    } ?: removeAll { it.eventId == eventId }
                }
                if (reminder == null) {
                    CustomEventReminderScheduler.cancel(baseContext, eventId)
                } else {
                    CustomEventReminderScheduler.schedule(baseContext, reminder)
                    if (
                        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                        android.content.pm.PackageManager.PERMISSION_GRANTED
                    ) {
                        requestNotificationPermissionIfNeeded()
                    }
                }
                eventReminders = updatedReminders
                EventReminderPreferences.save(baseContext, updatedReminders)
            }

            val allAvailableCompetitions = remember(
                userSelection.selectedSports,
                userSelection.selectedTypes,
                userSelection.selectedAgeCategory,
                userSelection.selectedGender,
                userSelection.countryCode,
                userSelection.departmentCode
            ) {
                competitionRepository.getCompetitions(
                    sports = userSelection.selectedSports,
                    types = userSelection.selectedTypes,
                    countryCode = userSelection.countryCode,
                    departmentCode = userSelection.departmentCode
                ).filter { competition ->
                    competition.matchesAgeCategory(userSelection.selectedAgeCategory)
                        && competition.matchesGender(userSelection.selectedGender)
                }
            }

            val availableCompetitions = remember(allAvailableCompetitions) {
                allAvailableCompetitions.filter { it.isVisibleInCatalog() }
            }

            val selectedCompetitions = remember(
                availableCompetitions,
                userSelection.selectedCompetitionIds
            ) {
                availableCompetitions.filter { it.id in userSelection.selectedCompetitionIds }
            }
            val calendarCompetitions = remember(
                availableCompetitions,
                userSelection.selectedCompetitionIds,
                userSelection.followedCompetitionIds,
                customEvents
            ) {
                availableCompetitions.filter {
                    it.id in userSelection.selectedCompetitionIds ||
                        it.id in userSelection.followedCompetitionIds
                } + customEvents.map(CustomCalendarEvent::asCompetition)
            }
            val summaryCompetitions = remember(allAvailableCompetitions, customEvents) {
                (allAvailableCompetitions + customEvents.map(CustomCalendarEvent::asCompetition))
                    .distinctBy { it.id }
            }

            val onToggleParticipation: (String) -> Unit = { competitionId ->
                val updatedIds = if (competitionId in userSelection.selectedCompetitionIds) {
                    userSelection.selectedCompetitionIds - competitionId
                } else {
                    userSelection.selectedCompetitionIds + competitionId
                }
                updateSelection(userSelection.copy(selectedCompetitionIds = updatedIds))
            }
            val onToggleFollow: (String) -> Unit = { competitionId ->
                val updatedIds = if (competitionId in userSelection.followedCompetitionIds) {
                    userSelection.followedCompetitionIds - competitionId
                } else {
                    userSelection.followedCompetitionIds + competitionId
                }
                updateSelection(userSelection.copy(followedCompetitionIds = updatedIds))
            }

            val onLanguageSelected: (com.example.tabletenniscalendar.data.AppLanguage) -> Unit = { newLanguage ->
                selectedLanguage = newLanguage
                LanguagePreferences.save(baseContext, newLanguage)
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedContext.resources.configuration
            ) {
                TableTennisCalendarTheme {
                    Scaffold(
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            NavigationBar {
                                AppTab.entries.forEach { tab ->
                                    val showBadge = tab == AppTab.COMPETITIONS &&
                                        selectedCompetitions.isNotEmpty()
                                    NavigationBarItem(
                                        selected = activeTab == tab,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            if (showBadge) {
                                                BadgedBox(
                                                    badge = {
                                                        Badge {
                                                            Text(text = selectedCompetitions.size.toString())
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        painter = painterResource(tab.iconRes),
                                                        contentDescription = null
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    painter = painterResource(tab.iconRes),
                                                    contentDescription = null
                                                )
                                            }
                                        },
                                        label = {
                                            Text(text = stringResource(tab.labelRes))
                                        }
                                    )
                                }
                            }

                        }
                    ) { outerPadding ->
                        val bottomInsets = PaddingValues(
                            bottom = outerPadding.calculateBottomPadding()
                        )
                        val contentModifier = Modifier
                            .padding(bottomInsets)
                            .consumeWindowInsets(bottomInsets)

                        when (activeTab) {
                            AppTab.CALENDAR -> {
                                CompetitionCalendarScreen(
                                    selectedCompetitions = calendarCompetitions,
                                    participatingCompetitionIds = userSelection.selectedCompetitionIds,
                                    followedCompetitionIds = userSelection.followedCompetitionIds,
                                    selectedLanguage = selectedLanguage,
                                    onLanguageSelected = onLanguageSelected,
                                    onToggleParticipation = onToggleParticipation,
                                    onToggleFollow = onToggleFollow,
                                    eventNotes = competitionNotes,
                                    onEventNoteChanged = ::updateCompetitionNote,
                                    eventLinks = eventLinks,
                                    onEventLinksChanged = ::updateEventLinks,
                                    matchNotes = matchNotes,
                                    onMatchNotesChanged = ::updateMatchNotes,
                                    eventReminders = eventReminders.associate {
                                        it.eventId to it.minutesBefore
                                    },
                                    onEventReminderChanged = ::updateEventReminder,
                                    customEvents = customEvents,
                                    onAddCustomEvent = ::addCustomEvent,
                                    onUpdateCustomEvent = ::updateCustomEvent,
                                    onDeleteCustomEvent = ::removeCustomEvent,
                                    onBrowseCompetitions = { activeTab = AppTab.COMPETITIONS },
                                    modifier = contentModifier
                                )
                            }

                            AppTab.COMPETITIONS -> {
                                CompetitionsCatalogScreen(
                                    competitions = availableCompetitions,
                                    selection = userSelection,
                                    selectedLanguage = selectedLanguage,
                                    onLanguageSelected = onLanguageSelected,
                                    onToggleParticipation = onToggleParticipation,
                                    onToggleFollow = onToggleFollow,
                                    eventNotes = competitionNotes,
                                    onEventNoteChanged = ::updateCompetitionNote,
                                    eventLinks = eventLinks,
                                    onEventLinksChanged = ::updateEventLinks,
                                    matchNotes = matchNotes,
                                    onMatchNotesChanged = ::updateMatchNotes,
                                    onEditPreferences = { activeTab = AppTab.PREFERENCES },
                                    modifier = contentModifier
                                )
                            }

                            AppTab.MATCH_SUMMARY -> {
                                MatchSummaryScreen(
                                    matchesByEvent = matchNotes,
                                    competitions = summaryCompetitions,
                                    selectedLanguage = selectedLanguage,
                                    modifier = contentModifier
                                )
                            }

                            AppTab.PREFERENCES -> {
                                PreferencesScreen(
                                    selection = userSelection,
                                    matchingCompetitionsCount = availableCompetitions.size,
                                    selectedLanguage = selectedLanguage,
                                    onLanguageSelected = onLanguageSelected,
                                    onToggleSport = { sport ->
                                        val nextSports = if (sport in userSelection.selectedSports) {
                                            // Keep at least one sport selected when toggling off
                                            val candidate = userSelection.selectedSports - sport
                                            candidate.ifEmpty { userSelection.selectedSports }
                                        } else {
                                            userSelection.selectedSports + sport
                                        }
                                        updateSelection(userSelection.copy(selectedSports = nextSports))
                                    },
                                    onToggleCompetitionType = { type ->
                                        val nextTypes = if (type in userSelection.selectedTypes) {
                                            userSelection.selectedTypes - type
                                        } else {
                                            userSelection.selectedTypes + type
                                        }
                                        updateSelection(userSelection.copy(selectedTypes = nextTypes))
                                    },
                                    onAgeCategorySelected = { ageCategory ->
                                        updateSelection(userSelection.copy(selectedAgeCategory = ageCategory))
                                    },
                                    onGenderSelected = { gender ->
                                        updateSelection(userSelection.copy(selectedGender = gender))
                                    },
                                    onCountrySelected = { countryCode ->
                                        val defaultDept = com.example.tabletenniscalendar.data.GeographyCatalog
                                            .findCountry(countryCode)
                                            .departments
                                            .firstOrNull()
                                            ?.code
                                            ?: userSelection.departmentCode
                                        updateSelection(
                                            userSelection.copy(
                                                countryCode = countryCode,
                                                departmentCode = defaultDept,
                                                clubName = ""
                                            )
                                        )
                                    },
                                    onDepartmentSelected = { deptCode ->
                                        updateSelection(
                                            userSelection.copy(
                                                departmentCode = deptCode,
                                                clubName = ""
                                            )
                                        )
                                    },
                                    onClubNameChanged = { clubName ->
                                        updateSelection(userSelection.copy(clubName = clubName))
                                    },
                                    onBrowseCompetitions = { activeTab = AppTab.COMPETITIONS },
                                    modifier = contentModifier
                                )
                            }
                        }

                    }
                }
            }
        }
    }
}
