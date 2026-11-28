// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.data

import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterDetail
import com.example.agentfoss.feature.characters.domain.Episode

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
                characters = pages.getOrElse(index) { emptyList() }.map { it.toCharacter() },
                nextPage = if (index < pages.lastIndex) page + 1 else null,
            ),
        )
    }

    override suspend fun character(id: String): Result<CharacterDetail> =
        sampleCharacters.find { it.id == id }?.let { Result.success(it) } ?: Result.failure(AppError.NotFound())
}

/** The bundled episodes of the offline sample, the counterpart of [FakeCharacterRemoteDataSource] (ADR-0009). */
internal class FakeEpisodeRemoteDataSource : EpisodeRemoteDataSource {

    override suspend fun episodes(ids: List<String>): Result<List<Episode>> =
        Result.success(ids.mapNotNull { id -> sampleEpisodes.find { it.id == id } })
}

private const val SAMPLE_PAGE_SIZE = 5

private fun CharacterDetail.toCharacter() = Character(id = id, name = name, imageUrl = imageUrl)

@Suppress("LongParameterList") // One argument per field of the record it builds.
private fun sample(
    id: Int,
    name: String,
    status: String,
    species: String,
    gender: String,
    origin: String,
    location: String,
    vararg episodeIds: Int,
) = CharacterDetail(
    id = "$id",
    name = name,
    imageUrl = null,
    status = status,
    species = species,
    gender = gender,
    origin = origin,
    location = location,
    episodeIds = episodeIds.map { "$it" },
)

// The API's own data for these characters, with their episodes cut down to the bundled ones.
private val sampleCharacters = listOf(
    sample(1, "Rick Sanchez", "Alive", "Human", "Male", "Earth (C-137)", "Citadel of Ricks", 1, 2, 3, 4, 5, 6),
    sample(2, "Morty Smith", "Alive", "Human", "Male", "unknown", "Citadel of Ricks", 1, 2, 3, 4, 5, 6),
    sample(
        3,
        "Summer Smith",
        "Alive",
        "Human",
        "Female",
        "Earth (Replacement Dimension)",
        "Earth (Replacement Dimension)",
        6,
    ),
    sample(
        4,
        "Beth Smith",
        "Alive",
        "Human",
        "Female",
        "Earth (Replacement Dimension)",
        "Earth (Replacement Dimension)",
        6,
    ),
    sample(
        5,
        "Jerry Smith",
        "Alive",
        "Human",
        "Male",
        "Earth (Replacement Dimension)",
        "Earth (Replacement Dimension)",
        6,
    ),
    sample(6, "Abadango Cluster Princess", "Alive", "Alien", "Female", "Abadango", "Abadango"),
    sample(
        7,
        "Abradolf Lincler",
        "unknown",
        "Human",
        "Male",
        "Earth (Replacement Dimension)",
        "Testicle Monster Dimension",
    ),
    sample(8, "Adjudicator Rick", "Dead", "Human", "Male", "unknown", "Citadel of Ricks"),
    sample(
        9,
        "Agency Director",
        "Dead",
        "Human",
        "Male",
        "Earth (Replacement Dimension)",
        "Earth (Replacement Dimension)",
    ),
    sample(10, "Alan Rails", "Dead", "Human", "Male", "unknown", "Worldender's lair"),
    sample(11, "Albert Einstein", "Dead", "Human", "Male", "Earth (C-137)", "Earth (Replacement Dimension)"),
    sample(12, "Alexander", "Dead", "Human", "Male", "Earth (C-137)", "Anatomy Park", 3),
)

private val sampleEpisodes = listOf(
    Episode(id = "1", name = "Pilot", code = "S01E01", airDate = "December 2, 2013"),
    Episode(id = "2", name = "Lawnmower Dog", code = "S01E02", airDate = "December 9, 2013"),
    Episode(id = "3", name = "Anatomy Park", code = "S01E03", airDate = "December 16, 2013"),
    Episode(id = "4", name = "M. Night Shaym-Aliens!", code = "S01E04", airDate = "January 13, 2014"),
    Episode(id = "5", name = "Meeseeks and Destroy", code = "S01E05", airDate = "January 20, 2014"),
    Episode(id = "6", name = "Rick Potion #9", code = "S01E06", airDate = "January 27, 2014"),
)
