# 0035. Rule IDs and fix-oriented error messages

Status: accepted (2026-11-03)

## Context
Agents learn from failures. Generic messages cause guessing.

## Decision
Every custom check prints `[AF-<AREA>-<NN>] <what> at <file:line>. Fix: <action>. Why: docs/adr/...`. `docs/RULES.md` is generated and checked by `checkRulesDoc`. `scripts/ci/explain-failure.sh` maps known third-party failures to AF-style fixes. Root AGENTS.md ≤120 lines plus 4 nested files of ≤40 lines.

## Consequences
AGENTS.md cites rule IDs and never restates rules.
