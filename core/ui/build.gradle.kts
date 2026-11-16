plugins {
    id("agentfoss.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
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
