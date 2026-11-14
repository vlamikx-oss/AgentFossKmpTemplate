# 0043. A Feature's domain must not depend on its api

Status: accepted (2026-11-14)

## Context
v3 let a Feature's `domain` depend on its own `api`. But `api` depends on `core:navigation`, which brings Navigation 3 and the Compose runtime, so `domain` wasn't the pure Kotlin layer the spec promises.

## Decision
`features:x:domain` must not depend on `features:x:api`. `features:x:data` may depend on its own `api`, so it can implement a cross-feature contract declared there. The module-graph assertions enforce both.

## Consequences
Types shared between a contract in `api` and the `domain` live in `core:model`.
