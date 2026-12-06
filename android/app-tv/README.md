# Octave for Android TV

## Needs

- JDK 21 or later (Robolectric needs it for API 36)
- Android SDK platform `android-37.1` and build tools 36.0.0, found through `ANDROID_HOME`

`android-tv.yml` (this app's, TV session) runs this app's lint, unit tests, builds and release APK check; `android.yml` (shared, web session) builds shared Android code.

## Commands

Run from `android/`:

- `./gradlew check`: lint and unit tests
- `./gradlew assembleDebug`: debug APK, in `app-tv/build/outputs/apk/debug/`
- `./gradlew assembleRelease`: unsigned release APK, ARM only

After a dependency change, refresh the checksums, review the diff, and commit it:

```sh
./gradlew --write-verification-metadata sha256 clean check assembleDebug assembleRelease assembleLab assembleDebugAndroidTest assembleNonMinifiedRelease assembleBenchmarkRelease
```

The checksums cover Linux's `aapt2` only: a macOS or Windows build needs its own added. Dependabot's Gradle pull requests may need the checksums refreshed by hand (unverified).

## Release checks and installing

Run from `android/`:

- `app-tv/scripts/check-release-apk.sh`: checks the release APK just built; `android-tv.yml` runs it
- `app-tv/scripts/install.sh <serial> <apk>`: the only way to install; a physical device must be a TV and the APK signed, not with a debug key, and not debuggable

Never run Gradle's `installDebug`, `installLab` or `connected*AndroidTest` while any device that is not an emulator is attached: they install on every attached device, past the guard. Every connected Gradle command must start with `ANDROID_SERIAL=emulator-NNNN`, using your own emulator's serial, so it cannot target another device. Never run a connected task without it.

The release APK is unsigned. Keep the signing key outside every checkout and sign a copy with the SDK's `apksigner`.

## Format lab

A developer tool for the picture and sound tests (`octave-docs: docs/plans/018-android-tv-picture-sound.md`): the `lab` build type (`src/lab/`), installed beside the app as `cloud.jellyscale.octave.dogfood.lab`. It is not debuggable, asks for no `INTERNET` permission and is never part of release.

To sign it, set `OCTAVE_SIGNING_PROPERTIES` to the absolute path of a Java properties file outside every checkout that holds `storeFile` (absolute, or relative to the file), `storePassword`, `keyAlias` and `keyPassword`. Then, from `android/`:

- `./gradlew --no-configuration-cache :app-tv:assembleLab`: APK in `app-tv/build/outputs/apk/lab/`. Without the variable it is unsigned (`app-tv-lab-unsigned.apk`), which no device installs; `install.sh` refuses it on a physical TV. With the variable set, the lab is not packaged if the flag is missing (Gradle's configuration cache, in the checkout, would hold the passwords), if the file is incomplete, or if it or the key is inside a checkout. A wrong password or alias fails with Gradle's own message, which names the key file, so do not post that log.
- `app-tv/scripts/install.sh <serial> app-tv/build/outputs/apk/lab/app-tv-lab.apk`

The launcher shows it as "Octave lab", with a LAB banner.

Open the lab once, so that it creates its `test-media` folder, then copy files to `/sdcard/Android/data/cloud.jellyscale.octave.dogfood.lab/files/test-media/` and return to it. Select plays a file, then pauses and resumes it; Left and Right seek 10 s; Up hides or shows the facts; Down switches between normal speed and 1.5x; Menu plays the next sound track; Back returns to the list.

While a file plays, the lab shows what the `:player` library reports, updated as it changes, in three columns that fit one screenshot: playback (phase, failure, position, speed played and asked, whether speed can change or decodes passed-through sound, a track or speed switch in progress or failed), picture (format, decoder and whether it is hardware, decoded size, pixel shape, aspect ratio, Dolby Vision profile, range shown, frame rate, display rate, frame-rate match) and sound (format, channels, Atmos, passed through or decoded, decoder, sound tracks with the playing one marked `>`). Anything the player does not report reads "Unknown". The lab adds nothing of its own: the player asks the display for the film's frame rate and reads its HDR itself.

## Test media

`app-tv/scripts/generate-samples.sh` (from `android/`) builds the picture, sound and subtitle samples and checks them with `ffprobe`. It needs Python 3, and `ffmpeg` with libx264, libx265, libsvtav1 and the experimental `dca` encoder. The output, `app-tv/build/test-media/` (about 500 MB), replaced only after a run passes its checks, is ignored by git, and Gradle's `clean` removes it. Never commit these samples; the only media committed is the debug build's small test film (The player). The picture and sound plan (`octave-docs: docs/plans/018-android-tv-picture-sound.md`) says what each file is for.

## Sample artwork

The debug build's invented titles, and their pages, have invented pictures, in `src/debug/assets/sample-art/`. They are the web app's sample artwork (`web/src/data/sample-art/`) and the dark-room design examples' (`docs/proposals/dark-room/art/` on the `design/dark-room` branch), which are the same files, made smaller for the TV: 16:9 pictures (`b-*.webp`) to 1024 by 576, the largest a TV draws one (a film's page), a show's episode stills (`e-*.webp`) to 480 by 270, twice the 240 by 135 an episode row draws, and posters (`p-*.webp`) to 448 by 672, a large-text card's size, as WebP at quality 82.

- **How they were made:** generated from written prompts with Google's Gemini image model (`gemini-nano-banana-2.1`). The full prompts were not kept.
- **Terms:** Google's Gemini API terms say Google claims no ownership of generated content, may generate the same or similar content for others, and leaves responsibility for its use to the user (checked 2026-12-01, for the web app). They don't promise the pictures are unique or free of other people's rights. No picture is meant to show a real film, show, person or brand.
- A poster's lettering names its title, so a poster is only given to the title it names.
- Each picture is decoded off the main thread at the size it is drawn, never larger, and kept while there is room (16 MB).
- Only the debug build carries them, with the rest of the sample (`src/debug/kotlin/dev/octave/tv/sample/`, `SampleLibrary`); `check-release-apk.sh` fails if any reaches release.

The film page's people have invented headshots, in the same folder (`h-*.webp`):

- **How they were made:** one contact sheet of portraits (asked for six, drawn as ten) generated with Google's Gemini image model (`gemini-nano-banana-2.1`) on 2026-12-03, from this prompt: "A contact sheet of six fictional actor headshots arranged in an exact 3 columns by 2 rows grid with thin dark gutters. Each cell is a portrait-orientation (2:3) cinematic head-and-shoulders studio photo against a dark muted background, soft moody light, natural skin tones. Six different invented people of varied ages, genders and ethnicities: a woman in her forties with weathered features, a man in his thirties with a beard, a young woman, an older man with grey hair, a woman in her sixties, a young man. No text, no logos, no watermarks, photographic realism, consistent framing so each face sits in the upper middle of its cell." The sheet has two rows of five; the six used are the top row's first three and the bottom row's first, second and fourth (`h-1`, `h-2` and `h-5` from the top row, then `h-4`, `h-3` and `h-6`). Each face was cut from the sheet as a 252 px square with ImageMagick and scaled to 304 by 304, twice the 152 px it is drawn at, as WebP at quality 82.
- **Terms:** the same as the artwork above. No portrait is meant to show a real person; the names beside them are invented.

## Server titles

Home, Films, Shows and the title pages take their titles from a `Library` (`library/`). Each build chooses one, with its sign-in, in `BuildOpening`:

- **Every build but debug, release included:** the signed-in server's titles (`signin/ServerOpening.kt`). Once signed in, it asks the Catalog library (`:catalog`) through `SignedInCall`: every request goes through Session's one signed-in client (`SignedInServer`) for the TV's latest sign-in, its paths as the Catalog library encoded them. Only its posters go another way, without the credential (Posters, below). No sample title, picture, Sample feature or test film is in these builds (`src/signsIn/`, `src/withoutSampleFeatures/`).
- **Debug:** the sample (`src/debug/`), unless opened with `--es dev.octave.tv.library examples` or to sign in to a development server.
  - With `examples`, it asks the Catalog library, wired to a server made of the pinned contract's example answers (`shared/contract/contract.json`, copied into the debug build's assets; the stand-in server, `ContractExamples`, is in `src/debug/`, and `check-release-apk.sh` fails if either reaches release). Nothing is sent anywhere.
  - With `--es dev.octave.tv.signin server`, it signs in and shows titles as release does, to a development server only (Signing in, below).

With the Catalog library:

- **Home:** Continue watching, the first 20 entries of the server's list: a film, or a show at the episode to play, with the place line and the time left where the server knows the length (Select resumes nothing until the player plays from the server); left out while there is nothing to continue, as Home has no empty row yet. If it fails while the lists answer, its place holds the reason's words and one button, as a list's message has (Try again asks for Home again; OK leaves the words), and Home opens on the next row (screen 05, A row fails); a refusal saying to sign in, or no other row, fails Home as a whole. Then Recently added, the 12 newest films then the 12 newest shows (the lists don't say when each title was added, so they can't share one order).
- **Films and Shows:** every page of the list, newest added first, then sorted and filtered on the TV as before.
- **States** (components.md and screens 02, 03, 04, 05): placeholders in the placeholder tone after `duration.patience` while a list or page loads; a refusal in a list's place, or as a page, with the reason's words and one focused button that follows the refusal's action: Try again for retry and any action Octave doesn't know; OK for the rest, and for sign-in in a build that can't sign in; Back for a title gone, as its words say. OK on a list leaves the words to be read; OK or Back on a page closes it. An empty library says so, focus resting on the tab; a show with no episode yet says so. The server is never named: a TV knows no server name yet.
- **Posters** (`pictures/`, `library/ServerPictures.kt`): each title's poster on Home, Films, Shows and the title pages; a title with none is a type card, and a 16:9 place (Continue watching, the plate, a title's page) shows the poster whole. A picture is fetched only from a poster path the Catalog library accepts (`posterAddress`), on the signed-in server's origin, through Session's client for that server that holds no credential (`serverClient`): a poster loads without a sign-in, so the credential is never sent with one, no redirect is followed and nothing is cached on disk. A refusal whose action is retry (too busy, unavailable, failed) is asked again after 1, 2, 4, 8 and then every 16 seconds for as long as the picture is on screen, its place keeping the placeholder tone; any other answer, one over 12 MB, or a picture that isn't one leaves the placeholder tone too. A picture no longer wanted (its card gone from the screen, the plate moved on) cancels its download, closing the request. At most three pictures are fetched and decoded at once, and one picture at one size is fetched once at a time, so a card and the plate never fetch it together. Pictures are decoded no larger than they are drawn, their shape kept (one of another shape is fitted, never stretched), and kept in a 16 MB cache. The plate waits `duration.patience` for its picture, then shows the placeholder tone until it comes. With the contract's examples, nothing is fetched.
- **Only what the server reports shows:** no notes, wide pictures, watched state outside Continue watching, running times in the lists, cast or age rating. jellyscale names no account, so the account button shows the account icon, as Octave Web does; the sample's invented initial is the debug build's. A film page's running time and tracks come from its first version that can play.
- **Playing:** in a debug build signed in to a development server, a film's or episode's Play plays its own film from that server (The player, From the server); the debug build's test film never plays in a server title's place. No other build, release included, plays from a server yet: there Play, Resume and Start over on a server's title do nothing, so nothing plays in its place. With the contract's example answers Play does nothing: they have no film to send. A film the server says isn't ready opens nothing. No approved TV design says how a page shows that a film can't play (Octave Web's "Not ready to play yet." is for a title the server says isn't ready), so the page looks as before; marked `shortcut:`.

## Signing in

The TV's sign-in by approval (`signin/`), built as drawn from screen 01 (`octave-docs: docs/design/screens/01-sign-in.md`) and the approved TV sign-in frames: the address, connecting, can't reach (tried again every 15 seconds), the plain http warning and refusal, the code with its QR code, busy, a refusal, can't sign in TVs, signed in, and, after a restart in a build that can't keep a sign-in, a new code with a note. From 130% the address step and the outcomes are one column, and on the code screen New code and Use another server are a column under the code, with the steps a block on the left that Left reaches and Up and Down scroll.

- **On the Session library's interface.** The screens ask the Session library's `TvSignIn` (`dev.octave.session`) for a server check and for one sign-in's states: a code waiting for approval, busy until a time, a refusal, signed in. Every build but debug connects its `ApprovalSignIn` to the server the viewer types, and opens on the address step on a fresh start; Home, Films, Shows and the title pages then come from that server (Server titles). Settings stays reachable from the account button.
- **A kept sign-in.** The sign-in is kept in the Session library's protected store (`SignIns.open`: sealed by an Android Keystore key, in `no_backup`), so a restart opens straight on Home. Octave shows only its ground while the store is read, never a sign-in screen it may not need. Neither the credential nor the server's address is written anywhere else, logged or saved with a screen's state; backup and device transfer take nothing (`allowBackup="false"`, `data_extraction_rules.xml`). A sign-in the store can't read back counts as none.
- **A sign-in that ends** (TV supplement, E6, E7 and E9; `SignedOut.kt`). When the server answers a list or a title with a refusal whose action is sign-in, such as `not-signed-in` after the TV was signed out elsewhere, the app gives way to "You've been signed out." with Sign in focused. Sign in opens the code screen for the same server, New code focused, without the restart note; Back leaves Octave. On the same refusals, `SignedInCall` forgets the sign-in that request was sent with, and only that one, through Session's sign-out, in memory and in the store, so nothing more is sent with it. A TV holding no sign-in when a screen asks the server reads as signed out.
- **The stand-in, in debug only.** `--es dev.octave.tv.signin fake` opens a debug build on the sign-in, against a stand-in (`src/debug/kotlin/dev/octave/tv/signin/FakeTvSignIn.kt`) that sends nothing anywhere; each address's first label chooses what it does (its comment lists them). No other build reads an extra. `check-release-apk.sh` fails if the stand-in, the debug build's sign-in to a development server, its extras or playing from a server reach release, or if the sign-in by approval and its screens don't.
- **A development server, from a debug build.** `--es dev.octave.tv.signin server` signs in by approval to a server at `localhost` or `127.0.0.1` only, such as jellyscale's development server (jellyscale's `docs/client-development.md`), and plays its titles' own films from it (The player, From the server); any other address is never asked and reads as Can't reach (`src/debug/kotlin/dev/octave/tv/signin/ThisComputerOnly.kt`). Debug's network security config (`src/debug/res/xml/`) allows plain http to those two names alone. On the emulator, run `adb -s <serial> reverse tcp:8420 tcp:8420`, type `http://localhost:8420` and continue past the plain http warning. Approve the code at Octave Web's `/tv`: `pnpm build`, then `OCTAVE_DEV_API=http://127.0.0.1:8420 pnpm preview`, with the development server started with `-web http://localhost:4173`.
- **The network.** Every build but the lab has INTERNET. Release's network security config (`src/main/res/xml/`) permits plain http because Android can't name the home network's ranges; the Session library holds it to this device and the home network (below, and its `ServerClient.kt`, which dials only resolved addresses still at home). Public plain http is refused before anything is sent.
- **Plain http** is judged by where the name leads, before anything is sent (screen 01, B5): the name is resolved off the main thread (`HomeNetwork.kt`), and every address it resolves to must be at home, each read back through `ServerAddress.parse`, the Session library's own rule; otherwise the address is refused under the field. A name that doesn't resolve is "Can't reach".
- **The QR code** (ZXing's encoder, a quiet zone of four modules) opens the server's approval page with `#code=` and the code. It and the no-camera line show only for an https page, or a plain http page whose name resolves only to home addresses, and only for a link of at most 150 characters that encodes in at most 49 modules; otherwise the code shows with why there is nothing to scan. The code and its link are never logged or saved with the screen's state.
- **Kept on this device:** the address of the server last signed in to (`files/datastore/sign-in.preferences_pb`), and the sign-in in the protected store (above), nowhere else.
- **Not built yet,** each marked `shortcut:`: the words shared/words doesn't have (in `strings.xml`); the server's name and the account's name, which jellyscale doesn't give; Decline, which the contract doesn't have. The system keyboard was asked for and its request seen by Android on the emulator, whose phone keyboard declined to show; it is unverified on a TV.

## Title pages

Built from design change J (`octave-docs: docs/proposals/design-change-j-tv-title-pages-and-settings.md`): a film's page as a quiet column beside the picture, About and More as side sheets; a show's page with the seasons at the far right and episode rows with no button, where Select plays and holding Select, the Menu key or a row's accessibility actions open the episode menu; an episode's page laid out as a film's.

- **Sample features:** a film's cast, genre and age rating, and Quality's lighter pictures, are Sample features (`octave-docs: docs/design/components.md`, Sample mark): jellyscale doesn't serve them yet. They are in `src/debug/` only; every other build type compiles `src/withoutSampleFeatures/`, which holds none, so a release build never shows them, and the page hides what isn't reported.
- **Not built yet:** marking changes the page only, and Remove from Continue watching, Clear your place and the show's More are left out, until the server's place actions exist, a later stage of the TV plan (`octave-docs: docs/plans/018-android-tv.md`). Trailer doesn't show until jellyscale serves trailers. The page's choices last while it is open. The sample's episodes play the debug build's test film, as its films do. Each place is marked `shortcut:` in the code.

## The player

A film's Resume, Play and Start over open the player (`player/`), built on the `:player` library from screen 07 (`octave-docs: docs/design/screens/07-player.md`) and the TV supplement's player (`octave-docs: docs/design/tv/player.md`): Select pauses and shows the band on Play; Left and Right skip by the step chosen in Settings, 10 s until changed, and the band shows that step's pair of icons; Down shows the band on Subtitles and audio, Up on the timeline, where Left and Right choose a place that Select plays from; Subtitles and audio lists the subtitles and sound tracks; Back closes, hides, then returns to the page on Resume. The remote's Play/Pause, Play, Pause, Rewind, Fast-forward and Previous keys work too. "Buffering…" shows after a wait, and a film that can't play says so with Try again focused. The player is released when Octave is put away, the screen goes off or the viewer leaves; back in front, a new one opens at the same place, paused, on the band, also after Android has rebuilt Octave meanwhile. The screen stays on while the film plays or waits for more of it. A reconnecting remote does not rebuild the activity (`configChanges`).

- **Test film:** every sample film plays one invented test film, `src/debug/assets/test-films/test-film.mkv` (790 kB, 90 s): moving gradients with the time drawn on them, two sound tracks of tones (English, French) and three subtitle tracks (English, French, and forced English), all made from ffmpeg's own sources by `scripts/make-test-film.sh`. Only the debug build carries it; every other build type's `SampleFilms` holds none, so Resume and Play in a release build play nothing.
- **Not built yet,** each marked `shortcut:`: playing from the server outside debug; what plays next; Playback (speed and the sleep timer), How it plays, chapters, Skip intro, the subtitle Size and Style columns; the page's Audio, Subtitles and Version choices reaching the player. With no speed control, the player's normal-speed guard for passed-through DTS and TrueHD is never asked to act.
- **Permissions:** the libraries' ACCESS_NETWORK_STATE and WAKE_LOCK are removed from the manifest: the player keeps the screen on through its view. INTERNET signs in, reads the server's titles and, in debug, plays from it; only the lab removes it.

### From the server

In a debug build signed in to a development server (Signing in), a server's title plays through the Playback library (`:playback`), one viewing from Play until the viewer leaves the player (`player/ServerFilm.kt`, `player/ServerViewing.kt`). No other build plays from a server yet, and `check-release-apk.sh` fails if release does.

- **Where it starts:** Play and Resume send no start, so the server starts at the viewer's place, whichever device they watched on; Start over sends 0. "Resumed at" shows when that place isn't the start (screen 07, B1).
- **Requests:** Play, reports and the playback's end go through Session's one signed-in client for the TV's latest sign-in (`SignedInPlayback`), as the titles' requests do. The film's link is read with Session's client for that server, which sends no credential, reaches only the server's origin and follows no redirect. The link is never logged, kept or shown; `FilmLink` and the libraries' types print it as `[redacted]`.
- **Reports** (screen 07, B17): the library is asked about once a second while Octave is in front, and reports every 10 s playing and every 30 s paused; at once when the viewer pauses, plays, skips or chooses a place; when Octave is put away or the screen goes off, paused (P3), and again when it comes back, so a playback the server ended meanwhile plays again from the place; and a last time as the viewer leaves or the film ends, before the playback is ended. Every call runs on one background thread, one at a time; ticks that pile up behind a slow answer are dropped, and only the newest change waits.
- **The server ended the playback** (after a long silence, or a changed file): the library plays again from the viewer's place, saying nothing, at most twice before the film has played steadily.
- **Refusals** (B18): the reason's words in place of the picture. Try again, focused, with Back to details for retry, play-again and an action Octave doesn't know; Back for choose-another and a title gone; OK for the rest, which return to the page. An answer the contract doesn't describe, no answer, or a player error while the server keeps the playback shows "This device couldn't play this film." with Try again.
- **A sign-in that ends during the film:** the picture stops, then "You've been signed out." shows, and the sign-in is forgotten as for the titles (Signing in).
- **What the TV says it plays** (`player/DeviceStatements.kt`): whole files in Matroska, MP4 and MPEG-TS; H.264, HEVC, VP9 and AV1 as each decoder reports its profiles, level, size and frame rate, only the hardware decoders where a codec has any; HDR10 and HLG only for 10-bit decoders on a display that reports them; the sound this TV decodes, passes through, or the Player library decodes itself. Not stated yet, each marked `shortcut:`: Dolby Vision, interlaced pictures, and versions that failed here.
- **Not proven:** a file whose own clock does not start at 0, and a physical TV.
- **Still local:** the episode still's width (240), which `sys.size.thumb-width` takes with the Home task's size changes; it is marked `shortcut:`.
- **No Stop after:** a show's page has none; episodes play on after the player's countdown (SP2).

## Settings

The account button opens Settings (`settings/`), from screen 08 (`octave-docs: docs/design/screens/08-settings.md`) and the TV supplement's Settings (ST1 to ST4): a panel at the right, a third of the screen wide (half from 130%), over the screen it was opened from, with no top bar. It shows one level at a time: the groups, a group's settings, a setting's choices, and in About Octave, Licences and then one licence's text. Up and Down move by whole rows; Select opens or acts; Left and Right do nothing; Back steps out a level, and from the groups closes the panel with focus on the account button. Presses wait until each level's row has focus, and the list keeps a little of the next row in view, so focus is never on a row accessibility services can't see.

- **Playback:** "Autoplay next episode", a switch acting in place, and "Skip back and forward by", 5, 10 or 30 seconds, which the player uses. Both are kept on this device with DataStore (`files/datastore/playback.preferences_pb`); a choice that can't be saved leaves the old value, with the reason under the list. Nothing plays a next episode yet, so the switch is only kept.
- **About Octave:** Version, from the APK, and Licences: what ships, each with its licence's name under it. Select opens a licence's whole text as one block, which Up and Down scroll a screenful less one line at a time; Back returns to the list, and Back again to About Octave. The list in `settings/Licences.kt` was checked against the release APK's files and R8's mapping (`app-tv/build/outputs/mapping/release/mapping.txt`): check both again when a dependency changes. The texts are in the APK's assets: Octave's own in `src/main/assets/licences/`, FFmpeg's from the Player library, the fonts' from the design library.
- **Not built yet,** each marked `shortcut:` where it touches code: the account menu (the account button opens Settings directly until Who's watching? and signing in exist); Subtitles and audio (start languages wait for jellyscale), Home's rows, Account, Credits and Copy details for support. The Licences layout follows screen 08's pattern for groups and their settings; no picture of it is approved yet.

## Tests

The unit tests run on the debug build, so Home, Films and Shows, and the film and show pages they open, show the debug build's invented content (`src/debug/kotlin/dev/octave/tv/sample/`) unless a test's application names its library or sign-in (`LibraryOwner`, `SignInOwner`). `./gradlew check` runs their remote-control tests on a simulated 1080p TV (Robolectric), which read the drawn pixels where words and focus must be seen.

### Focus gate

`app-tv/scripts/focus-gate.sh <emulator serial>`: three runs of at least 500 individually checked single D-pad taps on the real app (`MainActivity`), each first walking the sign-in, its taps checked the same way and counted on top of the 500: opened against the stand-in sign-in and walked through every screen it reaches without approving (`SignInWalk`), the address typed as a keyboard types. Then Octave opens afresh for the 500: Home, Films and Shows, the pages of two films and three shows opened from them, and the player opened from each film's page, paused once it shows its band, about 25 minutes after that wait, and Settings, opened from the account button and walked through every setting, choice and licence, on a 1920 by 1080, 320 dpi Android TV emulator of API 34 or later, at the default text size. The script deletes the kept playback settings and the server kept from a sign-in first, so the gate starts at their defaults and on the address step. Held keys and bursts are extra on top, not counted. It fails on wrong, lost, clipped or invisible focus, including a card outside the safe area, a screenshot in which any of the picture ring's four edges is not pink, or a focused card missing either of its lines of words. The ring alone shows which card has focus; a tab, the account button, a quick filter, Sort, Jump to a letter, a letter and a sheet's row must have the ring on all four sides of what is drawn, which must be inside the safe area. A time in the Finish by sheet must be the row the presses lead to, not only a time. On a title's page, Resume or Play, the watched button, More and its sheet, the choice rows and their menus, the seasons, About, the note's sheet, episode rows, the episode menu (held Select and the Menu key) and an episode's page must have the ring on all four sides, inside the safe area. Select on a card opens a page only where the oracles hold a copy of it (`PageOracles`); the gate never presses Select on any other card. In the player, the band's buttons, the timeline and the rows of Subtitles and audio must have the ring on all four sides; with nothing on screen the picture holds focus and nothing shows it, by design (`PlayerOracle`). Only the scripted walk presses Select on Resume, Play or Start over: playing, the band hides by itself after five seconds. The gate goes through the quick filters, Sort, the letters and both sheets, but never chooses a time in Finish by: what that leaves depends on the clock, so the Robolectric tests cover it on a fixed evening. An immediate check after each single tap, other than Select and Back, fails if focus disappears. Burst keys are sent back to back with nothing read between them, and are checked after the burst. The script refuses any serial that is not `emulator-NNNN` and any device that does not report itself as an emulator. Start the emulator from a cold boot (`-no-snapshot-load`): the script waits until it has been up for 10 minutes, because Android TV's own notification over the top-right corner, covering the account button's fill, appeared about 8 minutes after a boot. That time rests on one observation. A failed check leaves its screenshot in `app-tv/build/outputs/focus-gate/`. A run without extra arguments reports exactly `OK (3 tests)`; a filtered run is **not the gate**. `-e class dev.octave.tv.FocusTest#firstRun` after the serial runs one.

Back on the top bar leaves Octave, so the gate never sends it there, except in Settings, where it returns to the screen Settings was opened from; the Robolectric tests cover leaving.

The expected focus comes from `HomeOracle`, `GridOracle` and `PageOracles`, which hold their own copies of the titles, what has been watched, the orders, tabs and sizes and share nothing with the app: change them when the intended behaviour or the sample content changes, never to match what the app does.

The gate has run on an emulator only, so the binding gate is **NOT met**: it also needs real devices before release.

### The focus harness

`app-tv/src/harness/` is the spike's synthetic Home, in the debug, `nonMinifiedRelease` and `benchmarkRelease` builds and never in release. The focus gate no longer uses it. The benchmarks below still do, so their numbers say nothing about the real Home. The profile generator starts `MainActivity`, which in those builds opens on sign-in.

### Baseline Profile and benchmarks

The code is in `app-tv/baselineprofile/`. With only your own emulator attached (these tasks install on every attached device):

- `ANDROID_SERIAL=emulator-NNNN ./gradlew :app-tv:generateReleaseBaselineProfile`: writes `app-tv/src/release/generated/baselineProfiles/`. None is committed yet.
- `ANDROID_SERIAL=emulator-NNNN ./gradlew :app-tv:baselineprofile:connectedBenchmarkReleaseAndroidTest -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=Macrobenchmark`: cold start and frame times.

An emulator needs `-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=EMULATOR`, and its numbers prove nothing about a device.

## Focus in Compose

Learned on Compose 1.13.0; the harness shows each:

- A lazy list saves only the items on screen when its screen is left. Keep each row's scroll and focused place above the `LazyColumn`.
- A key can arrive before the last one is drawn. Give each card its own `FocusRequester` and ask for the saved place when a row is entered; a requester that moves between cards, as `focusRestorer`'s fallback does, is a frame late. Pin the card at a row's place: a row left before it scrolled there lets that card go, and its requester with it. A screen rebuilt at another text size restores a row's scroll in pixels that may not reach its place, so lay the row out there at once and ask again in the same step: anything waited for lets a key the viewer pressed meanwhile be undone.
- Compose's bring-into-view (`ContentInViewNode`) ignores a request for a card already in view, so the scroll towards the card just left carries on and can hide the focused one; and a spring that trails a key repeated every 50 ms leaves the focused card off screen. Home's rows follow focus with `FocusFollower`, which steps the same spring each frame, as smooth under a held key (`HeldKeyTest`); restarting an animation on each move stutters. Keep the ring in sight, not the card: a large card's ring is round its picture at the card's start, so a card behind the row comes in words first.
- Compose looks for the next card among cards as last laid out. In the grid, when a second Up or Down arrives before a redraw, lay the list out first, synchronously: cancel the glide and call `scrollToItem` without dispatching.
- A list item reused by position is not recomposed by that synchronous layout, so a row changed by a filter or an order keeps its old cards until the next frame. Key each grid row by its titles: a changed row is then a new item, composed as the list lays out, and its first card can take focus in the same step.
- Keep a control that must take focus in the same step as it appears (a sheet's rows, the letters) always composed, and switch it with `focusProperties { canFocus }`, which is read as focus moves; a modifier argument changed by recomposition is a frame late. Let a sheet's focus trap hold only while it is open, or it cancels the move out as it closes.
- A focused item pinned off screen in a lazy list is still a candidate for the next Up or Down. Bring the grid's controls back into view, laid out at once, before asking them for focus, rather than keeping them composed.
- Give every `LazyRow` the full width, or Down from a card far to the right skips a shorter row.
- A screen that replaces another (a title's page opening or closing, a season listed by Down) can take focus only once it is drawn, a frame or two after the press. `MainActivity` holds the presses that arrive meanwhile in `KeyGate`, and the new screen hands them on, in order, once it has focus; Back waits in the same line.
- Compose cuts a node's reported bounds where a node drawn after it overlaps it. A scrolling list's content reaches past the list, so what sits above it is raised (`zIndex`), or a screen reader and the focus gate read its controls cut.
