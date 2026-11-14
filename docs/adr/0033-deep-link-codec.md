# 0033. DeepLinkCodec for Android deep links

Status: accepted (2026-11-03), amended 2026-11-14 by ADR-0040

## Context
Android deep links need a mapping between URLs and NavKeys. The web target, which also needed an in-house browser history sync, was dropped (ADR-0040).

## Decision
`core:navigation` defines `DeepLinkCodec` (URL path ↔ NavKey, built from the contributed serializers). Android intent filters use it. Desktop has no deep links (ADR-0048).

## Consequences
The codec is common code with round-trip tests, so another platform can reuse it.
