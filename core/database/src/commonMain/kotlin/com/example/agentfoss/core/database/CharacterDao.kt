package com.example.agentfoss.core.database

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Transaction

/** A character as the characters Feature last loaded it. */
@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageUrl: String?,
    /** Where the character was in the list the server sent, so the cached list keeps the server's order. */
    val position: Int,
)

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
