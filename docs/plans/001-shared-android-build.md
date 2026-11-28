# 001: The shared Android build

Platform: shared.

## Goal

`android/` builds, with one module, `app-tv`, so Android TV work can start. Other modules arrive with their first code.

## Done when

- `./gradlew check assembleDebug assembleRelease` passes locally and in `.github/workflows/android.yml`.
- The app shows its name on a static screen. It has no network code or permission.

## Ownership

- Shared (web session): `android/` build files, `gradle/`, every library module, and `.github/workflows/android.yml`, which builds the whole Android build.
- Android TV: `android/app-tv/` only, including its build file. It asks the web session for a new dependency or shared version, and adds checks of its own in its own workflow file if it needs them.

## Choices

- `minSdk` 24, `targetSdk` 36, `compileSdk` 37.1. Google Play requires API 34 or later of TV apps ([target API requirements](https://developer.android.com/google/play/requirements/target-sdk), read 2026-11-28). Revisit `targetSdk` 37 with the first network code.
- Android Gradle Plugin 9.3 and Gradle 9.7, not the newest: [Kotlin's compatibility table](https://kotlinlang.org/docs/gradle-configure-project.html) lists Kotlin 2.4.21 as fully supported up to AGP 9.3.1 and Gradle 9.7.0. We take the latest patch of each of those lines.
- Release builds are shrunk by R8 and carry `arm64-v8a` and `armeabi-v7a` only; debug builds also run on x86 emulators.
- Compose Foundation only; no Material or TV component library.
- The application id `cloud.jellyscale.octave.dogfood` is provisional until the owner decides distribution.

## Dependency record, checked 2026-11-28

| Dependency | Version (published) | Source of the version | Maintenance | Licence |
|---|---|---|---|---|
| Android Gradle Plugin | 9.3.3 (2026-09-17) | Google Maven | 9.5.3 is newer; the line is current | Apache-2.0 |
| Kotlin and its Compose compiler plugin | 2.4.21 (2026-10-08) | Maven Central | `JetBrains/kotlin` pushed 2026-11-28 | Apache-2.0 |
| Compose BOM (Foundation 1.13.0) | 2026.11.01 (2026-11) | Google Maven | `androidx/androidx` pushed 2026-11-27 | Apache-2.0 |
| Activity Compose | 1.13.0 (2026-03-11) | Google Maven | same repository; latest stable | Apache-2.0 |
| Gradle and wrapper | 9.7.1 (2026-08-19) | services.gradle.org; checksums matched | `gradle/gradle` pushed 2026-11-28 | Apache-2.0 |
| `actions/checkout` | v7.0.1 | GitHub releases | not archived, pushed 2026-10-17 | MIT |
| `actions/setup-java` | v6.3.0 (2026-11-14) | GitHub releases | not archived, pushed 2026-11-20 | MIT |
| `gradle/actions` (wrapper validation) | v6.4.1 (2026-10-28) | GitHub releases | not archived, pushed 2026-11-28 | mixed; used in CI only, not shipped |

Checksums for every resolved artifact are in `android/gradle/verification-metadata.xml`, recorded on first download; signatures are not verified.

## Open

- Data-extraction rules and an explicit no-cleartext setting must land before the first network or credential code.
- An app Baseline Profile needs a device; only the libraries' profiles are packaged.
- Nothing has run on an emulator or device.
- The launcher banner and screen are placeholders until designed.
