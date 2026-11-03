# 0023. Supply chain: SBOM and attestation, no verification metadata

Status: accepted (2026-11-03)

## Context
Gradle dependency-verification metadata clashes with frequent Renovate updates.

## Decision
CycloneDX SBOM + `actions/attest-build-provenance` on release, wrapper validation via setup-gradle, actions pinned by SHA (updated by Renovate). No `verification-metadata.xml`.

## Consequences
Less tamper detection at resolve time, in exchange for frictionless updates.
