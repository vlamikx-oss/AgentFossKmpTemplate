# 0015. Strings owned by each presentation module; Weblate

Status: accepted (2026-11-03)

## Context
A single shared strings module means merge conflicts and a large blast radius for agents.

## Decision
Each `presentation` owns `composeResources/values/strings.xml`. `core:resources` holds shared strings only. Hosted Weblate (libre plan) with one component per module, auto-discovered by glob, English source. `checkLocales` asserts Android `localeConfig` equals the locales present. Hard-coded UI strings are banned.

## Consequences
More Weblate components. Features stay self-contained.
