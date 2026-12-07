// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

plugins {
    `kotlin-dsl`
}

group = "com.example.agentfoss.buildlogic"

dependencies {
    implementation(libs.gradlePlugin.android)
    implementation(libs.gradlePlugin.apollo)
    implementation(libs.gradlePlugin.baselineProfile)
    implementation(libs.gradlePlugin.compose)
    implementation(libs.gradlePlugin.composeCompiler)
    implementation(libs.gradlePlugin.cyclonedx)
    implementation(libs.gradlePlugin.kotlin)
    implementation(libs.gradlePlugin.kotlinSerialization)
    implementation(libs.gradlePlugin.ksp)
    implementation(libs.gradlePlugin.metro)
    implementation(libs.gradlePlugin.roborazzi)
    implementation(libs.gradlePlugin.room3)
    implementation(libs.gradlePlugin.dependencyAnalysis)
    implementation(libs.gradlePlugin.detekt)
    implementation(libs.gradlePlugin.kover)
    implementation(libs.gradlePlugin.moduleGraphAssert)
    implementation(libs.gradlePlugin.spotless)

    // The custom checks' tests: plain unit tests, and TestKit builds of a throwaway project for the tasks.
    testImplementation(kotlin("test-junit"))
    testImplementation(gradleTestKit())
}

tasks.test {
    useJUnit()
    // The throwaway projects of the TestKit builds read the real catalog, as the root project does.
    val catalog = layout.settingsDirectory.file("../gradle/libs.versions.toml").asFile
    inputs.file(catalog).withPropertyName("versionCatalog").withPathSensitivity(PathSensitivity.NONE)
    systemProperty("agentfoss.versionCatalog", catalog.absolutePath)
}

gradlePlugin {
    plugins {
        fun convention(id: String, implementation: String) = register(id) {
            this.id = id
            implementationClass = "com.example.agentfoss.buildlogic.$implementation"
        }

        convention("agentfoss.kmp.library", "KmpLibraryConventionPlugin")
        convention("agentfoss.kmp.compose", "KmpComposeConventionPlugin")
        convention("agentfoss.android.hosttest", "AndroidHostTestConventionPlugin")
        convention("agentfoss.screenshots", "ScreenshotTestConventionPlugin")
        convention("agentfoss.metro", "MetroConventionPlugin")
        convention("agentfoss.apollo", "ApolloConventionPlugin")
        convention("agentfoss.apollo.schema", "ApolloSchemaConventionPlugin")
        convention("agentfoss.serialization", "SerializationConventionPlugin")
        convention("agentfoss.room", "RoomConventionPlugin")
        convention("agentfoss.feature.api", "FeatureApiConventionPlugin")
        convention("agentfoss.feature.domain", "FeatureDomainConventionPlugin")
        convention("agentfoss.feature.data", "FeatureDataConventionPlugin")
        convention("agentfoss.feature.presentation", "FeaturePresentationConventionPlugin")
        convention("agentfoss.android.application", "AndroidApplicationConventionPlugin")
        convention("agentfoss.baselineprofile", "BaselineProfileConventionPlugin")
        convention("agentfoss.desktop.application", "DesktopApplicationConventionPlugin")
        convention("agentfoss.quality", "QualityConventionPlugin")
        convention("agentfoss.architecture.tests", "ArchitectureTestsConventionPlugin")
    }
}
