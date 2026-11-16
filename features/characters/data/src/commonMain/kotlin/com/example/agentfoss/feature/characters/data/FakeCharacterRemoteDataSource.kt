package com.example.agentfoss.feature.characters.data

import com.example.agentfoss.feature.characters.domain.Character

/**
 * The bundled fake data source. It backs tests and the offline sample, which `-Pagentfoss.sample.offline=true`
 * turns on (ADR-0009). It never touches the network, so its characters have no pictures.
 */
internal class FakeCharacterRemoteDataSource : CharacterRemoteDataSource {

    override suspend fun characters(): Result<List<Character>> = Result.success(sampleCharacters)
}

private val sampleCharacters = listOf(
    "Rick Sanchez",
    "Morty Smith",
    "Summer Smith",
    "Beth Smith",
    "Jerry Smith",
    "Abadango Cluster Princess",
    "Abradolf Lincler",
    "Adjudicator Rick",
    "Agency Director",
    "Alan Rails",
    "Albert Einstein",
    "Alexander",
).mapIndexed { index, name -> Character(id = "${index + 1}", name = name, imageUrl = null) }
