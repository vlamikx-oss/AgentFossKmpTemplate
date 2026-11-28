// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.settings.presentation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.agentfoss.core.navigation.EntryInstaller
import com.example.agentfoss.core.navigation.Navigator
import com.example.agentfoss.feature.settings.api.SettingsKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject

/** Adds the settings screen. It takes the whole window, however wide. */
@ContributesIntoSet(AppScope::class)
@Inject
internal class SettingsEntryInstaller : EntryInstaller {

    override fun EntryProviderScope<NavKey>.install(navigator: Navigator) {
        entry<SettingsKey> {
            SettingsRoute()
        }
    }
}
