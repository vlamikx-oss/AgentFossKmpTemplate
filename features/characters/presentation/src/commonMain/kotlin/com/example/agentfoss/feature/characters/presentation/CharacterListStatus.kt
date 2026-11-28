// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Immutable
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import com.example.agentfoss.core.ui.LoadFailure

/** What the characters list shows, as Paging's load states tell it. */
@Immutable
internal sealed interface CharacterListStatus {

    /** No characters yet, and the first page is on its way. */
    data object Loading : CharacterListStatus

    /** No characters, because the first page failed and none are cached. Retrying loads it again. */
    data class Failed(val failure: LoadFailure) : CharacterListStatus

    /** The server has no characters. */
    data object Empty : CharacterListStatus

    /** The characters, and what comes after the last one. */
    data class Content(val nextPage: NextPageStatus) : CharacterListStatus

    companion object {
        /** What the list shows, given its [loadStates] and how many characters it has, [itemCount]. */
        fun of(loadStates: CombinedLoadStates, itemCount: Int): CharacterListStatus {
            val refresh = loadStates.refresh
            val append = loadStates.append
            if (itemCount == 0) {
                return when {
                    refresh is LoadState.Error -> Failed(LoadFailure.of(refresh.error))
                    refresh is LoadState.NotLoading && append.endOfPaginationReached -> Empty
                    else -> Loading
                }
            }
            val nextPage = when {
                append is LoadState.Loading -> NextPageStatus.Loading

                append is LoadState.Error -> NextPageStatus.Failed(LoadFailure.of(append.error))

                // The cached characters show, but no more load until the first page loads again.
                refresh is LoadState.Error -> NextPageStatus.Failed(LoadFailure.of(refresh.error))

                append.endOfPaginationReached -> NextPageStatus.EndOfList

                else -> NextPageStatus.NotLoaded
            }
            return Content(nextPage)
        }
    }
}

/** What comes after the last character in the list. */
@Immutable
internal sealed interface NextPageStatus {

    /** More characters, which load when the user scrolls near the end. */
    data object NotLoaded : NextPageStatus

    data object Loading : NextPageStatus

    /** The next page failed. Retrying loads it again. */
    data class Failed(val failure: LoadFailure) : NextPageStatus

    /** The last character is the last one there is. */
    data object EndOfList : NextPageStatus
}
