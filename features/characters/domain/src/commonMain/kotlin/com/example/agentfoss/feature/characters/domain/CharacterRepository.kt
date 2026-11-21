package com.example.agentfoss.feature.characters.domain

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

/** Where the Feature gets its characters from. */
interface CharacterRepository {

    /**
     * Every character, a page at a time: Paging asks for the next page as the list nears its end (ADR-0054). A load
     * that fails shows up in the load states, and its error is always an `AppError`.
     */
    fun characters(): Flow<PagingData<Character>>
}
