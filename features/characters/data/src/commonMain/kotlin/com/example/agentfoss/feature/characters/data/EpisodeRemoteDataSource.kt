// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.data

import com.example.agentfoss.core.common.mapFailure
import com.example.agentfoss.core.common.runSuspendCatching
import com.example.agentfoss.core.network.toAppError
import com.example.agentfoss.feature.characters.domain.Episode
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Where the episodes come from. The live app asks the REST API. The offline sample asks
 * [FakeEpisodeRemoteDataSource], which never touches the network. A failure is always an `AppError`.
 */
internal interface EpisodeRemoteDataSource {

    /** The episodes with [ids], in the same order. */
    suspend fun episodes(ids: List<String>): Result<List<Episode>>
}

/** The Rick and Morty REST API. The app reaches it through [SelectedEpisodeRemoteDataSource]. */
@ContributesBinding(AppScope::class)
@LiveSource
@Inject
internal class RestEpisodeRemoteDataSource(private val httpClient: HttpClient) : EpisodeRemoteDataSource {

    override suspend fun episodes(ids: List<String>): Result<List<Episode>> {
        // The API rejects an empty list instead of answering with no episodes.
        if (ids.isEmpty()) return Result.success(emptyList())
        // `episode/[1,2]` answers with a list even for one id. `episode/1` would answer with a single object.
        return runSuspendCatching { httpClient.get("episode/[${ids.joinToString(",")}]").body<List<EpisodeDto>>() }
            .mapFailure { it.toAppError() }
            .map { episodes -> episodes.map { it.toEpisode() } }
    }
}

/** An episode as the REST API sends it. Only the fields the app shows are read. */
@Serializable
private data class EpisodeDto(
    val id: Int,
    val name: String,
    @SerialName("air_date") val airDate: String,
    /** Its season and number, such as "S01E01". */
    val episode: String,
)

private fun EpisodeDto.toEpisode() = Episode(id = id.toString(), name = name, code = episode, airDate = airDate)
