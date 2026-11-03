# 0039. AGENTS.md only, no CLAUDE.md

Status: accepted (2026-11-03)

## Context
The user wants one agent context file. Claude Code ≥ 2.1.277 reads `AGENTS.md`, but only as a fallback when no `CLAUDE.md`, `.claude/CLAUDE.md` or `CLAUDE.local.md` exists. Nested AGENTS.md files may not be auto-loaded.

## Decision
Ship `AGENTS.md` only. `[AF-AGENT-01]` fails CI if a **tracked** `CLAUDE.md` or `.claude/CLAUDE.md` is added, because it would shadow AGENTS.md. Root AGENTS.md explicitly lists each nested AGENTS.md with "read before working in <dir>".

## Consequences
One file for all agents. Claude Code older than 2.1.277, and Bedrock/Vertex/Foundry setups, won't load it automatically; README tells those users to add a local, git-ignored `CLAUDE.local.md` containing `@AGENTS.md`.
