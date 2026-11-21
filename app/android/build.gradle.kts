plugins {
    id("agentfoss.android.application")
}

// The deep links this app opens: `agentfoss://app/<path>`, where `DeepLinkCodec` maps the path to a screen (ADR-0033).
// The manifest's intent filter and `MainActivity` both read them from here.
val deepLinkScheme = "agentfoss"
val deepLinkHost = "app"

android {
    defaultConfig {
        manifestPlaceholders["deepLinkScheme"] = deepLinkScheme
        manifestPlaceholders["deepLinkHost"] = deepLinkHost
        buildConfigField("String", "DEEP_LINK_SCHEME", "\"$deepLinkScheme\"")
        buildConfigField("String", "DEEP_LINK_HOST", "\"$deepLinkHost\"")
    }
}

dependencies {
    implementation(project(":app:shared"))
    // `enableDeviceTraits()`, which the Application calls before any composition.
    implementation(project(":core:designsystem"))
    implementation(libs.androidx.activity.compose)
}
