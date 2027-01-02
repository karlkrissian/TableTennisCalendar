package com.example.tabletenniscalendar

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.tabletenniscalendar.data.MatchNote
import com.example.tabletenniscalendar.data.MatchNotesPreferences
import com.example.tabletenniscalendar.data.MatchPlayerDetails
import com.example.tabletenniscalendar.data.OpponentProfilesPreferences
import com.example.tabletenniscalendar.data.OpponentHandedness
import com.example.tabletenniscalendar.data.RacketGrip
import com.example.tabletenniscalendar.data.RubberSpecification
import com.example.tabletenniscalendar.data.RubberType
import com.example.tabletenniscalendar.ui.components.FullscreenNoteField
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.tabletenniscalendar", appContext.packageName)
    }
}

@RunWith(AndroidJUnit4::class)
class MatchEditorInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchAndNotesRemainEditableAcrossTabsAndCollapsedSections() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        fun text(id: Int) = context.getString(id)
        var matches by mutableStateOf(emptyList<MatchNote>())
        var note by mutableStateOf("")

        composeRule.setContent {
            MaterialTheme {
                FullscreenNoteField(
                    note = note,
                    onNoteChanged = { note = it },
                    matches = matches,
                    onMatchesChanged = { matches = it }
                )
            }

        }

        composeRule.onNodeWithText(text(R.string.action_edit_note)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.match_editor_matches, 0)).performClick()
        composeRule.onNodeWithText(text(R.string.match_add)).performClick()
        val opponent = text(R.string.match_player_opponent)
        val name = "$opponent : ${text(R.string.match_player_last_name)}"
        val firstName = "$opponent : ${text(R.string.match_player_first_name)}"
        val ranking = "$opponent : ${text(R.string.match_player_ranking)}"
        composeRule.onNodeWithContentDescription(name).performScrollTo()
        assertEquals(
            composeRule.onNodeWithContentDescription(name).getBoundsInRoot().top.value,
            composeRule.onNodeWithContentDescription(firstName).getBoundsInRoot().top.value,
            0.1f
        )
        assertEquals(
            composeRule.onNodeWithContentDescription(name).getBoundsInRoot().top.value,
            composeRule.onNodeWithContentDescription(ranking).getBoundsInRoot().top.value,
            0.1f
        )
        composeRule.onNodeWithContentDescription(name)
            .performScrollTo()
            .performTextInput("Martin")
        composeRule.onNodeWithText(text(R.string.match_racket_type)).assertDoesNotExist()
        composeRule.onNodeWithContentDescription("${text(R.string.match_player_details)} : $opponent")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText(text(R.string.match_racket_type)).assertExists()
        composeRule.onNodeWithText(text(R.string.match_editor_notes)).performClick()
        composeRule.onNodeWithText(text(R.string.event_note_hint)).performTextInput("Note")
        composeRule.onNodeWithText(context.getString(R.string.match_editor_matches, 1)).performClick()
        composeRule.onNodeWithText(text(R.string.match_editor_expand)).performClick()
        composeRule.onNodeWithContentDescription(name)
            .assertTextContains("Martin")
        composeRule.onNodeWithText(text(R.string.match_editor_notes)).performClick()
        composeRule.onNodeWithText("Note").assertExists()
    }

    @Test
    fun doublesPlayerDetailsAreEditedSeparately() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        var matches by mutableStateOf(listOf(MatchNote(isDoubles = true)))
        composeRule.setContent {
            MaterialTheme {
                FullscreenNoteField(
                    note = "",
                    onNoteChanged = {},
                    matches = matches,
                    onMatchesChanged = { matches = it }
                )
            }
        }

        composeRule.onNodeWithText(context.getString(R.string.action_edit_note)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.match_editor_expand)).performClick()
        val second = context.getString(R.string.match_player_second_opponent)
        val partner = context.getString(R.string.match_player_partner)
        val ranking = context.getString(R.string.match_player_ranking)
        val details = context.getString(R.string.match_player_details)
        composeRule.onNodeWithContentDescription("$second : $ranking")
            .performScrollTo().performTextInput("16")
        composeRule.onNodeWithContentDescription("$partner : $ranking")
            .performScrollTo().performTextInput("14")
        composeRule.onNodeWithContentDescription("$details : $second").performScrollTo().performClick()
        composeRule.onNodeWithText(context.getString(R.string.match_racket_type))
            .performScrollTo().performTextInput("Defensive")
        composeRule.onNodeWithContentDescription("$details : $second").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("$details : $partner").performScrollTo().performClick()
        composeRule.onNodeWithText(context.getString(R.string.match_racket_type))
            .performScrollTo().performTextInput("Offensive")
        composeRule.runOnIdle {
            assertEquals("16", matches.single().secondOpponentDetails.ranking)
            assertEquals("14", matches.single().partnerDetails.ranking)
            assertEquals("Defensive", matches.single().secondOpponentDetails.racketType)
            assertEquals("Offensive", matches.single().partnerDetails.racketType)
            assertEquals("", matches.single().opponentRanking)
        }
    }

    @Test
    fun doublesPlayersCanSaveAndSelectFavorites() {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val preferencesName = "match_player_favorites_test_${UUID.randomUUID()}"
        val context = object : ContextWrapper(base) {
            override fun getSharedPreferences(name: String, mode: Int) =
                if (name == "opponent_profiles") base.getSharedPreferences(preferencesName, mode)
                else super.getSharedPreferences(name, mode)
        }
        fun text(id: Int) = context.getString(id)
        var matches by mutableStateOf(listOf(MatchNote(isDoubles = true)))
        try {
            composeRule.setContent {
                CompositionLocalProvider(LocalContext provides context) {
                    MaterialTheme {
                        FullscreenNoteField(
                            note = "",
                            onNoteChanged = {},
                            matches = matches,
                            onMatchesChanged = { matches = it }
                        )
                    }
                }
            }
            composeRule.onNodeWithText(text(R.string.action_edit_note)).performClick()
            composeRule.onNodeWithText(text(R.string.match_editor_expand)).performClick()
            val partner = text(R.string.match_player_partner)
            val second = text(R.string.match_player_second_opponent)
            val favorites = text(R.string.match_player_favorites)
            composeRule.onNodeWithContentDescription("$partner : ${text(R.string.match_player_last_name)}")
                .performScrollTo().performTextInput("Dupont")
            composeRule.onNodeWithContentDescription("$partner : ${text(R.string.match_player_first_name)}")
                .performScrollTo().performTextInput("Camille")
            composeRule.onNodeWithContentDescription("$partner : ${text(R.string.match_player_ranking)}")
                .performScrollTo().performTextInput("14")
            composeRule.onNodeWithContentDescription("$favorites : $partner").performScrollTo().performClick()
            composeRule.onNodeWithText(text(R.string.match_favorite_opponent_add)).performClick()
            composeRule.onNodeWithContentDescription("$favorites : $second").performScrollTo().performClick()
            composeRule.onNodeWithText("Camille Dupont (14)").performClick()
            composeRule.runOnIdle {
                val match = matches.single()
                assertEquals("Camille", match.partnerFirstName)
                assertEquals("Camille", match.secondOpponentFirstName)
                assertEquals("Dupont", match.secondOpponentName)
                assertEquals("14", match.secondOpponentDetails.ranking)
                assertEquals(match.partnerProfileId, match.secondOpponentProfileId)
                assertEquals(1, OpponentProfilesPreferences.load(context).size)
            }
        } finally {
            base.deleteSharedPreferences(preferencesName)
        }
    }
}

@RunWith(AndroidJUnit4::class)
class MatchPlayerDetailsPreferencesTest {
    @Test
    fun doublesPlayerDetailsRoundTripIndependently() {
        withPreferences { context, _ ->
            val match = MatchNote(
                isDoubles = true,
                opponentName = "Martin",
                opponentRanking = "12",
                partnerName = "Camille",
                partnerFirstName = "Marie",
                partnerProfileId = "partner-favorite",
                partnerDetails = MatchPlayerDetails(
                    ranking = "14",
                    racketType = "Offensive",
                    forehandRubber = RubberSpecification(type = RubberType.BACKSIDE, brand = "A"),
                    handedness = OpponentHandedness.LEFT
                ),
                secondOpponentName = "Alex",
                secondOpponentFirstName = "Sophie",
                secondOpponentProfileId = "opponent-favorite",
                secondOpponentDetails = MatchPlayerDetails(
                    ranking = "16",
                    racketType = "Defensive",
                    backhandRubber = RubberSpecification(type = RubberType.LONG_PIPS, model = "B"),
                    grip = RacketGrip.PENHOLD
                )
            )
            MatchNotesPreferences.save(context, mapOf("event" to listOf(match)))
            assertEquals(match, MatchNotesPreferences.load(context).getValue("event").single())
        }
    }

    @Test
    fun oldDoublesKeepNamesAndFirstOpponentDetails() {
        withPreferences { context, preferencesName ->
            context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE).edit()
                .putString(
                    "matches_event",
                    """[{"id":"old","isDoubles":true,"partnerName":"Camille","opponentName":"Martin","secondOpponentName":"Alex","opponentRanking":"12","racketType":"Allround"}]"""
                ).commit()
            val match = MatchNotesPreferences.load(context).getValue("event").single()
            assertEquals("Camille", match.partnerName)
            assertEquals("Alex", match.secondOpponentName)
            assertEquals("", match.partnerFirstName)
            assertNull(match.partnerProfileId)
            assertEquals("", match.secondOpponentFirstName)
            assertNull(match.secondOpponentProfileId)
            assertEquals("12", match.opponentRanking)
            assertEquals("Allround", match.racketType)
            assertEquals(MatchPlayerDetails(), match.partnerDetails)
            assertEquals(MatchPlayerDetails(), match.secondOpponentDetails)
        }
    }

    private fun withPreferences(block: (Context, String) -> Unit) {
        val base = InstrumentationRegistry.getInstrumentation().context
        val preferencesName = "match_details_test_${UUID.randomUUID()}"
        val context = object : ContextWrapper(base) {
            override fun getSharedPreferences(name: String, mode: Int) =
                base.getSharedPreferences(preferencesName, mode)
        }
        try {
            block(context, preferencesName)
        } finally {
            base.deleteSharedPreferences(preferencesName)
        }
    }
}
