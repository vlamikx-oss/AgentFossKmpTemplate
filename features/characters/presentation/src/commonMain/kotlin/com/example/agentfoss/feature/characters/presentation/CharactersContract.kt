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
 * What the user can do on the characters screen. Nothing reaches the ViewModel yet: retrying a failed page goes to
 * Paging, which repeats the load that failed.
 */
internal sealed interface CharactersEvent

/** What the characters screen is told to do once. Nothing yet. */
internal sealed interface CharactersSideEffect
