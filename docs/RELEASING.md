# Releasing

A release is a signed universal APK and an AAB, built by `./gradlew ciRelease` from a commit tagged `v<versionName>`.
Releases go to GitHub Releases only, with no store upload (ADR-0020).

## Cutting a release

1. Bump the literals in `version.properties` (ADR-0022). `versionCode` is `MAJOR * 1_000_000 + MINOR * 1_000 + PATCH`:
   `1.4.2` is `1004002`. Gradle computes nothing, so both lines change by hand.
2. Write the changelogs: `scripts/ci/changelog.sh` (needs [git-cliff](https://git-cliff.org/docs/installation)). It
   writes `CHANGELOG.md` and `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` from the Conventional
   Commits since the last tag. Read the store file: the stores show at most 500 characters, so the script keeps the
   first lines that fit. Shorten or reword it by hand if you like; it's a plain file.
3. Commit with `chore(release): <versionName>` (git-cliff leaves this commit out), and tag it `v<versionName>`.
4. Try it locally with the signing variables set: `./gradlew ciRelease`.
5. Push the commit and the tag.

`ciRelease` runs `checkRelease` first, and nothing is built when it fails. It prints one line per problem:

- `[AF-RELEASE-01]`: `versionName` isn't `MAJOR.MINOR.PATCH`, or `versionCode` doesn't follow the formula. The line
  gives the right code.
- `[AF-RELEASE-02]`: no tag of the built commit is `v<versionName>`.
- `[AF-RELEASE-03]`: a signing variable is missing, or the keystore doesn't exist.

The release tag is, first found first: `RELEASE_TAG`, the tag a GitHub Actions run was pushed for
(`GITHUB_REF_TYPE=tag`, `GITHUB_REF_NAME`), or the `v…` tags on HEAD. Set `RELEASE_TAG=v<versionName>` to try a
release before tagging.

The outputs:

- `app/android/build/outputs/apk/release/android-release.apk`: universal, every ABI, no splits;
- `app/android/build/outputs/bundle/release/android-release.aab`.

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

## Adaptation points

- **Hotfix or re-upload codes:** a store re-upload needs a new `versionCode` with the same name. Drop the formula
  check in `releaseVersionViolation` (`build-logic/.../ReleaseChecks.kt`), or widen it, and record the change in
  ADR-0022.
- **Pre-release names** such as `1.0.0-rc1` don't fit the formula. Allow them in the same function if you need them.
- **release-please** can bump the literals and write the changelog in a pull request instead of steps 1 to 3.
- **Play publishing:** fastlane supply reads the same metadata; see ADR-0020 for the other ways.
