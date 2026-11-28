#!/usr/bin/env bash
# The focus gate: three runs of at least 500 checked single taps on one emulator, about 25 minutes.
# Installs with adb on the named emulator only, never through Gradle, which installs on every attached device.
# Usage: focus-gate.sh <emulator serial> [am instrument arguments]
set -euo pipefail

refuse() {
  echo "Not the focus gate: $1" >&2
  exit 1
}

has_line() {
  [[ $'\n'$1$'\n' == *$'\n'"$2"$'\n'* ]]
}

(($# >= 1)) || refuse "usage: focus-gate.sh <emulator serial> [am instrument arguments]"
[[ $1 =~ ^emulator-[0-9]+$ ]] || refuse "the serial must be emulator-NNNN"
serial="$1"
shift
extra_args=$#
adb="${ANDROID_HOME:?}/platform-tools/adb"
android="$(cd "$(dirname "$0")/../.." && pwd)"
outputs="$android/app-tv/build/outputs/apk"

marks="$("$adb" -s "$serial" shell 'getprop ro.boot.qemu; getprop ro.kernel.qemu' </dev/null | tr -d '\r')" ||
  refuse "the device cannot be read"
has_line "$marks" 1 || refuse "the device does not report itself as an emulator"

"$android/gradlew" -p "$android" :app-tv:assembleDebug :app-tv:assembleDebugAndroidTest
"$adb" -s "$serial" install -r -t "$outputs/debug/app-tv-debug.apk"
"$adb" -s "$serial" install -r -t "$outputs/androidTest/debug/app-tv-debug-androidTest.apk"

# am instrument exits with 0 even when tests fail, so the result is read from its output.
# Read even a failed run's output: adb can exit non-zero without saying why on stdout.
result="$("$adb" -s "$serial" shell am instrument -w "$@" \
  cloud.jellyscale.octave.dogfood.test/androidx.test.runner.AndroidJUnitRunner </dev/null 2>&1 | tr -d '\r')" || true
echo "$result"
if ((extra_args == 0)); then
  has_line "$result" 'OK (3 tests)' || refuse "the full gate must report OK (3 tests)"
else
  echo "Filtered run: not the gate." >&2
  [[ $result == *$'\nOK ('[1-9]* ]] || refuse "the filtered run did not pass"
fi
