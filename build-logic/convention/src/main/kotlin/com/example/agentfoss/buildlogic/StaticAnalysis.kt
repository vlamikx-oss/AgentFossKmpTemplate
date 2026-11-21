package com.example.agentfoss.buildlogic

import com.android.build.api.dsl.Lint
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType

/** detekt with the project's rules (ADR-0017). */
internal fun Project.configureDetekt() {
    pluginManager.apply("dev.detekt")
    extensions.configure<DetektExtension> {
        buildUponDefaultConfig.set(true)
        config.setFrom(isolated.rootProject.projectDirectory.file("config/detekt/detekt.yml"))
    }
    dependencies.add("detektPlugins", libs.library("detekt-compose-rules"))
    tasks.withType<Detekt>().configureEach {
        // Generated code (Room, Apollo, Compose resources) follows its generator's style, not ours.
        exclude { it.file.invariantSeparatorsPath.contains("/build/") }
    }
    // The tasks that analyse a compilation, with type resolution, which the coroutine rules need. The tasks per source
    // set see no types, and the plain `detekt` task sees no KMP source at all.
    ciCheck(tasks.withType<Detekt>().matching { it.name.matches(TYPE_RESOLVED_TASK) })
}

/**
 * Android Lint's settings for every Android module. An API call above minSdk fails, and so does an SDK check that a
 * minSdk raise made dead, so the code that a raise leaves behind gets deleted (ADR-0004).
 */
internal fun Lint.configureLint() {
    error += listOf("NewApi", "ObsoleteSdkInt")
    abortOnError = true
    // The report names the file and line; the console names the issue, so the failure is readable where it happens.
    textReport = true
}

/**
 * One task per compilation:
 * - a KMP library: `detektMainJvm`, `detektMainAndroid`, `detektTestJvm`, and `detektHostTestAndroid` where Android
 *   host tests are on;
 * - the desktop app: `detektMain`, `detektTest`;
 * - the Android app: `detektDebug`, `detektDebugUnitTest`. The release variant has the same sources.
 */
private val TYPE_RESOLVED_TASK = Regex("detekt((Main|Test|HostTest)(Jvm|Android)?|Debug(UnitTest)?)")
