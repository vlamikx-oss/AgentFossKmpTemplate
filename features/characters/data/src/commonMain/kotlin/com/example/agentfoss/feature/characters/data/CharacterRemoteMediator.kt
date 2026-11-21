package com.example.agentfoss.feature.characters.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room3.withWriteTransaction
import co.touchlab.kermit.Logger
import com.example.agentfoss.core.common.runSuspendCatching
import com.example.agentfoss.core.database.AppDatabase
import com.example.agentfoss.core.database.CharacterEntity
import com.example.agentfoss.core.database.RemoteKeyEntity
import com.example.agentfoss.feature.characters.domain.Character

/**
 * Loads the characters from [remote] into the database, a page at a time, and the list shows them from there
 * (ADR-0054). So the pages loaded last time still show offline and after a restart (ADR-0007).
 *
 * A refresh loads the first page again and replaces everything cached. An append loads the page after the last one
 * cached. The list never loads backwards: it starts at the first page.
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
                val key = runSuspendCatching { remoteKeys.remoteKey(REMOTE_KEY_LABEL) }
                    .getOrElse { return MediatorResult.Error(it) }
                    // No refresh has worked yet. Paging appends again after the next refresh, which writes the key.
                    ?: return MediatorResult.Success(endOfPaginationReached = false)
                key.nextPage ?: return MediatorResult.Success(endOfPaginationReached = true)
            }
        }
        val loaded = remote.characters(page)
        // A page that can't be cached is a failed load too: the list only shows what is in the database.
        return loaded.fold(
            onSuccess = { runSuspendCatching { save(it, replacingAll = loadType == LoadType.REFRESH) } },
            onFailure = { Result.failure(it) },
        )
            .fold(
                onSuccess = { nextPage -> MediatorResult.Success(endOfPaginationReached = nextPage == null) },
                onFailure = { error ->
                    log.w(error) { "Loading page $page of the characters failed." }
                    MediatorResult.Error(error)
                },
            )
    }

    /** Caches [loaded] after the pages already cached, or instead of them. Returns the page after it. */
    private suspend fun save(loaded: CharacterPage, replacingAll: Boolean): Int? = database.withWriteTransaction {
        if (replacingAll) characters.deleteAll()
        val start = characters.nextPosition()
        characters.upsertAll(loaded.characters.mapIndexed { index, character -> character.toEntity(start + index) })
        remoteKeys.upsert(RemoteKeyEntity(REMOTE_KEY_LABEL, loaded.nextPage))
        loaded.nextPage
    }
}

/** The characters list's row in `remote_keys`. */
private const val REMOTE_KEY_LABEL = "characters"

private val log = Logger.withTag("CharacterRemoteMediator")

private fun Character.toEntity(position: Int) =
    CharacterEntity(id = id, name = name, imageUrl = imageUrl, position = position)
