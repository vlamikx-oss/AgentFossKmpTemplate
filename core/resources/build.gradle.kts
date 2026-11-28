// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

// The strings and other Compose resources that more than one module shows. A Feature's own strings stay in its
// Presentation layer (ADR-0015).
plugins {
    id("agentfoss.kmp.compose")
}

compose.resources {
    // Every other module keeps its `Res` internal. This one exists to be read by others, such as `core:ui`.
    publicResClass = true
}
