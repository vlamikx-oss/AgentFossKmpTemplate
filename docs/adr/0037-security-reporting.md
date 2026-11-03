# 0037. Security reporting via GitHub private reports

Status: accepted (2026-11-03)

## Context
GitHub-first. Forgejo-style email-only flows are no longer needed as the primary channel.

## Decision
SECURITY.md: GitHub private vulnerability reporting is the only channel (enabled manually, documented in README). No email or personal contact, not even as a placeholder. `security.txt` `Contact:` points to the repo's `/security/advisories/new` URL, which `init-template.sh` fills in from the repo slug. Latest release supported only. 90-day coordinated disclosure. The web build serves `/.well-known/security.txt` (RFC 9116).

## Consequences
`init-template.sh` can't enable the GitHub setting, so it's a README step. Reporters without a GitHub account can't report privately, and that was accepted.
