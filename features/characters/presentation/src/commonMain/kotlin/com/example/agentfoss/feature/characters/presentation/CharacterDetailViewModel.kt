// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.lifecycle.viewModelScope
import com.example.agentfoss.core.ui.LoadFailure
import com.example.agentfoss.core.ui.mvi.ContractViewModel
import com.example.agentfoss.feature.characters.domain.CharacterDetail
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

/** The detail of the character with [characterId], and its episodes. */
@AssistedInject
internal class CharacterDetailViewModel(
    @Assisted private val characterId: String,
    private val repository: CharacterRepository,
) : ContractViewModel<CharacterDetailState, CharacterDetailEvent, CharacterDetailSideEffect>(CharacterDetailState()) {

    init {
        loadCharacter()
    }

    override fun processEvent(event: CharacterDetailEvent) {
        when (event) {
            // A retry while loading is ignored, so a double tap doesn't load twice.
            CharacterDetailEvent.RetryCharacter -> if (currentState.character is CharacterStatus.Failed) loadCharacter()

            CharacterDetailEvent.RetryEpisodes -> {
                val character = (currentState.character as? CharacterStatus.Loaded)?.character
                if (character != null && currentState.episodes is EpisodesStatus.Failed) loadEpisodes(character)
            }

            CharacterDetailEvent.BackClicked -> emitSideEffect(CharacterDetailSideEffect.Close)
        }
    }

    private fun loadCharacter() {
        updateState { copy(character = CharacterStatus.Loading) }
        viewModelScope.launch {
            repository.character(characterId).fold(
                onSuccess = { character ->
                    // One update, so the screen never shows the character without its episodes on their way.
                    updateState {
                        copy(character = CharacterStatus.Loaded(character), episodes = EpisodesStatus.Loading)
                    }
                    fetchEpisodes(character)
                },
                onFailure = { error ->
                    logger.w(error) { "Loading character $characterId failed." }
                    updateState { copy(character = CharacterStatus.Failed(LoadFailure.of(error))) }
                },
            )
        }
    }

    private fun loadEpisodes(character: CharacterDetail) {
        updateState { copy(episodes = EpisodesStatus.Loading) }
        viewModelScope.launch { fetchEpisodes(character) }
    }

    private suspend fun fetchEpisodes(character: CharacterDetail) {
        repository.episodes(character.episodeIds).fold(
            onSuccess = { episodes ->
                updateState { copy(episodes = EpisodesStatus.Loaded(episodes.toImmutableList())) }
            },
            onFailure = { error ->
                logger.w(error) { "Loading the episodes of character $characterId failed." }
                updateState { copy(episodes = EpisodesStatus.Failed(LoadFailure.of(error))) }
            },
        )
    }

    /** Creates the ViewModel for one character. The screen asks for it with `assistedMetroViewModel`. */
    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(@Assisted characterId: String): CharacterDetailViewModel
    }
}
