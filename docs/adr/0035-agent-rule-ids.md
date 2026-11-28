# 0035. Rule IDs and fix-oriented error messages

Status: accepted (2026-11-03)

## Context
Agents learn from failures. Generic messages cause guessing.

## Decision
Every custom check prints `[AF-<AREA>-<NN>] <what> at <file:line>. Fix: <action>. Why: docs/adr/...`. `docs/RULES.md` is generated and checked by `checkRulesDoc`. `scripts/ci/explain-failure.sh` maps known third-party failures to AF-style fixes. Root AGENTS.md ≤120 lines plus 4 nested files of ≤40 lines.

## Consequences
AGENTS.md cites rule IDs and never restates rules.

## Amendment (2026-11-22): ticket 15
- The rules are declared once, in `build-logic`'s `AgentRules.kt`. `docs/RULES.md` is generated from it, and `:architecture-tests` gets a generated copy. `checkRulesDoc` fails with `[AF-DOCS-01]`.
- A violation with no line, such as a dependency between modules or a value in the catalog, names the file alone after "at".
- `scripts/ci/selftest-rules.sh` plants one violation per rule and expects each rule's own ID.

## Amendment (2026-11-28): ticket 22
- The format is for rules, which a developer's change can break and `AgentRules.kt` declares. The self-tests of the
  template's own tooling (`selftest-rules.sh`, `check-scaffolder.sh`, `check-init.sh`) are not rules: they print
  `FAIL  <what>` lines, and a failure means the tooling is broken, not the change that ran it. The generators
  themselves (`new-feature.sh`, `init-template.sh`) end each refusal with `Fix: <action>`.
