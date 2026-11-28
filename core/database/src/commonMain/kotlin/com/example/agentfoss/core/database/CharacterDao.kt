// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.database

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert

/** The cached characters. */
@Dao
interface CharacterDao {

    /** The cached characters in the server's order, a page at a time. It reloads whenever the table changes. */
    @Query("SELECT * FROM characters ORDER BY position")
    fun pagingSource(): PagingSource<Int, CharacterEntity>

    /** The cached characters in the server's order. Empty when nothing has been cached yet. */
    @Query("SELECT * FROM characters ORDER BY position")
    suspend fun characters(): List<CharacterEntity>

    /** The position after the last cached character: where the next page starts. */
    @Query("SELECT COALESCE(MAX(position) + 1, 0) FROM characters")
    suspend fun nextPosition(): Int

    /**
     * Adds [characters], or updates the ones already cached. A character that moved to a later page between two loads
     * is then cached once, at its new position.
     */
    @Upsert
    suspend fun upsertAll(characters: List<CharacterEntity>)

    @Query("DELETE FROM characters")
    suspend fun deleteAll()
}
