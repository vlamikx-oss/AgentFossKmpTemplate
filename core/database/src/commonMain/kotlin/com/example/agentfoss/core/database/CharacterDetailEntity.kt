// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.database

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Upsert

/** A character's detail as the characters Feature last loaded it, so the detail still shows offline. */
@Entity(tableName = "character_details")
data class CharacterDetailEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageUrl: String?,
    val status: String,
    val species: String,
    val gender: String,
    val origin: String,
    val location: String,
    /** The ids of the character's episodes, in the order they aired, joined by commas. Empty when it's in none. */
    val episodeIds: String,
)

/** An episode as the characters Feature last loaded it. */
@Entity(tableName = "episodes")
data class EpisodeEntity(@PrimaryKey val id: String, val name: String, val code: String, val airDate: String)

/** The cached character details. */
@Dao
interface CharacterDetailDao {

    /** The cached detail of the character with [id], or `null` when it was never loaded. */
    @Query("SELECT * FROM character_details WHERE id = :id")
    suspend fun detail(id: String): CharacterDetailEntity?

    /** Adds [detail], or replaces the one cached for the same character. */
    @Upsert
    suspend fun upsert(detail: CharacterDetailEntity)
}

/** The cached episodes. */
@Dao
interface EpisodeDao {

    /** The cached episodes among [ids], in no particular order. One that was never loaded is missing. */
    @Query("SELECT * FROM episodes WHERE id IN (:ids)")
    suspend fun episodes(ids: List<String>): List<EpisodeEntity>

    /** Adds [episodes], or replaces the ones cached with the same ids. */
    @Upsert
    suspend fun upsertAll(episodes: List<EpisodeEntity>)
}
