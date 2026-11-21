package com.example.agentfoss.feature.characters.data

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
import kotlin.test.assertIs
import kotlin.test.assertNull

// Apollo marks its test transport experimental. It is the agreed way to fake the network for a repository.
@OptIn(ApolloExperimental::class)
class CharacterRepositoryImplTest {

    // Each test runs on this dispatcher, and so do the database's queries.
    private val dispatcher = StandardTestDispatcher()
    private val database: AppDatabase = inMemoryAppDatabase(TestDispatcherProvider(dispatcher))
    private val apolloClient = ApolloClient.Builder().networkTransport(QueueTestNetworkTransport()).build()
    private val repository = repository(GraphQlCharacterRemoteDataSource(apolloClient))

    @AfterTest
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun returnsTheCharactersTheServerAnswersWith() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(
            CharactersQuery(),
            charactersData(
                CharactersQuery.Result(
                    id = "1",
                    name = "Rick Sanchez",
                    image = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                ),
                CharactersQuery.Result(id = "2", name = "Morty Smith", image = null),
            ),
        )

        val characters = repository.characters().getOrThrow()

        assertEquals(
            listOf(
                Character(
                    id = "1",
                    name = "Rick Sanchez",
                    imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                ),
                Character(id = "2", name = "Morty Smith", imageUrl = null),
            ),
            characters,
        )
    }

    @Test
    fun leavesOutAnEntryWithoutAnIdOrAName() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(
            CharactersQuery(),
            charactersData(
                null,
                CharactersQuery.Result(id = null, name = "Summer Smith", image = null),
                CharactersQuery.Result(id = "4", name = null, image = null),
                CharactersQuery.Result(id = "5", name = "Jerry Smith", image = null),
            ),
        )

        val characters = repository.characters().getOrThrow()

        assertEquals(listOf(Character(id = "5", name = "Jerry Smith", imageUrl = null)), characters)
    }

    @Test
    fun answersFromTheCacheWhenTheRequestGetsNoAnswerAfterOneSuccessfulLoad() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(
            CharactersQuery(),
            charactersData(
                CharactersQuery.Result(id = "2", name = "Morty Smith", image = null),
                CharactersQuery.Result(
                    id = "1",
                    name = "Rick Sanchez",
                    image = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                ),
            ),
        )
        repository.characters().getOrThrow()
        apolloClient.enqueueTestNetworkError()
        // A new repository on the same database, like the app after a restart.
        val afterRestart = repository(GraphQlCharacterRemoteDataSource(apolloClient))

        val characters = afterRestart.characters().getOrThrow()

        assertEquals(
            listOf(
                Character(id = "2", name = "Morty Smith", imageUrl = null),
                Character(
                    id = "1",
                    name = "Rick Sanchez",
                    imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                ),
            ),
            characters,
        )
    }

    @Test
    fun keepsOnlyTheLatestLoadInTheCache() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(
            CharactersQuery(),
            charactersData(
                CharactersQuery.Result(id = "1", name = "Rick Sanchez", image = null),
                CharactersQuery.Result(id = "2", name = "Morty Smith", image = null),
            ),
        )
        repository.characters().getOrThrow()
        apolloClient.enqueueTestResponse(
            CharactersQuery(),
            charactersData(CharactersQuery.Result(id = "3", name = "Summer Smith", image = null)),
        )
        repository.characters().getOrThrow()
        apolloClient.enqueueTestNetworkError()

        val characters = repository.characters().getOrThrow()

        assertEquals(listOf(Character(id = "3", name = "Summer Smith", imageUrl = null)), characters)
    }

    @Test
    fun failsWithANetworkErrorWhenTheRequestGetsNoAnswerAndNothingIsCached() = runTest(dispatcher) {
        apolloClient.enqueueTestNetworkError()

        val failure = repository.characters().exceptionOrNull()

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

        val failure = repository.characters().exceptionOrNull()

        assertEquals(503, assertIs<AppError.Http>(failure).code)
    }

    @Test
    fun failsWithTheGraphQlErrorsWhenTheServerAnswersWithErrorsInsteadOfData() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(
            CharactersQuery(),
            data = null,
            errors = listOf(Error.Builder("Too many requests").build(), Error.Builder("Try later").build()),
        )

        val failure = repository.characters().exceptionOrNull()

        assertEquals(listOf("Too many requests", "Try later"), assertIs<AppError.GraphQl>(failure).errors)
    }

    @Test
    fun returnsTheCharactersThatArrivedWhenTheServerAlsoReportsErrors() = runTest(dispatcher) {
        apolloClient.enqueueTestResponse(
            CharactersQuery(),
            data = charactersData(CharactersQuery.Result(id = "1", name = "Rick Sanchez", image = null)),
            errors = listOf(Error.Builder("One entry could not be resolved").build()),
        )

        val characters = repository.characters().getOrThrow()

        assertEquals(listOf(Character(id = "1", name = "Rick Sanchez", imageUrl = null)), characters)
    }

    @Test
    fun answersFromTheBundledCharactersInTheOfflineSample() = runTest(dispatcher) {
        val repository = repository(
            SelectedCharacterRemoteDataSource(
                buildInfo = BuildInfo(debug = false, offlineSample = true),
                live = { error("The offline sample created the live source, which calls the network.") },
            ),
        )

        val characters = repository.characters().getOrThrow()

        assertEquals(Character(id = "1", name = "Rick Sanchez", imageUrl = null), characters.first())
        assertEquals(characters.size, characters.distinctBy { it.id }.size, "Every character needs its own id.")
    }

    @Test
    fun letsACancellationPropagate() = runTest(dispatcher) {
        // On the test's dispatcher Apollo can't answer before the test suspends, so the request stays in flight.
        val slowApolloClient = ApolloClient.Builder()
            .networkTransport(QueueTestNetworkTransport())
            .dispatcher(StandardTestDispatcher(testScheduler))
            .build()
        val repository = repository(GraphQlCharacterRemoteDataSource(slowApolloClient))
        var result: Result<List<Character>>? = null
        val call = launch(start = CoroutineStart.UNDISPATCHED) {
            result = repository.characters()
        }

        call.cancelAndJoin()

        assertNull(result, "The cancellation was captured as a Result instead of being rethrown.")
    }

    private fun repository(remote: CharacterRemoteDataSource): CharacterRepository =
        CharacterRepositoryImpl(remote, database.characterDao())

    private fun charactersData(vararg results: CharactersQuery.Result?) =
        CharactersQuery.Data(characters = CharactersQuery.Characters(results = results.toList()))
}
