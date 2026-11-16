package com.example.agentfoss.feature.characters.data

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.annotations.ApolloExperimental
import com.apollographql.apollo.testing.QueueTestNetworkTransport
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.feature.characters.data.graphql.CharactersQuery
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

// Apollo marks its test transport experimental. It is the agreed way to fake the network for a repository.
@OptIn(ApolloExperimental::class)
class CharacterRepositoryImplTest {

    private val apolloClient = ApolloClient.Builder().networkTransport(QueueTestNetworkTransport()).build()
    private val repository: CharacterRepository = CharacterRepositoryImpl(apolloClient)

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
    fun returnsAnAppErrorWhenTheRequestFails() = runTest {
        apolloClient.enqueueTestNetworkError()

        val failure = repository.characters().exceptionOrNull()

        assertIs<AppError>(failure)
    }

    @Test
    fun letsACancellationPropagate() = runTest {
        // On the test's dispatcher Apollo can't answer before the test suspends, so the request stays in flight.
        val slowApolloClient = ApolloClient.Builder()
            .networkTransport(QueueTestNetworkTransport())
            .dispatcher(StandardTestDispatcher(testScheduler))
            .build()
        val repository: CharacterRepository = CharacterRepositoryImpl(slowApolloClient)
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
