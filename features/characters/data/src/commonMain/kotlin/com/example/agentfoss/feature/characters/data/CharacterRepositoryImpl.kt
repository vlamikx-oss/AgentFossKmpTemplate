// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import co.touchlab.kermit.Logger
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.common.runSuspendCatching
import com.example.agentfoss.core.database.AppDatabase
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterDetail
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import com.example.agentfoss.feature.characters.domain.Episode
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Shows the characters cached in [database], and [CharacterRemoteMediator] loads the pages from [remote] into it.
 * When a load fails, the pages cached by an earlier one still show, so the list works offline and after a restart
 * (ADR-0007, ADR-0054).
 */
@ContributesBinding(AppScope::class)
@Inject
internal class CharacterRepositoryImpl(
    private val remote: CharacterRemoteDataSource,
    private val episodeRemote: EpisodeRemoteDataSource,
    private val database: AppDatabase,
) : CharacterRepository {

    /**
     * The character as the server has it now, which is then cached. When the server can't be asked, the one cached
     * by an earlier load, so the detail works offline (ADR-0007). When the server says the character doesn't exist,
     * the cached one isn't shown either.
     */
    override suspend fun character(id: String): Result<CharacterDetail> {
        val loaded = remote.character(id)
        val error = loaded.exceptionOrNull()
        if (error == null) {
            cacheAccess { database.characterDetailDao().upsert(loaded.getOrThrow().toEntity()) }
            return loaded
        }
        if (error is AppError.NotFound) return loaded
        val cached = cacheAccess { database.characterDetailDao().detail(id) } ?: return loaded
        log.i(error) { "Showing character $id as cached: loading it failed." }
        return Result.success(cached.toCharacterDetail())
    }

    /**
     * The episodes as the server has them now, which are then cached. When the server can't be asked, the ones cached
     * by an earlier load, but only when every one of them is cached: a part would look like the whole list.
     */
    override suspend fun episodes(ids: List<String>): Result<List<Episode>> {
        val loaded = episodeRemote.episodes(ids)
        val error = loaded.exceptionOrNull()
        if (error == null) {
            cacheAccess { database.episodeDao().upsertAll(loaded.getOrThrow().map { it.toEntity() }) }
            return loaded
        }
        val cached = cacheAccess { database.episodeDao().episodes(ids) }?.associateBy { it.id } ?: return loaded
        val episodes = ids.map { id -> cached[id]?.toEpisode() ?: return loaded }
        log.i(error) { "Showing ${ids.size} episodes as cached: loading them failed." }
        return Result.success(episodes)
    }

    /**
     * Runs [block] on the cache. The cache only helps: when it fails, the failure is logged and the result is `null`,
     * so a broken cache never hides what the server answered.
     */
    private suspend fun <T> cacheAccess(block: suspend () -> T): T? =
        runSuspendCatching { block() }.onFailure { log.w(it) { "The cache failed." } }.getOrNull()

    // `RemoteMediator` is experimental in Paging 3 (ADR-0014).
    @OptIn(ExperimentalPagingApi::class)
    override fun characters(): Flow<PagingData<Character>> = Pager(
        // The API's page size. The list asks for the next page while a page's worth is still ahead of the user.
        config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
        remoteMediator = CharacterRemoteMediator(remote, database),
        pagingSourceFactory = { database.characterDao().pagingSource() },
    ).flow.map { page -> page.map { it.toCharacter() } }
}

/** How many characters a page of the API holds. */
private const val PAGE_SIZE = 20

private val log = Logger.withTag("CharacterRepository")
