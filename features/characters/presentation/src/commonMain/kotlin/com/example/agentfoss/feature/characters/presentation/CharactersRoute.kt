package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.agentfoss.core.ui.mvi.CollectSideEffects
import dev.zacsweers.metrox.viewmodel.metroViewModel

/** Connects the characters screen to its ViewModel. */
@Composable
internal fun CharactersRoute(
    modifier: Modifier = Modifier,
    viewModel: CharactersViewModel = metroViewModel(),
) {
    val characters = viewModel.characters.collectAsLazyPagingItems()

    // The one collector of this ViewModel's side effects. There is nothing to handle until the Contract has one. Its
    // state holds nothing yet either, so it isn't collected.
    viewModel.sideEffects.CollectSideEffects {}

    CharactersScreen(characters = characters, modifier = modifier)
}
