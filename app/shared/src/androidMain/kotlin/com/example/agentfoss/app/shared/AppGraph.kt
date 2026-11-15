package com.example.agentfoss.app.shared

import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraphFactory

/** The Android dependency graph. */
@DependencyGraph(AppScope::class)
interface AppGraph : AppGraphBase {

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides context: Context): AppGraph
    }
}

/** Creates the graph. Call it once, from the `Application`. */
fun createAppGraph(context: Context): AppGraph =
    createGraphFactory<AppGraph.Factory>().create(context.applicationContext)
