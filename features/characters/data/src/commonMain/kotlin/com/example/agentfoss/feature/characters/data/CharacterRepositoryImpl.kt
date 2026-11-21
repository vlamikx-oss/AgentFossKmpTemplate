package com.example.agentfoss.feature.characters.data

import co.touchlab.kermit.Logger
import com.example.agentfoss.core.common.runSuspendCatching
import com.example.agentfoss.core.database.CharacterDao
import com.example.agentfoss.core.database.CharacterEntity
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/**
 * Loads the characters from [remote] and keeps the latest successful load in [cache]. When a load fails, the cached
 * characters stand in for it, so the list still shows offline and after a restart (ADR-0007).
 */
@ContributesBinding(AppScope::class)
@Inject
internal class CharacterRepositoryImpl(
    private val remote: CharacterRemoteDataSource,
    private val cache: CharacterDao,
) : CharacterRepository {

    override suspend fun characters(): Result<List<Character>> {
        val loaded = remote.characters()
        loaded.onSuccess { characters ->
            // The user still gets what was just loaded. Only the next offline start misses it.
            runSuspendCatching { cache.replaceAll(characters.toEntities()) }
                .onFailure { log.w(it) { "Couldn't cache the characters." } }
        }
        return loaded.orCached()
    }

    /** This load, or when it failed, the characters of the last load that worked. Without them, the failure. */
    private suspend fun Result<List<Character>>.orCached(): Result<List<Character>> {
        if (isSuccess) return this
        val cached = runSuspendCatching { cache.characters() }
            .onFailure { log.w(it) { "Couldn't read the cached characters." } }
            .getOrNull()
            .orEmpty()
        return if (cached.isEmpty()) this else Result.success(cached.map { it.toCharacter() })
    }
}

private val log = Logger.withTag("CharacterRepository")

private fun List<Character>.toEntities(): List<CharacterEntity> = mapIndexed { position, character ->
    CharacterEntity(id = character.id, name = character.name, imageUrl = character.imageUrl, position = position)
}

private fun CharacterEntity.toCharacter() = Character(id = id, name = name, imageUrl = imageUrl)
