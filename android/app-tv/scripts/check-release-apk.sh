#!/usr/bin/env bash
# Checks what the built release APK actually holds. Usage: check-release-apk.sh [apk [mapping]]
set -euo pipefail

outputs="$(dirname "$0")/../build/outputs"
apk="${1:-$outputs/apk/release/app-tv-release-unsigned.apk}"
mapping="${2:-$outputs/mapping/release/mapping.txt}"
tools="$(printf '%s\n' "${ANDROID_HOME:?}"/build-tools/* | sort -V | tail -n 1)"
scratch="$(mktemp -d)"
trap 'rm -rf "$scratch"' EXIT

failed=0
fail() {
  echo "FAIL: $1" >&2
  failed=1
}

# Dumps go to files so that a failed read stops the script instead of looking like "nothing found".
"$tools/aapt2" dump badging "$apk" >"$scratch/badging"
"$tools/aapt2" dump xmltree "$apk" --file AndroidManifest.xml >"$scratch/manifest"
"$tools/aapt2" dump resources "$apk" >"$scratch/resources"
unzip -Z1 "$apk" >"$scratch/entries"
package="$(sed -n "s/^package: name='\([^']*\)'.*/\1/p" "$scratch/badging")"

check_identity() {
  if grep -q '^application-debuggable' "$scratch/badging"; then
    fail "the APK is debuggable"
  fi
  grep -q "^leanback-launchable-activity: name='dev.octave.tv.MainActivity'" "$scratch/badging" ||
    fail "no TV launcher activity"
  grep -q "uses-feature-not-required: name='android.hardware.touchscreen'" "$scratch/badging" ||
    fail "a touchscreen is required"
}

# A new permission is added here, with the change that needs it.
check_permissions() {
  local unexpected
  sed -n "s/^uses-permission[^:]*: name='\([^']*\)'.*/\1/p" "$scratch/badging" >"$scratch/permissions"
  unexpected="$(grep -vxF -e "$package.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" "$scratch/permissions" || true)"
  [[ -z $unexpected ]] || fail "unexpected permissions: $unexpected"
}

check_exported() {
  local exported
  exported="$(awk '
    $1 == "E:" { element = $2; name = "" }
    /android:name\(/ && name == "" { split($0, quoted, "\""); name = quoted[2] }
    /android:exported\([^)]*\)=true/ { print element, name }
  ' "$scratch/manifest")"
  [[ $exported == "activity dev.octave.tv.MainActivity" ]] ||
    fail "only the launcher activity may be exported, found: $exported"
}

# Writes to $2 the tree of the one XML resource that the manifest attribute $1 names; empty when there is none.
dump_manifest_xml() {
  local id file
  : >"$2"
  id="$(sed -n "s/.*android:$1([^)]*)=@\(0x[0-9a-f]*\).*/\1/p" "$scratch/manifest")"
  [[ -n $id ]] || return 0
  file="$(awk -v id="$id" '
    $1 == "resource" { wanted = ($2 == id) }
    wanted && $2 == "(file)" { print $3 }
  ' "$scratch/resources")"
  [[ -n $file && $file != *$'\n'* ]] || return 0
  "$tools/aapt2" dump xmltree "$apk" --file "$file" >"$2"
}

check_backup() {
  local section domain missing
  grep -q 'android:allowBackup([^)]*)=false' "$scratch/manifest" || fail "backup is not off"

  dump_manifest_xml dataExtractionRules "$scratch/rules"
  if grep -q 'E: include' "$scratch/rules"; then
    fail "the data extraction rules include something"
  fi
  awk '
    $1 == "E:" { element = $2 }
    element == "cloud-backup" || element == "device-transfer" { section = element }
    element == "exclude" && /A: domain=/ { split($0, quoted, "\""); domain = quoted[2] }
    element == "exclude" && /A: path="\."/ { print section, domain }
  ' "$scratch/rules" >"$scratch/excluded"
  for section in cloud-backup device-transfer; do
    for domain in root file database sharedpref external device_root device_file device_database device_sharedpref; do
      echo "$section $domain"
    done
  done >"$scratch/expected"
  missing="$(grep -vxF -f "$scratch/excluded" "$scratch/expected" || true)"
  [[ -z $missing ]] || fail "the data extraction rules do not exclude: $(xargs <<<"$missing")"
}

check_cleartext() {
  dump_manifest_xml networkSecurityConfig "$scratch/network"
  grep -q 'cleartextTrafficPermitted.*false' "$scratch/network" || fail "plain HTTP is not refused"
  if grep -qE 'cleartextTrafficPermitted.*true|E: domain-config' "$scratch/network"; then
    fail "the network security configuration has an exception"
  fi
}

check_native_libraries() {
  local abis library alignments alignment
  "$tools/zipalign" -c -P 16 4 "$apk" || fail "the APK is not zip-aligned for 16 KB pages"

  abis="$(sed -n 's|^lib/\([^/]*\)/.*|\1|p' "$scratch/entries" | sort -u | xargs)"
  [[ -n $abis ]] || return 0
  [[ $abis == "arm64-v8a armeabi-v7a" ]] || fail "the ABIs must be arm64-v8a and armeabi-v7a, found: $abis"
  [[ "$(sed -n 's|^lib/arm64-v8a/||p' "$scratch/entries" | sort)" == "$(sed -n 's|^lib/armeabi-v7a/||p' "$scratch/entries" | sort)" ]] ||
    fail "the two ABIs do not hold the same libraries"

  # 16 KB pages exist on 64-bit devices only.
  sed -n '/^lib\/arm64-v8a\//p' "$scratch/entries" >"$scratch/libraries"
  while read -r library; do
    unzip -p "$apk" "$library" >"$scratch/library.so"
    alignments="$(readelf -lW "$scratch/library.so" | awk '$1 == "LOAD" { print $NF }')"
    [[ -n $alignments ]] || fail "$library has no loadable segment"
    for alignment in $alignments; do
      ((alignment >= 0x4000)) || fail "$library is aligned to $alignment, less than 16 KB"
    done
  done <"$scratch/libraries"
}

# R8 renames classes, so their real names are read from the mapping of this same build.
check_debug_tooling() {
  local map_id apk_ids found
  if grep -q 'DebugProbesKt.bin' "$scratch/entries"; then
    fail "the coroutine debug probes are packaged"
  fi
  if [[ ! -f $mapping ]]; then
    fail "no R8 mapping, so this is not a shrunk release build"
    return
  fi
  unzip -p "$apk" 'classes*.dex' >"$scratch/dex"
  map_id="$(sed -n 's/^# pg_map_id: //p' "$mapping")"
  apk_ids="$(grep -ao '"pg-map-id":"[0-9a-f]*"' "$scratch/dex" | sort -u || true)"
  [[ $apk_ids == "\"pg-map-id\":\"$map_id\"" ]] || fail "the R8 mapping is not from this APK's build"
  found="$(grep -m 3 -E 'androidx\.compose\.ui\.tooling\.([A-Z]|data\.|animation\.)|leakcanary\.|com\.chuckerteam\.|com\.facebook\.(flipper|stetho)\.|okhttp3\.logging\.' "$mapping" || true)"
  [[ -z $found ]] || fail "debug tooling is in the APK: $found"
}

check_identity
check_permissions
check_exported
check_backup
check_cleartext
check_native_libraries
check_debug_tooling

((failed == 0)) || exit 1
echo "Release APK checks passed."
