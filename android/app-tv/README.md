# Octave for Android TV

## Needs

- JDK 17
- Android SDK platform `android-37.1` and build tools 36.0.0, found through `ANDROID_HOME`

## Commands

Run from `android/`:

- `./gradlew check`: lint and unit tests
- `./gradlew assembleDebug`: debug APK, in `app-tv/build/outputs/apk/debug/`
- `./gradlew assembleRelease`: unsigned release APK, ARM only

After a dependency change, refresh the checksums, review the diff, and commit it:

```sh
./gradlew --write-verification-metadata sha256 clean check assembleDebug assembleRelease
```

## Tests

There are none: the app has no behaviour of its own yet. The change that adds the first behaviour adds its test and the test dependencies.
