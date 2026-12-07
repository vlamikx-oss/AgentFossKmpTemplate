// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.compose.ui.test.withKeyDown
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.designsystem.theme.AgentFossTheme
import com.example.agentfoss.core.ui.KeyboardShortcutRoot
import com.example.agentfoss.feature.characters.domain.Character
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The characters list as the user sees it, fed by real Paging. On the JVM these run with the desktop renderer and no
 * display (ADR-0049, spike S13).
 */
@OptIn(ExperimentalTestApi::class)
class CharactersScreenTest {

    @Test
    fun clickingACharacterOpensThatCharacter() = runComposeUiTest {
        val opened = mutableListOf<String>()
        setContent {
            CharactersScreenOf(FakeCharacterRepository(listOf(Characters)), onCharacterClick = { opened += it })
        }

        waitUntilExactlyOneExists(hasText("Morty Smith"), timeoutMillis = LOAD_TIMEOUT_MILLIS)
        onNodeWithText("Morty Smith").performClick()

        assertEquals(listOf("2"), opened)
    }

    @Test
    fun theKeyboardAloneMovesThroughTheListAndOpensACharacter() = runComposeUiTest {
        val opened = mutableListOf<String>()
        setContent {
            CharactersScreenOf(FakeCharacterRepository(listOf(Characters)), onCharacterClick = { opened += it })
        }

        waitUntilExactlyOneExists(hasText("Morty Smith"), timeoutMillis = LOAD_TIMEOUT_MILLIS)
        onRoot().performKeyInput { pressKey(Key.Tab) }
        onNode(isFocused()).assert(hasAnyDescendant(hasText("Rick Sanchez")))
        onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        onNode(isFocused()).assert(hasAnyDescendant(hasText("Morty Smith")))
        onRoot().performKeyInput { pressKey(Key.Enter) }

        assertEquals(listOf("2"), opened)
    }

    @Test
    fun theKeyboardOpensACharacterFromItsMenu() = runComposeUiTest {
        val opened = mutableListOf<String>()
        setContent {
            CharactersScreenOf(FakeCharacterRepository(listOf(Characters)), onCharacterClick = { opened += it })
        }

        waitUntilExactlyOneExists(hasText("Rick Sanchez"), timeoutMillis = LOAD_TIMEOUT_MILLIS)
        onRoot().performKeyInput {
            pressKey(Key.Tab)
            withKeyDown(Key.ShiftLeft) { pressKey(Key.F10) }
        }
        waitUntilExactlyOneExists(hasText("Copy name"), timeoutMillis = LOAD_TIMEOUT_MILLIS)
        onNodeWithText("Open").performKeyInput {
            pressKey(Key.DirectionDown)
            pressKey(Key.Enter)
        }

        assertEquals(listOf("1"), opened)
    }

    @Test
    fun theRefreshShortcutLoadsAFailedListAgain() = runComposeUiTest {
        val firstPageFailsOnce = mapOf(0 to listOf(AppError.Network()))
        setContent {
            CharactersScreenOf(FakeCharacterRepository(listOf(Characters), firstPageFailsOnce), onCharacterClick = {})
        }

        waitUntilExactlyOneExists(hasText("The characters could not be loaded."), timeoutMillis = LOAD_TIMEOUT_MILLIS)
        onRoot().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.R) } }

        waitUntilExactlyOneExists(hasText("Rick Sanchez"), timeoutMillis = LOAD_TIMEOUT_MILLIS)
    }

    @Test
    fun retryingAFailedFirstPageShowsTheCharacters() = runComposeUiTest {
        val firstPageFailsOnce = mapOf(0 to listOf(AppError.Network()))
        setContent {
            CharactersScreenOf(FakeCharacterRepository(listOf(Characters), firstPageFailsOnce), onCharacterClick = {})
        }

        waitUntilExactlyOneExists(hasText("The characters could not be loaded."), timeoutMillis = LOAD_TIMEOUT_MILLIS)
        onNodeWithText("Try again").performClick()

        waitUntilExactlyOneExists(hasText("Rick Sanchez"), timeoutMillis = LOAD_TIMEOUT_MILLIS)
        onNodeWithText("Summer Smith").assertIsDisplayed()
    }
}

@Composable
private fun CharactersScreenOf(repository: FakeCharacterRepository, onCharacterClick: (id: String) -> Unit) {
    AgentFossTheme(dynamicColor = false) {
        // The app's root, which runs the shortcuts the screen adds.
        KeyboardShortcutRoot(actions = emptyMap()) {
            val characters = remember { repository.characters() }
            CharactersScreen(characters.collectAsLazyPagingItems(), onCharacterClick)
        }
    }
}

// No pictures, so the test never waits for the network.
private val Characters = listOf("Rick Sanchez", "Morty Smith", "Summer Smith")
    .mapIndexed { index, name -> Character(id = "${index + 1}", name = name, imageUrl = null) }

/**
 * How long a test waits for what a load shows. Compose waits a second by default, and a slow CI runner has taken longer
 * for the first page, so the test failed now and then. A wait still ends as soon as the text is there.
 */
private const val LOAD_TIMEOUT_MILLIS = 5_000L
