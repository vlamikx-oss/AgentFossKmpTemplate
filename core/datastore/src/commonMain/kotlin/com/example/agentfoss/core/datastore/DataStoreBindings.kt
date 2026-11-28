// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.datastore

import com.example.agentfoss.core.common.DispatcherProvider
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * Gives the dependency graph the one [SettingsStore]. The file comes from `PlatformDataStoreBindings`, which only
 * decides where it lives.
 */
@ContributesTo(AppScope::class)
@BindingContainer
object DataStoreBindings {

    /** Open for as long as the app runs, and read and written on the I/O dispatcher. */
    @Provides
    @SingleIn(AppScope::class)
    fun provideSettingsStore(file: SettingsFile, dispatchers: DispatcherProvider): SettingsStore =
        openSettingsStore(file, CoroutineScope(dispatchers.io + SupervisorJob()))
}
