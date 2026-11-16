package com.example.agentfoss.feature.characters.data

import com.apollographql.apollo.ApolloClient
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.common.mapFailure
import com.example.agentfoss.core.common.runSuspendCatching
import com.example.agentfoss.feature.characters.data.graphql.CharactersQuery
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
internal class CharacterRepositoryImpl(
    private val apolloClient: ApolloClient,
) : CharacterRepository {

    override suspend fun characters(): Result<List<Character>> =
        runSuspendCatching { apolloClient.query(CharactersQuery()).execute().dataOrThrow().toCharacters() }
            .mapFailure { AppError.Unknown(it) }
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
