// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.domain

/**
 * Everything the detail screen shows about a character. The texts are the API's own words, such as "Alive" or
 * "Human", and an empty one means the API doesn't know.
 */
data class CharacterDetail(
    val id: String,
    val name: String,
    /** Where the character's picture is, or `null` when there is none. */
    val imageUrl: String?,
    /** Whether the character is alive: "Alive", "Dead" or "unknown". */
    val status: String,
    val species: String,
    val gender: String,
    /** Where the character comes from. */
    val origin: String,
    /** Where the character was last seen. */
    val location: String,
    /** The episodes the character is in, in the order they aired. [CharacterRepository.episodes] loads them. */
    val episodeIds: List<String>,
)

/** An episode of the show. */
data class Episode(
    val id: String,
    val name: String,
    /** Its season and number, such as "S01E01". */
    val code: String,
    /** When it first aired, in the API's words, such as "December 2, 2013". */
    val airDate: String,
)
