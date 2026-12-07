#!/bin/sh
# SPDX-FileCopyrightText: The AgentFoss contributors
# SPDX-License-Identifier: MIT
#
# Turns the template into your app, in one commit (ADR-0025).
#
#   scripts/init-template.sh --name <Name> --package <package> [--app-id <id>] [--license gpl3] [--remove-sample]
#
# --name      The app's name, one PascalCase word such as Notes. It is the launcher entry's, the window title's and the
#             store listing's name, the prefix of classes such as NotesTheme, and, in lowercase (notes), the Linux
#             package's, the deep-link scheme's, the data folder's and the convention plugins' (notes.kmp.library).
# --package   The base package of every module, such as org.example.notes. Sources move to match it.
# --app-id    The Android app ID, if it differs from the package.
# --license   gpl3 relicenses the app to GPL-3.0-or-later: LICENSE, the REUSE data, the SPDX headers and the Linux
#             packages' license. mit, the default, keeps the template's MIT license.
# --remove-sample
#             Removes the sample Feature, Rick and Morty's characters (ADR-0009), and everything only it needs. The
#             Settings Feature stays, as the first screen. By default the sample stays, to learn from.
#
# It checks every argument before it writes anything, and refuses a working tree with changes, so that its commit holds
# only its own. It records the template version in .template-version, which docs/TEMPLATE-UPDATES.md reads to merge
# later template versions, deletes itself, formats the result with `./gradlew spotlessApply` and commits it, signed off.
#
# Where a template file differs with or without the sample, it marks the lines: those between `sample:begin` and
# `sample:end` are the sample's, and a `// sample:else ` or `# sample:else ` line is what replaces them without it.
# Lines between `template:begin` and `template:end` are the template repository's own, such as the CI jobs that run
# this script, and go either way. scripts/ci/check-init.sh proves both ways in CI.
set -eu

usage="Usage: scripts/init-template.sh --name <Name> --package <package> [--app-id <id>] [--license gpl3]\
 [--remove-sample]"
die() {
    printf 'init-template.sh: %s\n' "$*" >&2
    exit 1
}

# The template's own names, which init replaces.
template_name=AgentFoss
template_slug=agentfoss
template_package=com.example.agentfoss
template_package_path=com/example/agentfoss

cd "$(dirname "$0")/.."

name=
package=
app_id=
license=mit
remove_sample=0
# value <option> <argument count> <argument>: the option's value, or a refusal when it has none.
value() { [ "$2" -ge 2 ] || die "$1 needs a value. $usage"; }
while [ $# -gt 0 ]; do
    case $1 in
        --name) value "$1" $# && name=$2 && shift 2 ;;
        --package) value "$1" $# && package=$2 && shift 2 ;;
        --app-id) value "$1" $# && app_id=$2 && shift 2 ;;
        --license) value "$1" $# && license=$2 && shift 2 ;;
        --name=*) name=${1#*=} && shift ;;
        --package=*) package=${1#*=} && shift ;;
        --app-id=*) app_id=${1#*=} && shift ;;
        --license=*) license=${1#*=} && shift ;;
        --remove-sample) remove_sample=1 && shift ;;
        -h | --help)
            echo "$usage"
            exit 0
            ;;
        *) die "Unknown option $1. $usage" ;;
    esac
done
[ -n "$name" ] && [ -n "$package" ] || die "$usage"
[ -n "$app_id" ] || app_id=$package

# --- The arguments ----------------------------------------------------------------------------------------------------
# The limits keep the renamed lines within ktlint's 120 columns, which scripts/ci/check-init.sh proves at the limits.
printf '%s\n' "$name" | grep -Eq '^[A-Z][A-Za-z0-9]{1,19}$' ||
    die "The name '$name' isn't PascalCase: one word of letters and digits, starting with a capital, 2 to 20" \
        "characters. Fix: name it like 'Notes' or 'TaskBoard'. Translate the shown name later in the strings."
slug=$(printf '%s' "$name" | tr '[:upper:]' '[:lower:]')

# Kotlin's hard keywords and Java's reserved words can't be a package segment, of the package or of the app ID: the
# Android R class is Java.
keywords=$(printf '%s' " as break class continue do else false for fun if in interface is null object package
 return super this throw true try typealias typeof val var when while abstract assert boolean byte case catch char
 const default double enum extends final finally float goto implements import instanceof int long native new private
 protected public short static strictfp switch synchronized throws transient void volatile _ " | tr '\n' ' ')
# no_keyword <what> <dotted name>
no_keyword() {
    for segment in $(printf '%s' "$2" | tr . ' '); do
        case $keywords in
            *" $segment "*) die "The $1 '$2' uses the keyword '$segment' as a segment. Fix: rename that segment." ;;
        esac
    done
}
printf '%s\n' "$package" | grep -Eq '^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$' ||
    die "The package '$package' isn't two or more lowercase segments of letters, digits and underscores, each" \
        "starting with a letter. Fix: use your reversed domain and the app, like 'org.example.notes'."
[ ${#package} -le 40 ] ||
    die "The package '$package' is longer than 40 characters. Fix: shorten it; the app ID can be longer (--app-id)."
no_keyword package "$package"
printf '%s\n' "$app_id" | grep -Eq '^[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+$' ||
    die "The app ID '$app_id' isn't two or more segments of letters, digits and underscores, each starting with a" \
        "letter. Fix: use your reversed domain and the app, like 'org.example.notes'."
[ ${#app_id} -le 60 ] || die "The app ID '$app_id' is longer than 60 characters. Fix: shorten it."
no_keyword "app ID" "$app_id"
# The renames run one after the other, so a new name that holds the template's would be renamed again.
for given in "$name" "$package" "$app_id"; do
    case $(printf '%s' "$given" | tr '[:upper:]' '[:lower:]') in
        *"$template_slug"*) die "'$given' holds the template's name, $template_name. Fix: choose a name without it." ;;
    esac
done
case $license in
    mit | gpl3) ;;
    *) die "Unknown license '$license'. Fix: leave --license out to keep MIT, or pass --license gpl3." ;;
esac

# --- The repository ---------------------------------------------------------------------------------------------------
# A download without git history gets a repository; a clone has to be clean, so the commit holds init's changes alone.
if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
    [ -z "$(git status --porcelain)" ] ||
        die "The working tree has changes. Fix: commit or stash them first, so that init's commit holds only its own."
    commit=$(git rev-parse -q --verify HEAD || true)
else
    git init -q
    commit=
fi
git add -A
tree=$(git write-tree)
template_version=$(sed -n 's/^versionName=//p' version.properties)

# rewrite <file> <command…>: replaces the file with what the command makes of it.
rewrite() {
    file=$1
    shift
    "$@" <"$file" >"$file.init"
    cat "$file.init" >"$file"
    rm "$file.init"
}

# text_files <extended regex>: the tracked text files that match, but not this script, which names them all.
text_files() {
    git add -A
    git grep -l -I -E -e "$1" -- . ':!scripts/init-template.sh' || true
}

# --- The sample -------------------------------------------------------------------------------------------------------
if [ "$remove_sample" = 1 ]; then
    rm -rf features/characters \
        core/database/schemas \
        core/database/src/commonMain/kotlin/$template_package_path/core/database/Character*.kt \
        core/database/src/jvmTest/kotlin/$template_package_path/core/database/DatabaseMigrationsTest.kt \
        baselineprofile/src/main/kotlin/$template_package_path/baselineprofile/CharactersJourney.kt \
        app/shared/src/commonMain/composeResources/drawable/person.xml
    # The store listing described the sample. The desktop packages take their description from it too.
    printf '%s for Android and Linux.\n' "$name" >fastlane/metadata/android/en-US/short_description.txt
    printf '%s is a free and open-source app for Android and Linux.\n' "$name" \
        >fastlane/metadata/android/en-US/full_description.txt
fi

# The markers: the sample's lines go or stay, the template repository's go, and no marker is left. ktlint takes no
# comment among the imports, so the imports have no markers: an import goes when the name it brings was used by the
# lines that went, and by no line that stayed. An import used without its name, such as `getValue` for `by`, stays.
markers() {
    awk -v remove="$remove_sample" '
        function kept(line) { lines[++count] = line }
        /template:begin/ { template = 1; next }
        /template:end/ { template = 0; next }
        template { gone = gone "\n" $0; next }
        /sample:begin/ { sample = remove; next }
        /sample:end/ { sample = 0; next }
        sample { gone = gone "\n" $0; next }
        /^[ \t]*(\/\/|#) sample:else / {
            if (remove) {
                match($0, /(\/\/|#) sample:else /)
                kept(substr($0, 1, RSTART - 1) substr($0, RSTART + RLENGTH))
            }
            next
        }
        { kept($0) }
        END {
            for (i = 1; i <= count; i++) if (lines[i] !~ /^import /) code = code "\n" lines[i]
            for (i = 1; i <= count; i++) {
                if (lines[i] ~ /^import [A-Za-z0-9_.`]+$/) {
                    name = lines[i]
                    sub(/.*\./, "", name)
                    word = "(^|[^A-Za-z0-9_])" name "([^A-Za-z0-9_]|$)"
                    if (gone ~ word && code !~ word) continue
                }
                print lines[i]
            }
        }
    '
}
for file in $(text_files '(sample|template):(begin|end|else)'); do
    rewrite "$file" markers
done

# --- The license ------------------------------------------------------------------------------------------------------
# REUSE-IgnoreStart
# LICENSES/ holds the GPL text for the template's own copy of it (scripts/templates/init), which goes below. With MIT,
# nothing else uses it, and REUSE fails on an unused license.
if [ "$license" = mit ]; then
    rm -f LICENSES/GPL-3.0-or-later.txt
fi
if [ "$license" = gpl3 ]; then
    gpl=scripts/templates/init/GPL-3.0-or-later.txt
    cp "$gpl" LICENSE
    if [ -d LICENSES ]; then
        rm -f LICENSES/MIT.txt
        cp "$gpl" LICENSES/GPL-3.0-or-later.txt
    fi
    for file in $(text_files 'SPDX-License-Identifier( =|:) "?MIT([^-.+A-Za-z0-9]|$)|rpmLicenseType = "MIT"'); do
        rewrite "$file" sed -e 's/SPDX-License-Identifier: MIT$/SPDX-License-Identifier: GPL-3.0-or-later/' \
            -e 's/SPDX-License-Identifier: MIT\([^-.+A-Za-z0-9]\)/SPDX-License-Identifier: GPL-3.0-or-later\1/g' \
            -e 's/SPDX-License-Identifier = "MIT"/SPDX-License-Identifier = "GPL-3.0-or-later"/g' \
            -e 's/rpmLicenseType = "MIT"/rpmLicenseType = "GPL-3.0-or-later"/'
    done
fi
# REUSE-IgnoreEnd

# --- The names --------------------------------------------------------------------------------------------------------
# The app ID first, where it isn't the package; then the package, dotted and as a path; then the names.
package_path=$(printf '%s' "$package" | tr . /)
quoted=$(printf '%s' "$template_package" | sed 's/\./\\./g')
rename_text() {
    sed -e "s/APPLICATION_ID = \"$quoted\"/APPLICATION_ID = \"$app_id\"/" \
        -e "s/APP_PACKAGE = \"$quoted\"/APP_PACKAGE = \"$app_id\"/" \
        -e "s/^appId: $quoted\$/appId: $app_id/" \
        -e "s/adb uninstall $quoted/adb uninstall $app_id/g" \
        -e "s/$quoted/$package/g" \
        -e "s|$template_package_path|$package_path|g" \
        -e "s/$template_name/$name/g" \
        -e "s/$template_slug/$slug/g"
}
for file in $(text_files "$template_slug|$template_name"); do
    rewrite "$file" rename_text
done
# The paths: the sources move to the package's folders, and files named after the app take its name.
git add -A
git ls-files | grep -e "$template_slug" -e "$template_name" | while IFS= read -r old; do
    new=$(printf '%s\n' "$old" | rename_text)
    mkdir -p "$(dirname "$new")"
    mv "$old" "$new"
    # The folders the move emptied.
    dir=$(dirname "$old")
    while [ "$dir" != . ] && rmdir "$dir" 2>/dev/null; do dir=$(dirname "$dir"); done
done

# --- The app's own history --------------------------------------------------------------------------------------------
# The app starts at its first version, without the template's release notes.
printf '%s\n' "# The app version, as literals (ADR-0022). Gradle computes nothing." \
    "# versionCode = MAJOR * 1_000_000 + MINOR * 1_000 + PATCH" "versionName=0.1.0" "versionCode=1000" \
    >version.properties
rm -rf CHANGELOG.md fastlane/metadata/android/*/changelogs

sample=kept
[ "$remove_sample" = 1 ] && sample=removed
cat >.template-version <<EOF
# Written by scripts/init-template.sh. docs/TEMPLATE-UPDATES.md reads it to merge later template versions.
# The template's version, its commit when this project was cloned from it, and its files' tree, which finds that
# commit when the project started from a copy without the template's history.
version=$template_version
commit=$commit
tree=$tree
# The names init gave the project, and the template's names it replaced.
name=$name
package=$package
app_id=$app_id
template_name=$template_name
template_slug=$template_slug
template_package=$template_package
license=$license
sample=$sample
EOF

# --- Clean up, format and commit --------------------------------------------------------------------------------------
rm -rf scripts/templates/init scripts/ci/check-init.sh scripts/init-template.sh

# ktlint orders the imports for the new package, wraps lines for the new names' lengths and drops imports the sample's
# lines needed.
./gradlew --quiet spotlessApply ||
    die "The project is renamed, but formatting it failed (above). Fix: correct what Gradle reports, run" \
        "./gradlew spotlessApply, then commit; or undo everything with git reset --hard and git clean -fd."

git add -A
git commit -q -F - <<EOF
chore: init $name from the template

Package $package, app ID $app_id, license $license, sample $sample. Template version $template_version
(.template-version).
EOF

cat <<EOF

$name is ready, in one commit. Next:
- ./gradlew ciCheck, then run it: ./gradlew :app:desktop:run, or install the Android app.
- Point core:network at your API: NetworkBindings and the GraphQL schema in core/network/build.gradle.kts.
- Replace the icons, app/desktop/packaging/icon.svg and the Android launcher icon in app/android/src/main/res,
  and the store listing in fastlane/metadata.
- Name your GitHub account in MAINTAINERS.md and .github/CODEOWNERS, and set up the repository: docs/CI.md.
- Merge later template versions with git: docs/TEMPLATE-UPDATES.md.
EOF
[ "$remove_sample" = 1 ] && echo "- Commit core/database/schemas after the first build: Room exports version 1 there."
exit 0
