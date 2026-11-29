# Octave for Android TV

## Needs

- JDK 21 or later (Robolectric needs it for API 36)
- Android SDK platform `android-37.1` and build tools 36.0.0, found through `ANDROID_HOME`

`android-tv.yml` (this app's, TV session) runs this app's lint, unit tests, screenshot check, builds and release APK check; `android.yml` (shared, web session) builds shared Android code.

## Commands

Run from `android/`:

- `./gradlew check`: lint and unit tests
- `./gradlew verifyRoborazziDebug`: compare screenshots; `recordRoborazziDebug` writes them
- `./gradlew assembleDebug`: debug APK, in `app-tv/build/outputs/apk/debug/`
- `./gradlew assembleRelease`: unsigned release APK, ARM only

After a dependency change, refresh the checksums, review the diff, and commit it:

```sh
./gradlew --write-verification-metadata sha256 clean check verifyRoborazziDebug assembleDebug assembleRelease assembleLab assembleDebugAndroidTest assembleNonMinifiedRelease assembleBenchmarkRelease
```

The checksums cover Linux's `aapt2` only: a macOS or Windows build needs its own added. Dependabot's Gradle pull requests may need the checksums refreshed by hand (unverified).

## Release checks and installing

Run from `android/`:

- `app-tv/scripts/check-release-apk.sh`: checks the release APK just built; `android-tv.yml` runs it
- `app-tv/scripts/install.sh <serial> <apk>`: the only way to install; a physical device must be a TV and the APK signed, not with a debug key, and not debuggable

Never run Gradle's `installDebug`, `installLab` or `connected*AndroidTest` while any device that is not an emulator is attached: they install on every attached device, past the guard. Every connected Gradle command must start with `ANDROID_SERIAL=emulator-NNNN`, using your own emulator's serial, so it cannot target another device. Never run a connected task without it.

The release APK is unsigned. Keep the signing key outside every checkout and sign a copy with the SDK's `apksigner`.

## Format lab

A developer tool for [the picture and sound tests](../../docs/plans/018-android-tv-picture-sound.md): the `lab` build type (`src/lab/`), installed beside the app as `cloud.jellyscale.octave.dogfood.lab`. It is not debuggable, asks for no `INTERNET` permission and is never part of release.

To sign it, set `OCTAVE_SIGNING_PROPERTIES` to the absolute path of a Java properties file outside every checkout that holds `storeFile` (absolute, or relative to the file), `storePassword`, `keyAlias` and `keyPassword`. Then, from `android/`:

- `./gradlew --no-configuration-cache :app-tv:assembleLab`: APK in `app-tv/build/outputs/apk/lab/`. Without the variable it is unsigned (`app-tv-lab-unsigned.apk`), which no device installs; `install.sh` refuses it on a physical TV. With the variable set, the lab is not packaged if the flag is missing (Gradle's configuration cache, in the checkout, would hold the passwords), if the file is incomplete, or if it or the key is inside a checkout. A wrong password or alias fails with Gradle's own message, which names the key file, so do not post that log.
- `app-tv/scripts/install.sh <serial> app-tv/build/outputs/apk/lab/app-tv-lab.apk`

The launcher shows it as "Octave lab", with a LAB banner.

Open the lab once, so that it creates its `test-media` folder, then copy files to `/sdcard/Android/data/cloud.jellyscale.octave.dogfood.lab/files/test-media/` and return to it. Select plays a file, then pauses and resumes it; Left and Right seek 10 s; Up hides or shows the facts; Back returns to the list.

## Test media

`app-tv/scripts/generate-samples.sh` (from `android/`) builds the picture, sound and subtitle samples and checks them with `ffprobe`. It needs Python 3, and `ffmpeg` with libx264, libx265, libsvtav1 and the experimental `dca` encoder. The output, `app-tv/build/test-media/` (about 500 MB), replaced only after a run passes its checks, is ignored by git, and Gradle's `clean` removes it. Never commit media. [The picture and sound plan](../../docs/plans/018-android-tv-picture-sound.md) says what each file is for.

## Tests

`./gradlew check` runs Home's remote-control tests on a simulated 1080p TV (Robolectric). Every run also draws Home to `app-tv/build/screenshots/` (default, above default and large text) for a person to look at. Nothing is compared yet: no reference picture is committed until the owner approves the screen. Home shows invented content from `sample/SampleHomeData.kt`.

The focus gate below is still a spike on a synthetic harness with synthetic rows (`app-tv/src/harness/`), which is in the debug, `nonMinifiedRelease` and `benchmarkRelease` builds and never in release. The real app's focus gate is **NOT met**: nothing here proves real Home focus works. When the real Home exists, the focus test must move onto it.

### Focus gate

`app-tv/scripts/focus-gate.sh <emulator serial>`: three runs of at least 500 individually checked single D-pad taps, about 25 minutes, on an Android TV emulator of API 34 or later. Held keys and bursts are extra on top, not counted. It fails on wrong, lost, clipped or invisible focus, including a screenshot in which any of the focus ring's four edges is not white; an immediate check after each single tap, other than Select and Back, fails if focus disappears. Burst keys are sent back to back with nothing read between them, and are checked after the burst. The script refuses any serial that is not `emulator-NNNN` and any device that does not report itself as an emulator. A run without extra arguments reports exactly `OK (3 tests)`; a filtered run is **not the gate**. `-e class dev.octave.tv.FocusTest#firstRun` after the serial runs one.

The expected focus comes from `HomeOracle`, which shares nothing with the screens: change it when the intended behaviour changes, never to match what the app does.

### Baseline Profile and benchmarks

The code is in `app-tv/baselineprofile/`. With only your own emulator attached (these tasks install on every attached device):

- `ANDROID_SERIAL=emulator-NNNN ./gradlew :app-tv:generateReleaseBaselineProfile`: writes `app-tv/src/release/generated/baselineProfiles/`. None is committed yet.
- `ANDROID_SERIAL=emulator-NNNN ./gradlew :app-tv:baselineprofile:connectedBenchmarkReleaseAndroidTest -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=Macrobenchmark`: cold start and frame times.

An emulator needs `-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=EMULATOR`, and its numbers prove nothing about a device.

## Focus in Compose

Learned on Compose 1.13.0; the harness shows each:

- A lazy list saves only the items on screen when its screen is left. Keep each row's scroll and focused place above the `LazyColumn`.
- `focusRestorer` needs that saved place as its fallback.
- Give every `LazyRow` the full width, or Down from a card far to the right skips a shorter row.
