// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.paging.LoadState
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.testing.PagedList
import com.example.agentfoss.core.testing.runViewModelTest
import com.example.agentfoss.core.testing.showPaged
import com.example.agentfoss.core.testing.test
import com.example.agentfoss.core.ui.LoadFailure
import com.example.agentfoss.feature.characters.domain.Character
import kotlin.test.Test
import kotlin.test.assertEquals

class CharactersViewModelTest {

    private val firstPage = characters(1..3)
    private val secondPage = characters(4..6)
    private val lastPage = characters(7..7)

    @Test
    fun showsLoadingAndThenTheFirstPage() = runViewModelTest {
        val viewModel = CharactersViewModel(FakeCharacterRepository(listOf(firstPage, secondPage)))

        showPaged(viewModel.characters) {
            awaitLoadStates { it.refresh is LoadState.Loading }
            assertEquals(CharacterListStatus.Loading, status())

            runUntilIdle()
            assertEquals(firstPage, items)
            assertEquals(CharacterListStatus.Content(NextPageStatus.NotLoaded), status())
        }
    }

    @Test
    fun loadsTheNextPageWhenTheUserScrollsToTheEnd() = runViewModelTest {
        val viewModel = CharactersViewModel(FakeCharacterRepository(listOf(firstPage, secondPage, lastPage)))
        showPaged(viewModel.characters) {
            runUntilIdle()

            scrollToEnd()
            runUntilIdle()

            assertEquals(firstPage + secondPage, items)
            assertEquals(CharacterListStatus.Content(NextPageStatus.NotLoaded), status())
        }
    }

    @Test
    fun showsTheEndOfTheListOnceTheLastPageLoaded() = runViewModelTest {
        val viewModel = CharactersViewModel(FakeCharacterRepository(listOf(firstPage, lastPage)))
        showPaged(viewModel.characters) {
            runUntilIdle()

            scrollToEnd()
            runUntilIdle()
            scrollToEnd()
            runUntilIdle()

            assertEquals(firstPage + lastPage, items)
            assertEquals(CharacterListStatus.Content(NextPageStatus.EndOfList), status())
        }
    }

    @Test
    fun showsThatTheNextPageFailedBelowTheCharactersAlreadyLoaded() = runViewModelTest {
        val viewModel = CharactersViewModel(
            FakeCharacterRepository(listOf(firstPage, secondPage), failures = mapOf(1 to listOf(AppError.Network()))),
        )
        showPaged(viewModel.characters) {
            runUntilIdle()

            scrollToEnd()
            runUntilIdle()

            assertEquals(firstPage, items)
            assertEquals(CharacterListStatus.Content(NextPageStatus.Failed(LoadFailure.Network)), status())
        }
    }

    @Test
    fun retryAfterTheNextPageFailedLoadsIt() = runViewModelTest {
        val viewModel = CharactersViewModel(
            FakeCharacterRepository(listOf(firstPage, secondPage), failures = mapOf(1 to listOf(AppError.Network()))),
        )
        showPaged(viewModel.characters) {
            runUntilIdle()
            scrollToEnd()
            runUntilIdle()

            retry()
            runUntilIdle()

            assertEquals(firstPage + secondPage, items)
            assertEquals(CharacterListStatus.Content(NextPageStatus.EndOfList), status())
        }
    }

    @Test
    fun scrollingToTheEndAgainDoesNotRetryAFailedPage() = runViewModelTest {
        val viewModel = CharactersViewModel(
            FakeCharacterRepository(listOf(firstPage, secondPage), failures = mapOf(1 to listOf(AppError.Network()))),
        )
        showPaged(viewModel.characters) {
            runUntilIdle()
            scrollToEnd()
            runUntilIdle()

            scrollToEnd()
            runUntilIdle()

            // Only the retry button loads the page again, so a list resting at its end doesn't retry in a loop.
            assertEquals(firstPage, items)
            assertEquals(CharacterListStatus.Content(NextPageStatus.Failed(LoadFailure.Network)), status())
        }
    }

    @Test
    fun showsThatTheFirstPageFailedAndRetryLoadsIt() = runViewModelTest {
        val viewModel = CharactersViewModel(
            FakeCharacterRepository(listOf(firstPage), failures = mapOf(0 to listOf(AppError.Http(code = 500)))),
        )
        showPaged(viewModel.characters) {
            runUntilIdle()
            assertEquals(CharacterListStatus.Failed(LoadFailure.Server), status())

            retry()
            runUntilIdle()

            assertEquals(firstPage, items)
            assertEquals(CharacterListStatus.Content(NextPageStatus.EndOfList), status())
        }
    }

    @Test
    fun showsThatThereAreNoCharacters() = runViewModelTest {
        val viewModel = CharactersViewModel(FakeCharacterRepository(listOf(emptyList())))
        showPaged(viewModel.characters) {
            runUntilIdle()

            assertEquals(CharacterListStatus.Empty, status())
        }
    }

    @Test
    fun showsTheCachedCharactersAndThatNoMoreLoadWhenTheServerCantBeReached() = runViewModelTest {
        val viewModel = CharactersViewModel(
            FakeCharacterRepository(listOf(firstPage), offline = AppError.Network()),
        )

        showPaged(viewModel.characters) {
            runUntilIdle()

            assertEquals(firstPage, items)
            assertEquals(CharacterListStatus.Content(NextPageStatus.Failed(LoadFailure.Network)), status())
        }
    }

    @Test
    fun opensTheCharacterTheUserClicked() = runViewModelTest {
        val viewModel = CharactersViewModel(FakeCharacterRepository(listOf(firstPage)))

        viewModel.test {
            awaitState()

            viewModel.onEvent(CharactersEvent.CharacterClicked(id = "2"))

            assertEquals(CharactersSideEffect.OpenCharacter(id = "2"), awaitSideEffect())
        }
    }

    /** What the screen shows for this list. */
    private fun PagedList<Character>.status() = CharacterListStatus.of(loadStates, items.size)

    private fun characters(ids: IntRange) = ids.map { Character(id = "$it", name = "Character $it", imageUrl = null) }
}
