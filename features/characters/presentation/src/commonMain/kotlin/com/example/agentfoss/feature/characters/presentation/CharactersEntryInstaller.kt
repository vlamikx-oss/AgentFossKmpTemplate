package com.example.agentfoss.feature.characters.presentation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.agentfoss.core.navigation.EntryInstaller
import com.example.agentfoss.core.navigation.Navigator
import com.example.agentfoss.feature.characters.api.CharactersKey
import com.example.agentfoss.feature.characters.domain.CharacterRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

@ContributesIntoSet(AppScope::class)
@Inject
internal class CharactersEntryInstaller(
    private val repository: CharacterRepository,
) : EntryInstaller {

    override fun EntryProviderScope<NavKey>.install(navigator: Navigator) {
        entry<CharactersKey> {
            // Walking skeleton only: the screen reads the repository directly. The entry gets its ViewModel when the
            // Contract base exists (ADR-0011).
            CharactersScreen(names = repository.characterNames())
        }
    }
}
