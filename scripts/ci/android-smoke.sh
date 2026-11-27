#!/bin/sh
# The Android smoke test (ADR-0060): installs the minified release APK on the connected device or emulator and runs
# the Maestro flow .maestro/smoke.yaml on it. It fails when R8 removed something that serialization or the dependency
# graph needs, which no test on the JVM can see. `./gradlew ciSmoke` builds the APK and runs it.
#
#   scripts/ci/android-smoke.sh <release APK, or the folder that holds it> <work folder>
#
# An unsigned APK, as a build without the SIGNING_* variables makes, is signed in a copy with a throwaway key that is
# kept in the work folder, so no secret is needed. The work folder also gets Maestro's JUnit report, its screenshots
# and logs, and the device's crash log after a failure.
#
# Needs: adb and apksigner (from ANDROID_HOME when they aren't on the PATH), keytool (from the JDK), and Maestro
# (from ~/.maestro/bin when it isn't on the PATH; docs/RELEASING.md says which version). With more than one device
# connected, ANDROID_SERIAL picks one. A failed flow is run once more (SMOKE_ATTEMPTS, default 2), since it calls the
# live API. Maestro's analytics are turned off (ADR-0018).
set -eu

if [ "$#" -ne 2 ] || [ ! -e "$1" ]; then
    echo "usage: $0 <release APK, or the folder that holds it> <work folder>" >&2
    exit 2
fi
root=$(cd "$(dirname "$0")/../.." && pwd)
flow="$root/.maestro/smoke.yaml"
apk=$1
if [ -d "$apk" ]; then
    apk=$(find "$apk" -maxdepth 1 -name '*.apk' | head -n 1)
    [ -n "$apk" ] || { echo "android-smoke: there is no APK in $1." >&2; exit 2; }
fi
work=$2
mkdir -p "$work"
app_id=$(sed -n 's/^appId: *//p' "$flow")

sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
if ! command -v adb >/dev/null 2>&1 && [ -x "$sdk/platform-tools/adb" ]; then
    PATH="$sdk/platform-tools:$PATH"
fi
if ! command -v apksigner >/dev/null 2>&1; then
    # The build tools' folders are named by version; the glob lists them oldest first.
    for dir in "$sdk"/build-tools/*/; do
        [ -x "${dir}apksigner" ] && tools=${dir%/}
    done
    [ -n "${tools:-}" ] && PATH="$tools:$PATH"
fi
if ! command -v maestro >/dev/null 2>&1 && [ -x "$HOME/.maestro/bin/maestro" ]; then
    PATH="$HOME/.maestro/bin:$PATH"
fi
export PATH
for tool in adb apksigner keytool maestro; do
    if ! command -v "$tool" >/dev/null 2>&1; then
        echo "android-smoke: $tool is missing. Set ANDROID_HOME, install a JDK or Maestro, or put it on the PATH." >&2
        exit 1
    fi
done

if ! apksigner verify "$apk" >/dev/null 2>&1; then
    key="$work/smoke-key.p12"
    if [ ! -f "$key" ]; then
        keytool -genkeypair -storetype PKCS12 -keystore "$key" -storepass smoketest -alias smoke -keyalg RSA \
            -keysize 2048 -validity 3650 -dname "CN=AgentFoss smoke test" >/dev/null 2>&1
    fi
    signed="$work/$(basename "$apk" .apk)-smoke.apk"
    apksigner sign --ks "$key" --ks-pass pass:smoketest --out "$signed" "$apk"
    echo "android-smoke: signed a copy of the unsigned APK with the throwaway key in $key"
    apk=$signed
fi

echo "android-smoke: installing $apk"
if ! adb install -r "$apk"; then
    echo "android-smoke: the APK could not be installed. If $app_id is already installed with another key, such as" \
        "a release from elsewhere, remove it first: adb uninstall $app_id" >&2
    exit 1
fi

adb logcat -b crash -c >/dev/null 2>&1 || true
export MAESTRO_CLI_NO_ANALYTICS=1 MAESTRO_CLI_ANALYSIS_NOTIFICATION_DISABLED=true
device=
[ -n "${ANDROID_SERIAL:-}" ] && device="--device=$ANDROID_SERIAL"
# A second attempt rides out a hiccup of the live API, such as a 5xx. R8 breaks the app the same way every time, so a
# missing keep rule still fails both.
attempts=${SMOKE_ATTEMPTS:-2}
attempt=1
while :; do
    rm -rf "$work/maestro/attempt-$attempt"
    # shellcheck disable=SC2086 # $device is empty or one argument.
    if maestro $device test --format junit --output "$work/report.xml" \
        --test-output-dir "$work/maestro/attempt-$attempt" "$flow"; then
        echo "android-smoke: the minified app passed the smoke flow (attempt $attempt of $attempts)."
        exit 0
    fi
    [ "$attempt" -lt "$attempts" ] || break
    attempt=$((attempt + 1))
    echo "android-smoke: the flow failed; trying again (attempt $attempt of $attempts)." >&2
done
adb logcat -b crash -d >"$work/crash.log" 2>&1 || true
echo "android-smoke: the minified app failed the smoke flow. Look at the screenshots in $work/maestro and the crash" \
    "in $work/crash.log; retrace it with the R8 mapping in app/android/build/outputs/mapping/release/mapping.txt." \
    "A class that R8 renamed or removed needs a keep rule, best from the library that owns it. If the screenshots" \
    "show the API failing instead, run it on the bundled sample: ./gradlew ciSmoke -Pagentfoss.sample.offline=true." \
    "Why: docs/adr/0060-minified-smoke-test.md" >&2
exit 1
