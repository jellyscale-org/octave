#!/usr/bin/env bash
# The focus gate: three runs of 500 D-pad presses on one emulator, about 15 minutes. It installs with adb on the
# named emulator only, never through Gradle, which installs on every attached device.
# Usage: focus-gate.sh <emulator serial> [am instrument arguments]
set -euo pipefail

(($# >= 1)) && [[ $1 == emulator-* ]] || {
  echo "usage: focus-gate.sh <emulator serial>; an emulator only" >&2
  exit 1
}
serial="$1"
shift
adb="${ANDROID_HOME:?}/platform-tools/adb"
android="$(cd "$(dirname "$0")/../.." && pwd)"
outputs="$android/app-tv/build/outputs/apk"

"$android/gradlew" -p "$android" :app-tv:assembleDebug :app-tv:assembleDebugAndroidTest
"$adb" -s "$serial" install -r -t "$outputs/debug/app-tv-debug.apk"
"$adb" -s "$serial" install -r -t "$outputs/androidTest/debug/app-tv-debug-androidTest.apk"

# am instrument exits with 0 even when tests fail, so the result is read from its output.
result="$("$adb" -s "$serial" shell am instrument -w "$@" \
  cloud.jellyscale.octave.dogfood.test/androidx.test.runner.AndroidJUnitRunner </dev/null)"
echo "$result"
[[ $result == *$'\nOK ('[1-9]* ]] || exit 1