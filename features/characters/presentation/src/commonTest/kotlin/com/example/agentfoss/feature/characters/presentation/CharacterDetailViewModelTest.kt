// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.testing.runViewModelTest
import com.example.agentfoss.core.testing.test
import com.example.agentfoss.core.ui.LoadFailure
import com.example.agentfoss.feature.characters.domain.CharacterDetail
import com.example.agentfoss.feature.characters.domain.Episode
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

class CharacterDetailViewModelTest {

    private val pilot = Episode(id = "1", name = "Pilot", code = "S01E01", airDate = "December 2, 2013")
    private val lawnmowerDog = Episode(id = "2", name = "Lawnmower Dog", code = "S01E02", airDate = "December 9, 2013")
    private val morty = CharacterDetail(
        id = "2",
        name = "Morty Smith",
        imageUrl = null,
        status = "Alive",
        species = "Human",
        gender = "Male",
        origin = "unknown",
        location = "Citadel of Ricks",
        episodeIds = listOf("1", "2"),
    )

    @Test
    fun showsLoadingThenTheCharacterAndThenItsEpisodes() = runViewModelTest {
        val viewModel = CharacterDetailViewModel("2", repository())

        viewModel.test {
            assertEquals(CharacterDetailState(CharacterStatus.Loading, EpisodesStatus.Waiting), awaitState())
            assertEquals(CharacterDetailState(CharacterStatus.Loaded(morty), EpisodesStatus.Loading), awaitState())
            assertEquals(
                CharacterDetailState(
                    CharacterStatus.Loaded(morty),
                    EpisodesStatus.Loaded(persistentListOf(pilot, lawnmowerDog)),
                ),
                awaitState(),
            )
        }
    }

    @Test
    fun showsThatTheCharacterFailedAndRetryLoadsIt() = runViewModelTest {
        val viewModel = CharacterDetailViewModel("2", repository(detailFailures = listOf(AppError.Network())))

        viewModel.test {
            awaitState()
            assertEquals(
                CharacterDetailState(CharacterStatus.Failed(LoadFailure.Network), EpisodesStatus.Waiting),
                awaitState(),
            )

            viewModel.onEvent(CharacterDetailEvent.RetryCharacter)

            assertEquals(CharacterDetailState(CharacterStatus.Loading, EpisodesStatus.Waiting), awaitState())
            assertEquals(CharacterStatus.Loaded(morty), awaitState().character)
            assertEquals(EpisodesStatus.Loaded(persistentListOf(pilot, lawnmowerDog)), awaitState().episodes)
        }
    }

    @Test
    fun showsThatTheCharacterDoesNotExist() = runViewModelTest {
        val viewModel = CharacterDetailViewModel("99999", repository())

        viewModel.test {
            awaitState()

            assertEquals(CharacterStatus.Failed(LoadFailure.NotFound), awaitState().character)
        }
    }

    @Test
    fun keepsShowingTheCharacterWhenItsEpisodesFailAndRetryLoadsThem() = runViewModelTest {
        val viewModel = CharacterDetailViewModel("2", repository(episodeFailures = listOf(AppError.Http(code = 503))))

        viewModel.test {
            awaitState()
            awaitState()
            assertEquals(
                CharacterDetailState(CharacterStatus.Loaded(morty), EpisodesStatus.Failed(LoadFailure.Server)),
                awaitState(),
            )

            viewModel.onEvent(CharacterDetailEvent.RetryEpisodes)

            assertEquals(CharacterDetailState(CharacterStatus.Loaded(morty), EpisodesStatus.Loading), awaitState())
            assertEquals(EpisodesStatus.Loaded(persistentListOf(pilot, lawnmowerDog)), awaitState().episodes)
        }
    }

    @Test
    fun ignoresARetryWhileTheCharacterIsLoading() = runViewModelTest {
        val repository = repository()
        val viewModel = CharacterDetailViewModel("2", repository)

        viewModel.test {
            awaitState()

            viewModel.onEvent(CharacterDetailEvent.RetryCharacter)
            viewModel.onEvent(CharacterDetailEvent.RetryEpisodes)

            assertEquals(CharacterStatus.Loaded(morty), awaitState().character)
            assertEquals(EpisodesStatus.Loaded(persistentListOf(pilot, lawnmowerDog)), awaitState().episodes)
        }
        assertEquals(1, repository.characterRequests, "The retry loaded the character a second time.")
    }

    @Test
    fun closesWhenTheUserGoesBack() = runViewModelTest {
        val viewModel = CharacterDetailViewModel("2", repository())

        viewModel.test {
            awaitState()

            viewModel.onEvent(CharacterDetailEvent.BackClicked)

            assertEquals(CharacterDetailSideEffect.Close, awaitSideEffect())
            awaitState()
            awaitState()
        }
    }

    private fun repository(
        detailFailures: List<Throwable> = emptyList(),
        episodeFailures: List<Throwable> = emptyList(),
    ) = FakeCharacterRepository(
        details = listOf(morty),
        episodes = listOf(pilot, lawnmowerDog),
        detailFailures = detailFailures,
        episodeFailures = episodeFailures,
    )
}
