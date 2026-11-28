// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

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

    /** The character with [id]. A character that doesn't exist fails with `AppError.NotFound`. */
    suspend fun character(id: String): Result<CharacterDetail>

    /** The episodes with [ids], in the same order. A failure is always an `AppError`. */
    suspend fun episodes(ids: List<String>): Result<List<Episode>>
}
