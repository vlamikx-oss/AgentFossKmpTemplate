# 0040. Drop the Kotlin/Wasm web target

Status: accepted (2026-11-14)

## Context
v3 shipped Android and a Kotlin/Wasm web app. The owner judged wasm not stable enough for a production template and didn't want the workarounds it forced: a web worker and OPFS for Room, an in-house browser history sync for navigation, and CORS and bundle-size constraints.

## Decision
Remove the web target: no `wasmJs` in shared modules, no `:app:web`, and no GitHub Pages deploy, size budget, loading skeleton, `security.txt`, browser history sync or Room web worker. Spikes S2, S3, S6 and S11 are retired. This supersedes ADR-0021 and amends ADR-0003, 0007, 0008, 0009, 0014, 0016, 0019, 0020, 0026, 0031, 0033 and 0037.

## Consequences
Both remaining targets run on the JVM, which removes the web-only code paths. Common code stays portable (ADR-0042), so web or iOS can be added later, but nothing plans for them.
