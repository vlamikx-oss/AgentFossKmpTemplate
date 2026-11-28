# Contributing

Thank you for helping. This page is what a pull request needs to be accepted the first time. Everyone who takes part
follows the [Code of Conduct](CODE_OF_CONDUCT.md). Security issues go through [SECURITY.md](SECURITY.md), never a
public issue.

## Setup

- JDK 25 and the Android SDK, as the [README](README.md#build) says. Gradle brings everything else.
- Sign off every commit: `git commit -s` (see [the DCO](#sign-off-dco)).
- Working with an AI agent? `AGENTS.md` is its entry point. `scripts/install-skills.sh` installs the Android skills it
  can use. There is no `CLAUDE.md`, and the build rejects one (`[AF-AGENT-01]`): Claude Code reads `AGENTS.md` when
  no `CLAUDE.md` exists. A Claude Code older than 2.1.277, or one on Bedrock, Vertex or Foundry, may not: give it a
  git-ignored `CLAUDE.local.md` that holds the line `@AGENTS.md`.

## How work flows

- Trunk-based: `main` is always releasable. Branch from it, keep the branch short-lived and open a pull request
  against it. CI (`verify`) must be green before a merge; [docs/CI.md](docs/CI.md) explains each job and how to run it
  locally.
- One concern per pull request. A bug or a feature starts as an issue, through the issue forms, unless it's small.
- Decisions that change the architecture, add a dependency or change a recorded decision get an ADR in `docs/adr/`.

## Commits

**Conventional Commits.** The subject is `type(scope): what changed`, in the imperative, such as
`fix(characters): keep the scroll position after a refresh`. The types are `feat`, `fix`, `perf`, `refactor`, `docs`,
`test`, `build`, `ci`, `chore` and `revert`; a `!` after the type, or a `BREAKING CHANGE:` footer, marks a breaking
change. The release notes come from them (git-cliff, `cliff.toml`): `feat` is Added, `fix` is Fixed, `perf` and
breaking changes are Changed, `revert` is Removed and `fix(security)` is Security.

### Sign-off (DCO)

Every commit carries a `Signed-off-by:` line with your name and the address you commit with: `git commit -s` adds
it. By signing off you certify the [Developer Certificate of Origin 1.1](https://developercertificate.org/): that you
wrote the change, or otherwise have the right to submit it under the project's license. There is no CLA.
`scripts/ci/check-dco.sh` checks every commit of a pull request (`[AF-CI-03]`). Forgot it? `git rebase --signoff
origin/main`, then force-push your branch.

## Definition of done

The pull request template repeats this list:

- `./gradlew ciCheck` is green locally.
- New or changed screens have `@FormFactorPreviews` and recorded Roborazzi goldens, and you reviewed their diff.
- User-facing strings are in the module's resources, not in the code.
- Each commit is a signed-off Conventional Commit.
- An ADR exists if a dependency was added or a recorded decision changed.
- None of the four experimental Compose opt-ins of ADR-0014 outside `core:designsystem`. Any other `@OptIn` is fine
  where an API needs it.

## AI-assisted contributions

They are welcome, under the same rules as any other (ADR-0002):

- A human submits the pull request and is accountable for every line of it, as if they had written it.
- That human ran `./gradlew ciCheck`, read the diff and signed off the commits. An agent doesn't sign off for you.
- Tick **AI-assisted** in the pull request template when an AI tool wrote or changed code, tests or documentation in
  it. Autocompletion of a few words doesn't count.

The checks are written for agents too: a failure prints a rule ID, the fix and the ADR behind it
([docs/RULES.md](docs/RULES.md)).

## License headers

Every file states its license and copyright, as the [REUSE specification](https://reuse.software/) asks
(ADR-0061). A file you write starts with the SPDX header in its comment syntax:

<!-- REUSE-IgnoreStart -->
```kotlin
// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT
```

In a shell script it goes after the `#!` line; in XML, after the `<?xml …?>` line, as `<!-- … -->` comments; in YAML,
TOML and properties files, as `#` comments. `./gradlew spotlessApply` writes it into Kotlin files and Gradle scripts,
and `spotlessCheck` fails without it. The copyright belongs to the contributors together, as git history records
them, so a file has no copyright line of its own. Documents, translations, generated files and binaries have no header;
`REUSE.toml` covers them by path. Code taken from elsewhere keeps its own copyright and license: give it its own
`SPDX-FileCopyrightText` and `SPDX-License-Identifier`, and add the license text to `LICENSES/`.
<!-- REUSE-IgnoreEnd -->

`scripts/ci/reuse-lint.sh` checks the whole repository, as CI does. It needs the reuse tool (`pipx install reuse`),
Docker or Podman.

## Translations

Each module keeps its own strings, in `src/commonMain/composeResources/values/strings.xml`, in English (ADR-0015). A
translation is the same file in `values-<language>/`, such as `values-de/`, with the same names. Android's own
resources (`app/android/src/main/res/`) get the language too, so that Android offers it: `./gradlew checkLocales`
fails when the two disagree (`[AF-L10N-01]`). Translations through a hosted Weblate follow once the owner sets it up.
