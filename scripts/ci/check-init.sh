#!/bin/sh
# Proves that scripts/init-template.sh can't rot (ADR-0025). In a copy of the repository it first checks that init
# refuses what it can't do and leaves the copy as it was. Then it runs init one way and checks the commit it made:
#
#   remove  --remove-sample --license gpl3 --app-id, with a name and a package as long as init takes
#   keep    the sample kept, the license kept, the app ID taken from the package
#
# and runs `./gradlew ciCheck ciAssemble` on the result, which must be green with no edits.
#
#   scripts/ci/check-init.sh remove|keep [Gradle arguments]
#
# The working tree isn't touched. KEEP=1 keeps the copy for a look afterwards; CHECK_INIT_GRADLE=0 skips Gradle.
set -eu

mode=${1:-}
case $mode in
    remove | keep) shift ;;
    *)
        echo "Usage: scripts/ci/check-init.sh remove|keep [Gradle arguments]" >&2
        exit 2
        ;;
esac

repo=$(cd "$(dirname "$0")/../.." && pwd)
work=$(mktemp -d "${TMPDIR:-/tmp}/check-init.XXXXXX")
cleanup() { if [ "${KEEP:-0}" = 1 ]; then echo "Kept $work"; else rm -rf "$work"; fi; }
trap cleanup EXIT

# The tracked and new files, as a commit of the working tree would hold them.
(cd "$repo" && git ls-files -z --cached --others --exclude-standard) |
    (cd "$repo" && xargs -0 tar -cf - --) | tar -xf - -C "$work"
[ -f "$repo/local.properties" ] && cp "$repo/local.properties" "$work/"
cd "$work"

git init -q
git config user.name check-init
git config user.email check-init@localhost
git config commit.gpgsign false

# Until the repository carries its REUSE data (ticket 23), a stand-in shows what the license swap does to it: an MIT
# LICENSE, LICENSES/MIT.txt, a REUSE.toml and an SPDX header. `reuse lint` only runs on the real data.
reuse_real=1
if [ ! -f REUSE.toml ]; then
    reuse_real=0
    printf 'MIT License\n' >LICENSE
    mkdir -p LICENSES
    printf 'MIT License\n' >LICENSES/MIT.txt
    printf '%s\n' 'version = 1' '' '[[annotations]]' 'path = "**"' 'SPDX-FileCopyrightText = "The authors"' \
        'SPDX-License-Identifier = "MIT"' >REUSE.toml
    printf '# SPDX-License-Identifier: MIT\n' >>scripts/new-feature.sh
fi

git add -A
git commit -q -m snapshot
snapshot=$(git rev-parse HEAD)

failures=0
fail() { echo "FAIL  $*"; failures=$((failures + 1)); }

# refuse <text the message must contain> <arguments…>: init must exit with an error that says so, and change nothing.
refuse() {
    expected=$1
    shift
    if scripts/init-template.sh "$@" >.refused 2>&1; then
        fail "init-template.sh $* was accepted; it must be refused with '$expected'."
    elif ! grep -qF -- "$expected" .refused; then
        fail "init-template.sh $* was refused without '$expected':"
        cat .refused
    fi
    rm -f .refused
    if [ -n "$(git status --porcelain)" ] || [ "$(git rev-parse HEAD)" != "$snapshot" ]; then
        fail "init-template.sh $* changed the repository although it was refused:"
        git status --porcelain
        git reset -q --hard "$snapshot" && git clean -qfd
    fi
}

refuse "Usage: scripts/init-template.sh --name <Name> --package <package>"
refuse "Usage: scripts/init-template.sh --name <Name> --package <package>" --name Notes
refuse "Unknown option --bogus" --name Notes --package org.example.notes --bogus
refuse "The name 'notes' isn't PascalCase" --name notes --package org.example.notes
refuse "The name 'My Notes' isn't PascalCase" --name "My Notes" --package org.example.notes
refuse "The name 'ExtraLongApplicationName' isn't PascalCase" \
    --name ExtraLongApplicationName --package org.example.notes
refuse "The package 'notes' isn't" --name Notes --package notes
refuse "The package 'org.Example.notes' isn't" --name Notes --package org.Example.notes
refuse "The package 'org.example.package' uses the keyword 'package'" --name Notes --package org.example.package
refuse "The package 'org.example.new' uses the keyword 'new'" --name Notes --package org.example.new
refuse "The package 'org.example.averyveryverylongcompanyname.notes' is longer than 40" \
    --name Notes --package org.example.averyveryverylongcompanyname.notes
refuse "The app ID '1org.notes' isn't" --name Notes --package org.example.notes --app-id 1org.notes
refuse "'org.agentfoss.notes' holds the template's name" --name Notes --package org.agentfoss.notes
refuse "Unknown license 'apache'" --name Notes --package org.example.notes --license apache
# A dirty working tree: init's commit would take in changes that aren't init's.
touch untracked.txt
if scripts/init-template.sh --name Notes --package org.example.notes >.refused 2>&1; then
    fail "init-template.sh ran on a working tree with changes; it must be refused."
elif ! grep -qF "The working tree has changes" .refused; then
    fail "init-template.sh on a dirty working tree was refused without 'The working tree has changes':"
    cat .refused
fi
rm -f untracked.txt .refused
if [ -n "$(git status --porcelain)" ] || [ "$(git rev-parse HEAD)" != "$snapshot" ]; then
    fail "init-template.sh changed a dirty working tree although it was refused."
    git reset -q --hard "$snapshot" && git clean -qfd
fi

if [ "$mode" = remove ]; then
    name=ExtraLongAppNameHere
    package=org.example.averyverylongcompany.myapp12
    app_id=org.example.appid.different
    slug=extralongappnamehere
    scripts/init-template.sh --name "$name" --package "$package" --app-id "$app_id" --license gpl3 --remove-sample
else
    name=Notes
    package=org.example.notes
    app_id=$package
    slug=notes
    scripts/init-template.sh --name "$name" --package "$package"
fi
package_path=$(printf '%s' "$package" | tr . /)

# has <file> <fixed text>: the file holds the text.
has() { grep -qF -- "$2" "$1" 2>/dev/null || fail "$1 doesn't hold '$2'."; }
# gone <path>: the path no longer exists.
gone() { [ ! -e "$1" ] || fail "$1 is still there."; }

# One signed-off commit on top, and nothing left over.
commits=$(git rev-list --count "$snapshot"..HEAD)
[ "$commits" = 1 ] || fail "init made $commits commits, not 1."
git log -1 --format=%B | grep -q "^Signed-off-by: check-init <check-init@localhost>$" ||
    fail "The init commit isn't signed off."
subject=$(git log -1 --format=%s)
[ "$subject" = "chore: init $name from the template" ] || fail "The init commit's subject is '$subject'."
[ -z "$(git status --porcelain)" ] || { fail "init left changes outside its commit:"; git status --porcelain; }
gone scripts/init-template.sh
gone scripts/ci/check-init.sh
gone scripts/templates/init
grep -q "check-init" .github/workflows/verify.yml && fail "verify.yml still runs check-init.sh."

# No trace of the template's names or of the markers, in paths or in text. .template-version names them on purpose.
leftover=$(git ls-files | grep -i -e agentfoss -e com/example/agentfoss || true)
[ -z "$leftover" ] || fail "Paths still carry the template's names: $leftover"
leftover=$(git grep -I -l -i -e agentfoss -- ':!.template-version' || true)
[ -z "$leftover" ] || fail "Files still carry the template's names: $leftover"
leftover=$(git grep -I -l -E -e "(sample|template):(begin|end|else)" || true)
[ -z "$leftover" ] || fail "Files still carry init's markers: $leftover"

# The identity.
has build-logic/convention/src/main/kotlin/$package_path/buildlogic/ProjectExt.kt "BASE_PACKAGE = \"$package\""
has build-logic/convention/src/main/kotlin/$package_path/buildlogic/ProjectExt.kt "APPLICATION_ID = \"$app_id\""
has .maestro/smoke.yaml "appId: $app_id"
has baselineprofile/src/main/kotlin/$package_path/baselineprofile/AppJourney.kt "APP_PACKAGE = \"$app_id\""
has app/android/src/main/res/values/strings.xml "<string name=\"app_name\">$name</string>"
has app/shared/src/jvmMain/kotlin/$package_path/app/shared/DesktopShell.kt "WINDOW_TITLE = \"$name\""
has build-logic/convention/src/main/kotlin/$package_path/buildlogic/DesktopPackaging.kt "DESKTOP_APP_NAME = \"$name\""
has build-logic/convention/src/main/kotlin/$package_path/buildlogic/DesktopPackaging.kt "LINUX_PACKAGE_NAME = \"$slug\""
has app/desktop/src/main/resources/$slug.png ""
has settings.gradle.kts "rootProject.name = \"$name\""
has fastlane/metadata/android/en-US/title.txt "$name"

# The record of the template version.
has .template-version "name=$name"
has .template-version "package=$package"
has .template-version "app_id=$app_id"
has .template-version "template_package=com.example.agentfoss"
has .template-version "commit=$snapshot"
has .template-version "tree=$(git rev-parse "$snapshot^{tree}")"

if [ "$mode" = remove ]; then
    gone features/characters
    gone core/database/schemas
    grep -q characters settings.gradle.kts app/shared/build.gradle.kts && fail "The build still includes the sample."
    has .template-version "sample=removed"
    has .template-version "license=gpl3"
    has fastlane/metadata/android/en-US/short_description.txt "$name"
    grep -q "Rick" fastlane/metadata/android/en-US/full_description.txt &&
        fail "The store listing still describes the sample."
    # The license swap.
    head -1 LICENSE | grep -q "GNU GENERAL PUBLIC LICENSE" || fail "LICENSE isn't the GPL."
    gone LICENSES/MIT.txt
    has LICENSES/GPL-3.0-or-later.txt "GNU GENERAL PUBLIC LICENSE"
    has REUSE.toml 'SPDX-License-Identifier = "GPL-3.0-or-later"'
    has scripts/new-feature.sh "SPDX-License-Identifier: GPL-3.0-or-later"
    has build-logic/convention/src/main/kotlin/$package_path/buildlogic/DesktopPackaging.kt \
        'rpmLicenseType = "GPL-3.0-or-later"'
    leftover=$(git grep -I -l -E -e 'SPDX-License-Identifier( =|:) "?MIT([^-.+A-Za-z0-9]|$)' || true)
    [ -z "$leftover" ] || fail "Files are still MIT-licensed: $leftover"
else
    has features/characters/api/build.gradle.kts ""
    has settings.gradle.kts ":features:characters:api"
    has .template-version "sample=kept"
    has .template-version "license=mit"
    has LICENSE "MIT License"
    has build-logic/convention/src/main/kotlin/$package_path/buildlogic/DesktopPackaging.kt 'rpmLicenseType = "MIT"'
fi

if [ "$reuse_real" = 1 ]; then
    if command -v reuse >/dev/null; then
        reuse lint || fail "reuse lint fails after init."
    elif command -v docker >/dev/null; then
        docker run --rm -v "$PWD":/data fsfe/reuse lint || fail "reuse lint fails after init."
    else
        echo "reuse lint skipped: neither reuse nor docker is installed."
    fi
fi

if [ "$failures" -ne 0 ]; then
    echo "$failures check(s) of init failed."
    exit 1
fi
echo "init's commit holds what it should."

[ "${CHECK_INIT_GRADLE:-1}" = 0 ] && exit 0

./gradlew ciCheck ciAssemble "$@"

# The APK carries the app ID, and the desktop app folder and its start script the name.
metadata=app/android/build/outputs/apk/release/output-metadata.json
grep -q "\"applicationId\": \"$app_id\"" "$metadata" || { echo "FAIL  The APK's app ID isn't $app_id."; exit 1; }
[ -x "app/desktop/build/compose/binaries/main-release/app/$name/bin/$name" ] ||
    { echo "FAIL  The desktop app folder has no bin/$name."; exit 1; }
echo "init gave a green build: $name, $package, $app_id."
