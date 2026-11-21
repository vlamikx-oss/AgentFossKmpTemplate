package com.example.agentfoss.core.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction

/** The cached characters. */
@Dao
interface CharacterDao {

    /** The cached characters in the server's order. Empty when nothing has been cached yet. */
    @Query("SELECT * FROM characters ORDER BY position")
    suspend fun characters(): List<CharacterEntity>

    /** Replaces the whole cache with [characters], in one transaction. */
    @Transaction
    suspend fun replaceAll(characters: List<CharacterEntity>) {
        deleteAll()
        insertAll(characters)
    }

    @Query("DELETE FROM characters")
    suspend fun deleteAll()

    @Insert
    suspend fun insertAll(characters: List<CharacterEntity>)
}
