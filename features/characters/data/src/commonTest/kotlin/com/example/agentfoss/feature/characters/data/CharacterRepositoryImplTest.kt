// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.data

import androidx.paging.LoadState
import androidx.paging.testing.ErrorRecovery
import androidx.paging.testing.asSnapshot
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.annotations.ApolloExperimental
import com.apollographql.apollo.api.Error
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpEngine
import com.apollographql.apollo.testing.QueueTestNetworkTransport
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.common.BuildInfo
import com.example.agentfoss.core.database.AppDatabase
import com.example.agentfoss.core.database.inMemoryAppDatabase
import com.example.agentfoss.core.testing.TestDispatcherProvider
import com.example.agentfoss.core.testing.showPaged
import com.example.agentfoss.feature.characters.data.graphql.CharactersQuery
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.Buffer
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

// Apollo marks its test transport experimental. It is the agreed way to fake the network for a repository.
@OptIn(ApolloExperimental::class)
class CharacterRepositoryImplTest {

    // Each test runs on this dispatcher, and so do the database's queries.
    private val dispatcher = StandardTestDispatcher()
    private val database: AppDatabase = inMemoryAppDatabase(TestDispatcherProvider(dispatcher))
    private val apolloClient = ApolloClient.Builder().networkTransport(QueueTestNetworkTransport()).build()
    private val repository = repository(GraphQlCharacterRemoteDataSource(apolloClient))

    private val rick = Character(
        id = "1",
        name = "Rick Sanchez",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
    )
    private val morty = Character(id = "2", name = "Morty Smith", imageUrl = null)
    private val summer = Character(id = "3", name = "Summer Smith", imageUrl = null)

    @AfterTest
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun loadsThePagesOneAfterAnotherUntilTheLastOne() = runTest(dispatcher) {
        // The queue has no third answer, so asking for a third page would fail the test.
        enqueuePage(page = 1, next = 2, rick, morty)
        enqueuePage(page = 2, next = null, summer)

        val characters = repository.characters().asSnapshot { appendScrollWhile { true } }

        assertEquals(listOf(rick, morty, summer), characters)
    }

    @Test
    fun failsTheNextPageWithANetworkErrorWhenItsRequestGetsNoAnswer() = runTest(dispatcher) {
        enqueuePage(page = 1, next = 2, rick, morty)
        apolloClient.enqueueTestNetworkError()

        val failure = assertFails { repository.characters().asSnapshot { appendScrollWhile { true } } }

        assertIs<AppError.Network>(failure)
    }

    @Test
    fun loadsTheNextPageWhenItIsRetriedAfterAFailure() = runTest(dispatcher) {
        enqueuePage(page = 1, next = 2, rick, morty)
        apolloClient.enqueueTestNetworkError()
        enqueuePage(page = 2, next = null, summer)
        var failedOnce = false

        // The queue answers page 2 only after the failure, so the third character arrives only through a retry.
        val characters = repository.characters().asSnapshot(
            onError = {
                failedOnce = true
                ErrorRecovery.RETRY
            },
        ) { appendScrollWhile { true } }

        assertEquals(listOf(rick, morty, summer), characters)
        assertTrue(failedOnce, "The next page never failed, so it wasn't retried.")
    }

    @Test
    fun leavesOutAnEntryWithoutAnIdOrAName() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(
            CharactersQuery(page = 1),
            charactersData(
                next = null,
                null,
                CharactersQuery.Result(id = null, name = "Summer Smith", image = null),
                CharactersQuery.Result(id = "4", name = null, image = null),
                CharactersQuery.Result(id = "5", name = "Jerry Smith", image = null),
            ),
        )

        val characters = repository.characters().asSnapshot()

        assertEquals(listOf(Character(id = "5", name = "Jerry Smith", imageUrl = null)), characters)
    }

    @Test
    fun showsACharacterOnceWhenItMovedToTheNextPageBetweenTwoLoads() = runTest(dispatcher) {
        enqueuePage(page = 1, next = 2, rick, morty)
        enqueuePage(page = 2, next = null, morty, summer)

        val characters = repository.characters().asSnapshot { appendScrollWhile { true } }

        assertEquals(listOf(rick, morty, summer), characters)
    }

    @Test
    fun showsTheCachedPagesWhenTheFirstPageGetsNoAnswerAfterARestart() = runTest(dispatcher) {
        enqueuePage(page = 1, next = 2, morty, rick)
        enqueuePage(page = 2, next = null, summer)
        repository.characters().asSnapshot { appendScrollWhile { true } }
        apolloClient.enqueueTestNetworkError()
        // A new repository on the same database, like the app after a restart.
        val afterRestart = repository(GraphQlCharacterRemoteDataSource(apolloClient))

        showPaged(afterRestart.characters()) {
            // Apollo answers on its own thread, and the database on the test's dispatcher. Let both arrive.
            val loadStates = awaitLoadStates { it.refresh is LoadState.Error }
            runUntilIdle()

            assertEquals(listOf(morty, rick, summer), items)
            assertIs<AppError.Network>(assertIs<LoadState.Error>(loadStates.refresh).error)
        }
    }

    @Test
    fun replacesTheCachedPagesWhenTheFirstPageLoadsAgain() = runTest(dispatcher) {
        enqueuePage(page = 1, next = 2, rick, morty)
        enqueuePage(page = 2, next = null, summer)
        repository.characters().asSnapshot { appendScrollWhile { true } }
        enqueuePage(page = 1, next = null, summer)
        val afterRestart = repository(GraphQlCharacterRemoteDataSource(apolloClient))

        // `asSnapshot` fails when a refresh shrinks the list (paging-testing 3.5.3), so a list shows it instead.
        showPaged(afterRestart.characters()) {
            awaitLoadStates { it.mediator?.append?.endOfPaginationReached == true }
            runUntilIdle()

            assertEquals(listOf(summer), items)
        }
    }

    @Test
    fun failsWithANetworkErrorWhenTheFirstPageGetsNoAnswerAndNothingIsCached() = runTest(dispatcher) {
        apolloClient.enqueueTestNetworkError()

        val failure = assertFails { repository.characters().asSnapshot() }

        assertIs<AppError.Network>(failure)
    }

    @Test
    fun failsWithAnHttpErrorWhenTheServerAnswersWithAnErrorStatus() = runTest(dispatcher) {
        // The queue transport can't answer with an HTTP status, so this request goes through Apollo's real HTTP
        // transport to an engine that answers like an overloaded server.
        val unavailableServer = object : HttpEngine {
            override suspend fun execute(request: HttpRequest): HttpResponse =
                HttpResponse.Builder(statusCode = 503).body(Buffer().writeUtf8("Service Unavailable")).build()
        }
        val apolloClient = ApolloClient.Builder()
            .serverUrl("https://example.com/graphql")
            .httpEngine(unavailableServer)
            .build()
        val repository = repository(GraphQlCharacterRemoteDataSource(apolloClient))

        val failure = assertFails { repository.characters().asSnapshot() }

        assertEquals(503, assertIs<AppError.Http>(failure).code)
    }

    @Test
    fun failsWithTheGraphQlErrorsWhenTheServerAnswersWithErrorsInsteadOfData() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(
            CharactersQuery(page = 1),
            data = null,
            errors = listOf(Error.Builder("Too many requests").build(), Error.Builder("Try later").build()),
        )

        val failure = assertFails { repository.characters().asSnapshot() }

        assertEquals(listOf("Too many requests", "Try later"), assertIs<AppError.GraphQl>(failure).errors)
    }

    @Test
    fun returnsTheCharactersThatArrivedWhenTheServerAlsoReportsErrors() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(
            CharactersQuery(page = 1),
            data = pageData(next = null, rick),
            errors = listOf(Error.Builder("One entry could not be resolved").build()),
        )

        val characters = repository.characters().asSnapshot()

        assertEquals(listOf(rick), characters)
    }

    @Test
    fun pagesThroughTheBundledCharactersInTheOfflineSample() = runTest(dispatcher) {
        val repository = repository(
            SelectedCharacterRemoteDataSource(
                buildInfo = BuildInfo(debug = false, offlineSample = true),
                live = { error("The offline sample created the live source, which calls the network.") },
            ),
        )

        val characters = repository.characters().asSnapshot { appendScrollWhile { true } }

        assertEquals(Character(id = "1", name = "Rick Sanchez", imageUrl = null), characters.first())
        assertEquals(12, characters.size, "The list stopped before the last bundled page.")
        assertEquals(characters.size, characters.distinctBy { it.id }.size, "Every character needs its own id.")
    }

    @Test
    fun letsACancellationPropagate() = runTest(dispatcher) {
        // On the test's dispatcher Apollo can't answer before the test suspends, so the request stays in flight.
        val slowApolloClient = ApolloClient.Builder()
            .networkTransport(QueueTestNetworkTransport())
            .dispatcher(StandardTestDispatcher(testScheduler))
            .build()
        val remote = GraphQlCharacterRemoteDataSource(slowApolloClient)
        var result: Result<CharacterPage>? = null
        val call = launch(start = CoroutineStart.UNDISPATCHED) {
            result = remote.characters(page = 1)
        }

        call.cancelAndJoin()

        assertNull(result, "The cancellation was captured as a Result instead of being rethrown.")
    }

    private fun repository(remote: CharacterRemoteDataSource): CharacterRepository =
        CharacterRepositoryImpl(remote, NoEpisodes, database)

    /** The list never asks for episodes. `CharacterDetailRepositoryTest` covers them. */
    private object NoEpisodes : EpisodeRemoteDataSource {
        override suspend fun episodes(ids: List<String>) = error("The characters list asked for episodes.")
    }

    private fun enqueuePage(page: Int, next: Int?, vararg characters: Character) {
        apolloClient.enqueueTestResponse(CharactersQuery(page = page), pageData(next, *characters))
    }

    private fun pageData(next: Int?, vararg characters: Character) = charactersData(
        next,
        *characters.map { CharactersQuery.Result(id = it.id, name = it.name, image = it.imageUrl) }.toTypedArray(),
    )

    private fun charactersData(next: Int?, vararg results: CharactersQuery.Result?) = CharactersQuery.Data(
        characters = CharactersQuery.Characters(info = CharactersQuery.Info(next = next), results = results.toList()),
    )
}
