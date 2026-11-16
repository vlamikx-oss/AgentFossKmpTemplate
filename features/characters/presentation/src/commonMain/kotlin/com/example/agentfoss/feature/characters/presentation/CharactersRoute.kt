package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agentfoss.core.ui.mvi.CollectSideEffects
import dev.zacsweers.metrox.viewmodel.metroViewModel

/** Connects the characters screen to its ViewModel. */
@Composable
internal fun CharactersRoute(
    modifier: Modifier = Modifier,
    viewModel: CharactersViewModel = metroViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The one collector of this ViewModel's side effects. There is nothing to handle until the Contract has one.
    viewModel.sideEffects.CollectSideEffects {}

    CharactersScreen(state = state, onEvent = viewModel::onEvent, modifier = modifier)
}
