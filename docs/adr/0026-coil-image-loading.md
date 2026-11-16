# 0026. Coil 3 for images

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0040, amended 2026-11-16 on where the image loader is set up

## Context
Images on Android and desktop, sharing the Ktor stack.

## Decision
Coil 3.6.3 + `coil-network-ktor3`.

The Composition root sets up the one image loader. Putting Coil on the shared Ktor client needs both libraries, and no other module may see both: `core:network` has no UI library, and the design system and the Presentation layers have no network library.

## Consequences
Image loading stays in designsystem and presentation only. They show images and never see the network stack.

`app:shared` imports Ktor for that one binding. The rule that keeps Ktor imports inside `data` and `core:*` exempts the Composition root.

The alternative was to build the loader in `core:designsystem`. That would have made the design system depend on an HTTP client. The owner left the choice to the implementer of ticket 02 on 2026-11-16.
