// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

plugins {
    id("agentfoss.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // `api`, because `DispatcherProvider` gives out coroutine dispatchers.
            api(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
