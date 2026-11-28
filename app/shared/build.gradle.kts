// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

plugins {
    id("agentfoss.kmp.compose")
    id("agentfoss.metro")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:common"))
            implementation(project(":core:database"))
            implementation(project(":core:datastore"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:navigation"))
            implementation(project(":core:network"))
            // The names of the shortcuts that the screens add, such as "Back".
            implementation(project(":core:resources"))
            // The app-wide keyboard shortcuts.
            implementation(project(":core:ui"))
            // sample:begin
            implementation(project(":features:characters:api"))
            implementation(project(":features:characters:data"))
            implementation(project(":features:characters:presentation"))
            // sample:end
            implementation(project(":features:settings:api"))
            implementation(project(":features:settings:data"))
            implementation(project(":features:settings:presentation"))
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
            implementation(libs.kermit)
            implementation(libs.lifecycle.viewmodel.navigation3)
            implementation(libs.metrox.viewmodel.compose)
            implementation(libs.navigation3.ui)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        jvmMain.dependencies {
            // `api`, because the desktop entry point passes `AppDirs` and `BuildInfo` in.
            api(project(":core:common"))
            // Gives the desktop app its main dispatcher.
            implementation(libs.kotlinx.coroutines.swing)
        }
        jvmTest.dependencies {
            // `InMemorySettingsFile`, for the window placement kept across launches.
            implementation(project(":core:testing"))
        }
    }
}
