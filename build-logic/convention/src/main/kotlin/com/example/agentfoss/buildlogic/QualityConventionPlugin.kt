package com.example.agentfoss.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.register

/**
 * The root project's checks, which look across modules. `./gradlew ciCheck` runs them with every module's own.
 *
 * - `checkLocales` (`[AF-L10N-01]`): the locales Android advertises are the locales the app is translated into.
 * - `checkHardcodedStrings` (`[AF-L10N-02]`): no user-facing string is typed into a module's main code.
 * - The tests of these checks, in `build-logic`.
 */
class QualityConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        check(this == rootProject) { "agentfoss.quality is for the root project only." }

        val checkLocales = tasks.register<CheckLocalesTask>("checkLocales") {
            group = "verification"
            description = "Checks that the locales Android advertises are the locales the app is translated into."
            rootDirectory.set(layout.projectDirectory)
            androidValues.from(
                layout.projectDirectory.dir(ANDROID_APP_RES).asFileTree.matching { include("values-*/**") },
            )
            composeValues.from(
                layout.projectDirectory.asFileTree.matching {
                    include("**/src/main/composeResources/values-*/**", "**/src/*Main/composeResources/values-*/**")
                    exclude("**/build/**", ".*/**", "build-logic/**")
                },
            )
            report.set(layout.buildDirectory.file("reports/checkLocales.txt"))
        }
        ciCheck(checkLocales)

        val checkHardcodedStrings = tasks.register<CheckHardcodedStringsTask>("checkHardcodedStrings") {
            group = "verification"
            description = "Checks that no user-facing string is typed into the code instead of the resources."
            rootDirectory.set(layout.projectDirectory)
            sources.from(
                layout.projectDirectory.asFileTree.matching {
                    include("**/src/main/kotlin/**/*.kt", "**/src/*Main/kotlin/**/*.kt")
                    exclude("**/build/**", ".*/**", "build-logic/**")
                },
            )
            report.set(layout.buildDirectory.file("reports/checkHardcodedStrings.txt"))
        }
        ciCheck(checkHardcodedStrings)

        // The checks' own tests live in the included build that holds the checks.
        val buildLogic = gradle.includedBuilds.find { it.name == "build-logic" }
        if (buildLogic != null) ciCheck(buildLogic.task(":convention:test"))
    }
}
