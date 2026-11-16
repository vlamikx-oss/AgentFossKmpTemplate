package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Immutable
import com.example.agentfoss.core.ui.LoadFailure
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

    data class Failed(val failure: LoadFailure) : CharacterListState
}

/** What the user can do on the characters screen. */
internal sealed interface CharactersEvent {
    /** Load the list again after it failed. */
    data object Retry : CharactersEvent
}

/** What the characters screen is told to do once. Nothing yet. */
internal sealed interface CharactersSideEffect
