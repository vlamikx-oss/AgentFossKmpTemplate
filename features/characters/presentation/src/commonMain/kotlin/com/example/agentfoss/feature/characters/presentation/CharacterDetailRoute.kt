// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agentfoss.core.ui.mvi.CollectSideEffects
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel

/** Connects the detail screen of the character with [characterId] to its ViewModel. [onClose] leaves the detail. */
@Composable
internal fun CharacterDetailRoute(
    characterId: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharacterDetailViewModel =
        assistedMetroViewModel<CharacterDetailViewModel, CharacterDetailViewModel.Factory> { create(characterId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The one collector of this ViewModel's side effects.
    viewModel.sideEffects.CollectSideEffects { sideEffect ->
        when (sideEffect) {
            CharacterDetailSideEffect.Close -> onClose()
        }
    }

    CharacterDetailScreen(state = state, onEvent = viewModel::onEvent, modifier = modifier)
}
