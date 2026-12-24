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
import com.example.tabletenniscalendar.data.PlayerGender
import com.example.tabletenniscalendar.data.Sport
import com.example.tabletenniscalendar.data.UserSelection
import com.example.tabletenniscalendar.ui.components.LanguageMenuButton
import com.example.tabletenniscalendar.ui.theme.TableTennisCalendarTheme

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
