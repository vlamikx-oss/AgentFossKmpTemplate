// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.data

import com.example.agentfoss.core.database.CharacterDetailEntity
import com.example.agentfoss.core.database.CharacterEntity
import com.example.agentfoss.core.database.EpisodeEntity
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterDetail
import com.example.agentfoss.feature.characters.domain.Episode

/** The cached form of this character, at [position] in the whole list. */
internal fun Character.toEntity(position: Int) =
    CharacterEntity(id = id, name = name, imageUrl = imageUrl, position = position)

internal fun CharacterEntity.toCharacter() = Character(id = id, name = name, imageUrl = imageUrl)

internal fun CharacterDetail.toEntity() = CharacterDetailEntity(
    id = id,
    name = name,
    imageUrl = imageUrl,
    status = status,
    species = species,
    gender = gender,
    origin = origin,
    location = location,
    episodeIds = episodeIds.joinToString(EPISODE_ID_SEPARATOR),
)

internal fun CharacterDetailEntity.toCharacterDetail() = CharacterDetail(
    id = id,
    name = name,
    imageUrl = imageUrl,
    status = status,
    species = species,
    gender = gender,
    origin = origin,
    location = location,
    // `split` would give one empty id for a character in no episode.
    episodeIds = if (episodeIds.isEmpty()) emptyList() else episodeIds.split(EPISODE_ID_SEPARATOR),
)

internal fun Episode.toEntity() = EpisodeEntity(id = id, name = name, code = code, airDate = airDate)

internal fun EpisodeEntity.toEpisode() = Episode(id = id, name = name, code = code, airDate = airDate)

/** An id is a number, so it never holds the separator. */
private const val EPISODE_ID_SEPARATOR = ","
