import dev.zacsweers.metro.gradle.DiagnosticSeverity

plugins {
    id("agentfoss.kmp.compose")
    id("agentfoss.metro")
}

metro {
    // Temporary. The graph already takes its platform inputs (the Android Context, the desktop AppDirs), but nothing
    // reads them until the database does, and Metro warns about an unused input. Delete this once they are read.
    unusedGraphInputsSeverity = DiagnosticSeverity.NONE
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:navigation"))
            implementation(project(":features:characters:api"))
            implementation(project(":features:characters:data"))
            implementation(project(":features:characters:presentation"))
            implementation(libs.navigation3.ui)
        }
        jvmMain.dependencies {
            // `api`, because the desktop entry point passes `AppDirs` in.
            api(project(":core:common"))
            // Gives the desktop app its main dispatcher.
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}
