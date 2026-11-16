package com.example.agentfoss.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import java.util.Properties

/** The Android entry point, `:app:android`. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        val version = versionProperties()
        extensions.configure<ApplicationExtension> {
            namespace = BASE_PACKAGE
            compileSdk = libs.version("android-compileSdk").toInt()

            defaultConfig {
                applicationId = BASE_PACKAGE
                minSdk = libs.version("android-minSdk").toInt()
                targetSdk = libs.version("android-targetSdk").toInt()
                versionCode = version.getProperty("versionCode").toInt()
                versionName = version.getProperty("versionName")
                // Read by the `Application`, which hands it to the graph's `BuildInfo`.
                buildConfigField("boolean", "OFFLINE_SAMPLE", offlineSample.toString())
            }
            buildFeatures {
                buildConfig = true
            }
            buildTypes {
                getByName("debug") {
                    // Lets a debug build sit next to the release build on one device.
                    applicationIdSuffix = ".debug"
                }
            }
            compileOptions {
                sourceCompatibility = JavaVersion.toVersion(jvmTargetVersion)
                targetCompatibility = JavaVersion.toVersion(jvmTargetVersion)
            }
        }
        configureJvmToolchain()

        ciCheck("compileDebugKotlin")
    }
}

/** The version literals in the root `version.properties` (ADR-0022). */
private fun Project.versionProperties(): Properties {
    val file = isolated.rootProject.projectDirectory.file("version.properties")
    val text = providers.fileContents(file).asText.get()
    return Properties().apply { load(text.reader()) }
}
