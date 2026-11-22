#!/bin/sh
# Checks that the release APK is reproducible (ADR-0034): builds it a second time, in a copy of the source tree at
# another path and without Gradle's build cache, and compares it with the signed APK given, the way F-Droid verifies a
# release. `./gradlew ciRelease -Pagentfoss.reproducible=true` runs it.
#
#   scripts/ci/reproducible-compare.sh <signed release APK>
#
# Needs apksigcopier (pip install apksigcopier) and apksigner, which the newest Android build tools provide when it
# isn't on the PATH already. Exits 0 when the APKs match.
set -eu

if [ "$#" -ne 1 ] || [ ! -f "$1" ]; then
    echo "usage: $0 <signed release APK>" >&2
    exit 2
fi
first=$(cd "$(dirname "$1")" && pwd)/$(basename "$1")
root=$(cd "$(dirname "$0")/../.." && pwd)

if ! command -v apksigcopier >/dev/null 2>&1; then
    echo "reproducible-compare: apksigcopier is missing. Install it: pip install apksigcopier" >&2
    exit 1
fi
if ! command -v apksigner >/dev/null 2>&1; then
    sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
    tools=$(ls -d "$sdk"/build-tools/*/ 2>/dev/null | sort -V | tail -n 1)
    if [ -z "$sdk" ] || [ ! -x "${tools}apksigner" ]; then
        echo "reproducible-compare: apksigner is missing. Set ANDROID_HOME or put the build tools on the PATH." >&2
        exit 1
    fi
    PATH="${tools%/}:$PATH"
    export PATH
fi

work=$(mktemp -d "${TMPDIR:-/tmp}/agentfoss-reproducible.XXXXXX")
trap 'rm -rf "$work"' EXIT
copy="$work/source"
mkdir "$copy"

# The files Git tracks and the new ones it doesn't ignore: the source as it is now, without any build output.
(cd "$root" && git ls-files -z --cached --others --exclude-standard) | (cd "$root" && xargs -0 cp --parents -t "$copy")
# The SDK path, which Git ignores, when ANDROID_HOME doesn't give it.
[ -f "$root/local.properties" ] && cp "$root/local.properties" "$copy/"

echo "reproducible-compare: building the release again in $copy"
# Unsigned: the compare copies the first APK's signature onto it. The second build mustn't see the first one's outputs
# or its build cache, and it doesn't need the signing secrets.
(cd "$copy" && env -u SIGNING_STORE_FILE -u SIGNING_STORE_PASSWORD -u SIGNING_KEY_ALIAS -u SIGNING_KEY_PASSWORD \
    ./gradlew --no-build-cache --no-configuration-cache -Pagentfoss.reproducible=true :app:android:assembleRelease)

second="$copy/app/android/build/outputs/apk/release/android-release-unsigned.apk"
if apksigcopier compare --unsigned "$first" "$second"; then
    echo "reproducible-compare: the APKs match."
else
    echo "reproducible-compare: the APKs differ. Compare them with diffoscope:" >&2
    echo "  diffoscope '$first' '$second'" >&2
    trap - EXIT
    echo "The second build is kept in $copy" >&2
    exit 1
fi
