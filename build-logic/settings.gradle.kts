// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        // module-graph-assert and the CycloneDX plugin are published only there.
        gradlePluginPortal {
            content {
                includeGroup("com.jraska.module.graph.assertion")
                includeGroup("org.cyclonedx")
            }
        }
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"

include(":convention")
