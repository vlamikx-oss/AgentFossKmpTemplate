// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.testing

import com.example.agentfoss.core.common.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher

/**
 * The [DispatcherProvider] for a test. Every dispatcher is [dispatcher], so the test decides when anything runs.
 *
 * Inside `runTest` or [runViewModelTest]: `TestDispatcherProvider(StandardTestDispatcher(testScheduler))`.
 */
class TestDispatcherProvider(dispatcher: CoroutineDispatcher) : DispatcherProvider {
    override val main: CoroutineDispatcher = dispatcher
    override val default: CoroutineDispatcher = dispatcher
    override val io: CoroutineDispatcher = dispatcher
}
