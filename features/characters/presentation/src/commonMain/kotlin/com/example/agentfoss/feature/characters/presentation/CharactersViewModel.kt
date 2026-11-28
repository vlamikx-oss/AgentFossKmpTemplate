// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.agentfoss.core.ui.mvi.ContractViewModel
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.Flow

@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
@ViewModelKey
@Inject
internal class CharactersViewModel(repository: CharacterRepository) :
    ContractViewModel<CharactersState, CharactersEvent, CharactersSideEffect>(CharactersState) {

    /**
     * Every character, a page at a time (ADR-0054). The pages loaded so far stay with the ViewModel, so the list keeps
     * them when the screen is recreated, such as on rotation or a resize.
     */
    val characters: Flow<PagingData<Character>> = repository.characters().cachedIn(viewModelScope)

    override fun processEvent(event: CharactersEvent) {
        when (event) {
            is CharactersEvent.CharacterClicked -> emitSideEffect(CharactersSideEffect.OpenCharacter(event.id))
        }
    }
}
