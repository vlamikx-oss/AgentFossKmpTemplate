// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

plugins {
    id("agentfoss.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // `LoadFailure` turns a repository's `AppError` into what the user is told.
            implementation(project(":core:common"))
            // The tooltip of `BackButton`.
            implementation(project(":core:designsystem"))
            // The strings of the shared components, such as `LoadFailureMessage`.
            implementation(project(":core:resources"))
            // `api`, because every ViewModel in a Presentation layer extends `ContractViewModel` and uses its flows
            // and its logger.
            api(libs.lifecycle.viewmodel)
            api(libs.kotlinx.coroutines.core)
            api(libs.kermit)
            implementation(libs.lifecycle.runtime.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}
