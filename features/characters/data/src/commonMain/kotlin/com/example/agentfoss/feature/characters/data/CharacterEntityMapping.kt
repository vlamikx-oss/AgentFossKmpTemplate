package com.example.agentfoss.feature.characters.data

import com.example.agentfoss.core.database.CharacterEntity
import com.example.agentfoss.feature.characters.domain.Character

/** The cached form of this character, at [position] in the whole list. */
internal fun Character.toEntity(position: Int) =
    CharacterEntity(id = id, name = name, imageUrl = imageUrl, position = position)

internal fun CharacterEntity.toCharacter() = Character(id = id, name = name, imageUrl = imageUrl)
