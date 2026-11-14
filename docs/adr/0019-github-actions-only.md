# 0019. GitHub Actions only, forge-portable by design

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0040

## Context
Most apps built from the template live on GitHub. Multi-forge YAML would be untested and rot.

## Decision
Ship only `.github/workflows/{verify,release}.yml` using `setup-gradle`. All logic lives in `./gradlew ci*` and `scripts/ci/*.sh`. `scripts/ci/lint-workflows.sh` allowlists `uses:` and restricts `run:` to those entry points. No Forgejo, GitLab or Woodpecker files.

## Consequences
Porting means rewriting thin wrappers (stated in `docs/CI.md`). §0 reads "GitHub-first, forge-portable by design".
