# 018: Octave for Android TV

**Platform: Android TV.** A native Kotlin app on jellyscale's own API. It decides nothing for the phone, web or Apple apps, which build a feature after Android TV and the web have proved it. Tracked in octave#407.

## For the owner

**What you get:** a first release your household uses every day, not a demo. **What holds it back:** jellyscale's new server is not built and has no dates, and the web session writes the shared libraries under the TV screens.

Product questions go to the Product Owner, who decides them; you can veto any. You are asked only about the design, how a viewer interacts with the app, trying the real app, and what is yours alone.

### What we will ask of you

| What | When | Recommendation; consequence |
|---|---|---|
| **Design and interaction choices:** pictures of each screen, viewed on your TV from the sofa, with at most three questions at a time. They include what large text drops, and you can say if octave#401 records you wrongly | Before stage A, then with each new screen | Nothing becomes a real screen until you approve it |
| **A time for the look check** of the new colours, font and art size on your TV | Before you approve the new design | One run on the Shield; without it the design change waits |
| **Whether "Who's watching?" returns after a long absence** | Once tried on the TV, stage C | Left open until then |
| **Whether approving from an iPhone must work** in the first release (asked in octave#401) | Before stage C | Say if yours is an iPhone-only household: Octave Web does not promise Safari, so you might be unable to approve the TV |
| **Distribution channel and permanent app id** | Before the first upload, stage E | Recommended: a Google Play internal test, under the current `cloud.jellyscale.octave.dogfood` id, keeping `cloud.jellyscale.octave` for a public release. An uploaded id cannot change; without a decision nothing is uploaded and every update needs a computer |
| **Where the signing key lives** | Before the first install on your TV | A key on your own machine, outside every copy of the code; without one nothing installs |
| **Your yes for each run on the Shield,** our picture and sound tests included | Stage 0 onwards | Give it per run; otherwise picture and sound stay unproven |
| **The low-memory Google TV box** (you agreed to buy it) | Before stage A's speed checks | Without it the memory gate cannot be met |
| **Try the real app** with the remote at stages A, C, D and E, ending in a dogfood week | As each stage is ready | This is the real-world test; agents' checks do not replace it |
| **Judge HDR and surround** on your TV and receiver, with your own Atmos and Dolby Vision files | Stages C, D | Without them TrueHD Atmos and Dolby Vision profile 7 stay unproven |
| **A Google Play developer account** ([US$25 once and an identity check](https://support.google.com/googleplay/android-developer/answer/6112435)) | Before stage E | Open it; without it every update needs a computer |
| **Which server you dogfood against:** is jellyscale's test installation your household's server? | Before stage E | If it is, replacing it needs your approval and signs every device out, so wait until the TV and web apps are ready |
| **Agree speed and memory targets** | After stage C's measurements | Until then they block nothing |

No guiding-document change is proposed. If the shared sign-in and playback libraries have not started when stage A is ready to try, you agreed to look again, which could lead to one.

## The design is being replaced

A new direction replaces the approved design language on every client ([plan 004](004-design-pivot.md), octave#478). The old design stays in force until its replacement merges; until then no new visible screen work starts. Non-visual work, fixes to behaviour that change no styling, and the picture and sound tests carry on.

## Approved so far

- **App development.** The owner's goal for the TV session is "Complete the Android TV Octave app", which octave#407 reads as covering the shared libraries that development needs (#410 among them). The owner also confirmed TV development approval directly to the web session, as that session records (octave#401, #410). Neither approves a screen design, guiding-document change or run on a household device.
- **"Who's watching?"** with separate histories (octave#407, #401). A TV is a shared screen: it asks even when one person is signed in, and "Go straight to my library" is that person's opt-out (plan 004; this replaces asking only with two or more). The exact design awaits the owner's approval.
- **Sign-in by approving the TV,** with no password on it; settled. The release waits for Octave Web's approval page, which has no date (octave#398, #401, #407).
- **The web session writes the Android libraries,** to be looked at again as above (octave#407).

## Goal and done when

The household watches films and shows on the Shield with this app every day.

- [ ] Everything the app does in the first-release table has an integration test that fails without it, against a jellyscale test server or a stand-in for its contract.
- [ ] Switching audio and subtitles mid-film, pause and the media keys, start over, sort, recent searches, the hold-Select menu and every Settings entry (licences and support details included) work with the remote.
- [ ] Two people on one TV keep separate histories; signing one out leaves the other; with one person signed in the app still asks, unless they chose "Go straight to my library".
- [ ] A debug build holds a gallery of every component in every state; behaviour and accessibility checks cover them.
- [ ] Every binding gate passes where and when the table says.
- [ ] The owner has seen HDR, Dolby Vision and surround reported correctly on their own TV and receiver.
- [ ] A dogfood week passes with no crash and no reason to use anything else.

## Scope: first release

Server tasks are jellyscale's at its commit `2479637`, all still to do; its order is JS-300 to JS-319, JS-330, JS-331, then stages 2 to 7. **Stage** is where the row first works against a real server (stage A shows screens on sample data first). "App" means no server work; "Design" means the TV design step owes the screen or control.

| Viewer gets | Stage | Needs |
|---|---|---|
| Name the server; plain `http://` only on this device or the home network, after a warning | B | JS-301; App |
| Approve the TV from another device, by typed code or a QR code that opens the server's approval page with the code filled in (it never approves by itself); stay signed in; sign out; use another server | C | JS-305, JS-311; JS-310 and JS-317 for the approving page; a QR encoder |
| "Who's watching?": each person their own account, added by their own approval, with separate histories. It asks even with one person signed in, unless they chose "Go straight to my library", last person focused; also from the account button. When it asks again is for design change B. Each person's menu ("Watch with others" among it) opens by holding Select or from a visible Options control. No PIN or lock; on a shared screen no history shows until the viewer chooses; signing one out leaves the others | C | JS-311 once per person; that one TV may hold several sign-ins is unproven (asked, jellyscale#329). Design |
| Home: Recently added, "See all" | B | JS-306 |
| Home: Continue watching with next episodes | C | JS-309 |
| Hold Select on a card: mark watched, remove from Continue watching | C | JS-309 |
| Films and Shows: grid, letter jump, sort (title either way, newest or oldest added); shows give their number of seasons | B | JS-306 |
| "Not watched yet" | C | JS-309's watched state in lists (jellyscale#327, planned; not yet in its task files) |
| Search by title, voice, recent searches (on the TV, cleared at sign-out) | B | JS-306; App |
| Film and show pages, seasons, episodes, every track with its marks | B | JS-306 |
| Version picker | C | JS-306, JS-308 |
| Play a film as it is; resume; start over | C | JS-308, JS-309 |
| Pause with Select or Play/Pause; skip and hold to seek; the remote's other media keys; pause on leaving the app; screen awake only while playing | C | JS-308; App |
| Playback speed; sleep timer | C | App; Design |
| Chapters in the player (none on the film page); skip intro and credits only where a chapter is named so. **Left out of the release if jellyscale's tasks slip or it says no** | C | JS-304, JS-306 (jellyscale#328, planned; not yet in its task files) |
| HDR10, Dolby Vision, surround passthrough, frame-rate matching, right picture shape | C | JS-308; App |
| "How it plays", with "Unknown" for anything not reported | C; conversion reasons in D | JS-308, JS-312; App |
| Settings and the in-player settings sheet; version, licences, copy details for support | C; languages in D, credits in E | JS-316 for languages; App; Design |
| Converted playback with its reason | D | JS-312, JS-313 |
| Switch audio and subtitles while watching without leaving the film | D | JS-312, JS-314, JS-315. On a converted film an audio change may restart the picture until JS-323 (stage 3; unverified) |
| Languages chosen once, picks remembered | D | JS-316 |
| Subtitle size and style in the player: "same as the TV" by default, a person's own choice applying to them on that TV. Picture or self-styled subtitles may not change (unproven) | D | JS-314, JS-315; App; Design |
| Next episode with countdown, "Still watching?", off switch, "Stop after this episode" | D | JS-306, JS-309 |
| Synopses, wide artwork, logos; people, with photos or placeholders, on the film page below the note (shown, not opened; none on the show page) | E | JS-330 |
| The Movie Database's logo and notice when the server says its data is in use | E | JS-331 |
| Updates without a computer | E | Play account; channel and id confirmed |
| Accounts and history carried to the new server | E | JS-319 and the server replaced |
| Screen reader, large text, reduced motion; clear empty, error and offline screens | Every stage from A | App; Design |

**Later:** profiles with a PIN and a list of your devices (jellyscale stage 4); server search (it stays in stage 5, jellyscale#325), filters, My list, collections, more like this, previews while seeking, a "New episode" mark (JS-327); sorting by year, if viewers miss it; choosing quality (stage 3); finding the server on the home network (jellyscale#324, declined for now; the address is typed once); Change Home and daily picks (jellyscale#319); a Continue watching age limit, review scores, trailers, pages for people (jellyscale's backlog); the launcher's "Continue watching" row, voice commands, Fire TV.

## Now and blocked

**The TV session can do now,** in order:

1. **Stage 0 packaging and safety checks** (in progress, branch `tv/foundation-checks`): manifest, backup and data-extraction rules, release checks (both ARM ABIs, 16 KB pages, permissions), release signing set-up, `android-tv.yml`.
2. Ask the web session for a **QR encoder** dependency, which no request covers yet. Android's own framework is not known to make QR codes (unverified), so one is likely needed; [ZXing's core](https://github.com/zxing/zxing) is a candidate, Apache-2.0 and in maintenance mode, to be checked before adoption. How the code is handled, server logs included, gets the sign-in security review.
3. Test-media scripts and the install guard in `app-tv/scripts/`.
4. The written plan for picture and sound tests on the Shield.

**Blocked:**

| Work | Blocked by |
|---|---|
| Any test; navigation, gallery, Baseline Profile | #408 dependencies (started, not merged) |
| The no-cleartext setting | Agreement with the web session (#411) |
| The design supplement | Plan 004's design changes A and B, approved and merged |
| Real screens on sample data | The owner's design approval; tokens and words (#409) |
| Picture and sound tests on the Shield | Player library (#410, started once #408 merges); signing key; the owner's yes per run |
| Contract models, then browsing | #412, #411, #413; jellyscale's first stop (JS-307, octave#397); browsing a real server also waits for TV approval (JS-311) |
| Approval and watching | #411, #414; jellyscale's second stop (JS-311); something to approve with (#398) |
| Conversions, subtitles, languages | JS-312 to JS-316 |
| Daily use | JS-317, JS-319, JS-330, JS-331; a released Octave Web; the server replaced; the box; Play |

The TV's open board notes are planned: octave#397 (stops), #398 (sign-in; Octave Web first, no date), #399 (public pictures without the credential, temporary links like media links), #400 (people and credit).

## Who writes what

**TV session:** `android/app-tv/`, including its build file, app ids, ABIs, release signing, test tasks, manifest, backup and data-extraction rules, cleartext setting, `README.md` and scripts; the code of the baseline-profile and benchmark module at `android/app-tv/baselineprofile/`; `.github/workflows/android-tv.yml`; TV plans, decisions and design supplement; its `dependabot.yml` entry.

**Web session:** `shared/`, every Android library, shared build files, `android.yml`, every dependency (test ones included), root files, the design language. The TV asks through the board, and writes no sign-in, network, playback or player library to get round a wait.

**What is on `main`** ([shared build plan](001-shared-android-build.md), [TV readme](../../android/app-tv/README.md)): `app-tv` with a static placeholder screen, a provisional application id, both ARM ABIs in release, Compose Foundation and Activity Compose only, building with JDK 17. It has no tests or test dependencies, library modules, release signing, baseline profile or network rules. Data-extraction rules and a no-cleartext setting must land before any network or credential code. That setting conflicts with the plain HTTP to the home network that `AGENTS.md` allows after a warning: Android's network configuration cannot express those ranges (the previous client allowed cleartext and enforced the rule in its client).

**`android-tv.yml`** runs on `android/**` (except `android/app-mobile/**`), `shared/**` and itself; jobs `android-tv-…`; read-only permissions; actions pinned by commit. It runs app-tv's lint, unit tests, builds and release checks (the screenshot tests are no longer allowed: the next TV code change removes them, their dependencies and the workflow's screenshot check); it does not build android/app-mobile.

### Requests to the web session, in the order needed

| Issue | Asks for |
|---|---|
| #408 | Test and app dependencies, each checked before adoption, and `:app-tv:baselineprofile`. The web session's unmerged branch for it adds the include and the module's build file together (so its dependencies have checksums; [Gradle 9 rejects an include whose directory is missing](https://docs.gradle.org/current/userguide/upgrading_major_version_9.html)), leaves its code to the TV session, and raises the build to JDK 21 |
| #409 | Large text with the TV, room for the new controls, then tokens, words, icons and fonts |
| #410 | Player library, first. `modules/player` is a starting point: its dependency on the old Session module is cut, media goes through the one client without the account credential, and HLS, track selection and frame-rate matching are new work |
| #411 | Session library, from `modules/session` and `modules/artwork` |
| #412 | Contract models (after JS-301) |
| #413 | Catalog library |
| #414 | Playback library |

Sources are at the tag `react-native-final`. **The TV copies itself,** as rules or new small code: manifest and backup trimming (`apps/tv/plugins/`), remote-key rules (`apps/tv/src/player/chrome-keys.ts`), the install guard's rules (no debug build on a real device; only a TV), and the test-media scripts, into `app-tv/scripts/`.

**Asked of jellyscale:** no redirects or other addresses (jellyscale#326), watched state in lists (#327) and chapters in the first stage (#328) are answered as planned, though no task-file text for any of the three was found at `2479637`. Open: several sign-ins on one TV (#329), and whether an approval says the TV is on the approver's network (#330), which the approval page shows only if jellyscale says it.

## Design step

The TV supplement is based on plan 004's two design changes, A (language and browsing) and B (shared screens and privacy), not on the old proposal; it starts once they are approved and merged. Opus 5.5 or better designs, reviews and builds what a viewer sees. Moods are a row with an Adjust side sheet, built only once their data is served and a test on the dogfood collection shows they feel right. With `frontend-design` then `impeccable`, the TV owes: large text up to 200%, where from 130% (Android TV's "Largest") Home drops its large preview, the film page its picture and previews (the previews setting says so) and the show page its preview, with no words or functions lost, which the owner sees at design approval; focus, keys and Back; missing states, banner and icon; "Who's watching?"; version picker, speed, sleep timer, chapters and skip, subtitle style and the in-player settings sheet, keeping the press limits change A sets (today's: pause and skip 1, subtitles and audio 2, all else 5 or fewer). Research and press counts for anything new, against [Android TV quality](https://developer.android.com/docs/quality-guidelines/tv-app-quality). Then a fresh `design-critic` (two fix rounds at most), then the owner at 1080p on the real TV. Design and interaction choices recorded in octave#401 are confirmed there, from the pictures.

## Stages

A real TV only ever gets a non-debuggable, signed build. One agent at a time uses a physical device; the Shield only with the owner's word for that run.

| Stage | Built | Checked by | Waits for |
|---|---|---|---|
| 0 Foundation | Shell, workflow, release checks, gallery, focus test; **TV session runs picture and sound tests on the Shield** with local files | CI green; results written down | #408, #410; signing key and the owner's word for the Shield |
| Look check | The sample Home in the candidate colours, font and art size, signed and not debuggable | **Owner on the TV,** one run at an agreed time, before they approve design change A; findings written down | Candidate values; signing key; the owner's word |
| A Look and feel | Every screen on sample data, in a sample variant | **Owner on the TV:** Resume from Home in 1 press, Films in 3, focus never lost | Design approval, #409, signing key |
| B Browse | Server address, Recently added, Films and Shows, search, title pages, built against jellyscale's example answers | **Agents on an emulator only.** No build signs in by password, debug builds included (octave#435), and a TV cannot sign in to jellyscale's first server (JS-307), so real browsing waits for TV approval (JS-311) | The contract's examples; #411 to #413 |
| C Approve and watch | Approval with QR, "Who's watching?", Continue watching and watched marks, "Not watched yet", direct play and its controls, versions, speed, sleep timer, chapters, "How it plays", settings, HDR, surround, frame rate | **Owner on the TV,** against a test server: approve it; find a film by letter and search; TV and receiver show the format; close and reopen, it resumes; pause 31 minutes. A second emulator shows the same place. You also say whether "Who's watching?" should return after a long absence | JS-304 to JS-311; #410, #411, #414; something to approve with |
| D Every film | Conversions, switching, subtitle style, languages, next episode | **Owner:** switch audio and subtitles; a pick carries on; two episodes untouched | JS-312 to JS-316 |
| E Daily use | Artwork, people, credit, accessibility, speed, updates | **Owner:** a dogfood week on your library | JS-317, JS-319, JS-330, JS-331; a released Octave Web; server replaced; box; Play |

**Approving before Octave Web can:** the TV session owns a test-only stand-in script in `app-tv/scripts/`, for a development server, never in the app. Whether the contract allows one is unverified.

**Commands** (from `android/`): `./gradlew check assembleDebug assembleRelease` for every stage, plus `:app-tv:connectedDebugAndroidTest` once tests exist. **Models:** as [AGENTS.md](../../AGENTS.md) says: Opus 5.5 or better for design and everything a viewer sees, and for sensitive code; free models first for the rest.

**Updates without a computer** (recommended; the owner confirms channel and id). A Google Play [internal test](https://support.google.com/googleplay/android-developer/answer/9845334): up to 100 invited accounts, new builds within minutes, installed and updated by Play. The package name is fixed at first upload; the app is opted in to [Android TV](https://developer.android.com/training/tv/publishing/distribute). A build installed earlier with another key is removed first, and signs in again. The app updates itself no other way. That internal testing on TV needs no review is unverified.

**Test media** (generated or downloaded at test time; none committed):

| Format | Source |
|---|---|
| H.264, HEVC, AV1, HDR10, subtitles, AC-3, DTS core | Generated with ffmpeg (`generate-samples.sh` and `make-vobsub.py` from the tag) |
| Dolby Vision 5, 8.1, 8.4 | [Dolby Laboratories' test contents](https://github.com/DolbyLaboratories/dolby-vision-contents); no licence stated, so testing only |
| DTS-HD MA 5.1 and 7.1 | Short FFmpeg test-suite streams, as jellyscale uses; licence unverified |
| Dolby Digital Plus with Atmos | [Dolby's test signals](https://professionalsupport.dolby.com/s/article/Endpoint-Device-Testing-for-Streaming-Services?language=en_US), testing only; download unverified |
| **TrueHD with Atmos, Dolby Vision 7** | **Unsolved.** Only the owner playing their own files |

## Gates

Binding from the first build ([AGENTS.md](../../AGENTS.md)). Tests are mostly integration tests through the screens; build and device checks are not tests. An emulator proves nothing about decoders, HDR, speed or memory on a box.

| Gate | Before merge | Before release |
|---|---|---|
| Every journey with D-pad, Select, Back | UI tests | By hand on both boxes |
| Text 24 px or more, ring 3 px or more, contrast | The generator's contrast gate; focus-visibility checks; text and ring sizes in the design review of each screen | Sofa view |
| No wrong, lost or invisible focus, 3 runs of 500 presses | Emulator run | Both boxes |
| Names, reduced motion, captions, at most 3 flashes a second | UI and accessibility checks | TalkBack pass |
| Nothing lost at 200% text (words and functions; pictures drop from 130%, seen by the owner at design approval) | Every control reached with the remote at 115%, 130% and 200% | Spot check |
| Low memory: 280 MB total, 200 MB anonymous plus graphics | 1 GB emulator as warning | Low-memory box |
| Baseline Profile, both ARM ABIs, 16 KB pages | Release APK check | Install on both |
| Reports every 10 s and 30 s, never over 45 s | Against a stand-in | Test server |
| "Unknown" for unreported facts; HDR only when the display says | UI tests | Shield |
| Unknown reason, action or field shows the general message | Contract vectors | Same |
| **Safety:** credential only in the protected store and only to its server; one client; no token in a link; 3xx and status 0 are errors; no other origin beyond the platform's sign-in, store and update services and a server-named identity provider; plain HTTP only at home, after a warning; development builds only to development servers; no token, password or authenticated link in logs or screens; media link in no log, store, screen, cache or saved state; no third-party SDK; no debug tooling or request logging in release; keys outside every checkout | Tests that plant marked secrets and scan logs and storage; dependency and APK checks | Same scan on a release build |
| No crash in the dogfood week; after Play release, crashes under 1.09%, not-responding under 0.47% | none | Dogfood log; Play's figures |

**Speed targets** are provisional until measured and agreed: on the Shield and the box, focus, cold start and janky frames from stage A, 150 MB after scrolling Home from B, playback and switching medians from C.

## Product Owner calls, open to the owner's veto

Already recorded in octave#401, so not repeated here: matching search on the TV, the first Home, leaving out "Change Home" and Fire TV, in-player subtitle size and style, and accepting jellyscale's "no" on home-network discovery.

- The scope above.
- A public store release is not part of this plan.
- Chapters and skip intro are left out of the release if jellyscale's tasks slip or it says no.
- Compose Foundation; `tv-material` only where it saves real work. Navigation 3, constructor injection, no injection framework.
- Styled (ASS) subtitles: a test decides whether Media3's partial styling is enough or a native renderer is added; jellyscale's JS-314 expects the film's own fonts.
- A film's link may carry its own one-playback secret: used as the server gives it, never logged, cached, saved or shown, and the app never puts a token in a link. The `AGENTS.md` wording allows this; no change is proposed.

## Risks

| Risk | Response |
|---|---|
| The web session is the only source of every library and dependency | Requests in order; work in "Now"; the agreed second look |
| Octave Web's approval page is late | Stand-in for testing; the release waits. Approval-only reopens if the TV must ship before Octave Web works with the new contract, or households have no second device (octave#401) |
| A household has only iPhones | Octave Web's first release does not promise Safari (octave#401), so it may be unable to approve a TV |
| jellyscale lets a TV hold only one sign-in | Back to the Product Owner before anything of "Who's watching?" is cut |
| jellyscale's chapters slip | Release without chapters and skip intro |
| Compose misses focus or frames on the box | Test early; after two tuning rounds, bring the numbers |
| A format fails on Media3 | Server conversion with its reason, never a black screen |
| Device search too heavy for a very large library | Measure 50,000 titles on the box; switch Search off if a limit breaks, and tell jellyscale (#325) |
| A public store release later | It needs the publishing permission octave#401 lists as undecided, which only the copyright holder can give |

## Unverified

The new contract's shape; that a development jellyscale runs in CI; Media3 with Dolby Vision in MKV, embedded fonts and frame-rate switching on the Shield; TalkBack and profile generation on a TV emulator; how many films have named chapters; Compose focus and memory (an earlier agent spike survives only as summaries).

## Progress

- [ ] Stage 0 (in progress: packaging and safety checks) · [ ] Look check · [ ] Design supplement · [ ] A · [ ] B · [ ] C · [ ] D · [ ] E and release
