## What and why

<!-- What changes, and why. Link the issue it closes: Closes #123. -->

## Definition of done

<!-- CONTRIBUTING.md explains each line. Strike through what doesn't apply, such as goldens when no screen changed. -->

- [ ] `./gradlew ciCheck` is green locally.
- [ ] New or changed screens have `@FormFactorPreviews` and recorded Roborazzi goldens, and I reviewed their diff.
- [ ] User-facing strings are in the module's resources.
- [ ] Each commit is a signed-off (DCO) Conventional Commit.
- [ ] An ADR exists if a dependency was added or a recorded decision changed.
- [ ] None of the four experimental Compose opt-ins of ADR-0014 outside `core:designsystem`.

## AI assistance

- [ ] **AI-assisted:** an AI tool wrote or changed code, tests or documentation in this pull request. I reviewed every
  line, ran `ciCheck` and am accountable for it, as CONTRIBUTING.md asks.
