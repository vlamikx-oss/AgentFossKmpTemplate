// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.data

import com.apollographql.apollo.ApolloClient
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.network.executeForData
import com.example.agentfoss.feature.characters.data.graphql.CharacterQuery
import com.example.agentfoss.feature.characters.data.graphql.CharactersQuery
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterDetail
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/**
 * Where the characters come from when they aren't on the device. The live app asks the GraphQL API. The offline
 * sample asks [FakeCharacterRemoteDataSource], which never touches the network. A failure is always an `AppError`.
 */
internal interface CharacterRemoteDataSource {

    /** The characters of [page]. The first page is [FIRST_PAGE]. */
    suspend fun characters(page: Int): Result<CharacterPage>

    /** The character with [id]. A character that doesn't exist fails with `AppError.NotFound`. */
    suspend fun character(id: String): Result<CharacterDetail>
}

/** One page of the characters list. */
internal data class CharacterPage(
    val characters: List<Character>,
    /** The page after this one, or `null` when this is the last page. */
    val nextPage: Int?,
)

/** The number of the first page. The API counts pages from 1. */
internal const val FIRST_PAGE = 1

/** The Rick and Morty GraphQL API. The app reaches it through [SelectedCharacterRemoteDataSource]. */
@ContributesBinding(AppScope::class)
@LiveSource
@Inject
internal class GraphQlCharacterRemoteDataSource(private val apolloClient: ApolloClient) : CharacterRemoteDataSource {

    override suspend fun characters(page: Int): Result<CharacterPage> =
        apolloClient.query(CharactersQuery(page = page)).executeForData().map { it.toCharacterPage() }

    override suspend fun character(id: String): Result<CharacterDetail> {
        val data = apolloClient.query(CharacterQuery(id = id)).executeForData().getOrElse { return Result.failure(it) }
        // The API answers an unknown id with no character and no error.
        val character = data.character?.toCharacterDetail() ?: return Result.failure(AppError.NotFound())
        return Result.success(character)
    }
}

/** An empty text where the schema allows none, as the API itself says when it doesn't know. */
private fun CharacterQuery.Character.toCharacterDetail(): CharacterDetail? {
    return CharacterDetail(
        id = id ?: return null,
        name = name ?: return null,
        imageUrl = image,
        status = status.orEmpty(),
        species = species.orEmpty(),
        gender = gender.orEmpty(),
        origin = origin?.name.orEmpty(),
        location = location?.name.orEmpty(),
        episodeIds = episode.mapNotNull { it?.id },
    )
}

private fun CharactersQuery.Data.toCharacterPage() = CharacterPage(
    characters = characters?.results.orEmpty().mapNotNull { it?.toCharacter() },
    nextPage = characters?.info?.next,
)

/** The schema makes every field optional. An entry without an id or a name can't be shown, so it's left out. */
private fun CharactersQuery.Result.toCharacter(): Character? {
    return Character(
        id = id ?: return null,
        name = name ?: return null,
        imageUrl = image,
    )
}
