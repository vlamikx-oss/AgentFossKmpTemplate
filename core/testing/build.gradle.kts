plugins {
    id("agentfoss.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // `api`, because a test that uses these helpers also uses the libraries behind them.
            api(project(":core:ui"))
            api(libs.kotlinx.coroutines.test)
            api(libs.turbine)
        }
    }
}
