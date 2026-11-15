package com.example.agentfoss.feature.characters.domain

/** Where the Feature gets its characters from. */
interface CharacterRepository {

    /**
     * The names of some characters.
     *
     * Walking skeleton only: it gives the start screen something to show through all four Layers. The live, paged
     * list replaces it.
     */
    fun characterNames(): List<String>
}
