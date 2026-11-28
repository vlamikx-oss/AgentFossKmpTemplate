// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Immutable

/**
 * What the characters screen shows besides the characters. Nothing yet: the characters come as their own paged
 * stream, [CharactersViewModel.characters], and [CharacterListStatus] tells from its load states what the list
 * shows (ADR-0054).
 */
@Immutable
internal data object CharactersState

/**
 * What the user can do on the characters screen. Retrying a failed page doesn't reach the ViewModel: it goes to
 * Paging, which repeats the load that failed.
 */
internal sealed interface CharactersEvent {

    /** The user picked the character with [id]. */
    data class CharacterClicked(val id: String) : CharactersEvent
}

/** What the characters screen is told to do once. */
internal sealed interface CharactersSideEffect {

    /** Show the detail of the character with [id]. */
    data class OpenCharacter(val id: String) : CharactersSideEffect
}
