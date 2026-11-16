# 0014. Experimental Compose APIs confined to core:designsystem

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0040, amended 2026-11-16 by the owner's ruling on other opt-ins

## Context
Styles (`@ExperimentalFoundationStyleApi`), `mediaQuery`, `Grid` and `FlexBox` are experimental. Styles' shape changes in CMP 1.13. Styles is a user requirement. CMP 1.12.2 declares `mediaQuery` on desktop but ships no implementation.

## Decision
Only `core:designsystem` may opt in to these four (`[AF-UI-01]`). Features see token-based components and `rememberDeviceTraits()`. That function has a per-platform implementation: Android reads `mediaQuery`, with heuristics if S5 shows wrong values, and desktop returns fine pointer plus physical keyboard. A breaking CMP bump touches designsystem only, and screenshot tests are the regression net.

Any other `@OptIn` is allowed in any module, wherever an API needs it. The owner ruled so on 2026-11-16: "Whole template app can have @OptIn where it is required." The first two are in test code: `ExperimentalCoroutinesApi` for `Dispatchers.setMain`, and `ApolloExperimental` for Apollo's test transport.

## Consequences
One ADR covers experimental use, not one per bump. API churn is absorbed in one module.

`[AF-UI-01]` checks the four opt-ins named above and no others. A feature never needs one of the four, because it uses the design system's components instead of those APIs.
