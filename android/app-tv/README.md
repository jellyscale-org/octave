# Octave for Android TV

## Needs

- JDK 21 or later (Robolectric needs it for API 36)
- Android SDK platform `android-37.1` and build tools 36.0.0, found through `ANDROID_HOME`

`android.yml` builds the whole Android build and is shared (web session). Checks only this app needs go in a workflow file of its own.

## Commands

Run from `android/`:

- `./gradlew check`: lint and unit tests
- `./gradlew verifyRoborazziDebug`: compare screenshots; `recordRoborazziDebug` writes them
- `./gradlew assembleDebug`: debug APK, in `app-tv/build/outputs/apk/debug/`
- `./gradlew assembleRelease`: unsigned release APK, ARM only

After a dependency change, refresh the checksums, review the diff, and commit it:

```sh
./gradlew --write-verification-metadata sha256 clean check verifyRoborazziDebug assembleDebug assembleRelease assembleDebugAndroidTest assembleNonMinifiedRelease assembleBenchmarkRelease
```

The checksums cover Linux's `aapt2` only: a macOS or Windows build needs its own added. Dependabot's Gradle pull requests may need the checksums refreshed by hand (unverified).

## Release checks and installing

Run from `android/`:

- `app-tv/scripts/check-release-apk.sh`: checks the release APK just built; `android-tv.yml` runs it
- `app-tv/scripts/install.sh <serial> <apk>`: the only way to install; a physical device must be a TV and the APK signed, not with a debug key, and not debuggable

Never run Gradle's `installDebug` or `connected*AndroidTest` while any device that is not an emulator is attached: they install on every attached device, past the guard.

The release APK is unsigned. Keep the signing key outside every checkout and sign a copy with the SDK's `apksigner`.

## Test media

`app-tv/scripts/generate-samples.sh` (from `android/`) builds the picture, sound and subtitle samples and checks them with `ffprobe`. It needs Python 3, and `ffmpeg` with libx264, libx265, libsvtav1 and the experimental `dca` encoder. The output, `app-tv/build/test-media/` (about 500 MB), replaced only after a run passes its checks, is ignored by git, and Gradle's `clean` removes it. Never commit media. [The picture and sound plan](../../docs/plans/018-android-tv-picture-sound.md) says what each file is for.

## Tests

The app is still a static screen. The focus gate and the benchmarks run against a harness with synthetic rows (`app-tv/src/harness/`), which is in the debug, `nonMinifiedRelease` and `benchmarkRelease` builds and never in release.

### Focus gate

`app-tv/scripts/focus-gate.sh <emulator serial>`: three runs of 500 D-pad presses, about 6 minutes, on an Android TV emulator of API 34 or later. It fails on wrong, lost or clipped focus. `-e class dev.octave.tv.FocusTest#firstRun` after the serial runs one.

The expected focus comes from `HomeOracle`, which shares nothing with the screens: change it when the intended behaviour changes, never to match what the app does.

### Baseline Profile and benchmarks

The code is in `app-tv/baselineprofile/`. With only the intended device attached (these tasks install on every attached device):

- `./gradlew :app-tv:generateReleaseBaselineProfile`: writes `app-tv/src/release/generated/baselineProfiles/`. None is committed yet.
- `./gradlew :app-tv:baselineprofile:connectedBenchmarkReleaseAndroidTest -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=Macrobenchmark`: cold start and frame times.

An emulator needs `-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=EMULATOR`, and its numbers prove nothing about a device.

## Focus in Compose

Learned on Compose 1.13.0; the harness shows each:

- A lazy list saves only the items on screen when its screen is left. Keep each row's scroll and focused place above the `LazyColumn`.
- `focusRestorer` needs that saved place as its fallback.
- Give every `LazyRow` the full width, or Down from a card far to the right skips a shorter row.
