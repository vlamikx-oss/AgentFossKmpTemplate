plugins {
    id("agentfoss.kmp.library")
}

// The tests declare their own serializable navigation keys.
apply(plugin = "org.jetbrains.kotlin.plugin.serialization")

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.navigation3.runtime)
            api(libs.kotlinx.serialization.core)
        }
    }
}
