// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Immutable
import com.example.agentfoss.core.ui.LoadFailure
import com.example.agentfoss.feature.characters.domain.CharacterDetail
import com.example.agentfoss.feature.characters.domain.Episode
import kotlinx.collections.immutable.ImmutableList

/**
 * What the detail screen shows: the character, and its episodes below. The two load one after the other and fail on
 * their own, so a failure of the episodes still shows the character.
 */
@Immutable
internal data class CharacterDetailState(
    val character: CharacterStatus = CharacterStatus.Loading,
    val episodes: EpisodesStatus = EpisodesStatus.Waiting,
)

@Immutable
internal sealed interface CharacterStatus {
    data object Loading : CharacterStatus

    /** Retrying loads the character again. */
    data class Failed(val failure: LoadFailure) : CharacterStatus

    data class Loaded(val character: CharacterDetail) : CharacterStatus
}

@Immutable
internal sealed interface EpisodesStatus {
    /** The episodes load once the character has, because the character says which ones they are. */
    data object Waiting : EpisodesStatus

    data object Loading : EpisodesStatus

    /** Retrying loads the episodes again. */
    data class Failed(val failure: LoadFailure) : EpisodesStatus

    /** The character's episodes, in the order they aired. Empty when the character is in none. */
    data class Loaded(val episodes: ImmutableList<Episode>) : EpisodesStatus
}

/** What the user can do on the detail screen. */
internal sealed interface CharacterDetailEvent {

    /** Try the character again, after it failed. */
    data object RetryCharacter : CharacterDetailEvent

    /** Try the episodes again, after they failed. */
    data object RetryEpisodes : CharacterDetailEvent

    /** The user asked to leave the detail, with the arrow in its top bar. */
    data object BackClicked : CharacterDetailEvent
}

/** What the detail screen is told to do once. */
internal sealed interface CharacterDetailSideEffect {

    /** Close the detail. */
    data object Close : CharacterDetailSideEffect
}
