# 0056. The design system's libraries: MaterialKolor core, Material 3 Adaptive, navigation suite

Status: accepted (2026-11-21), by ticket 08. It names the libraries behind the blueprint's theme and adaptive chrome (§8) and adds them to `core:designsystem`'s dependencies (§3). The owner accepted it on 2026-11-21.

## Context
Ticket 08 builds `core:designsystem`. The blueprint asks for a MaterialKolor seed scheme where dynamic colour isn't available, `currentWindowAdaptiveInfo()` for size breakpoints and `NavigationSuiteScaffold` for the navigation bar or rail. None of these libraries was in the catalog.

MaterialKolor publishes three artifacts. `material-kolor` 5.0.1 and `material-kolor-material3` 6.0.0 both require `org.jetbrains.compose.material3:material3` 1.12.0-alpha03, which would pull the whole app onto an alpha Material 3 (ADR-0004 takes the newest stable). `material-kolor-core` 6.0.0 needs only Compose Multiplatform 1.12.2, which the app already uses, and no Material 3 at all.

## Decision
- **`com.materialkolor:material-kolor-core` 6.0.0** builds the seed scheme: `seedColorScheme()` turns its `DynamicScheme` into a Material 3 `ColorScheme` field by field. Not `material-kolor` or `material-kolor-material3`, while they need an alpha Material 3.
- **`org.jetbrains.compose.material3.adaptive:adaptive` 1.3.0** gives `currentWindowAdaptiveInfo()`, whose window size class picks the bar or the rail on both targets.
- **`org.jetbrains.compose.material3:material3-adaptive-navigation-suite`**, on the Material 3 version (1.9.0), gives `NavigationSuiteScaffold`. It is `api` in `core:designsystem`, because the Composition root adds the navigation items through its `NavigationSuiteScope`.
- All three stay inside `core:designsystem`. Features use its components and never these libraries directly.

## Consequences
- When `material-kolor-material3` works with a stable Material 3, it can replace the hand-written mapping in `seedColorScheme()`.
- A new colour role in Material 3 needs a line in `seedColorScheme()`. Until then the role keeps Material's baseline value.
- The list-detail scene in `core:navigation` still reads the window width itself (ADR-0055), because it can't depend on the design system. Both use Material's 600 dp medium width.
