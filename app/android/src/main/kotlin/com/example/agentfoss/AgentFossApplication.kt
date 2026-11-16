package com.example.agentfoss

import android.app.Application
import com.example.agentfoss.app.shared.AppGraph
import com.example.agentfoss.app.shared.createAppGraph

class AgentFossApplication : Application() {

    /** The dependency graph, created once for the whole process. */
    val graph: AppGraph by lazy { createAppGraph(this, offlineSample = BuildConfig.OFFLINE_SAMPLE) }
}
