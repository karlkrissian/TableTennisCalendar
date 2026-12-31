package com.example.tabletenniscalendar.ui.setup

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.tabletenniscalendar.data.AgeCategory
import com.example.tabletenniscalendar.data.AppLanguage
import com.example.tabletenniscalendar.data.CompetitionType
import com.example.tabletenniscalendar.data.ClubCatalog
import com.example.tabletenniscalendar.data.Department
import com.example.tabletenniscalendar.data.GeographyCatalog
import com.example.tabletenniscalendar.data.BacksideVariant
import com.example.tabletenniscalendar.data.CustomEventSuggestionsPreferences
import com.example.tabletenniscalendar.data.OpponentHandedness
import com.example.tabletenniscalendar.data.OpponentProfile
import com.example.tabletenniscalendar.data.OpponentProfilesPreferences
import com.example.tabletenniscalendar.data.PlayerGender
import com.example.tabletenniscalendar.data.RacketGrip
import com.example.tabletenniscalendar.data.RubberSpecification
import com.example.tabletenniscalendar.data.RubberType
import com.example.tabletenniscalendar.data.Sport
import com.example.tabletenniscalendar.data.UserSelection
import com.example.tabletenniscalendar.ui.components.LanguageMenuButton
import com.example.tabletenniscalendar.ui.theme.TableTennisCalendarTheme

private enum class FavoriteTextKind {
    EVENT,
    LOCATION
}

private data class FavoriteTextEditorState(
    val kind: FavoriteTextKind,
    val original: String,
    val value: String
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PreferencesScreen(
    selection: UserSelection,
    matchingCompetitionsCount: Int,
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onToggleSport: (Sport) -> Unit,
    onToggleCompetitionType: (CompetitionType) -> Unit,
    onAgeCategorySelected: (AgeCategory) -> Unit,
    onGenderSelected: (PlayerGender) -> Unit,
    onCountrySelected: (String) -> Unit,
    onDepartmentSelected: (String) -> Unit,
    onClubNameChanged: (String) -> Unit,
    onBrowseCompetitions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCountry = remember(selection.countryCode) {
        GeographyCatalog.findCountry(selection.countryCode)
    }
    val selectedDepartment = remember(selection.countryCode, selection.departmentCode) {
        GeographyCatalog.findDepartment(selection.countryCode, selection.departmentCode)
    }
    val showDepartmentSection = selection.selectedTypes.any { it.requiresDepartment }

    var showCountryMenu by remember { mutableStateOf(false) }
    var showDepartmentSheet by remember { mutableStateOf(false) }
    var showClubMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val officialClubFinderUrl = "https://www.fftt.com/site/structures/clubs"
    var favoriteTitles by remember {
        mutableStateOf(CustomEventSuggestionsPreferences.favoriteTitles(context))
    }
    var favoriteLocations by remember {
        mutableStateOf(CustomEventSuggestionsPreferences.favoriteLocations(context))
    }
    var opponentProfiles by remember {
        mutableStateOf(OpponentProfilesPreferences.load(context))
    }
    var favoriteTextEditor by remember { mutableStateOf<FavoriteTextEditorState?>(null) }
    var editingOpponentProfile by remember { mutableStateOf<OpponentProfile?>(null) }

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
                    Text(
                        text = stringResource(R.string.setup_title),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "sports_card") {
                SectionCard(
                    title = stringResource(R.string.setup_sports_section),
                    subtitle = stringResource(R.string.setup_sports_hint)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Sport.entries.forEach { sport ->
                            val isSelected = sport in selection.selectedSports
                            FilterChip(
                                selected = isSelected,
                                onClick = { onToggleSport(sport) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(
                                            if (isSelected) R.drawable.ic_check_circle else R.drawable.ic_table_tennis
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                label = { Text(text = stringResource(sport.labelRes)) }
                            )
                        }
                    }
                }
            }

            item(key = "types_card") {
                SectionCard(
                    title = stringResource(R.string.setup_types_section),
                    subtitle = stringResource(R.string.setup_types_hint)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompetitionType.entries.forEach { type ->
                            val isSelected = type in selection.selectedTypes
                            FilterChip(
                                selected = isSelected,
                                onClick = { onToggleCompetitionType(type) },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_check_circle),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    null
                                },
                                label = { Text(text = stringResource(type.labelRes)) }
                            )
                        }
                    }
                }
            }

            item(key = "age_card") {
                SectionCard(
                    title = stringResource(R.string.setup_age_section),
                    subtitle = stringResource(R.string.setup_age_hint)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgeCategory.entries.forEach { category ->
                            val isSelected = selection.selectedAgeCategory == category
                            FilterChip(
                                selected = isSelected,
                                onClick = { onAgeCategorySelected(category) },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_check_circle),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    null
                                },
                                label = { Text(text = stringResource(category.labelRes)) }
                            )
                        }
                    }
                }
            }

            item(key = "gender_card") {
                SectionCard(
                    title = stringResource(R.string.setup_gender_section),
                    subtitle = stringResource(R.string.setup_gender_hint)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlayerGender.entries.forEach { gender ->
                            val isSelected = selection.selectedGender == gender
                            FilterChip(
                                selected = isSelected,
                                onClick = { onGenderSelected(gender) },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_check_circle),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    null
                                },
                                label = { Text(text = stringResource(gender.labelRes)) }
                            )
                        }
                    }
                }
            }

            if (showDepartmentSection) {
                item(key = "location_card") {
                    SectionCard(
                        title = stringResource(R.string.setup_location_section),
                        subtitle = stringResource(R.string.setup_location_hint)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box {
                                PickerField(
                                    label = stringResource(R.string.setup_country_label),
                                    value = stringResource(selectedCountry.labelRes),
                                    onClick = { showCountryMenu = true }
                                )
                                DropdownMenu(
                                    expanded = showCountryMenu,
                                    onDismissRequest = { showCountryMenu = false }
                                ) {
                                    GeographyCatalog.countries.forEach { country ->
                                        DropdownMenuItem(
                                            text = { Text(text = stringResource(country.labelRes)) },
                                            onClick = {
                                                showCountryMenu = false
                                                onCountrySelected(country.code)
                                            }
                                        )
                                    }
                                }
                            }

                            PickerField(
                                label = stringResource(R.string.setup_department_label),
                                value = selectedDepartment?.displayName ?: "",
                                onClick = { showDepartmentSheet = true }
                            )

                            OutlinedTextField(
                                value = selection.clubName,
                                onValueChange = onClubNameChanged,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text(text = stringResource(R.string.setup_club_label)) },
                                placeholder = { Text(text = stringResource(R.string.setup_club_hint)) },
                                singleLine = true
                            )
                            val localClubs = selectedDepartment?.let {
                                ClubCatalog.clubsForDepartment(it.code)
                            }.orEmpty()
                            if (localClubs.isNotEmpty()) {
                                Box {
                                    TextButton(
                                        onClick = { showClubMenu = true }
                                    ) {
                                        Text(text = stringResource(R.string.setup_club_choose))
                                    }
                                    DropdownMenu(
                                        expanded = showClubMenu,
                                        onDismissRequest = { showClubMenu = false }
                                    ) {
                                        localClubs.forEach { club ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = club.name,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                onClick = {
                                                    onClubNameChanged(club.name)
                                                    showClubMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            TextButton(
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(officialClubFinderUrl))
                                    )
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(text = stringResource(R.string.setup_club_finder))
                            }

                            if (selectedDepartment != null) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_location_on),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.setup_league_source,
                                                selectedDepartment.leagueName
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "summary_cta") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(
                            R.string.setup_matching_summary,
                            matchingCompetitionsCount
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onBrowseCompetitions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_browse_competitions),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item(key = "favorites_card") {
                SectionCard(
                    title = stringResource(R.string.setup_favorites_section),
                    subtitle = stringResource(R.string.setup_favorites_hint)
                ) {
                    FavoriteTextList(
                        title = stringResource(R.string.setup_favorite_events),
                        values = favoriteTitles,
                        emptyText = stringResource(R.string.setup_favorites_empty),
                        onAdd = {
                            favoriteTextEditor = FavoriteTextEditorState(
                                kind = FavoriteTextKind.EVENT,
                                original = "",
                                value = ""
                            )
                        },
                        onEdit = { value ->
                            favoriteTextEditor = FavoriteTextEditorState(
                                kind = FavoriteTextKind.EVENT,
                                original = value,
                                value = value
                            )
                        },
                        onDelete = {
                            favoriteTitles = CustomEventSuggestionsPreferences.removeFavoriteTitle(
                                context,
                                it
                            )
                        }
                    )
                    FavoriteTextList(
                        title = stringResource(R.string.setup_favorite_locations),
                        values = favoriteLocations,
                        emptyText = stringResource(R.string.setup_favorites_empty),
                        onAdd = {
                            favoriteTextEditor = FavoriteTextEditorState(
                                kind = FavoriteTextKind.LOCATION,
                                original = "",
                                value = ""
                            )
                        },
                        onEdit = { value ->
                            favoriteTextEditor = FavoriteTextEditorState(
                                kind = FavoriteTextKind.LOCATION,
                                original = value,
                                value = value
                            )
                        },
                        onDelete = {
                            favoriteLocations =
                                CustomEventSuggestionsPreferences.removeFavoriteLocation(
                                    context,
                                    it
                                )
                        }
                    )
                    FavoriteOpponentList(
                        profiles = opponentProfiles,
                        emptyText = stringResource(R.string.setup_favorites_empty),
                        onAdd = { editingOpponentProfile = OpponentProfile() },
                        onEdit = { editingOpponentProfile = it },
                        onDelete = {
                            opponentProfiles =
                                OpponentProfilesPreferences.remove(context, it.id)
                        }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showDepartmentSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showDepartmentSheet = false },
            sheetState = sheetState
        ) {
            DepartmentPickerSheetContent(
                departments = selectedCountry.departments,
                selectedCode = selection.departmentCode,
                onSelect = { dept ->
                    showDepartmentSheet = false
                    onDepartmentSelected(dept.code)
                }
            )
        }
    }

    favoriteTextEditor?.let { editor ->
        AlertDialog(
            onDismissRequest = { favoriteTextEditor = null },
            title = {
                Text(
                    text = stringResource(
                        if (editor.kind == FavoriteTextKind.EVENT) {
                            if (editor.original.isBlank()) {
                                R.string.setup_add_favorite_event
                            } else {
                            R.string.setup_edit_favorite_event
                            }
                        } else {
                            if (editor.original.isBlank()) {
                                R.string.setup_add_favorite_location
                            } else {
                                R.string.setup_edit_favorite_location
                            }
                        }
                    )
                )
            },
            text = {
                OutlinedTextField(
                    value = editor.value,
                    onValueChange = { favoriteTextEditor = editor.copy(value = it) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val value = editor.value.trim()
                        if (editor.kind == FavoriteTextKind.EVENT) {
                            favoriteTitles = CustomEventSuggestionsPreferences.updateFavoriteTitle(
                                context,
                                editor.original,
                                value
                            )
                        } else {
                            favoriteLocations =
                                CustomEventSuggestionsPreferences.updateFavoriteLocation(
                                    context,
                                    editor.original,
                                    value
                                )
                        }
                        favoriteTextEditor = null
                    }
                ) {
                    Text(text = stringResource(R.string.custom_event_save_changes))
                }
            },
            dismissButton = {
                TextButton(onClick = { favoriteTextEditor = null }) {
                    Text(text = stringResource(R.string.custom_event_cancel))
                }
            }
        )
    }

    editingOpponentProfile?.let { profile ->
        OpponentProfileEditorDialog(
            profile = profile,
            onDismiss = { editingOpponentProfile = null },
            onSave = {
                opponentProfiles = OpponentProfilesPreferences.upsert(context, it)
                editingOpponentProfile = null
            }
        )
    }
}

@Composable
private fun FavoriteTextList(
    title: String,
    values: List<String>,
    emptyText: String,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            TextButton(onClick = onAdd) {
                Text(text = stringResource(R.string.action_add_favorite))
            }
        }
        if (values.isEmpty()) {
            Text(text = emptyText, style = MaterialTheme.typography.bodySmall)
        } else {
            values.forEach { value ->
                FavoriteValueRow(
                    value = value,
                    onEdit = { onEdit(value) },
                    onDelete = { onDelete(value) }
                )
            }
        }
    }
}

@Composable
private fun FavoriteOpponentList(
    profiles: List<OpponentProfile>,
    emptyText: String,
    onAdd: () -> Unit,
    onEdit: (OpponentProfile) -> Unit,
    onDelete: (OpponentProfile) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.setup_favorite_players),
                style = MaterialTheme.typography.titleSmall
            )
            TextButton(onClick = onAdd) {
                Text(text = stringResource(R.string.action_add_favorite))
            }
        }
        if (profiles.isEmpty()) {
            Text(text = emptyText, style = MaterialTheme.typography.bodySmall)
        } else {
            profiles.forEach { profile ->
                FavoriteValueRow(
                    value = listOf(profile.firstName, profile.name)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                        .ifBlank { stringResource(R.string.setup_favorite_player_unknown) },
                    secondary = listOf(profile.ranking, profile.racketType)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    onEdit = { onEdit(profile) },
                    onDelete = { onDelete(profile) }
                )
            }
        }
    }
}

@Composable
private fun FavoriteValueRow(
    value: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    secondary: String = ""
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = value, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (secondary.isNotBlank()) {
                    Text(
                        text = secondary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TextButton(onClick = onEdit) {
                Text(text = stringResource(R.string.action_edit_preferences))
            }
            TextButton(onClick = onDelete) {
                Text(text = stringResource(R.string.action_delete_favorite))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpponentProfileEditorDialog(
    profile: OpponentProfile,
    onDismiss: () -> Unit,
    onSave: (OpponentProfile) -> Unit
) {
    var name by remember(profile.id) { mutableStateOf(profile.name) }
    var firstName by remember(profile.id) { mutableStateOf(profile.firstName) }
    var ranking by remember(profile.id) { mutableStateOf(profile.ranking) }
    var racketType by remember(profile.id) { mutableStateOf(profile.racketType) }
    var handedness by remember(profile.id) { mutableStateOf(profile.handedness) }
    var grip by remember(profile.id) { mutableStateOf(profile.grip) }
    var forehand by remember(profile.id) { mutableStateOf(profile.forehandRubber) }
    var backhand by remember(profile.id) { mutableStateOf(profile.backhandRubber) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (
                        profile.name.isBlank() &&
                        profile.firstName.isBlank() &&
                        profile.ranking.isBlank()
                    ) {
                        R.string.setup_add_favorite_player
                    } else {
                        R.string.setup_edit_favorite_player
                    }
                )
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.match_opponent_first_name)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.match_opponent_name)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = ranking,
                    onValueChange = { ranking = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.match_opponent_ranking)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = racketType,
                    onValueChange = { racketType = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.match_racket_type)) },
                    singleLine = true
                )
                ProfileChoiceField(
                    label = stringResource(R.string.match_handedness),
                    value = handedness?.let { stringResource(it.labelRes) } ?: "",
                    options = OpponentHandedness.entries,
                    optionLabel = { stringResource(it.labelRes) },
                    onSelected = { handedness = it }
                )
                ProfileChoiceField(
                    label = stringResource(R.string.match_grip),
                    value = grip?.let { stringResource(it.labelRes) } ?: "",
                    options = RacketGrip.entries,
                    optionLabel = { stringResource(it.labelRes) },
                    onSelected = { grip = it }
                )
                Text(
                    text = stringResource(R.string.match_forehand),
                    style = MaterialTheme.typography.titleSmall
                )
                RubberEditor(specification = forehand, onChanged = { forehand = it })
                Text(
                    text = stringResource(R.string.match_backhand),
                    style = MaterialTheme.typography.titleSmall
                )
                RubberEditor(specification = backhand, onChanged = { backhand = it })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        profile.copy(
                            name = name.trim(),
                            firstName = firstName.trim(),
                            ranking = ranking.trim(),
                            racketType = racketType.trim(),
                            handedness = handedness,
                            grip = grip,
                            forehandRubber = forehand,
                            backhandRubber = backhand
                        )
                    )
                }
            ) {
                Text(text = stringResource(R.string.custom_event_save_changes))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.custom_event_cancel))
            }
        }
    )
}

@Composable
private fun <T> ProfileChoiceField(
    label: String,
    value: String,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    onSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        PickerField(
            label = label,
            value = value.ifBlank { stringResource(R.string.setup_not_set) },
            onClick = { expanded = true }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = optionLabel(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RubberEditor(
    specification: RubberSpecification,
    onChanged: (RubberSpecification) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        RubberType.entries.forEach { type ->
            FilterChip(
                selected = specification.type == type,
                onClick = {
                    onChanged(
                        specification.copy(
                            type = type,
                            backsideVariant = specification.backsideVariant
                                .takeIf { type == RubberType.BACKSIDE }
                        )
                    )
                },
                label = { Text(text = stringResource(type.labelRes)) }
            )
        }
    }
    if (specification.type == RubberType.BACKSIDE) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BacksideVariant.entries.forEach { variant ->
                FilterChip(
                    selected = specification.backsideVariant == variant,
                    onClick = { onChanged(specification.copy(backsideVariant = variant)) },
                    label = { Text(text = stringResource(variant.labelRes)) }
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
    OutlinedTextField(
        value = specification.spongeThicknessMm,
        onValueChange = { onChanged(specification.copy(spongeThicknessMm = it)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = stringResource(R.string.match_sponge_thickness)) },
        singleLine = true
    )
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@Composable
private fun PickerField(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_keyboard_arrow_down),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DepartmentPickerSheetContent(
    departments: List<Department>,
    selectedCode: String,
    onSelect: (Department) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.select_department_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
        ) {
            items(departments, key = { it.code }) { dept ->
                val isSelected = dept.code == selectedCode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(dept) }
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dept.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        Text(
                            text = dept.leagueName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isSelected) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check_circle),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Preferences French", locale = "fr", showBackground = true)
@Composable
private fun PreferencesFrenchPreview() {
    TableTennisCalendarTheme(dynamicColor = false) {
        PreferencesScreen(
            selection = UserSelection(),
            matchingCompetitionsCount = 3,
            selectedLanguage = AppLanguage.FRENCH,
            onLanguageSelected = {},
            onToggleSport = {},
            onToggleCompetitionType = {},
            onAgeCategorySelected = {},
            onGenderSelected = {},
            onCountrySelected = {},
            onDepartmentSelected = {},
            onClubNameChanged = {},
            onBrowseCompetitions = {}
        )
    }
}
