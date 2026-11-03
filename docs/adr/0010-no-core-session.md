# 0010. Don't ship core:session

Status: accepted (2026-11-03)

## Context
The sample has no auth. Unused shipped code rots untested.

## Decision
No `core:session`. `docs/recipes/session.md` shows `@GraphExtension(SessionScope::class)`, a shared token source for Ktor `Auth { bearer }` and an Apollo interceptor, DataStore token storage, and logout clearing Room.

## Consequences
Smaller template. Apps with auth follow the recipe.
