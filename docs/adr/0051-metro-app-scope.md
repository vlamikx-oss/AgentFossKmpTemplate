# 0051. Use Metro's AppScope; declare no scope class

Status: proposed (2026-11-15), applied in the walking skeleton and waiting for the owner's sign-off

## Context
The blueprint put an `AppScope` class in `core:di`. Metro ships its own `dev.zacsweers.metro.AppScope`, and it can't be taken off the classpath. With two classes of that name, a contribution annotated with the wrong one belongs to a scope that no graph aggregates. Spike S1 showed how Metro treats a contribution the graph can't see (ADR-0030): a binding goes missing, but a set or map entry is left out with no error.

## Decision
The app's single scope is Metro's `AppScope`. The project declares no scope class of its own. `core:di` holds qualifiers only, and it isn't created until the first qualifier is needed.

## Consequences
There is one `AppScope` to import, so nobody can pick the wrong one. Feature code imports the scope from Metro's package.

To switch to a project-owned scope instead: add the class to `core:di`, replace the imports, and add an architecture rule that bans Metro's `AppScope`.
