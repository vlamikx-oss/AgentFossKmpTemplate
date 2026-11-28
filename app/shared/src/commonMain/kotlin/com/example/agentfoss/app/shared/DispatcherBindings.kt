// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.app.shared

import com.example.agentfoss.core.common.DefaultDispatcherProvider
import com.example.agentfoss.core.common.DispatcherProvider
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

/**
 * Gives the dependency graph the real coroutine dispatchers. The binding is here because `core:common` is plain
 * Kotlin and knows nothing about the graph.
 */
@ContributesTo(AppScope::class)
@BindingContainer
object DispatcherBindings {

    @Provides
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider
}
