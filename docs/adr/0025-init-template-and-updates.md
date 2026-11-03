# 0025. init-template.sh and git-merge template updates

Status: accepted (2026-11-03)

## Context
Projects must rename in one step and still pull later template fixes. Copier would add Python.

## Decision
`init-template.sh --name --package [--app-id] [--license gpl3] [--remove-sample]` rewrites packages, app ID and names, keeps the sample by default, deletes itself, writes `.template-version` and makes one commit. Updates are done with `git remote add template` + `git merge` (`docs/TEMPLATE-UPDATES.md`).

## Consequences
CI runs init with and without `--remove-sample` and then `ciCheck`. Conflicts appear only where a project diverged.
