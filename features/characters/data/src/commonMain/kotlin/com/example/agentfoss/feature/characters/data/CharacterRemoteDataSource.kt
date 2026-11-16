package com.example.agentfoss.feature.characters.data

import com.apollographql.apollo.ApolloClient
import com.example.agentfoss.core.network.executeForData
import com.example.agentfoss.feature.characters.data.graphql.CharactersQuery
import com.example.agentfoss.feature.characters.domain.Character
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/**
 * Where the characters come from when they aren't on the device. The live app asks the GraphQL API. The offline
 * sample asks [FakeCharacterRemoteDataSource], which never touches the network. A failure is always an `AppError`.
 */
internal interface CharacterRemoteDataSource {
    suspend fun characters(): Result<List<Character>>
}

/** The Rick and Morty GraphQL API. The app reaches it through [SelectedCharacterRemoteDataSource]. */
@ContributesBinding(AppScope::class)
@LiveSource
@Inject
internal class GraphQlCharacterRemoteDataSource(
    private val apolloClient: ApolloClient,
) : CharacterRemoteDataSource {

    override suspend fun characters(): Result<List<Character>> =
        apolloClient.query(CharactersQuery()).executeForData().map { it.toCharacters() }
}

private fun CharactersQuery.Data.toCharacters(): List<Character> =
    characters?.results.orEmpty().mapNotNull { it?.toCharacter() }

/** The schema makes every field optional. An entry without an id or a name can't be shown, so it's left out. */
private fun CharactersQuery.Result.toCharacter(): Character? {
    return Character(
        id = id ?: return null,
        name = name ?: return null,
        imageUrl = image,
    )
}
