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
import com.example.agentfoss.feature.characters.data.graphql.CharactersQuery
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.Buffer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

// Apollo marks its test transport experimental. It is the agreed way to fake the network for a repository.
@OptIn(ApolloExperimental::class)
class CharacterRepositoryImplTest {

    private val apolloClient = ApolloClient.Builder().networkTransport(QueueTestNetworkTransport()).build()
    private val repository: CharacterRepository = CharacterRepositoryImpl(GraphQlCharacterRemoteDataSource(apolloClient))

    @Test
    fun returnsTheCharactersTheServerAnswersWith() = runTest {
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
    fun leavesOutAnEntryWithoutAnIdOrAName() = runTest {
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
    fun failsWithANetworkErrorWhenTheRequestGetsNoAnswer() = runTest {
        apolloClient.enqueueTestNetworkError()

        val failure = repository.characters().exceptionOrNull()

        assertIs<AppError.Network>(failure)
    }

    @Test
    fun failsWithAnHttpErrorWhenTheServerAnswersWithAnErrorStatus() = runTest {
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
        val repository: CharacterRepository = CharacterRepositoryImpl(GraphQlCharacterRemoteDataSource(apolloClient))

        val failure = repository.characters().exceptionOrNull()

        assertEquals(503, assertIs<AppError.Http>(failure).code)
    }

    @Test
    fun failsWithTheGraphQlErrorsWhenTheServerAnswersWithErrorsInsteadOfData() = runTest {
        apolloClient.enqueueTestResponse(
            CharactersQuery(),
            data = null,
            errors = listOf(Error.Builder("Too many requests").build(), Error.Builder("Try later").build()),
        )

        val failure = repository.characters().exceptionOrNull()

        assertEquals(listOf("Too many requests", "Try later"), assertIs<AppError.GraphQl>(failure).errors)
    }

    @Test
    fun returnsTheCharactersThatArrivedWhenTheServerAlsoReportsErrors() = runTest {
        apolloClient.enqueueTestResponse(
            CharactersQuery(),
            data = charactersData(CharactersQuery.Result(id = "1", name = "Rick Sanchez", image = null)),
            errors = listOf(Error.Builder("One entry could not be resolved").build()),
        )

        val characters = repository.characters().getOrThrow()

        assertEquals(listOf(Character(id = "1", name = "Rick Sanchez", imageUrl = null)), characters)
    }

    @Test
    fun answersFromTheBundledCharactersInTheOfflineSample() = runTest {
        val repository: CharacterRepository = CharacterRepositoryImpl(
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
    fun letsACancellationPropagate() = runTest {
        // On the test's dispatcher Apollo can't answer before the test suspends, so the request stays in flight.
        val slowApolloClient = ApolloClient.Builder()
            .networkTransport(QueueTestNetworkTransport())
            .dispatcher(StandardTestDispatcher(testScheduler))
            .build()
        val repository: CharacterRepository =
            CharacterRepositoryImpl(GraphQlCharacterRemoteDataSource(slowApolloClient))
        var result: Result<List<Character>>? = null
        val call = launch(start = CoroutineStart.UNDISPATCHED) {
            result = repository.characters()
        }

        call.cancelAndJoin()

        assertNull(result, "The cancellation was captured as a Result instead of being rethrown.")
    }

    private fun charactersData(vararg results: CharactersQuery.Result?) =
        CharactersQuery.Data(characters = CharactersQuery.Characters(results = results.toList()))
}
