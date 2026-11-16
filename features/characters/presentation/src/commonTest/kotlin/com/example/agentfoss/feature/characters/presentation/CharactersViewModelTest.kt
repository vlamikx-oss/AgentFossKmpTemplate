package com.example.agentfoss.feature.characters.presentation

import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.testing.runViewModelTest
import com.example.agentfoss.core.testing.test
import com.example.agentfoss.core.ui.LoadFailure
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
    fun showsThatTheConnectionFailed() = runViewModelTest {
        val viewModel = CharactersViewModel(FakeCharacterRepository(Result.failure(AppError.Network())))

        viewModel.test {
            assertEquals(CharactersState(list = CharacterListState.Loading), awaitState())
            assertEquals(CharactersState(list = CharacterListState.Failed(LoadFailure.Network)), awaitState())
        }
    }

    @Test
    fun showsThatTheServerFailed() = runViewModelTest {
        val viewModel = CharactersViewModel(FakeCharacterRepository(Result.failure(AppError.Http(code = 500))))

        viewModel.test {
            assertEquals(CharactersState(list = CharacterListState.Loading), awaitState())
            assertEquals(CharactersState(list = CharacterListState.Failed(LoadFailure.Server)), awaitState())
        }
    }

    @Test
    fun retryAfterAFailureLoadsTheCharacters() = runViewModelTest {
        val viewModel = CharactersViewModel(
            FakeCharacterRepository(listOf(Result.failure(AppError.Network()), Result.success(listOf(rick, morty)))),
        )

        viewModel.test {
            assertEquals(CharactersState(list = CharacterListState.Loading), awaitState())
            assertEquals(CharactersState(list = CharacterListState.Failed(LoadFailure.Network)), awaitState())

            viewModel.onEvent(CharactersEvent.Retry)

            assertEquals(CharactersState(list = CharacterListState.Loading), awaitState())
            assertEquals(
                CharactersState(list = CharacterListState.Content(persistentListOf(rick, morty))),
                awaitState(),
            )
        }
    }

    @Test
    fun ignoresARetryWhileTheListIsStillLoading() = runViewModelTest {
        val viewModel = CharactersViewModel(
            FakeCharacterRepository(
                listOf(
                    Result.failure(AppError.Network()),
                    Result.failure(AppError.Network()),
                    Result.success(listOf(rick, morty)),
                ),
            ),
        )

        viewModel.test {
            assertEquals(CharactersState(list = CharacterListState.Loading), awaitState())
            assertEquals(CharactersState(list = CharacterListState.Failed(LoadFailure.Network)), awaitState())

            viewModel.onEvent(CharactersEvent.Retry)
            viewModel.onEvent(CharactersEvent.Retry)

            // Only the first retry loads. A second load would have ended with the characters.
            assertEquals(CharactersState(list = CharacterListState.Loading), awaitState())
            assertEquals(CharactersState(list = CharacterListState.Failed(LoadFailure.Network)), awaitState())
        }
    }
}
