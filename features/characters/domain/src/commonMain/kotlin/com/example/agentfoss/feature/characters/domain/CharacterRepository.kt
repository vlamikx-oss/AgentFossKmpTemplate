package com.example.agentfoss.feature.characters.domain

/** Where the Feature gets its characters from. A failure is always an `AppError`. */
interface CharacterRepository {

    /** The characters the list starts with. */
    suspend fun characters(): Result<List<Character>>
}
