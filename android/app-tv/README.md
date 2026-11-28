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

None yet: the app is a static screen.
