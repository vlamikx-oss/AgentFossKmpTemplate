# 0062. No sign-off, no AI disclosure, squash merges

Status: accepted (2026-11-28), supersedes ADR-0002

## Context
ADR-0002 asked every commit for a `Signed-off-by:` line (the DCO), checked in CI, and every pull request for an
"AI-assisted" checkbox. Both are friction for a first-time contributor: a pull request fails for a missing trailer,
and a contributor is asked which tools they used. The template wants to be easy to contribute to, and doesn't care
which editor or agent wrote a change.

## Decision
- No sign-off. `scripts/ci/check-dco.sh` and its rule, `[AF-CI-03]`, are gone; the ID isn't reused. Init, template
  updates and Renovate don't add `Signed-off-by:` either.
- No AI disclosure. The pull request template asks for no tool, and no commit needs a trailer naming one. Whoever
  opens a pull request answers for it, as for any other: they read the diff and ran `ciCheck`.
- Pull requests are squash-merged, with the pull request's title as the commit's subject. Only that title has to be a
  Conventional Commit, because git-cliff makes the release notes from the subjects on `main`. A contributor's own
  commits can say anything; a maintainer corrects the title before merging if needed.
- The license grant is the one GitHub's terms of service give for a contribution to a public repository: the
  repository's license, MIT.

## Consequences
One required check and one rule fewer. An app made from the template that wants the DCO, for example to accept
contributions from employers who require it, can bring it back as a script in `scripts/ci/` and a rule in
`AgentRules.kt`.
