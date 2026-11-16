package com.example.agentfoss.app.desktop

import com.example.agentfoss.app.shared.runDesktopApp
import com.example.agentfoss.core.common.AppDirs
import com.example.agentfoss.core.common.BuildInfo

/** The app's folder name inside the per-user data, config and cache folders. */
private const val APP_FOLDER = "agentfoss"

/** `./gradlew :app:desktop:run` sets this system property to `true`. A packaged app doesn't have it. */
private const val DEBUG_PROPERTY = "agentfoss.debug"

fun main() = runDesktopApp(
    appDirs = AppDirs.resolve(folderName = APP_FOLDER),
    buildInfo = BuildInfo(debug = System.getProperty(DEBUG_PROPERTY).toBoolean()),
)
