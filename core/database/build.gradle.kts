plugins {
    id("agentfoss.room")
    id("agentfoss.metro")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // `api`, because the bindings take `DispatcherProvider`, and on desktop `AppDirs`.
            api(project(":core:common"))
        }
        commonTest.dependencies {
            implementation(project(":core:testing"))
        }
    }
}
