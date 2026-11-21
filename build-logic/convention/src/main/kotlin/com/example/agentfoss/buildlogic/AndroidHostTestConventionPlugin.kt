package com.example.agentfoss.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Turns on tests that run on the Android host (`src/androidHostTest`). Only for a module with Android-specific code
 * or screenshots. The module's common tests still run on the JVM only (ADR-0044).
 */
class AndroidHostTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(KmpLibraryConventionPlugin::class.java)

        extensions.configure<KotlinMultiplatformExtension> {
            androidLibrary {
                withHostTestBuilder {
                    // By default the host tests would also run everything in `commonTest`, a second time.
                    sourceSetTreeName = ANDROID_HOST_TEST
                }.configure {
                    // Robolectric, which draws the screenshots, needs the module's resources and theme.
                    isIncludeAndroidResources = true
                }
            }
            sourceSets.matching { it.name == ANDROID_HOST_TEST }.configureEach {
                dependencies {
                    implementation(kotlin("test"))
                }
            }
        }

        ciCheck("testAndroidHostTest")
    }
}

private const val ANDROID_HOST_TEST = "androidHostTest"
