package com.example.agentfoss.app.shared

import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.agentfoss.core.common.BuildInfo
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraphFactory

/** The Android dependency graph. */
@DependencyGraph(AppScope::class)
interface AppGraph : AppGraphBase {

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides context: Context, @Provides buildInfo: BuildInfo): AppGraph
    }
}

/** Sets up logging and creates the graph. Call it once, from the `Application`. */
fun createAppGraph(context: Context): AppGraph {
    // The debug build type is the debuggable one, so the entry point doesn't have to pass its `BuildConfig` in.
    val buildInfo = BuildInfo(debug = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0)
    configureLogging(buildInfo)
    return createGraphFactory<AppGraph.Factory>().create(context.applicationContext, buildInfo)
}
