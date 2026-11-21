plugins {
    id("agentfoss.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // `api`, because a test that uses these helpers also uses the types and libraries behind them.
            api(project(":core:common"))
            api(project(":core:datastore"))
            api(project(":core:ui"))
            api(libs.kotlinx.coroutines.test)
            // The settings file of `InMemorySettingsFile`.
            implementation(libs.okio.fakefilesystem)
            api(libs.paging.common)
            api(libs.paging.testing)
            api(libs.turbine)
        }
    }
}
