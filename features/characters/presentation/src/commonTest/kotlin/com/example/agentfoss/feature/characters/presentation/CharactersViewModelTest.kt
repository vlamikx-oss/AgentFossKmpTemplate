package com.example.agentfoss.feature.characters.presentation

import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.testing.runViewModelTest
import com.example.agentfoss.core.testing.test
import com.example.agentfoss.feature.characters.domain.Character
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

class CharactersViewModelTest {

    private val rick = Character(
        id = "1",
        name = "Rick Sanchez",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
    )
    private val morty = Character(
        id = "2",
        name = "Morty Smith",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/2.jpeg",
    )

    @Test
    fun showsLoadingAndThenTheCharacters() = runViewModelTest {
        val viewModel = CharactersViewModel(FakeCharacterRepository(Result.success(listOf(rick, morty))))

        viewModel.test {
            assertEquals(CharactersState(list = CharacterListState.Loading), awaitState())
            assertEquals(
                CharactersState(list = CharacterListState.Content(persistentListOf(rick, morty))),
                awaitState(),
            )
        }
    }

    @Test
    fun showsLoadingAndThenThatLoadingFailed() = runViewModelTest {
        val viewModel = CharactersViewModel(FakeCharacterRepository(Result.failure(AppError.Network())))

        viewModel.test {
            assertEquals(CharactersState(list = CharacterListState.Loading), awaitState())
            assertEquals(CharactersState(list = CharacterListState.Failed), awaitState())
        }
    }
}
