package com.example.agentfoss.buildlogic

import com.diffplug.gradle.spotless.SpotlessExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Formats every Kotlin file and Gradle script in the repository with ktlint, in the style `.editorconfig` sets
 * (ADR-0017). `./gradlew spotlessApply` fixes what it can; `spotlessCheck`, in `ciCheck`, fails on what is left.
 */
internal fun Project.configureFormatting() {
    pluginManager.apply("com.diffplug.spotless")
    val ktlint = libs.version("ktlint")
    // Spotless reads the rest of `.editorconfig` but not the code style, which it has to be given.
    val codeStyle = mapOf("ktlint_code_style" to "intellij_idea")
    extensions.configure<SpotlessExtension> {
        kotlin {
            target("**/*.kt")
            targetExclude(OUTSIDE_THE_SOURCES)
            ktlint(ktlint).editorConfigOverride(codeStyle)
        }
        kotlinGradle {
            target("**/*.gradle.kts")
            targetExclude(OUTSIDE_THE_SOURCES)
            ktlint(ktlint).editorConfigOverride(codeStyle)
        }
    }
    ciCheck("spotlessCheck")
}

/** Build output and hidden folders, such as `.gradle` and `.git`, hold no file of ours. */
private val OUTSIDE_THE_SOURCES = listOf("**/build/**", ".*/**", "**/.*/**")
