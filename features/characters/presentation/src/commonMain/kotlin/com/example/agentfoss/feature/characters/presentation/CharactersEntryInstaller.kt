// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.agentfoss.core.navigation.EntryInstaller
import com.example.agentfoss.core.navigation.ListDetailPanes
import com.example.agentfoss.core.navigation.Navigator
import com.example.agentfoss.feature.characters.api.CharacterDetailKey
import com.example.agentfoss.feature.characters.api.CharactersKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

/**
 * Adds the characters list and a character's detail. Their metadata makes them the list and the detail of the app's
 * list-detail scene: side by side on a wide window, one at a time on a narrow one.
 */
@ContributesIntoSet(AppScope::class)
@Inject
internal class CharactersEntryInstaller : EntryInstaller {

    override fun EntryProviderScope<NavKey>.install(navigator: Navigator) {
        entry<CharactersKey>(metadata = ListDetailPanes.list(detailPlaceholder = { CharacterDetailPlaceholder() })) {
            CharactersRoute(
                onOpenCharacter = { id ->
                    // In two panes the detail on top is the one beside the list, so the new one takes its place.
                    navigator.navigate(CharacterDetailKey(id), replaces = { it is CharacterDetailKey })
                },
            )
        }
        entry<CharacterDetailKey>(metadata = ListDetailPanes.detail()) { key ->
            CharacterDetailRoute(characterId = key.id, onClose = navigator::back)
        }
    }
}
