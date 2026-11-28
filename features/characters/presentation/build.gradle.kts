// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

plugins {
    id("agentfoss.feature.presentation")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // `collectAsLazyPagingItems()`, which shows the paged characters in a lazy list (ADR-0054).
            implementation(libs.paging.compose)
        }
    }
}
