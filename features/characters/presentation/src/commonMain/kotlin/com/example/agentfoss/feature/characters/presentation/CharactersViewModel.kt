package com.example.agentfoss.feature.characters.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agentfoss.core.ui.LoadFailure
import com.example.agentfoss.core.ui.mvi.ContractViewModel
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
@ViewModelKey
@Inject
internal class CharactersViewModel(
    private val repository: CharacterRepository,
) : ContractViewModel<CharactersState, CharactersEvent, CharactersSideEffect>(CharactersState()) {

    init {
        loadCharacters()
    }

    override fun processEvent(event: CharactersEvent) {
        when (event) {
            // Only a failed list loads again. A second tap while it loads would start a load that races the first.
            CharactersEvent.Retry -> if (currentState.list is CharacterListState.Failed) loadCharacters()
        }
    }

    private fun loadCharacters() {
        updateState { copy(list = CharacterListState.Loading) }
        viewModelScope.launch {
            repository.characters()
                .onSuccess { characters ->
                    updateState { copy(list = CharacterListState.Content(characters.toImmutableList())) }
                }
                .onFailure { error ->
                    logger.w(error) { "Loading the characters failed." }
                    updateState { copy(list = CharacterListState.Failed(LoadFailure.of(error))) }
                }
        }
    }
}
