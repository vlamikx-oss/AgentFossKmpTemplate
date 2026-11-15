# 0030. Metro graph in app:shared platform source sets

Status: accepted (2026-11-03), amended 2026-11-14 by the result of spike S1

## Context
Metro's docs: a commonMain `@DependencyGraph` misses platform-only contributions, and `internal` classes aggregate across modules only with `generateContributionProviders`.

## Decision
`app:shared/commonMain` has an unannotated `AppGraphBase`. Each platform set declares `@DependencyGraph(AppScope::class) interface AppGraph : AppGraphBase` with a factory. Every module that applies Metro enables `generateContributionProviders`; the convention plugins do it.

## Consequences
About 10 lines per platform. Impl types aren't injectable; inject interfaces.

Spike S1 passed on the android and jvm targets, so the `@BindingContainer` fallback isn't used. The evidence command is `./gradlew :app:shared:compileKotlinJvm :app:shared:compileAndroidMain`.

S1 also showed what happens without `generateContributionProviders`: the graph doesn't see an `internal` contribution at all. A binding goes missing, and a set or map entry is left out with no error. So the setting isn't limited to `data`: the Presentation layer's `internal` entry installers and ViewModels need it too.
