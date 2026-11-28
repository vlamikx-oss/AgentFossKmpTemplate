// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.datastore

import com.example.agentfoss.core.common.AppDirs
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

/** On desktop the settings are in the per-user config folder (ADR-0008, ADR-0050). DataStore creates the folder. */
@ContributesTo(AppScope::class)
@BindingContainer
actual object PlatformDataStoreBindings {

    @Provides
    fun platformSettingsFile(appDirs: AppDirs): SettingsFile =
        SettingsFile(appDirs.config.resolve(SETTINGS_FILE_NAME).toString())
}
