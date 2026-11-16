package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Immutable
import com.example.agentfoss.feature.characters.domain.Character
import kotlinx.collections.immutable.ImmutableList

/** What the characters screen shows. Each property is an independent part of the screen. */
@Immutable
internal data class CharactersState(
    val list: CharacterListState = CharacterListState.Loading,
)

@Immutable
internal sealed interface CharacterListState {
    data object Loading : CharacterListState

    data class Content(val characters: ImmutableList<Character>) : CharacterListState

    data object Failed : CharacterListState
}

/** What the user can do on the characters screen. Nothing yet: the list only shows what it loaded. */
internal sealed interface CharactersEvent

/** What the characters screen is told to do once. Nothing yet. */
internal sealed interface CharactersSideEffect
