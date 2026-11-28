// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

plugins {
    // Compose, for the list-detail scene.
    id("agentfoss.kmp.compose")
}

// The tests declare their own serializable navigation keys.
apply(plugin = "org.jetbrains.kotlin.plugin.serialization")

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.navigation3.runtime)
            // `Scene` and `SceneStrategy`, which the list-detail scene implements.
            api(libs.navigation3.ui)
            api(libs.kotlinx.serialization.core)
        }
    }
}
