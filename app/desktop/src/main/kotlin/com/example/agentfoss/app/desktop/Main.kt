package com.example.agentfoss.app.desktop

import com.example.agentfoss.app.shared.runDesktopApp
import com.example.agentfoss.core.common.AppDirs

/** The app's folder name inside the per-user data, config and cache folders. */
private const val APP_FOLDER = "agentfoss"

fun main() = runDesktopApp(AppDirs.resolve(folderName = APP_FOLDER))
