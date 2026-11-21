package com.example.agentfoss.feature.characters.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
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

    override suspend fun character(id: String): Result<CharacterDetail> = remote.character(id)

    override suspend fun episodes(ids: List<String>): Result<List<Episode>> = episodeRemote.episodes(ids)

    // `RemoteMediator` is experimental in Paging 3 (ADR-0014).
    @OptIn(ExperimentalPagingApi::class)
    override fun characters(): Flow<PagingData<Character>> =
        Pager(
            // The API's page size. The list asks for the next page while a page's worth is still ahead of the user.
            config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
            remoteMediator = CharacterRemoteMediator(remote, database),
            pagingSourceFactory = { database.characterDao().pagingSource() },
        ).flow.map { page -> page.map { it.toCharacter() } }
}

/** How many characters a page of the API holds. */
private const val PAGE_SIZE = 20
