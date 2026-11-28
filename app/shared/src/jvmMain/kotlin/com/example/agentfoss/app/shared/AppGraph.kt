// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.app.shared

import com.example.agentfoss.core.common.AppDirs
import com.example.agentfoss.core.common.BuildInfo
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides

/** The desktop dependency graph. */
@DependencyGraph(AppScope::class)
interface AppGraph : AppGraphBase {

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides appDirs: AppDirs, @Provides buildInfo: BuildInfo): AppGraph
    }
}
