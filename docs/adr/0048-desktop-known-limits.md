# 0048. Accepted desktop limits on Linux

Status: accepted (2026-11-14)

## Context
Four things can't be done properly on Linux desktop with Compose Multiplatform 1.12.2.

## Decision
Accept them and list them in the README, with no extra libraries:
- no screen-reader support on Linux, because Compose Desktop exposes accessibility on Windows and macOS only;
- the system dark theme often can't be read, so "system" falls back to light and the in-app theme setting is the dependable control;
- no deep links, because the packaging can't register a URL scheme (`DeepLinkCodec` serves Android only);
- on Wayland desktops, windows run through XWayland.

## Consequences
The accessibility checks cover Android only. Revisit each limit when upstream fixes it.
