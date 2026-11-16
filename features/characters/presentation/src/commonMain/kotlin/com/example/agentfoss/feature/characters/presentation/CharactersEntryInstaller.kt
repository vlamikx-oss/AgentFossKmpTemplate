package com.example.agentfoss.feature.characters.presentation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.agentfoss.core.navigation.EntryInstaller
import com.example.agentfoss.core.navigation.Navigator
import com.example.agentfoss.feature.characters.api.CharactersKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

@ContributesIntoSet(AppScope::class)
@Inject
internal class CharactersEntryInstaller : EntryInstaller {

    override fun EntryProviderScope<NavKey>.install(navigator: Navigator) {
        entry<CharactersKey> { CharactersRoute() }
    }
}
