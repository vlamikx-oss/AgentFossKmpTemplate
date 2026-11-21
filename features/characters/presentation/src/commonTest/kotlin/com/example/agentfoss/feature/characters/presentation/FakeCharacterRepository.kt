package com.example.agentfoss.feature.characters.presentation

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

/**
 * A repository that pages through [pages], one list per page.
 *
 * - [failures]: for a page's index, the errors that loading it fails with, one per attempt, before it succeeds.
 * - [offline]: when set, [pages] are the cached pages, and updating them from the server fails with this error, as
 *   it does for the real repository offline.
 */
internal class FakeCharacterRepository(
    private val pages: List<List<Character>>,
    failures: Map<Int, List<Throwable>> = emptyMap(),
    private val offline: Throwable? = null,
) : CharacterRepository {

    private val failuresLeft = failures.mapValues { it.value.toMutableList() }

    // `RemoteMediator` is experimental in Paging 3 (ADR-0014).
    @OptIn(ExperimentalPagingApi::class)
    override fun characters(): Flow<PagingData<Character>> =
        Pager(
            // One page at a time, and the next one only once the user is at the last character.
            config = PagingConfig(
                pageSize = PAGE_SIZE,
                prefetchDistance = 1,
                initialLoadSize = PAGE_SIZE,
                enablePlaceholders = false,
            ),
            remoteMediator = offline?.let(::OfflineMediator),
            pagingSourceFactory = { PagesSource() },
        ).flow

    private inner class PagesSource : PagingSource<Int, Character>() {

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
            // A load takes a moment, as a real one does, so a test can see the list loading.
            delay(1)
            val index = params.key ?: 0
            failuresLeft[index]?.removeFirstOrNull()?.let { return LoadResult.Error(it) }
            return LoadResult.Page(
                data = pages[index],
                prevKey = null,
                nextKey = if (index < pages.lastIndex) index + 1 else null,
            )
        }

        override fun getRefreshKey(state: PagingState<Int, Character>): Int? = null
    }

    /** The server can't be reached: every update fails with [error], and the cached pages are all there is. */
    @OptIn(ExperimentalPagingApi::class)
    private class OfflineMediator(private val error: Throwable) : RemoteMediator<Int, Character>() {
        override suspend fun load(loadType: LoadType, state: PagingState<Int, Character>): MediatorResult =
            if (loadType == LoadType.REFRESH) MediatorResult.Error(error) else MediatorResult.Success(true)
    }
}

/** What Paging asks for. A page of the fake may hold fewer characters, as the last page of the API does. */
private const val PAGE_SIZE = 3
