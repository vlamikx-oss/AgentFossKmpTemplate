# 0021. Web app on GitHub Pages

Status: superseded by ADR-0040 (2026-11-14). The web target was dropped, so nothing below applies

## Context
Static wasm output. Pages can't set response headers.

## Decision
`web.yml` deploys `wasmJsBrowserDistribution` to GitHub Pages on push to `main`. Tags attach the dist zip. Gzipped size budget (S11 + 20%). Static loading skeleton plus a wasm-GC unsupported message. No service worker unless S3 needs `coi-serviceworker`.

## Consequences
No PR previews. COOP/COEP (if ever needed) only through the shim. Documented in the AGENTS.md deploy notes.
