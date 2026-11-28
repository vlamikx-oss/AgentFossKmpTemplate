// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

plugins {
    id("agentfoss.room")
    id("agentfoss.metro")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // `api`, because the bindings take `DispatcherProvider`, and on desktop `AppDirs`.
            api(project(":core:common"))
            // `api`, because a DAO gives out Paging's `PagingSource` (ADR-0054).
            api(libs.room3.paging)
        }
        commonTest.dependencies {
            implementation(project(":core:testing"))
        }
        jvmTest.dependencies {
            implementation(libs.room3.testing)
        }
    }
}
