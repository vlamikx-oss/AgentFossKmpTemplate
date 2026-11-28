// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import com.example.agentfoss.core.designsystem.theme.AgentFossTheme
import com.example.agentfoss.core.ui.KeyboardShortcutRoot
import com.example.agentfoss.core.ui.LoadFailure
import com.example.agentfoss.feature.characters.domain.CharacterDetail
import kotlin.test.Test
import kotlin.test.assertEquals

/** A character's detail, driven by the keyboard alone. On the JVM it runs with the desktop renderer, offscreen. */
@OptIn(ExperimentalTestApi::class)
class CharacterDetailScreenTest {

    @Test
    fun theKeyboardAloneRetriesTheEpisodesAndLeaves() = runComposeUiTest {
        val events = mutableListOf<CharacterDetailEvent>()
        setContent {
            AgentFossTheme(dynamicColor = false) {
                // The app's root, which runs the shortcuts the screen adds.
                KeyboardShortcutRoot(actions = emptyMap()) {
                    CharacterDetailScreen(state = EpisodesFailed, onEvent = { events += it })
                }
            }
        }

        onRoot().performKeyInput {
            // The back arrow first, then the retry of the episodes.
            pressKey(Key.Tab)
            pressKey(Key.Tab)
            pressKey(Key.Enter)
            withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) }
            pressKey(Key.Enter)
            withKeyDown(Key.AltLeft) { pressKey(Key.DirectionLeft) }
        }

        assertEquals(
            listOf(
                CharacterDetailEvent.RetryEpisodes,
                CharacterDetailEvent.BackClicked,
                CharacterDetailEvent.BackClicked,
            ),
            events,
        )
    }
}

private val EpisodesFailed = CharacterDetailState(
    character = CharacterStatus.Loaded(
        CharacterDetail(
            id = "2",
            name = "Morty Smith",
            imageUrl = null,
            status = "Alive",
            species = "Human",
            gender = "Male",
            origin = "unknown",
            location = "Citadel of Ricks",
            episodeIds = listOf("1"),
        ),
    ),
    episodes = EpisodesStatus.Failed(LoadFailure.Server),
)
