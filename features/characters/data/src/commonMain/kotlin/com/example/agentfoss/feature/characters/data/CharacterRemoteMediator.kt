// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room3.withWriteTransaction
import co.touchlab.kermit.Logger
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.common.mapFailure
import com.example.agentfoss.core.common.runSuspendCatching
import com.example.agentfoss.core.database.AppDatabase
import com.example.agentfoss.core.database.CharacterEntity
import com.example.agentfoss.core.database.RemoteKeyEntity

/**
 * Loads the characters from [remote] into the database, a page at a time, and the list shows them from there
 * (ADR-0054). So the pages loaded last time still show offline and after a restart (ADR-0007).
 *
 * A refresh loads the first page again and replaces everything cached. An append loads the page after the last one
 * cached. The list never loads backwards: it starts at the first page. A failure is always an `AppError`.
 */
// `RemoteMediator` is experimental in Paging 3. Every opt-in is allowed where an API needs it (ADR-0014).
@OptIn(ExperimentalPagingApi::class)
internal class CharacterRemoteMediator(
    private val remote: CharacterRemoteDataSource,
    private val database: AppDatabase,
) : RemoteMediator<Int, CharacterEntity>() {

    private val characters = database.characterDao()
    private val remoteKeys = database.remoteKeyDao()

    override suspend fun load(loadType: LoadType, state: PagingState<Int, CharacterEntity>): MediatorResult {
        val page = when (loadType) {
            LoadType.REFRESH -> FIRST_PAGE

            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)

            LoadType.APPEND -> {
                val key = cacheAccess { remoteKeys.remoteKey(REMOTE_KEY_LABEL) }
                    .getOrElse { return failed(page = null, it) }
                    // No refresh has worked yet. Paging appends again after the next refresh, which writes the key.
                    ?: return MediatorResult.Success(endOfPaginationReached = false)
                key.nextPage ?: return MediatorResult.Success(endOfPaginationReached = true)
            }
        }
        val loaded = remote.characters(page).getOrElse { return failed(page, it) }
        // A page that can't be cached is a failed load too: the list only shows what is in the database.
        cacheAccess { save(loaded, replacingAll = loadType == LoadType.REFRESH) }
            .getOrElse { return failed(page, it) }
        return MediatorResult.Success(endOfPaginationReached = loaded.nextPage == null)
    }

    /** Caches [loaded] after the pages already cached, or instead of them. */
    private suspend fun save(loaded: CharacterPage, replacingAll: Boolean) = database.withWriteTransaction {
        if (replacingAll) characters.deleteAll()
        val start = characters.nextPosition()
        characters.upsertAll(loaded.characters.mapIndexed { index, character -> character.toEntity(start + index) })
        remoteKeys.upsert(RemoteKeyEntity(REMOTE_KEY_LABEL, loaded.nextPage))
    }

    private fun failed(page: Int?, error: Throwable): MediatorResult {
        log.w(error) { if (page == null) "Finding the next page failed." else "Loading page $page failed." }
        return MediatorResult.Error(error)
    }
}

/** Runs [block] on the database. A failure of the database becomes an `AppError`, as the repository promises. */
private suspend fun <T> cacheAccess(block: suspend () -> T): Result<T> =
    runSuspendCatching { block() }.mapFailure { AppError.Unknown(it) }

/** The characters list's row in `remote_keys`. */
private const val REMOTE_KEY_LABEL = "characters"

private val log = Logger.withTag("CharacterRemoteMediator")
