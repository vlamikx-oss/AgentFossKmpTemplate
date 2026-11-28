# 0039. AGENTS.md only, no CLAUDE.md

Status: accepted (2026-11-03)

## Context
The user wants one agent context file. Claude Code ≥ 2.1.277 reads `AGENTS.md`, but only as a fallback when no `CLAUDE.md`, `.claude/CLAUDE.md` or `CLAUDE.local.md` exists. Nested AGENTS.md files may not be auto-loaded.

## Decision
Ship `AGENTS.md` only. `[AF-AGENT-01]` fails CI if a **tracked** `CLAUDE.md` or `.claude/CLAUDE.md` is added, because it would shadow AGENTS.md. Root AGENTS.md explicitly lists each nested AGENTS.md with "read before working in <dir>".

## Consequences
One file for all agents. Claude Code older than 2.1.277, and Bedrock/Vertex/Foundry setups, won't load it automatically; README tells those users to add a local, git-ignored `CLAUDE.local.md` containing `@AGENTS.md`.

## Amendment (2026-11-28): ticket 25
- `scripts/ci/check-agent-context.sh` holds three rules, in the `check` job of `verify`, after `ciCheck`:
  `[AF-AGENT-01]`, a tracked file named `CLAUDE.md` anywhere (a nested one would shadow a nested AGENTS.md too);
  `[AF-AGENT-02]`, the line limits of ADR-0035; `[AF-AGENT-03]`, that every rule ID, repository path, script, link and
  `./gradlew` task an AGENTS.md names exists, and that the root one names every nested one. An untracked `CLAUDE.md`
  passes: it is one person's, as `CLAUDE.local.md` is.
- It is a script, not a Gradle task, because it asks Gradle about the tasks with a dry run of them (`./gradlew tasks
  --all` fails on a Compose Preview task of `:app:android`). `--no-gradle` skips that part; `check-init.sh` runs it
  after init, so the files stay right without the sample.
- A line the template repository alone needs, such as the init command, sits between `template:begin` and
  `template:end`, which init removes.
- The README and CONTRIBUTING carry the `CLAUDE.local.md` advice; `.gitignore` lists the file.
