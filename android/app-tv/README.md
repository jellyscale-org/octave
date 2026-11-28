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

## Tests

None yet: the app is a static screen.
