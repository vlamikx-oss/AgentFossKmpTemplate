package com.example.agentfoss.feature.characters.data

import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
internal class CharacterRepositoryImpl(
    private val remote: CharacterRemoteDataSource,
) : CharacterRepository {

    override suspend fun characters(): Result<List<Character>> = remote.characters()
}
