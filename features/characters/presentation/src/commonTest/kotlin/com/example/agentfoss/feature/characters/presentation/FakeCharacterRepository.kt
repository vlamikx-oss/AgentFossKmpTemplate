package com.example.agentfoss.feature.characters.presentation

import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository

/** A repository that answers with [characters], whatever is asked. */
internal class FakeCharacterRepository(
    private val characters: Result<List<Character>>,
) : CharacterRepository {

    override suspend fun characters(): Result<List<Character>> = characters
}
