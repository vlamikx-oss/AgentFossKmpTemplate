# 0037. Security reporting via GitHub private reports

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0040

## Context
GitHub-first. Forgejo-style email-only flows are no longer needed as the primary channel.

## Decision
SECURITY.md: GitHub private vulnerability reporting is the only channel (enabled manually, documented in README). No email or personal contact, not even as a placeholder. Latest release supported only. 90-day coordinated disclosure.

## Consequences
`init-template.sh` can't enable the GitHub setting, so it's a README step. Reporters without a GitHub account can't report privately, and that was accepted. There's no `security.txt`, because no web build remains to serve it.
