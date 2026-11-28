// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope

/** The release app's id. The profiles are generated against the release build, without the debug suffix. */
internal const val APP_PACKAGE = "com.example.agentfoss"

/** Starts the app from the home screen and waits until its first frame is drawn. */
internal fun MacrobenchmarkScope.startApp() {
    pressHome()
    startActivityAndWait()
}
