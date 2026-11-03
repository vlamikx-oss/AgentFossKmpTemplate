# 0033. In-house BrowserHistorySync and shared DeepLinkCodec

Status: accepted (2026-11-03)

## Context
Official Nav3 browser history is only planned (CMP-8924). The community library is a proof of concept.

## Decision
`core:navigation` defines `DeepLinkCodec` (URL ↔ NavKey). `app:web` owns `BrowserHistorySync` (back-stack top ↔ `window.history`). Android intent filters use the same codec.

## Consequences
About 100 lines owned by us. Replace with the official binding when it ships.
