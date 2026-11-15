package com.example.agentfoss.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

/** The package every module's own package starts with. */
internal const val BASE_PACKAGE = "com.example.agentfoss"

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.version(alias: String): String = findVersion(alias).get().requiredVersion

internal fun VersionCatalog.library(alias: String): Provider<MinimalExternalModuleDependency> = findLibrary(alias).get()

/** `:features:characters:data` becomes `com.example.agentfoss.feature.characters.data` (ADR-0027). */
internal val Project.modulePackage: String
    get() = path.split(':')
        .filter { it.isNotEmpty() }
        .joinToString(separator = ".", prefix = "$BASE_PACKAGE.") { if (it == "features") "feature" else it }

/** The path of another Layer of the same Feature: `:features:characters:data` and `domain` give `:features:characters:domain`. */
internal fun Project.layerPath(layer: String): String = "${path.substringBeforeLast(':')}:$layer"
