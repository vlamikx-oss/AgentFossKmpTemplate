# 0014. Experimental Compose APIs confined to core:designsystem

Status: accepted (2026-11-03)

## Context
Styles (`@ExperimentalFoundationStyleApi`), `mediaQuery`, `Grid` and `FlexBox` are experimental. Styles' shape changes in CMP 1.13. Styles is a user requirement.

## Decision
Only `core:designsystem` may opt in (`[AF-UI-01]`). Features see token-based components and `rememberDeviceTraits()`, which is common code with no expect/actual and has a heuristic fallback if S5 shows web reports defaults. A breaking CMP bump touches designsystem only, and screenshot tests are the regression net.

## Consequences
One ADR covers experimental use, not one per bump. API churn is absorbed in one module.
