// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

plugins {
    id("agentfoss.feature.domain")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // `api`, because the repository gives out `PagingData`. Paging's common module is plain Kotlin (ADR-0054).
            api(libs.paging.common)
        }
    }
}
