# 0011. One ViewModel per Nav entry; side-effect delivery rules

Status: accepted (2026-11-03)

## Context
v1 proposed sibling child VMs with undefined coordination. A buffered Channel has edge cases: overflow, fan-out, and loss at the lifecycle stop.

## Decision
One VM per entry with independent stable sub-states. Complex sections use plain state holders. Effects use `Channel.BUFFERED` and `trySend`, and an overflow is logged at error level. Exactly one `CollectSideEffects` per VM (`[AF-UI-02]`). Effects carry navigation or snackbars only, never data that must survive. Test helper: `vm.test { awaitState(); awaitSideEffect() }`.

## Consequences
Predictable state ownership. The rare effect lost at a lifecycle boundary is accepted by design.
