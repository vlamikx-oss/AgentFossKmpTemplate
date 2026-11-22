# 0058. The Layer dependency table

Status: accepted (2026-11-22), by ticket 15. It records the module rules the checks enforce; ADR-0043 and ADR-0013 hold two of them.

## Context
Each `[AF-ARCH-…]` failure cites an ADR, but the table of which module may depend on which lived only in the blueprint, which doesn't ship with the template.

## Decision
| Module | May depend on |
| :--- | :--- |
| `app:shared` | every Feature's `api`, `data` and `presentation`, every core module. It is the Composition root |
| `app:android` | `app:shared`, `core:designsystem` |
| `app:desktop` | `app:shared`, `core:designsystem`, `core:common` |
| `features:x:api` | `core:navigation`, `core:model` |
| `features:x:domain` | `core:common`, `core:model`. Never an `api` (ADR-0043) |
| `features:x:data` | its own `domain` and `api`, `core:network`, `core:database`, `core:datastore`, `core:di`, `core:common`, `core:model` |
| `features:x:presentation` | its own `domain` and `api`, other Features' `api`, `core:designsystem`, `core:ui`, `core:resources`, `core:navigation`, `core:di`, `core:common`, `core:model` |
| `core:navigation` | `core:di` |
| `core:designsystem` | `core:resources` |
| `core:ui` | `core:designsystem`, `core:resources`, `core:common` |
| `core:network`, `core:database`, `core:datastore` | `core:common`, `core:di` |
| `core:common`, `core:model`, `core:di`, `core:resources` | no project module |
| `core:testing` | any core module, from test source sets only |

- `data` and `presentation` may also see `core:common` and `core:model`, which the blueprint's table left out. Their `domain` already gives them `core:common`, and the types a cross-feature contract shares live in `core:model` (ADR-0043), so forbidding either would only force workarounds.
- No core module depends on a Feature or an app module.
- A `domain` imports no Compose, Metro, Android, Ktor, Apollo or Room. The graph can't see libraries, so `:architecture-tests` checks the imports.
- Everything a `data` Layer declares at the top level is `internal` or `private`. Metro's `generateContributionProviders` lets the graph see internal contributions, so other modules only see the `domain`'s interfaces.
- `*Dto` types live in `data`, and ViewModels in `presentation`.
- Only `data`, `core:*` and the Composition root import Apollo, Ktor or Room (ADR-0026).

`assertModuleGraph` checks the table over the main configurations of every module (`commonMain`, `androidMain` and `jvmMain`, `api` and `implementation`, plus the app modules' `api` and `implementation`). `:architecture-tests` checks the bullets (ADR-0036).

## Consequences
A new dependency between modules starts with a change to this table and to the rules in `build-logic`'s `ModuleGraphRules.kt`. `docs/RULES.md` names the rule each row maps to.
