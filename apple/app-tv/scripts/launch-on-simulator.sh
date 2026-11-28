#!/usr/bin/env bash
# Starts the app on a fresh Apple TV simulator, checks it stays running and takes a screenshot.
# Needs macOS with Xcode. Usage: launch-on-simulator.sh <simulator app> <screenshot.png>
set -euo pipefail

app="${1:?usage: launch-on-simulator.sh <simulator app> <screenshot.png>}"
screenshot="${2:?usage: launch-on-simulator.sh <simulator app> <screenshot.png>}"
device_type="com.apple.CoreSimulator.SimDeviceType.Apple-TV-4K-3rd-generation-1080p"
runtime="com.apple.CoreSimulator.SimRuntime.tvOS-26-5"
bundle_id="$(plutil -extract CFBundleIdentifier raw -o - "$app/Info.plist")"

# Its own simulator, so it never touches one that someone else is using.
simulator="$(xcrun simctl create octave-launch-check "$device_type" "$runtime")"
jobs="$(mktemp)"
trap 'xcrun simctl delete "$simulator"; rm -f "$jobs"' EXIT

xcrun simctl bootstatus "$simulator" -b
xcrun simctl install "$simulator" "$app"
xcrun simctl launch "$simulator" "$bundle_id"
sleep 10

# Columns are PID, status and label. A job with no live process shows "-" as its PID.
xcrun simctl spawn "$simulator" launchctl list >"$jobs"
if ! awk -v label="UIKitApplication:$bundle_id[" '$1 ~ /^[0-9]+$/ && index($3, label) == 1 { found = 1 } END { exit !found }' "$jobs"; then
  echo "FAIL: the app is not running 10 s after launch" >&2
  exit 1
fi

xcrun simctl io "$simulator" screenshot "$screenshot"
