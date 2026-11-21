package com.example.agentfoss.buildlogic

import com.autonomousapps.DependencyAnalysisExtension
import com.jraska.module.graph.assertion.GraphRulesExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * The Dependency Analysis Gradle Plugin. Every module applies it through its convention plugin, and the root's
 * `buildHealth` gathers their advice: dependencies that are declared but unused, used but undeclared, or on the
 * wrong configuration.
 */
internal const val DEPENDENCY_ANALYSIS = "com.autonomousapps.dependency-analysis"

/**
 * The rules over which module may depend on which (BLUEPRINT §3), checked by module-graph-assert in `ciCheck`. It
 * reads the KMP source sets' own configurations, so a dependency added in any of them counts.
 *
 * These are the first rules, which prove the check works on the Android-KMP plugin (spike S9). The whole Layer table,
 * with `[AF-…]` messages, comes with ticket 15.
 */
internal fun Project.configureModuleGraphRules() {
    check(this == rootProject) { "The module graph rules are for the root project only." }
    pluginManager.apply("com.jraska.module.graph.assertion")
    extensions.configure<GraphRulesExtension> {
        configurations = setOf(
            "commonMainApi",
            "commonMainImplementation",
            "androidMainImplementation",
            "jvmMainImplementation",
        )
        restricted = arrayOf(
            // A `domain` stays pure Kotlin, so it can't see its own `api`, which brings Navigation 3 (ADR-0043).
            ":features:[a-z]+:domain -X> :features:[a-z]+:api",
            // A `domain` knows no implementation and no screen.
            ":features:[a-z]+:domain -X> :features:[a-z]+:(data|presentation)",
            // The core modules serve every Feature and know none.
            ":core:[a-z]+ -X> :features:.*",
        )
    }
    ciCheck("assertModuleGraph")
}

/** `buildHealth` in `ciCheck`, report only: it prints its advice and fails on none of it (ADR-0036). */
internal fun Project.configureDependencyHealth() {
    check(this == rootProject) { "buildHealth is for the root project only." }
    pluginManager.apply(DEPENDENCY_ANALYSIS)
    extensions.configure<DependencyAnalysisExtension> {
        // Spike S9 failed: its advice for KMP modules is wrong, so none of it may fail the build.
        issues { all { onAny { severity("warn") } } }
    }
    ciCheck("buildHealth")
}
