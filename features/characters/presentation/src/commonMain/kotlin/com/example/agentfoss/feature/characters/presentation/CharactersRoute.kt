// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.agentfoss.core.ui.mvi.CollectSideEffects
import dev.zacsweers.metrox.viewmodel.metroViewModel

/** Connects the characters screen to its ViewModel. [onOpenCharacter] shows the detail of the character with an id. */
@Composable
internal fun CharactersRoute(
    onOpenCharacter: (id: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharactersViewModel = metroViewModel(),
) {
    val characters = viewModel.characters.collectAsLazyPagingItems()

    // The one collector of this ViewModel's side effects. Its state holds nothing yet, so it isn't collected.
    viewModel.sideEffects.CollectSideEffects { sideEffect ->
        when (sideEffect) {
            is CharactersSideEffect.OpenCharacter -> onOpenCharacter(sideEffect.id)
        }
    }

    CharactersScreen(
        characters = characters,
        onCharacterClick = { id -> viewModel.onEvent(CharactersEvent.CharacterClicked(id)) },
        modifier = modifier,
    )
}
