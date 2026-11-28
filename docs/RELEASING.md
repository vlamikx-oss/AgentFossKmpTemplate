# Releasing

A release is a signed universal APK, an AAB, a CycloneDX SBOM and the Linux `.deb`, `.rpm` and `.tar.gz`, built by
`./gradlew ciRelease` from a commit tagged `v<versionName>`. Releases go to GitHub Releases only, with no store upload
(ADR-0020).

## Cutting a release

1. Bump the literals in `version.properties` (ADR-0022). `versionCode` is `MAJOR * 1_000_000 + MINOR * 1_000 + PATCH`:
   `1.4.2` is `1004002`. Gradle computes nothing, so both lines change by hand.
2. Write the changelogs: `scripts/ci/changelog.sh` (needs git-cliff: `scripts/ci/install-tool.sh git-cliff`). It
   writes `CHANGELOG.md` and `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` from the Conventional
   Commits since the last tag. Read the store file: the stores show at most 500 characters, so the script keeps the
   first lines that fit. Shorten or reword it by hand if you like; it's a plain file.
3. Commit with `chore(release): <versionName>` (git-cliff leaves this commit out), and tag it `v<versionName>`.
4. Try it locally with the signing variables set: `./gradlew ciRelease`.
5. Push the commit and the tag. The tag starts `.github/workflows/release.yml`, which runs `ciRelease` with the
   signing secrets, attests the files' build provenance, and creates the GitHub Release with git-cliff's notes for the
   version (`scripts/ci/publish-release.sh`). docs/CI.md lists the secrets it needs.

`ciRelease` runs `checkRelease` first, and nothing is built when it fails. It prints one line per problem:

- `[AF-RELEASE-01]`: `versionName` isn't `MAJOR.MINOR.PATCH`, or `versionCode` doesn't follow the formula. The line
  gives the right code.
- `[AF-RELEASE-02]`: no tag of the built commit is `v<versionName>`.
- `[AF-RELEASE-03]`: a signing variable is missing, or the keystore doesn't exist.

The release tag is, first found first: `RELEASE_TAG`, the tag a GitHub Actions run was pushed for
(`GITHUB_REF_TYPE=tag`, `GITHUB_REF_NAME`), or the `v…` tags on HEAD. Set `RELEASE_TAG=v<versionName>` to try a
release before tagging.

The outputs, in `build/release/android/`, which the release workflow publishes as they are:

- `<applicationId>-<versionName>.apk`: universal, every ABI, no splits;
- `<applicationId>-<versionName>.aab`;
- `<applicationId>-<versionName>.cdx.json`: the CycloneDX SBOM of what the APK holds, the release runtime classpath
  (`cyclonedxDirectBom`, ADR-0023).

The desktop outputs, for Linux x64, are in `build/release/desktop/` (ADR-0045):

- `<applicationId>-<versionName>-linux-x64.deb` and `.rpm`: install the app to `/opt/agentfoss` with a launcher entry
  and icon; the package is called `agentfoss`;
- `<applicationId>-<versionName>-linux-x64.tar.gz`: the same app folder, `AgentFoss/`, for distributions that take
  neither; start it with `AgentFoss/bin/AgentFoss`.

`./gradlew ciAssemble`, which `verify` runs on every pull request, builds the release APK, unsigned without the
signing variables, and the desktop app folder, `app/desktop/build/compose/binaries/main-release/app/AgentFoss/`.

## Desktop packages

`:app:desktop` packages the app with the Compose plugin's `jpackage` tasks: a Java runtime cut down to the modules the
app needs, its jars and a start script, as an app folder, then as `.deb` and `.rpm`. A small `Tar` task packs the same
folder as `.tar.gz`. The version is `versionName`; the metadata names the app only, no person and no address.
ProGuard is off, so the jars ship as they are (ADR-0047).

**JDK.** `jlink` and `jpackage` come from the JDK that runs Gradle, and the packages bundle its runtime, so CI runs
Gradle on Temurin 25 (spike S15). Android Studio's JetBrains Runtime has no `jpackage`; when Gradle runs on it, the
packaging uses `JAVA_HOME` instead, if that is a full JDK 25 or newer. Otherwise `checkRuntime` fails with
`'jpackage' is missing` and names the JDK: set `JAVA_HOME` to a JDK 25. Building the `.deb` needs `dpkg-deb` and
`fakeroot`, the `.rpm` needs `rpmbuild`; each package task fails without its tool, the app folder and `.tar.gz` don't.

**Installing.** `sudo apt install ./<file>.deb` or `sudo dnf install ./<file>.rpm` puts the app in `/opt/agentfoss`
and `AgentFoss` in the launcher. The `.rpm` doesn't list the X11 libraries the app needs, which every desktop has; on
a minimal system, install `libXi libXtst libXrender libXext libX11 fontconfig freetype mesa-libGL` (ADR-0045).

The `.tar.gz` unpacks anywhere, so it can't carry a launcher entry with the right path. In the folder it was
unpacked into, this adds one for the current user:

```sh
printf '[Desktop Entry]\nType=Application\nName=AgentFoss\nExec=%s/AgentFoss/bin/AgentFoss\nIcon=%s/AgentFoss/lib/AgentFoss.png\nCategories=Utility;\n' \
    "$PWD" "$PWD" >~/.local/share/applications/agentfoss.desktop
```

**Smoke test.** `./gradlew ciDesktopSmoke` builds the app folder and starts it with `--smoke-test` under `xvfb-run`
(`scripts/ci/desktop-smoke.sh`), with empty data, config and cache folders under `app/desktop/build/smoke/`. The app
prints a line and exits once its window has drawn the first frame. Anything else fails with `[AF-RELEASE-06]` and the
app's output: most often a Java module missing from the bundled runtime, which only the packaged app shows. Run
`./gradlew :app:desktop:suggestRuntimeModules` after adding a library, and add what it lists to `RUNTIME_MODULES` in
`DesktopPackaging.kt`. Without `xvfb-run`, the window opens on your display for a moment.

## Baseline profile

The release APK carries a baseline profile, which tells Android which classes and methods to compile ahead of time,
so the app starts and scrolls faster from its first run (ADR-0034). `:baselineprofile` generates it by running the app
through a typical session: start, open a character, go back, scroll the list.

The profile is committed in `app/android/src/release/generated/baselineProfiles/`, and a release build only reads it,
so building never needs a device. Regenerate it when the app's start or main screens change a lot:

```sh
# With an emulator or device on Android 13 (API 33) or later connected:
./gradlew :app:android:generateBaselineProfile
```

Review the diff and commit both files. `startup-prof.txt` is written too, but dex layout optimization is off, so only
`baseline-prof.txt` changes the APK.

To see what the profile is worth, measure a cold start with and without it on a real device (Macrobenchmark refuses an
emulator unless you add
`-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=EMULATOR`):

```sh
./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest
```

## Reproducible builds

F-Droid builds the APK again from source and publishes yours only if the two are byte-identical. The ART profile
compiled into the APK (`assets/dexopt/baseline.prof`) is known not to be identical between machines, so
`-Pagentfoss.reproducible=true` builds without it: every `*ArtProfile*` task is skipped, and its output from an
earlier build is deleted. An APK built this way works the same; it just starts without the profile until Android has
profiled it on the device (ADR-0034).

`./gradlew ciRelease -Pagentfoss.reproducible=true` builds the signed APK, then runs `checkReproducibleRelease`
(`scripts/ci/reproducible-compare.sh`). The script copies the source tree to another folder, builds the APK there
again without Gradle's build cache, and checks with `apksigcopier compare` that the signature of the first fits the
second. It needs `apksigcopier` (`pip install apksigcopier`) and `apksigner` from the Android build tools. Without the
signing variables, `./gradlew :app:android:checkReproducibleRelease -Pagentfoss.reproducible=true` compares two
unsigned builds byte for byte instead, with no keys and no apksigcopier. When the APKs differ, it fails with
`[AF-RELEASE-04]`, keeps the second build and names the `diffoscope` command that shows where.

Release builds leave out AGP's `META-INF/version-control-info.textproto`: it records how the source was checked out
(a clone, a worktree, an archive), not what it contains.

**JDK.** The APK is built the same on any JDK 25, including a Linux distribution's own OpenJDK 25 such as Debian's
`openjdk-25-jdk-headless`, which F-Droid's build server uses. Gradle and the compilers both run on it; no vendor is
pinned (ADR-0005).

## Smoke test

R8 shrinks and renames the release, using the libraries' own keep rules and none of ours (ADR-0038). A rule that is
missing only shows when the minified app runs, so `ciSmoke` runs the main flow on it: the list, Rick Sanchez's detail
and his episodes (ADR-0060).

```sh
# With one emulator or device connected (ANDROID_SERIAL picks one of several), and Maestro installed:
./gradlew ciSmoke
```

It builds the release APK, signs an unsigned one in a copy with a throwaway key (no secrets needed), installs it, and
runs `.maestro/smoke.yaml` through `scripts/ci/android-smoke.sh`. The report, screenshots and logs go to
`app/android/build/smoke/`. A failure prints `[AF-RELEASE-05]`; with the debug build passing it usually means a missing
keep rule: retrace the crash with `app/android/build/outputs/mapping/release/mapping.txt`, and prefer a newer library
that ships the rule over a rule of our own.

The flow runs against the live API, because the bundled sample skips Apollo, the REST call and their JSON parsing.
A failed flow runs once more (`SMOKE_ATTEMPTS`, default 2) to ride out a failing request; a missing keep rule fails
both attempts. CI always runs it against the live API. To narrow a failure down on your own machine,
`./gradlew ciSmoke -Pagentfoss.sample.offline=true` runs the flow on the bundled sample, which skips the network: a
failure there is outside the network code; a pass leaves the API or a rule for its parsing, which the screenshots tell
apart. A copy installed with an earlier smoke key, as after a `clean`, is reinstalled; a copy signed with any other
key has to be removed first: `adb uninstall com.example.agentfoss`.

**Maestro.** The smoke test is checked with Maestro CLI 2.12.1. Install it from its GitHub release, not with a piped
script: `scripts/ci/install-tool.sh maestro` downloads `maestro.zip`, compares it with the release's
`checksums_sha256.txt`, unpacks it and prints the folder to put on the PATH, as the `smoke` job of `verify` does. By
hand: download it from <https://github.com/mobile-dev-inc/maestro/releases/tag/cli-2.12.1>, compare it, and unpack
it so that `~/.maestro/bin/maestro` exists. It runs on Java 17 or later. The script turns Maestro's analytics off
(ADR-0018).

## Signing

The release is signed with the keystore these environment variables name. Nothing about signing is committed.

| Variable | Value |
| :--- | :--- |
| `SIGNING_STORE_FILE` | path to the keystore (`.jks` or PKCS12) |
| `SIGNING_STORE_PASSWORD` | the keystore's password |
| `SIGNING_KEY_ALIAS` | the alias of the key in it |
| `SIGNING_KEY_PASSWORD` | the key's password |

Without all four, `assembleRelease` still builds an unsigned APK for local checks, but `ciRelease` fails with
`[AF-RELEASE-03]`.

In the release workflow the four come from the repository's Actions secrets, the keystore as
`SIGNING_KEYSTORE_BASE64`, which `scripts/ci/release-keystore.sh` writes into a file (docs/CI.md).

Create a key once, keep it out of the repository, and back it up: an app signed with another key can't update the
installed one.

```sh
keytool -genkeypair -keystore release.jks -storetype PKCS12 -alias release \
    -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=<app name>"
```

The signing config holds the passwords, so Gradle's configuration cache of a release build may store them. Don't share
or upload that cache.

## Changelogs

`cliff.toml` maps the commit types to Keep a Changelog sections: `feat` to Added, `perf` to Changed, `revert` to
Removed, `fix` to Fixed and `fix(security)` to Security. A breaking change (`!` after the type, or a
`BREAKING CHANGE:` footer) stays in its type's section, marked **Breaking**; one of a type that is otherwise left out,
such as `refactor!:`, goes to Changed. Docs, tests, CI, build, chores and dependency updates (the `deps` scope) are left
out. Only the first line of a commit message is used, so write it for users.

## Store metadata

`fastlane/metadata/android/<locale>/` is the single source of the store listing (ADR-0032): `title.txt`,
`short_description.txt` (at most 80 characters), `full_description.txt` (at most 4000), `changelogs/<versionCode>.txt`,
and later `images/`. F-Droid, IzzyOnDroid and fastlane supply read this layout. No Ruby tooling is needed.

## F-Droid

F-Droid builds the app itself from a tag and reads the store listing from `fastlane/metadata/android/`. A listing is
a merge request to [fdroiddata](https://gitlab.com/fdroid/fdroiddata) that adds `metadata/<applicationId>.yml`.
Two ways to sign:

- **F-Droid's key** (simplest): leave out `Binaries` and `AllowedAPKSigningKeys` below. F-Droid signs the APK with its
  own key, so users can't switch between its APK and yours without reinstalling.
- **Your key, reproducibly**: F-Droid builds the APK, checks that it is byte for byte the one in your GitHub Release,
  and publishes yours. Your release must then be built without the ART profile too: change the `ciRelease` step of
  `.github/workflows/release.yml` to `./gradlew ciRelease -Pagentfoss.reproducible=true`, which also runs
  `checkReproducibleRelease` (see [Reproducible builds](#reproducible-builds)).

The recipe, with `<owner>/<repo>` and the names filled in:

```yaml
Categories:
  - System
License: MIT # the SPDX ID of LICENSE
SourceCode: https://github.com/<owner>/<repo>
IssueTracker: https://github.com/<owner>/<repo>/issues
Changelog: https://github.com/<owner>/<repo>/blob/HEAD/CHANGELOG.md

AutoName: AgentFoss

RepoType: git
Repo: https://github.com/<owner>/<repo>.git
# Your key only: the APK of each GitHub Release, and the SHA-256 of your signing certificate
# (apksigner verify --print-certs <apk>, without colons).
Binaries: https://github.com/<owner>/<repo>/releases/download/v%v/com.example.agentfoss-%v.apk
AllowedAPKSigningKeys: <sha256 of the signing certificate>

Builds:
  - versionName: 0.1.0
    versionCode: 1000
    commit: v0.1.0
    subdir: app/android
    sudo:
      - apt-get update
      - apt-get install -y openjdk-25-jdk-headless
      - update-java-alternatives -a
    gradle:
      - yes
    gradleprops:
      - agentfoss.reproducible=true
      - org.gradle.java.installations.auto-download=false

AutoUpdateMode: Version
UpdateCheckMode: Tags ^v[0-9.]+$
UpdateCheckData: version.properties|versionCode=(\d+)|.|versionName=(.+)
CurrentVersion: 0.1.0
CurrentVersionCode: 1000
```

- **The JDK.** The build needs JDK 25 (ADR-0005). Debian's `openjdk-25-jdk-headless` builds the same APK as Temurin;
  the auto-download switch stops Gradle from fetching a JDK when the server's is found. Check the `sudo` lines
  against the Debian release fdroiddata's build server runs at the time.
- **The version.** `UpdateCheckData` reads both literals from `version.properties`, so F-Droid picks a new tag up by
  itself (ADR-0022). The APK is universal, one per version, as F-Droid expects.
- **Before submitting**, run fdroidserver's checks in your fdroiddata fork: `fdroid lint <applicationId>` and
  `fdroid build -v -l <applicationId>`. Its scanner rejects proprietary libraries; the app has none (ADR-0018).
- **IzzyOnDroid** takes the APK of your GitHub Release as it is, with your key; ask for it in its issue tracker.

## Flathub

Flathub builds from source with no network, from a list of every file the build downloads, and that list changes
with every dependency update. So the recipe lives here, and CI doesn't build it (ADR-0046). It builds only the
desktop app: Gradle configures the Android modules, which needs the Android Gradle Plugin's files but no Android SDK,
and builds none of them.

A Flathub submission is a repository of its own (`flathub/<app-id>`) that holds the manifest and its files. The app
ID must be a domain or code host you control, such as `io.github.<owner>.<app>`; `com.example.agentfoss` stands in
for it below.

**1. The list of downloads.** In a checkout of the release tag, with JDK 25, generate `flatpak-sources.json` with
[flatpak-gradle-generator](https://github.com/jwharm/flatpak-gradle-generator) through an init script, so the build
itself doesn't change. The plugin covers only the project its task belongs to, so the init script applies it to every
project, `build-logic`'s too, which brings the Gradle plugins. `generate-sources.init.gradle` (Groovy, as an init
script applies a plugin by its class):

```groovy
initscript {
    repositories { gradlePluginPortal() }
    dependencies {
        classpath 'io.github.jwharm.flatpak-gradle-generator:io.github.jwharm.flatpak-gradle-generator.gradle.plugin:1.9.0'
    }
}

allprojects {
    apply plugin: io.github.jwharm.flatpakgradlegenerator.FlatpakGradleGeneratorPlugin
    tasks.named('flatpakGradleGenerator') {
        outputFile = rootProject.file("build/flatpak/${project.path.replace(':', '-')}.json")
        downloadDirectory = './offline-repository'
    }
}
```

```sh
./gradlew --no-configuration-cache -I generate-sources.init.gradle :app:desktop:createReleaseDistributable \
    flatpakGradleGenerator :build-logic:convention:flatpakGradleGenerator
jq -s 'add | unique_by(.dest + "/" + .["dest-filename"])' build/flatpak/*.json build-logic/build/flatpak/*.json \
    >flatpak-sources.json
```

Running `createReleaseDistributable` in the same build makes every configuration that the desktop build resolves
appear in the list. The plugin's version and class are those of its README and sources at the time of writing; the
task is incompatible with the configuration cache, hence the flag. If the offline build later names a missing file,
the list lacks it: generate it again with that task's configuration resolved. Copy `flatpak-sources.json` to the
Flathub repository.

**2. The offline build.** `offline.init.gradle.kts`, in the Flathub repository, puts the downloaded files first in
every build of the composite, `build-logic` included:

```kotlin
beforeSettings {
    val offline = File(System.getenv("OFFLINE_REPOSITORY"))
    pluginManagement.repositories { maven { url = offline.toURI() } }
    dependencyResolutionManagement.repositories { maven { url = offline.toURI() } }
}
```

**3. The manifest**, `com.example.agentfoss.yml`. The Gradle distribution is a download of its own, at the version
and checksum of `gradle/wrapper/gradle-wrapper.properties`:

```yaml
id: com.example.agentfoss
runtime: org.freedesktop.Platform
runtime-version: '25.08'
sdk: org.freedesktop.Sdk
sdk-extensions:
  - org.freedesktop.Sdk.Extension.openjdk25
command: agentfoss
finish-args:
  - --share=ipc
  - --share=network
  - --socket=x11
  - --device=dri
modules:
  - name: agentfoss
    buildsystem: simple
    build-options:
      env:
        JAVA_HOME: /usr/lib/sdk/openjdk25/jvm/openjdk-25
        GRADLE_USER_HOME: /run/build/agentfoss/gradle-home
        OFFLINE_REPOSITORY: /run/build/agentfoss/offline-repository
    build-commands:
      - sed -i "s|^distributionUrl=.*|distributionUrl=file\\:$PWD/gradle-9.9.1-bin.zip|" gradle/wrapper/gradle-wrapper.properties
      - ./gradlew --offline --no-daemon --no-configuration-cache -I offline.init.gradle.kts
        -Porg.gradle.java.installations.auto-download=false :app:desktop:createReleaseDistributable
      - mkdir -p /app/lib /app/bin
      - cp -r app/desktop/build/compose/binaries/main-release/app/AgentFoss /app/lib/
      - ln -s /app/lib/AgentFoss/bin/AgentFoss /app/bin/agentfoss
      - install -Dm644 app/desktop/src/main/resources/agentfoss.png /app/share/icons/hicolor/512x512/apps/com.example.agentfoss.png
      - install -Dm644 com.example.agentfoss.desktop -t /app/share/applications
      - install -Dm644 com.example.agentfoss.metainfo.xml -t /app/share/metainfo
    sources:
      - type: git
        url: https://github.com/<owner>/<repo>.git
        tag: v0.1.0
        commit: <the tag's commit>
      - type: file
        url: https://services.gradle.org/distributions/gradle-9.9.1-bin.zip
        sha256: d8a18a7a841dd5df825d35a685fad6f2d7f12ac0c280e57b67c27b4a520ba228
      - type: file
        path: offline.init.gradle.kts
      - type: file
        path: com.example.agentfoss.desktop
      - type: file
        path: com.example.agentfoss.metainfo.xml
      - flatpak-sources.json
```

- **The launcher entry**, `com.example.agentfoss.desktop`: `[Desktop Entry]`, `Type=Application`, `Name=AgentFoss`,
  `Exec=agentfoss`, `Icon=com.example.agentfoss`, `Categories=Utility;`.
- **The metainfo**, `com.example.agentfoss.metainfo.xml`: the AppStream description Flathub shows, with the ID, the
  name, the summary and the description of `fastlane/metadata/android/en-US/`, the license, screenshots and a
  `<release>` per version. Check it with `flatpak run --command=flatpak-builder-lint org.flatpak.Builder appstream`.
- **The JDK extension.** The app bundles its own Java runtime, cut down by `jlink`, so the extension is only for the
  build. Use the OpenJDK 25 extension Flathub offers; if it offers only a newer one, the bytecode target of 25 still
  builds with it (ADR-0003).
- **The window** is an X11 one, through XWayland (ADR-0048), hence `--socket=x11`. The app's data, settings and cache
  go to `~/.var/app/<app-id>/`, which Flatpak gives it as its XDG folders, and which `AppDirs` reads.
- **Each release:** regenerate `flatpak-sources.json`, update the tag, commit and Gradle checksum, and add a
  `<release>` to the metainfo. Try it with `flatpak run org.flatpak.Builder --force-clean --sandbox --user
  --install-deps-from=flathub build-dir com.example.agentfoss.yml` before opening the pull request.

Checked so far (2026-11-28): with no Android SDK at all, `./gradlew :app:desktop:createReleaseDistributable` on
Temurin 25 configures every module and builds the app folder. The offline Flatpak build itself is not run anywhere.

## Adaptation points

- **Desktop packages for Windows or macOS:** `nativeDistributions` in `DesktopPackaging.kt` takes the formats
  `Msi`, `Exe`, `Dmg` and `Pkg`, but `jpackage` only builds for the system it runs on, so each needs a release job
  on that system (docs/CI.md). `AppDirs` already has untested folders for both (ADR-0050). Signing is per system:
  macOS needs a Developer ID and notarization (`macOS { signing { … } notarization { … } }`), Windows a code-signing
  certificate. Add each new package kind to the list `scripts/ci/publish-release.sh` requires.
- **Linux arm64:** the same packages, built on an arm64 runner (GitHub's `ubuntu-24.04-arm`): `jpackage` packages the
  runtime of the JDK that runs Gradle, so the architecture follows the runner. The file names say `linux-x64` in
  `DesktopPackaging.kt`; make that part follow `os.arch`, so two runners don't write the same names.
- **Shrinking the desktop app** with ProGuard: off on purpose (ADR-0047). To turn it on, enable
  `buildTypes.release.proguard` in `DesktopPackaging.kt`, set a ProGuard version that reads Kotlin 2.4's metadata,
  write keep rules for what the libraries load by reflection (kotlinx.serialization, Ktor, Room, Metro), and package on
  a JDK that ships `jmods`. Then run `./gradlew ciDesktopSmoke` and click through the app: a missing rule only fails
  at run time.
- **Hotfix or re-upload codes:** a store re-upload needs a new `versionCode` with the same name. Drop the formula
  check in `releaseVersionViolation` (`build-logic/.../ReleaseChecks.kt`), or widen it, and record the change in
  ADR-0022.
- **Pre-release names** such as `1.0.0-rc1` don't fit the formula. Allow them in the same function if you need them.
- **release-please** can bump the literals and write the changelog in a pull request instead of steps 1 to 3.
- **Play publishing:** fastlane supply reads the same metadata; see ADR-0020 for the other ways.
