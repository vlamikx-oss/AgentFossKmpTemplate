package com.example.agentfoss.buildlogic

import androidx.baselineprofile.gradle.consumer.BaselineProfileConsumerExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** The Gradle property that makes the APK reproducible: `-Pagentfoss.reproducible=true` (ADR-0034). */
internal const val REPRODUCIBLE_PROPERTY = "agentfoss.reproducible"

/** Whether this build was asked for a reproducible APK, as the F-Droid recipe does. */
internal val Project.reproducibleBuild: Boolean
    get() = providers.gradleProperty(REPRODUCIBLE_PROPERTY).map { it.toBoolean() }.getOrElse(false)

/**
 * Whether a reproducible build skips the task [name]: every task that compiles, merges or expands the ART profile.
 * Its output, `baseline.prof` in the APK, isn't byte-identical from one build to the next, so a reproducible APK goes
 * without it (ADR-0034). The `clean…` tasks that delete such a task's old output aren't among them.
 */
internal fun disabledByReproducibleBuild(name: String): Boolean = "ArtProfile" in name && !name.startsWith("clean")

/**
 * Packs the baseline profile that `:baselineprofile` generates into the app (ADR-0034). The profile is committed under
 * `src/release/generated/baselineProfiles/`, so a release build reads it and never needs a device. Dex layout
 * optimization stays off: it rewrites the dex order from the startup profile, which F-Droid can't reproduce.
 */
internal fun Project.configureBaselineProfileConsumer() {
    pluginManager.apply("androidx.baselineprofile")
    extensions.configure<BaselineProfileConsumerExtension> {
        dexLayoutOptimization = false
        // `generateBaselineProfile` writes into the source folder, where it is reviewed and committed.
        saveInSrc = true
        automaticGenerationDuringBuild = false
    }
    if (reproducibleBuild) {
        tasks.named { disabledByReproducibleBuild(it) }.configureEach {
            enabled = false
            // A skipped task leaves the profile of an earlier build in place, and packaging would pack it. Gradle's
            // `clean<Task>` rule deletes it first; a skipped task's dependencies still run.
            dependsOn("clean" + name.replaceFirstChar(Char::uppercase))
        }
    }
}
