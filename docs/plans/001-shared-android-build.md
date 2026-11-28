# 001: The shared Android build

Platform: shared.

## Goal

`android/` builds, with `app-tv` and `:app-tv:baselineprofile`, so Android TV work can start. Other modules arrive with their first code.

## Done when

- `./gradlew check assembleDebug assembleRelease verifyRoborazziDebug` passes locally and in `.github/workflows/android.yml`.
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

### Test, app and performance dependencies (Android TV, #408), checked 2026-11-28

Dates are Google Maven's or Maven Central's `Last-Modified` for the POM; licences are the POM's. Repository state is from the GitHub API.

| Dependency | Version (published) | Maintenance | Licence |
|---|---|---|---|
| Navigation 3 (`runtime`, `ui`) | 1.2.2 (2026-11-19) | `androidx/androidx` pushed 2026-11-27 | Apache-2.0 |
| Lifecycle (`runtime-compose`, `viewmodel-compose`, `viewmodel-navigation3`) | 2.11.1 (2026-11-19) | same repository | Apache-2.0 |
| DataStore Preferences | 1.3.0 (2026-10-21) | same repository | Apache-2.0, except `datastore-preferences-external-protobuf` 1.3.0, which is BSD-3-Clause (POM); its licence text is in the APK, without a copyright line |
| Okio, brought in by DataStore | 3.17.0 | `lysine-dev/okio` (was `square/okio`) pushed 2026-11-28, not archived | Apache-2.0 |
| `profileinstaller` | 1.4.1 (2024-10-02) | same repository; latest stable | Apache-2.0 |
| Macrobenchmark and the Baseline Profile Gradle plugin | 1.5.0 (2026-09-09) | same repository | Apache-2.0 |
| Compose UI test (`junit4`, `manifest`) | from the Compose BOM (1.13.0) | same repository | Apache-2.0 |
| AndroidX Test `runner`; `ext:junit` | 1.7.0; 1.3.0 (2025-07-30) | `android/android-test` pushed 2026-11-27; latest stable | Apache-2.0 |
| JUnit 4, tests only | 4.13.2 (2021-02-13) | [maintenance mode](https://github.com/junit-team/junit4#readme): critical and security fixes only | **EPL-1.0** |
| Robolectric, tests only | 4.18.1 (2026-11-18) | `robolectric/robolectric` pushed 2026-11-28 | MIT |
| Roborazzi and its Gradle plugin, tests only | 1.79.0 (2026-11-12) | `takahirom/roborazzi` pushed 2026-11-24 | Apache-2.0 |

- JUnit 4's EPL-1.0 is [not compatible with the GPL](https://www.gnu.org/licenses/license-list.html#EPL). It is here because the AndroidX test runner, Compose UI test and Robolectric tests are built on it. It is in test builds only, which are not distributed.
- Screenshots use Roborazzi. Google says its [standalone screenshot plugin is no longer maintained](https://developer.android.com/studio/preview/compose-screenshot-testing); the replacement is experimental and needs AGP 9.5 or later.
- Robolectric needs [Java 21 for API 36](https://robolectric.org/compatibility_table/), so CI runs on 21.
- `:app-tv:baselineprofile` is included with only its build file, so that its dependencies have checksums; the TV session writes its code.

### QR code encoder (Android TV sign-in, #421), checked 2026-11-28

| Dependency | Version (published) | Source of the version | Maintenance | Licence |
|---|---|---|---|---|
| `com.google.zxing:core` | 3.5.4 (2025-11-11) | Maven Central | maintenance mode: changes driven by contributed patches only; no active development or roadmap | Apache-2.0 |

- Compared with `io.nayuki:qrcodegen` 1.8.0 (MIT, last published 2022-04-17): chosen because ZXing is the reference implementation, published recently, and Apache-2.0 fits GPL-3.0-or-later; Nayuki is smaller but effectively unmaintained in releases. Maintenance mode is acceptable for stable QR encoding.
- Checksums recorded via a temporary resolution (no consumer yet); the TV session will use `libs.zxing.core` when it draws the sign-in QR code.

Checksums for every resolved artifact are in `android/gradle/verification-metadata.xml`, recorded on first download; signatures are not verified.

## Open

- Data-extraction rules and an explicit no-cleartext setting must land before the first network or credential code.
- An app Baseline Profile needs a device; only the libraries' profiles are packaged.
- Nothing has run on an emulator or device.
- No test exists yet, so no test, screenshot or profile collection has run.
- Robolectric downloads its Android images while tests run, outside Gradle's checksum verification.
- Licences of the test tools' own dependencies have not been checked.
- The launcher banner and screen are placeholders until designed.
