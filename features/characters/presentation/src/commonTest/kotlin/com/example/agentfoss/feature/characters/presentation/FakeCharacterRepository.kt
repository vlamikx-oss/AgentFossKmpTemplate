package com.example.agentfoss.feature.characters.presentation

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import kotlinx.coroutines.flow.Flow

/**
 * A repository that pages through [pages], one list per page. Loading a page fails with the errors that [failures]
 * holds for its index, one per attempt, before it succeeds.
 */
internal class FakeCharacterRepository(
    private val pages: List<List<Character>>,
    failures: Map<Int, List<Throwable>> = emptyMap(),
) : CharacterRepository {

    private val failuresLeft = failures.mapValues { it.value.toMutableList() }

    override fun characters(): Flow<PagingData<Character>> =
        Pager(
            // One page at a time, and the next one only once the user is at the last character.
            config = PagingConfig(
                pageSize = PAGE_SIZE,
                prefetchDistance = 1,
                initialLoadSize = PAGE_SIZE,
                enablePlaceholders = false,
            ),
            pagingSourceFactory = { PagesSource() },
        ).flow

    private inner class PagesSource : PagingSource<Int, Character>() {

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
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
}

/** What Paging asks for. A page of the fake may hold fewer characters, as the last page of the API does. */
private const val PAGE_SIZE = 3
