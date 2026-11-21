package com.example.agentfoss.feature.characters.data

import com.example.agentfoss.feature.characters.domain.Character

/**
 * The bundled fake data source. It backs tests and the offline sample, which `-Pagentfoss.sample.offline=true`
 * turns on (ADR-0009). It never touches the network, so its characters have no pictures. It pages like the API, in
 * smaller pages, so the offline sample shows paging too.
 */
internal class FakeCharacterRemoteDataSource : CharacterRemoteDataSource {

    override suspend fun characters(page: Int): Result<CharacterPage> {
        val pages = sampleCharacters.chunked(SAMPLE_PAGE_SIZE)
        val index = page - FIRST_PAGE
        return Result.success(
            CharacterPage(
                characters = pages.getOrElse(index) { emptyList() },
                nextPage = if (index < pages.lastIndex) page + 1 else null,
            ),
        )
    }
}

private const val SAMPLE_PAGE_SIZE = 5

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
