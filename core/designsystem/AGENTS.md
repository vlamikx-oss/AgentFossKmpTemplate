# core/designsystem/

The app's look and its adaptive building blocks. Every Feature's `presentation` uses it; it knows no Feature.

## Tokens first

- Colors, type and shapes come from `MaterialTheme` inside `AgentFossTheme`, spacing from `AgentFossTheme.spacing`.
  A Feature uses no literal color or `dp` where a token exists: add the token here instead.
- The theme follows the user's setting (`ThemeMode`); on Linux "system" falls back to light (ADR-0048).

## Experimental APIs stay here

Styles, `mediaQuery`, Grid and FlexBox are experimental, and only this module opts in to them (`[AF-UI-01]`,
ADR-0014). Wrap what a Feature needs in a stable composable here. Any other `@OptIn` is fine where an API needs it.

## Reuse before you build

- `adaptive/`: `DeviceTraits` (form factor, posture, pointer precision, keyboard) and `NavigationLayout`.
- `component/`: `AdaptiveNavigationScaffold` (bar, rail or drawer by width), `ScreenScaffold`, `ClickableSurface`
  (hover, focus, context menu), `Tooltip`, `WrappingRow`, `LabeledValues`.
- Mouse and keyboard count: hover, tooltips, context menus and focus are part of a component, not extras. The
  keyboard shortcuts live in `core/ui`, and the desktop menu bar shows the same ones.

## Previews and screenshots

- Every new or changed composable has `@FormFactorPreviews`: phone, foldable, tablet and desktop, light and dark,
  and a phone at 200% font size.
- Its Roborazzi test, with accessibility checks, is in `src/androidHostTest/`; the goldens are in `screenshots/`.
- Re-record with `./gradlew :core:designsystem:recordRoborazziAndroidHostTest`, then review the image diff.
- The Android skills `adaptive` and `edge-to-edge` know the platform APIs behind these.
