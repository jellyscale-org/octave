#!/usr/bin/env bash
# Starts the app on a fresh Apple TV simulator, checks it stays running and takes a screenshot.
# Needs macOS with Xcode. Usage: launch-on-simulator.sh <simulator app> <screenshot.png>
set -euo pipefail

app="${1:?usage: launch-on-simulator.sh <simulator app> <screenshot.png>}"
screenshot="${2:?usage: launch-on-simulator.sh <simulator app> <screenshot.png>}"
device_type="com.apple.CoreSimulator.SimDeviceType.Apple-TV-4K-3rd-generation-1080p"
bundle_id="$(plutil -extract CFBundleIdentifier raw -o - "$app/Info.plist")"

# Its own simulator, so it never touches one that someone else is using.
simulator="$(xcrun simctl create octave-launch-check "$device_type")"
trap 'xcrun simctl delete "$simulator"' EXIT

xcrun simctl bootstatus "$simulator" -b
xcrun simctl install "$simulator" "$app"
xcrun simctl launch "$simulator" "$bundle_id"
sleep 10

# A crash at start removes the app from the simulator's process list.
running="$(xcrun simctl spawn "$simulator" launchctl list)"
if ! grep -qF "UIKitApplication:$bundle_id" <<<"$running"; then
  echo "FAIL: the app is not running 10 s after launch" >&2
  exit 1
fi

xcrun simctl io "$simulator" screenshot "$screenshot"
