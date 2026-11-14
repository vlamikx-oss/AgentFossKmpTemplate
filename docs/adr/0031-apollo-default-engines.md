# 0031. Apollo default engines, no Ktor engine bridge

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0040

## Context
`apollo-engine-ktor` for Apollo 5 exists only as 1.0.0-alpha.0. The user wants zero platform-specific network code.

## Decision
Apollo uses its default engine and Ktor picks its engine from per-target dependencies. Both end up on OkHttp on Android and desktop. One `NetworkConfig` in `core:network` feeds Ktor plugins and Apollo interceptors. Tests use `MockEngine` and `QueueTestNetworkTransport`.

## Consequences
Two HTTP clients configured from one place. Revisit when apollo-engine-ktor goes stable (catalog comment + Renovate).
