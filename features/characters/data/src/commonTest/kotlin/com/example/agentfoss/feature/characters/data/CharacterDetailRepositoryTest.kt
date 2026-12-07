// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.data

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.annotations.ApolloExperimental
import com.apollographql.apollo.api.Error
import com.apollographql.apollo.testing.QueueTestNetworkTransport
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.common.BuildInfo
import com.example.agentfoss.core.database.AppDatabase
import com.example.agentfoss.core.database.inMemoryAppDatabase
import com.example.agentfoss.core.network.NetworkConfig
import com.example.agentfoss.core.network.configureFrom
import com.example.agentfoss.core.testing.TestDispatcherProvider
import com.example.agentfoss.feature.characters.data.graphql.CharacterQuery
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterDetail
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import com.example.agentfoss.feature.characters.domain.Episode
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * A character's detail and its episodes, through the repository. The detail comes from GraphQL, faked with Apollo's
 * queue transport. The episodes come over REST, faked with Ktor's mock engine behind the app's real client setup.
 */
@OptIn(ApolloExperimental::class)
class CharacterDetailRepositoryTest {

    private val dispatcher = StandardTestDispatcher()
    private val database: AppDatabase = inMemoryAppDatabase(TestDispatcherProvider(dispatcher))
    private val apolloClient = ApolloClient.Builder().networkTransport(QueueTestNetworkTransport()).build()

    private val morty = CharacterDetail(
        id = "2",
        name = "Morty Smith",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/2.jpeg",
        status = "Alive",
        species = "Human",
        gender = "Male",
        origin = "unknown",
        location = "Citadel of Ricks",
        episodeIds = listOf("1", "2", "3"),
    )

    @AfterTest
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun loadsTheCharacter() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(CharacterQuery(id = "2"), characterData(morty))

        val character = repository().character("2").getOrThrow()

        assertEquals(morty, character)
    }

    @Test
    fun failsWithNotFoundWhenThereIsNoSuchCharacter() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(CharacterQuery(id = "99999"), CharacterQuery.Data(character = null))

        val failure = repository().character("99999").exceptionOrNull()

        assertIs<AppError.NotFound>(failure)
    }

    @Test
    fun failsTheCharacterWithANetworkErrorWhenItsRequestGetsNoAnswer() = runTest(dispatcher) {
        apolloClient.enqueueTestNetworkError()

        val failure = repository().character("2").exceptionOrNull()

        assertIs<AppError.Network>(failure)
    }

    @Test
    fun failsTheCharacterWithTheGraphQlErrorsWhenTheServerAnswersWithErrorsInsteadOfData() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(
            CharacterQuery(id = "2"),
            data = null,
            errors = listOf(Error.Builder("Too many requests").build()),
        )

        val failure = repository().character("2").exceptionOrNull()

        assertEquals(listOf("Too many requests"), assertIs<AppError.GraphQl>(failure).errors)
    }

    @Test
    fun showsTheCachedCharacterWhenItsRequestGetsNoAnswerAfterAnEarlierLoad() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(CharacterQuery(id = "2"), characterData(morty))
        val _ = repository().character("2").getOrThrow()
        apolloClient.enqueueTestNetworkError()

        // A new repository on the same database, like the app after a restart.
        val character = repository().character("2").getOrThrow()

        assertEquals(morty, character)
    }

    @Test
    fun showsTheCharacterTheServerSentLastWhenItChanged() = runTest(dispatcher) {
        val movedMorty = morty.copy(location = "Earth (Replacement Dimension)")
        apolloClient.enqueueTestResponse(CharacterQuery(id = "2"), characterData(morty))
        apolloClient.enqueueTestResponse(CharacterQuery(id = "2"), characterData(movedMorty))
        apolloClient.enqueueTestNetworkError()
        val _ = repository().character("2").getOrThrow()
        val _ = repository().character("2").getOrThrow()

        val character = repository().character("2").getOrThrow()

        assertEquals(movedMorty, character)
    }

    @Test
    fun showsACachedCharacterThatIsInNoEpisodeAsInNoEpisode() = runTest(dispatcher) {
        val inNoEpisode = morty.copy(episodeIds = emptyList())
        apolloClient.enqueueTestResponse(CharacterQuery(id = "2"), characterData(inNoEpisode))
        val _ = repository().character("2").getOrThrow()
        apolloClient.enqueueTestNetworkError()

        val character = repository().character("2").getOrThrow()

        assertEquals(emptyList(), character.episodeIds)
    }

    @Test
    fun doesNotShowACachedCharacterThatTheServerSaysIsGone() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(CharacterQuery(id = "2"), characterData(morty))
        val _ = repository().character("2").getOrThrow()
        apolloClient.enqueueTestResponse(CharacterQuery(id = "2"), CharacterQuery.Data(character = null))

        val failure = repository().character("2").exceptionOrNull()

        assertIs<AppError.NotFound>(failure)
    }

    @Test
    fun showsTheCachedEpisodesWhenTheirRequestGetsNoAnswerAfterAnEarlierLoad() = runTest(dispatcher) {
        val _ = repository { respondJson(EPISODES_1_AND_2) }.episodes(listOf("1", "2")).getOrThrow()

        val episodes = repository { throw IOException("Connection refused") }.episodes(listOf("2", "1")).getOrThrow()

        assertEquals(listOf(lawnmowerDog, pilot), episodes)
    }

    @Test
    fun failsTheEpisodesWhenSomeOfThemWereNeverLoaded() = runTest(dispatcher) {
        val _ = repository { respondJson(EPISODES_1_AND_2) }.episodes(listOf("1", "2")).getOrThrow()

        val failure = repository { throw IOException("Connection refused") }.episodes(listOf("1", "2", "3"))
            .exceptionOrNull()

        // Half a list would look like the whole one, so the user is told it failed instead.
        assertIs<AppError.Network>(failure)
    }

    @Test
    fun loadsTheEpisodesInOneRequestInTheOrderAskedFor() = runTest(dispatcher) {
        val requests = mutableListOf<String>()
        val repository = repository { request ->
            requests += request.url.toString()
            respondJson(EPISODES_1_AND_2)
        }

        val episodes = repository.episodes(listOf("1", "2")).getOrThrow()

        assertEquals(listOf(pilot, lawnmowerDog), episodes)
        assertEquals(listOf("https://example.com/api/episode/%5B1,2%5D"), requests)
    }

    @Test
    fun asksForNoEpisodesWhenTheCharacterIsInNone() = runTest(dispatcher) {
        // The default server fails the test on any request.
        val episodes = repository().episodes(emptyList()).getOrThrow()

        assertEquals(emptyList(), episodes)
    }

    @Test
    fun failsTheEpisodesWithAnHttpErrorWhenTheServerKeepsAnsweringWithAnErrorStatus() = runTest(dispatcher) {
        var requests = 0
        val repository = repository {
            requests++
            respond("Service Unavailable", HttpStatusCode.ServiceUnavailable)
        }

        val failure = repository.episodes(listOf("1")).exceptionOrNull()

        assertEquals(503, assertIs<AppError.Http>(failure).code)
        assertEquals(1 + config.maxRetries, requests, "The request wasn't retried as often as the config says.")
    }

    @Test
    fun loadsTheEpisodesWhenTheServerAnswersOnlyAfterAnError() = runTest(dispatcher) {
        var requests = 0
        val repository = repository {
            if (requests++ == 0) respond("Bad Gateway", HttpStatusCode.BadGateway) else respondJson(EPISODES_1_AND_2)
        }

        val episodes = repository.episodes(listOf("1", "2")).getOrThrow()

        assertEquals(listOf(pilot, lawnmowerDog), episodes)
    }

    @Test
    fun failsTheEpisodesWithANetworkErrorWhenTheRequestGetsNoAnswer() = runTest(dispatcher) {
        val repository = repository { throw IOException("Connection refused") }

        val failure = repository.episodes(listOf("1")).exceptionOrNull()

        assertIs<AppError.Network>(failure)
    }

    @Test
    fun doesNotRetryAClientError() = runTest(dispatcher) {
        var requests = 0
        val repository = repository {
            requests++
            respond("Not Found", HttpStatusCode.NotFound)
        }

        val failure = repository.episodes(listOf("1")).exceptionOrNull()

        assertEquals(404, assertIs<AppError.Http>(failure).code)
        assertEquals(1, requests)
    }

    @Test
    fun letsACancellationOfTheEpisodesPropagate() = runTest(dispatcher) {
        val answered = CompletableDeferred<Unit>()
        val remote = RestEpisodeRemoteDataSource(
            httpClient {
                answered.await()
                respondJson(EPISODES_1_AND_2)
            },
        )
        var result: Result<List<Episode>>? = null
        // Started at once, so the request is in flight, waiting for an answer that never comes, when it's cancelled.
        val call = launch(start = CoroutineStart.UNDISPATCHED) { result = remote.episodes(listOf("1", "2")) }

        call.cancelAndJoin()

        assertNull(result, "The cancellation was captured as a Result instead of being rethrown.")
    }

    @Test
    fun showsTheBundledCharacterAndItsEpisodesInTheOfflineSample() = runTest(dispatcher) {
        val offlineSample = BuildInfo(debug = false, offlineSample = true)
        val repository = CharacterRepositoryImpl(
            SelectedCharacterRemoteDataSource(offlineSample) { error("The offline sample created the live source.") },
            SelectedEpisodeRemoteDataSource(offlineSample) { error("The offline sample created the live source.") },
            database,
        )

        val rick = repository.character("1").getOrThrow()
        val episodes = repository.episodes(rick.episodeIds).getOrThrow()

        assertEquals("Rick Sanchez", rick.name)
        assertTrue(episodes.isNotEmpty(), "The bundled Rick is in no episode.")
        assertEquals(rick.episodeIds, episodes.map { it.id })
    }

    @Test
    fun hasADetailForEveryBundledCharacterInTheOfflineSample() = runTest(dispatcher) {
        val remote = FakeCharacterRemoteDataSource()
        val listed = mutableListOf<Character>()
        var page: Int? = FIRST_PAGE
        while (page != null) {
            val loaded = remote.characters(page).getOrThrow()
            listed += loaded.characters
            page = loaded.nextPage
        }

        assertTrue(listed.isNotEmpty())
        for (character in listed) {
            val detail = remote.character(character.id).getOrThrow()
            assertEquals(character.name, detail.name)
        }
        assertIs<AppError.NotFound>(remote.character("99999").exceptionOrNull())
    }

    private fun MockRequestHandleScope.respondJson(json: String) =
        respond(json, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))

    private val pilot = Episode(id = "1", name = "Pilot", code = "S01E01", airDate = "December 2, 2013")
    private val lawnmowerDog = Episode(id = "2", name = "Lawnmower Dog", code = "S01E02", airDate = "December 9, 2013")

    private fun repository(server: MockRequestHandler = { error("The test made an unexpected REST request.") }) =
        repository(RestEpisodeRemoteDataSource(httpClient(server)))

    private fun repository(episodes: EpisodeRemoteDataSource): CharacterRepository =
        CharacterRepositoryImpl(GraphQlCharacterRemoteDataSource(apolloClient), episodes, database)

    /** A client with the app's setup, whose requests go to [server]. */
    private fun httpClient(server: MockRequestHandler) = HttpClient(MockEngine(server)) { configureFrom(config) }

    private val config = NetworkConfig(
        graphQlUrl = "https://example.com/graphql",
        restUrl = "https://example.com/api/",
        userAgent = "AgentFoss",
        timeout = 30.seconds,
        maxRetries = 2,
        retryDelay = 1.milliseconds,
        logRequests = false,
    )

    private fun characterData(character: CharacterDetail) = CharacterQuery.Data(
        character = CharacterQuery.Character(
            id = character.id,
            name = character.name,
            image = character.imageUrl,
            status = character.status,
            species = character.species,
            gender = character.gender,
            origin = CharacterQuery.Origin(name = character.origin),
            location = CharacterQuery.Location(name = character.location),
            episode = character.episodeIds.map { CharacterQuery.Episode(id = it) },
        ),
    )
}

/** How the API answers `episode/[1,2]`, shortened: the fields the app doesn't read are left out but one. */
private const val EPISODES_1_AND_2 = """
[
  {"id": 1, "name": "Pilot", "air_date": "December 2, 2013", "episode": "S01E01",
   "url": "https://rickandmortyapi.com/api/episode/1"},
  {"id": 2, "name": "Lawnmower Dog", "air_date": "December 9, 2013", "episode": "S01E02",
   "url": "https://rickandmortyapi.com/api/episode/2"}
]
"""
