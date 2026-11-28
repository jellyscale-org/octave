#!/usr/bin/env bash
# Checks what the built Release app actually holds. Needs macOS. Usage: check-release-app.sh <app>
set -euo pipefail

app="${1:?usage: check-release-app.sh <app>}"
scratch="$(mktemp -d)"
trap 'rm -rf "$scratch"' EXIT

failed=0
fail() {
  echo "FAIL: $1" >&2
  failed=1
}

# Dumps go to files so that a failed read stops the script instead of looking like "nothing found".
plutil -convert xml1 -o "$scratch/info.plist" "$app/Info.plist"
executable="$(plutil -extract CFBundleExecutable raw -o - "$app/Info.plist")"
otool -L "$app/$executable" >"$scratch/linked"
find "$app" -mindepth 1 >"$scratch/files"

# A change that needs a transport-security exception changes this check with it.
check_transport_security() {
  if grep -qF '<key>NSAppTransportSecurity</key>' "$scratch/info.plist"; then
    fail "the app loosens App Transport Security"
  fi
}

# No third-party code yet. A Debug build fails here too: it carries debug and preview dylibs.
# Sees embedded code by its name or folder only.
check_embedded_code() {
  local embedded
  embedded="$(grep -E '\.(framework|dylib|xcframework|bundle|appex|xctest)$|/(Frameworks|PlugIns)/.' "$scratch/files" || true)"
  [[ -z $embedded ]] || fail "unexpected embedded code: $embedded"
}

# Statically linked code does not show here.
check_linked_libraries() {
  local foreign test_support
  grep -qF '/usr/lib/libSystem.B.dylib' "$scratch/linked" || fail "could not read the linked libraries"
  foreign="$(awk '/^\t/ { print $1 }' "$scratch/linked" | grep -vE '^(/System/Library/|/usr/lib/)' || true)"
  [[ -z $foreign ]] || fail "linked outside the system: $foreign"
  test_support="$(grep -E 'XCTest|Testing|libViewDebuggerSupport|PreviewsInjection' "$scratch/linked" || true)"
  [[ -z $test_support ]] || fail "debug or test libraries are linked: $test_support"
}

check_transport_security
check_embedded_code
check_linked_libraries

((failed == 0)) || exit 1
echo "Release app checks passed."
