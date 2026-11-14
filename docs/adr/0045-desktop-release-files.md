# 0045. Desktop release files: deb, rpm and tar.gz for Linux x64

Status: accepted (2026-11-14)

## Context
The Compose plugin builds `.deb` and `.rpm` on Linux. Its `AppImage` format is an unpacked app folder, not an `.AppImage` file. Distributions that use neither package format need something else. Each operating system packages on its own runner.

## Decision
A release attaches `.deb`, `.rpm` and a `.tar.gz` of the app folder (packed by a small `Tar` task of our own), for Linux x64, built on the `ubuntu-24.04` runner. The package version comes from `versionName`. Package metadata carries no personal contact data.

## Consequences
Linux arm64, Windows and macOS are adaptation points. Desktop packages aren't checked for reproducibility in v1.
