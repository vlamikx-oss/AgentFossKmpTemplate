# 0002. DCO sign-off and AI disclosure

Status: superseded (2026-11-28) by ADR-0062

## Context
Agents write most code. Contributions need a clear accountable human and a provenance trail without CLA overhead.

## Decision
Every commit carries `Signed-off-by` (DCO), checked by `scripts/ci/check-dco.sh`. No CLA. The PR template has an "AI-assisted" checkbox, and the human submitter is accountable and must have run `ciCheck`.

## Consequences
Forge-independent check. Contributors must configure `git commit -s`.
