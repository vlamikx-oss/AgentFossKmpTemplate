# Template updates

How to merge later versions of the template into a project that `scripts/init-template.sh` made, with plain git
(ADR-0025). Git follows the files init renamed, so conflicts appear only where your project changed the same lines.

`.template-version`, which init wrote, says where you started: the template's `version`, its `commit` (when you cloned
the template with its history), the `tree` of its files, and the names init replaced (`template_*`) with yours.

## Once: connect the template

```sh
git remote add template <the template repository's URL>
git fetch template --tags
. ./.template-version
```

Git has to know which template commit your project started from, or the first merge sees every file as added on both
sides. A clone of the template already has that commit in its history:

```sh
git merge-base --is-ancestor "$commit" HEAD && echo "Nothing to do."
```

A project made with GitHub's "Use this template", or from a download, doesn't. Find the commit by its files, then
record it as merged. That merge changes no file; it only tells git where the two histories meet:

```sh
start=$(git log template/main --format='%H %T' | awk -v tree="$tree" '$2 == tree { print $1; exit }')
git merge --signoff -s ours --allow-unrelated-histories -m "chore: record template $version as merged" "$start"
```

If `start` comes out empty, the template's history has no commit with exactly those files (you changed them before
running init). Take the release tag of `version` instead: `start=v$version`.

## Each update

On a branch, merge the template's `main` or one of its release tags:

```sh
git fetch template --tags
git switch -c template-update
git -c merge.renameLimit=20000 merge --signoff template/main
```

Resolve the conflicts as usual. Two kinds are particular to a template:

- **The sample, if init removed it.** The template's changes to its files come back as "deleted by us": `git rm` them.
  In files you both have, a new block between the sample's begin and end marker comments is the sample's: delete it
  with the markers, and keep each of the sample's "else" lines without its comment prefix. With the sample kept,
  delete only the marker lines and the "else" lines. `scripts/init-template.sh` in the template explains the markers.
- **The template repository's own blocks**, between its "template" begin and end markers, such as the CI jobs that
  test init: delete them with the markers.

## After the merge: rename what is new

Files the template added, and lines it changed, still carry the template's names. Rename them as init did, then move
the new sources to your package (GNU sed; on macOS write `sed -i ''`):

```sh
. ./.template-version
slug=$(printf '%s' "$name" | tr '[:upper:]' '[:lower:]')
path=$(printf '%s' "$package" | tr . /)
template_path=$(printf '%s' "$template_package" | tr . /)
git grep -l -I -e "$template_slug" -e "$template_name" -- ':!.template-version' | xargs -r sed -i \
    -e "s/$template_package/$package/g" -e "s|$template_path|$path|g" \
    -e "s/$template_name/$name/g" -e "s/$template_slug/$slug/g"
git ls-files | grep -e "$template_path" -e "$template_slug" -e "$template_name" | while IFS= read -r old; do
    new=$(printf '%s\n' "$old" | sed -e "s|$template_path|$path|" -e "s/$template_name/$name/" -e "s/$template_slug/$slug/")
    mkdir -p "$(dirname "$new")" && git mv "$old" "$new"
done
```

Then check by hand what a rename can't know:

- **The app ID**, when it differs from the package: `APPLICATION_ID` in `build-logic`, `APP_PACKAGE` in
  `baselineprofile` and `appId` in `.maestro/smoke.yaml` must stay `app_id`.
- **The license**, after `--license gpl3`: new files with `SPDX-License-Identifier: MIT` become `GPL-3.0-or-later`.
- **The version**: `version.properties` is your app's. Keep yours where the template's changed.

Finish with `./gradlew spotlessApply ciCheck`, set `version` and `commit` in `.template-version` to the template's
version and the commit you merged (`git rev-parse template/main`), commit, and open the pull request.
