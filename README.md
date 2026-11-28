# AgentFoss

<!-- template:begin -->
A Kotlin Multiplatform app template for Android and the Linux desktop, built so that AI agents can write most of the
code and be told exactly what they broke. One command turns it into your app: build logic, dependency injection,
networking, an offline cache, navigation, adaptive layouts, quality gates, CI, signed releases and the FOSS
paperwork are done. A sample Feature, Rick and Morty's characters, shows each piece at work; init removes it if you
don't want it.

## Use the template

1. On GitHub, **Use this template**, then clone your new repository.
2. Turn it into your app, in one signed-off commit:

   ```sh
   scripts/init-template.sh --name Notes --package org.example.notes [--app-id org.example.notes.app] \
       [--license gpl3] [--remove-sample]
   ```

   `--license gpl3` relicenses the app to GPL-3.0-or-later; without it the app stays MIT. `--remove-sample` leaves
   Settings as the only screen. The script explains each option: `scripts/init-template.sh --help`.
3. Set up the repository: [docs/CI.md](docs/CI.md#setting-up-a-repository).
4. Later template versions arrive as a git merge: [docs/TEMPLATE-UPDATES.md](docs/TEMPLATE-UPDATES.md).

The template itself is MIT-licensed, and so is every dependency it brings: Apache-2.0 or MIT.
<!-- template:end -->

AgentFoss is a free and open-source app for Android phones, foldables, tablets and Googlebooks, and for the Linux
desktop. It collects no data ([PRIVACY.md](PRIVACY.md)).

<!-- sample:begin -->
| Phone | Tablet | Desktop, dark |
| :---: | :---: | :---: |
| ![The list of characters on a phone](features/characters/presentation/screenshots/CharactersScreen_Phone.png) | ![A character's details beside the list on a tablet](features/characters/presentation/screenshots/CharacterDetailScreen_Tablet.png) | ![The list of characters on the desktop, in the dark theme](features/characters/presentation/screenshots/CharactersScreen_Desktop_dark.png) |
<!-- sample:end -->

## Install

**Android** (8.0 or later): from F-Droid or IzzyOnDroid once the app is listed there, or the APK of a
[release](../../releases). Every release file is attested by GitHub Actions: `gh attestation verify <file> --repo
<owner>/<repository>` shows it was built from this repository's source.

**Linux** (x64): each [release](../../releases) has a `.deb`, an `.rpm` and a `.tar.gz`.

```sh
sudo apt install ./<file>.deb        # Debian, Ubuntu
sudo dnf install ./<file>.rpm        # Fedora
```

Both put the app in `/opt/agentfoss` and add it to the launcher. The `.tar.gz` unpacks anywhere and runs from
`AgentFoss/bin/AgentFoss`; [docs/RELEASING.md](docs/RELEASING.md#desktop-packages) shows how to give it a launcher
entry, and which libraries a minimal system needs.

### Known limits on the Linux desktop

These come from Compose Multiplatform on Linux and are accepted for now (ADR-0048):

- **No screen reader.** Compose Desktop exposes accessibility on Windows and macOS only, so Orca can't read the app.
- **The system dark theme is unreliable.** The app often can't read it, so "System" falls back to light. Choose Light
  or Dark in the app's settings instead.
- **No deep links.** The packages can't register the app's link scheme, so links open the app on Android only.
- **XWayland.** On a Wayland desktop the window runs through XWayland, as an X11 window, not as a native Wayland one.

## Build

You need JDK 25 and the Android SDK (`ANDROID_HOME`, or `sdk.dir` in `local.properties`). Gradle downloads the rest.

```sh
./gradlew :app:desktop:run             # the desktop app
./gradlew :app:android:installDebug    # the Android app, on the connected device or emulator
./gradlew ciCheck                      # every check CI runs on a pull request
```

[docs/CI.md](docs/CI.md) explains the checks and how to run each CI job locally; [docs/RELEASING.md](docs/RELEASING.md)
explains releases, [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) the code.

**AI agents** start at [AGENTS.md](AGENTS.md). There is no `CLAUDE.md` on purpose: Claude Code 2.1.277 and later
reads `AGENTS.md` when none exists. With an older Claude Code, or one on Bedrock, Vertex or Foundry, add a
git-ignored `CLAUDE.local.md` that holds the line `@AGENTS.md`.

## Contribute

Contributions are welcome, AI-assisted ones too: read [CONTRIBUTING.md](CONTRIBUTING.md) and the
[Code of Conduct](CODE_OF_CONDUCT.md). Where to ask for help: [SUPPORT.md](SUPPORT.md). Report security issues
privately, as [SECURITY.md](SECURITY.md) explains, never in a public issue.

**Repository owners:** turn on **private vulnerability reporting** (Settings → Advanced Security), which
SECURITY.md relies on, and **reported content** for collaborators and prior contributors (Settings → Moderation
options), which the Code of Conduct relies on. [docs/CI.md](docs/CI.md#setting-up-a-repository) lists the other
settings.

## License

The license is in [LICENSE](LICENSE). Every file states its own license and copyright, in an SPDX header or in
[REUSE.toml](REUSE.toml), as the [REUSE specification](https://reuse.software/) asks; `scripts/ci/reuse-lint.sh`
checks it. The Code of Conduct is the Contributor Covenant, CC BY-SA 4.0; the Gradle wrapper and the Material Symbols
icons are Apache-2.0. The license texts are in [LICENSES/](LICENSES).
