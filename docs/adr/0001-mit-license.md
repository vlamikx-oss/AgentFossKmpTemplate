# 0001. MIT license for the template

Status: accepted (2026-11-03)

## Context
The template must be easy to adopt and relicense. All dependencies are Apache-2.0 or MIT.

## Decision
License the template under MIT. `init-template.sh --license gpl3` swaps LICENSE, `REUSE.toml` and SPDX headers to GPL-3.0-or-later for apps that want copyleft.

## Consequences
Short and widely understood. There's no patent grant (unlike Apache-2.0), and that was accepted knowingly. Keep NOTICE obligations of Apache dependencies in mind when distributing.
