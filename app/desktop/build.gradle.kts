// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

plugins {
    id("agentfoss.desktop.application")
}

dependencies {
    implementation(project(":app:shared"))
    implementation(project(":core:common"))
}
