# 0030. Metro graph in app:shared platform source sets

Status: accepted (2026-11-03)

## Context
Metro's docs: a commonMain `@DependencyGraph` misses platform-only contributions, and `internal` classes aggregate across modules only with `generateContributionProviders`.

## Decision
`app:shared/commonMain` has an unannotated `AppGraphBase`. Each platform set declares `@DependencyGraph(AppScope::class) interface AppGraph : AppGraphBase` with a factory. `agentfoss.feature.data` enables `generateContributionProviders`.

## Consequences
About 10 lines per platform. Impl types aren't injectable; inject interfaces. Fallback (S1): `@BindingContainer` in `data`.
