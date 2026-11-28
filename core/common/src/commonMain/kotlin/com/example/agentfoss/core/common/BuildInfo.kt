// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.common

/**
 * Facts about this build of the app that common code can't find out by itself. The Composition root gives them to
 * the dependency graph on each platform.
 */
data class BuildInfo(
    /**
     * Whether this is a debug build. A debug build logs what it does. Any other build logs warnings and errors only
     * (ADR-0018).
     */
    val debug: Boolean,
    /**
     * Whether the app runs on the bundled sample data instead of the live API. The Gradle property
     * `agentfoss.sample.offline=true` turns it on, on both platforms (ADR-0009).
     */
    val offlineSample: Boolean,
)
