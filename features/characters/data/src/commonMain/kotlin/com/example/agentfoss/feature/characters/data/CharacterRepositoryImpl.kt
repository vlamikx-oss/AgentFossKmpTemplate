package com.example.agentfoss.feature.characters.data

import com.example.agentfoss.feature.characters.domain.CharacterRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@ContributesBinding(AppScope::class)
@Inject
internal class CharacterRepositoryImpl : CharacterRepository {

    override fun characterNames(): List<String> =
        listOf("Rick Sanchez", "Morty Smith", "Summer Smith", "Beth Smith", "Jerry Smith")
}
