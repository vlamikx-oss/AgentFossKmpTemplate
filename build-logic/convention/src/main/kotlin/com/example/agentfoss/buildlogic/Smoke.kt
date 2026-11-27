package com.example.agentfoss.buildlogic

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.Project
import org.gradle.api.tasks.Exec
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.gradle.process.CommandLineArgumentProvider

private const val CI_SMOKE = "ciSmoke"

/**
 * Registers `ciSmoke`, which runs `.maestro/smoke.yaml` on the release APK, on the one connected device or emulator,
 * through `scripts/ci/android-smoke.sh` (ADR-0060). It is the APK `assembleRelease` builds, so R8 shrank it exactly as
 * it shrinks a release. Without the `SIGNING_*` variables that APK is unsigned, and the script signs a copy of it with a
 * throwaway key, so the smoke test needs no secrets. It needs a device and Maestro, so `ciCheck` doesn't run it.
 * `-Pagentfoss.sample.offline=true` runs it on the bundled sample instead of the live API.
 */
internal fun Project.registerCiSmoke() {
    val workDir = layout.buildDirectory.dir("smoke")
    tasks.register<Exec>(CI_SMOKE) {
        group = "verification"
        description = "Runs the Maestro smoke flow on the minified release APK, on the connected device or emulator."
        executable = isolated.rootProject.projectDirectory.file("scripts/ci/android-smoke.sh").asFile.absolutePath
        // A test on a device: its result depends on the device and the API, which Gradle can't compare.
        outputs.upToDateWhen { false }
    }
    val components = extensions.getByType<ApplicationAndroidComponentsExtension>()
    components.onVariants(components.selector().withBuildType("release")) { variant ->
        val apks = variant.artifacts.get(SingleArtifact.APK)
        tasks.named<Exec>(CI_SMOKE) {
            // The folder is the packaging task's output, so the release APK is built first.
            inputs.dir(apks).withPropertyName("apks")
            argumentProviders += CommandLineArgumentProvider {
                listOf(apks.get().asFile.absolutePath, workDir.get().asFile.absolutePath)
            }
        }
    }
}
