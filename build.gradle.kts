// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

// The checks that look across modules, such as `checkLocales`. Each module's own checks come from its convention
// plugin, and `./gradlew ciCheck` runs them all.
plugins {
    id("agentfoss.quality")
}
