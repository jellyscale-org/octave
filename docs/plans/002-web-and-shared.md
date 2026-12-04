# 002: Octave Web and the shared files, to completion

Platforms: web and shared (including the Android libraries the TV app uses). Not the TV, phone or Apple apps. Date: 2026-11-28; updated for #435. Plan approved (provisional; the owner can veto, #401, #435). It approves no design, release or guiding document.

## In plain words

- **What can be finished now:** test and app dependencies for Android, the design's colours, words, fonts and icons turned into code, the web app's empty shell with its security and speed checks, the video player on Android and on the web (with local test films), and the TV's server-address rules.
- **Sign-in:** no client or library takes a name, password, passkey, sign-up or invitation, debug builds included (#435). Web and phones sign in on the operator's sign-in page; a TV is approved. Genres and hand-made collections wait for jellyscale.
- **What waits for the owner:** admin screens. Octave Web only, for operators (`PRODUCT.md`); none is built before the owner approves its design. Default languages and the storage budget belong to completion, not to the first web release (#435).
- **What waits for jellyscale:** its contract v1 is published; its test server does not exist yet. Provider sign-in, TV approval, browsing and playing are built as its contract and stops land. Nothing is built against its earlier contract (#397).
- **The order that matters:** web sign-in and the page that approves a TV come before the Android TV app ships (#398).
- **No dates.** jellyscale gives none.

## Done when

1. In installed Chrome and in Firefox, against jellyscale's test server, a viewer signs in on the operator's sign-in page, approves a TV, browses Films and Shows, finds a title by search, resumes from Continue watching, and watches with their audio and subtitles, including films the server converts.
2. Every refusal shows plain words and an action; an unknown one shows the general message.
3. jellyscale ships a pinned, licensed Octave Web release that rebuilds from its tag to the same digest (JS-317).
4. Every binding gate in `AGENTS.md` that applies to the web is shown to pass, with its output.
5. `shared/` holds the tokens, words, fonts, icons, pinned contract and test cases, with generated files checked in and CI failing when one is stale.
6. The TV app has the Player, Session, Contract, Catalog and Playback libraries it asked for (#410–#414); the Session library has no password path.
7. Titles show synopses, wide artwork and people, with a placeholder for a missing photo, and an about section shows TMDB's logo and notice when the server says its data is in use (#400).
8. Default languages and the storage budget land once their admin design is approved; the first web release does not wait for them (#435).

**Browsers the first release promises:** desktop Chrome and Firefox (checked in CI), and Chrome on Android once tried on our own emulator. Edge is not claimed until tried. Safari and Apple devices come later: no promise, testing or Safari-only work, and nothing that blocks them on purpose.

Beyond this plan until asked for: what jellyscale plans after its first stage (genres, hand-made collections, profiles, invitations, server search and filters, viewer-arranged Home, trailers, review scores, watching in step), and the phone and Apple apps. The one exception is the titles' information and TMDB credit right after stage 1 (#400).

## Where jellyscale stands (`origin/main` at `4ffde0f`)

JS-301 is merged: the new server starts and serves contract v1. There is no `internal/contract/openapi.yaml`; its `internal/contract/v1/*.json` fragments are joined at start into the served document pinned in `shared/contract/`. No test server is ready yet. Order is `tasks/order.txt` in the jellyscale repository.

| Point | Tasks | What it gives Octave |
|---|---|---|
| Contract first appears | JS-301 (merged) | Server identity, the published contract, one list of reasons |
| **First stop** | JS-307 (after 302–306) | A test server to run ourselves; sign-in through the operator's identity provider in a browser and a phone emulator (JS-305, JS-307); Films, Shows, title details, letter positions, public posters, chapters (#328). A TV cannot sign in yet (JS-311) |
| **Second stop** | JS-308–311 | Playing files as they are; one history and Continue watching (watched marks in lists, #327); the web's cookie sign-in and TV approval (JS-310, JS-311) |
| Rest of stage 1 | JS-312–316, 318 | Conversions, subtitles, languages, storage budget |
| Web inside jellyscale | JS-317 | Needs our release: sign in, approve a TV, browse, play in Chromium |
| Right after | JS-330, 331 | Synopses, wide artwork, people; the TMDB credit |

There is no password sign-in at either stop, nor in any debug build (#435). The web signs in on the provider's page with a cookie page scripts cannot read (JS-310); a TV signs in only by approval (JS-311), so real TV browsing waits for it. Octave still asks jellyscale for the sign-in reasons it cannot tell apart (#338) and for the title-menu actions about a viewer's place (#336); both requests are open.

## Order

Milestones 1–4 are done; 5a, 5b, 5c and 6a are on `main`. The rest follow what they wait on.

| # | Milestone | Waits on | Issues |
|---|---|---|---|
| 1 | Android dependencies | done (#416) | #408 |
| 2 | Design files become code | done | #409.4 |
| 3 | Design approved and merged | done: language, screens, title menu and sign-in words (#433, #442, #446) | #409.1, .2, .5, #435 |
| 4 | Web shell and gates | done (#422) | |
| 5 | Android Player library | 5a–c on main; 5d next | #410 |
| 6 | Android Session, first half | 6a on main; 6b next; no password path | #411, #435 |
| 7 | Web player on local films | 4, 6 | |
| 8 | Web components and screens on sample data | 2, 4; the approved web design and title menu; place actions on jellyscale#336 | |
| 9 | Contract pinned and models generated | JS-301 published | #412 |
| 10 | Browsing: web and Catalog library | 8, 9; library JS-307; web on the real server and Continue watching JS-311 | #413 |
| 11 | Sign-in and TV approval: web and Session | 6, 8, 9; JS-305, JS-310, JS-311; reasons on jellyscale#338 | #398, #411, #435 |
| 12 | Playback: web and Playback library | 5, 7, 9; JS-311 | #414 |
| 13 | First Octave Web release | 10, 11, 12; not default languages, storage budget or admin | #398, JS-317 |
| 14 | The rest of stage 1, and complete | JS-312–316, 330, 331; default languages and storage budget after their design is approved | #400, #435 |

Every pull request is reviewed in a fresh context (`change-review`) and shipped with `ship`. UI work loads `frontend-design`, then `impeccable`.

## Models

The model rule, to spare usage limits: free models wherever no application code is written; Sonnet 5.5 writes application code, Opus 5.5 for sign-in, playback and the video player; otherwise Opus only at the decision points below.

**Free** means `opencode/hy4-flash-free` or `opencode/beam-free`: tests (except security, sign-in, playback and player tests), test films and cases, CI and build files, scripts that run checks, documents, research, logs.

| Milestones | Application code | Tests and other work |
|---|---|---|
| 1 | none | free |
| 2, 4, 8, 9, 10, 13 | Sonnet 5.5; Opus 5.5 for the web's one client | free; Sonnet 5.5 for security tests |
| 3 | none | Sonnet 5.5 designs and critiques (judgment); free renders and runs checks |
| 5, 6, 7, 11, 12 | Opus 5.5 | Sonnet 5.5 tests; free makes films and runs checks |
| 14 | Opus 5.5 for playback and player, else Sonnet 5.5 | as the rows above |

- Free models never write or test security code (sign-in, credentials, the network client, security policy, link guard), and never get a credential, private data, a household server or a device.
- A free model's work is checked from its diff and a run by someone else; "passes" from it is not evidence. After it fails the same step twice, Sonnet 5.5 takes over.
- `change-review` runs on Sonnet 5.5.
- Session code counts as sign-in, so Opus 5.5 writes it: `android/session/` (6, 11) and the web's one client, wherever it changes (4 onward).

**Opus 5.5 at high effort, decision points only:**

1. Security boundary: the web's policy and one client (4), the credential path (6, 11), each before merge.
2. Player and playback: each interface before it is built and its review before merge (5, 7, 12, 14).
3. Contract fit, once, when it is first pinned (9): what the screens and players lack, and what to ask jellyscale.
4. Release: go or no-go on the first release (13) and on "complete" (14).

The Product Owner also stays on Opus 5.5 high, as `AGENTS.md` says.

## Milestones

**1. Android dependencies (done, #416).** The work on `chore/tv-dependencies`, with its dependency record; reconcile the open Dependabot pull request #406.
Check: `./gradlew check assembleDebug assembleRelease` in `android/`, and CI.

**2. Design files become code (done).** Tokens, words, fonts, icons and the wordmark are generated into both clients. Breakpoints preserve the web's existing layout edges. Contrast and reduced-motion variants are generated for web CSS and Android Kotlin, and the contrast gate checks standard and more. The generator refuses a colour pair below its contrast threshold. Reason keys are marked working names until 9. Nothing published shows the wordmark before the owner approves it. No Swift output until the Apple app's first code.
Font check, 2026-12-01: the upstream `vercel/geist-font` is not archived (pushed 2026-11-06; release v1.9.2 on that date) and the distribution repository `google/fonts` is active (pushed 2026-12-01). Both faces publish under OFL-1.1 with no Reserved Font Name. `shared/fonts/sources.json` pins Geist at `google/fonts` commit `121c8e30e20960139d24d1e93f350745205dd680` (upstream `a6d260e6cbc07eafdfad438f33601fe3c38b1e6f`) and Geist Serif at `5e0102e8ac5ead51ebb11e0964f1d1fea2f0b185` (upstream `a2026e99b3f1b36ffb6c0473fdf383e97d3f9d5a`), with each source's SHA-256. The web ships Geist at weights 400 to 700 and Geist Serif 400; Android ships static Geist 400, 600 and 700 and Geist Serif 400. `shared/tools/subset-fonts.py` (fonttools 4.62.0, brotli 1.2.0) downloads into a fresh empty temporary directory, verifies the hashes and emits one Latin woff2 subset per face (64,356 bytes total: Geist 27,292; Geist Serif 37,064) and four matching TTF subsets for Android (249,484 bytes total). Keeping all layout features preserved `ss05`, `ss09` and `tnum` in every Geist output and `ss05` and `tnum` in Geist Serif, verified with fontTools; the serif source has no `ss09`. Repeating the build gave identical hashes. The OFL text sits beside each family's files and in both clients; no font host is used at run time.
Budget check, 2026-12-01: first load is 116.5 kB gzip of scripts and styles against the 200 kB budget; the two fonts are 64.4 kB and are outside that scripts-and-styles limit, 180.9 kB in total. The lab's median of five throttled cold loads with Home's serif title is LCP 548 ms mobile and 544 ms desktop, with CLS 0.000 on both.
Check: `node shared/tools/generate.mjs --check` in CI fails on a hand edit; both outputs compile.

**3. Design approved (done).** The language, first-release screens, title menu and sign-in words are approved and on `main` (#433, #442, #446). Admin screens are outside this milestone; their design is not yet made or approved (#435).

**4. Web shell and gates (done, #422).** `web/` (React, React Aria Components, Vite, TypeScript), `.github/workflows/web.yml`, an npm Dependabot entry, `web/README.md`. Single-page app, relative asset addresses so one build serves `/` or a prefix, hashed assets, no service worker. Lint forbids HTML injection, storage APIs and any network call outside the one client (same origin, `redirect: "error"`). Content-Security-Policy starting `default-src 'none'` with `'self'` sources, `frame-ancestors 'none'`, Trusted Types; prove it in the browser (the earlier spike's findings on hls.js's worker and React Aria's inline styles are unverified on today's versions). Size check: 200 kB of scripts and styles for signed-out and Home, player code separate. Lab Core Web Vitals and axe runs in installed Chrome. A release build holds no debug page.
Check: `pnpm check`, `pnpm e2e`, `pnpm budgets` in `web/`; a test page under the policy blocks an inline script and an other-origin request.

**5. Player library** (`android/player/`). Media3 behind an interface: capabilities, HDR10 and Dolby Vision, surround passthrough, frame-rate matching, picture shape, audio and subtitle tracks, subtitle style from the TV's caption settings, speed, given chapter positions, load errors and stalls as events, "Unknown" for anything unreported, buffers within the low-memory limit. HLS too. Takes an injected HTTP client (Session's, without the credential); follows no redirect; replaces Media3's logger; no media cache. Copy the engine and tests from `react-native-final` without the old bridge or Session imports, and the two vector files into `shared/`. Land it in small pull requests, original-file playback first so the TV session can start its picture and sound tests; 5a to 5c are on `main`.
Check: `./gradlew :player:check`; instrumented tests on our own emulator play generated films; a redirect and a canary link in the log both fail. Hardware runs are the TV session's, each with the owner's word.

Landing order (#410):

- 5a (done): original files (`http`, `https`, `file`): start position, play, pause, seek, states and failures, no redirect, no cache, buffer cap. JVM tests with sound only.
- 5b (done): audio and subtitle choices at load and while playing, subtitle drawing, size, style and sample, speed, chapter positions, audio-focus suppression. Picture subtitles, timings and caption settings are unproven on a device.
- 5c (done): device capabilities (video decoders and named profiles, display HDR, passthrough formats); picture and sound facts from the player's own events (decoder, format, decoded size, pixel shape, frame rate, Dolby Vision profile, range shown, sound output), each Unknown when unreported, HDR named only when the display reports it; Dolby Vision decoders hidden from a display without Dolby Vision, so profiles 8.1 and 8.4 play their base layer and others are refused, and a Dolby Vision picture refused where no decoder lists its profile; frame-rate matching with the exact rate (non-seamless only from Android 12, within the viewer's setting), cleared while paused and on end, failure and release; passed-through sound decoded at other speeds and passed through again at normal speed, normal speed kept where the device cannot decode it, and a fresh output after a receiver or TV changes; a track or speed switch reported in progress and, on failure, undone with the old one playing on. No new dependency. Unproven on a device: everything with a picture, HDR and Dolby Vision, real passthrough, receiver changes, and frame-rate switching (Android 11 may need the window's display mode). Known gap: profile 7 on a TV without Dolby Vision is refused, not played as its HDR10 layer; Media3 adds that fallback in 1.12.0, which is only a release candidate (1.12.0-rc01) today.
- After the first Shield run (#530, #531): a sound decoder bundled with the player (FFmpeg's Dolby Digital, Dolby Digital Plus, DTS and TrueHD decoders, through Media3's FFmpeg module) decodes passed-through sound at other speeds where the TV has no decoder of its own; before Android 12 the window chooses a display mode at the film's rate, at the same resolution; the rate is kept through a pause on every version and given back at the end, on failure and on leaving. Proven on our emulator: the four formats play at 1.5x through the bundled decoder. Unproven on a TV: passthrough to decoding and back on the Shield, the mode switch and its return on Android 11, memory, and whether keeping the rate through a pause looks right on Android 12 and later.
- 5d: HLS, held to its link, with the vector files in `shared/`.
- Emulator tests with generated films, before milestone 5 is ticked.

**6. Session, first half** (`android/session/`). Server address and identity rules, plain HTTP only to this device or the home network after a warning, protected credential store, the one client, the media client without the credential, public pictures through it. First the manifest settings plan 001 requires (data extraction, cleartext), agreed with the TV session, and the `targetSdk` revisit. Address vectors into `shared/`. No sign-in calls and no password path in any half (#435); 6a is on `main`.
Check: `./gradlew :session:check` runs the shared address cases and redirect, 3xx and status 0 tests.

Landing order (#411):

- 6a (done): address and plain-HTTP rules (`shared/cases/`), and the client that holds no credential, for media and public pictures. No new dependency: OkHttp, MockWebServer, JUnit and Robolectric as recorded for the Player.
- 6b: the protected credential store.
- With 11, once the contract is published: the signed-in client, server identity, refusals.

The app that takes `:session` must set `cleartextTrafficPermitted="true"` in its network security config, because Android cannot express the home network's ranges; the library holds plain HTTP to this device and the home network. Its data-extraction rules stay. The library declares `INTERNET`. The app shows the warning before it uses an address that needs one. That app makes no request except through a client from `:session` (no other HTTP client, URL connection or WebView), and hands Player only such a client.

`targetSdk` stays 36, revisited 2026-11-28: [targeting 37 blocks the home network](https://developer.android.com/privacy-and-security/local-network-permission) until the viewer grants `ACCESS_LOCAL_NETWORK`. Raising it needs that request in each app first.

Unproven: address classification and the cleartext setting on a device.

**7. Web player on local films.** From `docs/design/web/player.md` and screen 07: `<video>`, with hls.js loaded only when needed; seek, audio switch, WebVTT, stall watchdog, keyboard controls, "Unknown" facts. A link guard (shared vectors) refuses any address outside the media link, so a link is never logged, stored or put in the address bar. Fixtures are made by script.
Check: `pnpm e2e` plays, seeks and switches tracks in Chrome and Firefox; a hostile playlist is refused.
Note: the link guard must also stop `window.open` and location navigation, which the Content-Security-Policy does not.
Built on local films. The player's one media client (`web/src/player/mediaFetch.ts`) asks only inside the link (`shared/cases/media-links.json`), with `redirect: "error"`, no cache and no cookie; hls.js (only for a stream, no worker) and WebVTT subtitles (handed to `<track>` as revoked `blob:` addresses) go through it. A browser without Media Source Extensions does not play a stream. While a link is held, `window.open`, navigations and every activation of a link to it are refused. Policy change: `media-src 'self' blob:` only. Single-key shortcuts follow the stored Settings preference (`useViewer().preferences.singleKeys`); Space, arrows and Escape always work. On the player the app-wide `?` sheet is off, so `?` opens only the player's list. A subtitle that does not answer within 10 s is cancelled and fails playback, ahead of the 15 s stall watchdog. Lint lets only `mediaFetch.ts` use bare `fetch`, `preferences.ts` bare `localStorage` and `linkGuard.ts` `document.open`; every other ban holds in those files. The player's keys, skip buttons, their names and both shortcut lists follow the stored "Skip back and forward by" step (5, 10 or 30 seconds; screen 08). The skip icons still draw "10", as the icon set in `foundations.md` fixes them; an icon per step is the design's to decide.
Not in the page's control: an original file plays from `<video src>`, which holds the link in the page, follows a same-origin redirect (the policy refuses another origin) and sends the same-origin cookie. The `AGENTS.md` redirect rule holds for it only if jellyscale answers media without a redirect (jellyscale#326) and its session cookie is not sent to media links, which then carry their own permission; both are unconfirmed. Whether to rely on that or not play original files on the web is for the Product Owner; changing the rule is the owner's.
Unproven: audio choice for an original file (Chrome and Firefox expose one track), HDR, speed (no web design draws it), resume position, picture in picture in Firefox (no API), and media links working without the cookie.

**8. Components and screens on sample data.** From `docs/design/web/` and `docs/design/title-menu.md`: Home, Films and Shows, film and show pages, search, player controls, settings, sign-in on the provider's page, approve a TV. The title menu's Mark as watched or not, Clear your place and Remove from Continue watching show only once jellyscale#336 says what the server does. Screens take small display types we own, filled from sample data in a dev build; the contract is mapped onto them in 10–12.
Check: keyboard-only journeys, axe with no serious or critical finding, 200% zoom, reduced motion, light and dark; design review of screenshots.
Note: before any component that announces, solve React Aria's `innerHTML` assignment, which Trusted Types refuses; never with a default policy.

**9. Contract (first slice done).** Pin the document jellyscale serves for v1 and its examples in `shared/contract/` by its commit, with an update script. It is the server's joined `internal/contract/v1/*.json` at `d28a329e`, not the old `openapi.yaml`; it has sixteen operations for identity, the contract, devices with their list and removal, the signed-in person, sign-in, its return, the web sign-in's start and finish, the Films and Shows lists with their letter positions, and a title's details. `shared/tools/update-contract.mjs` fetches those fragments and joins them as jellyscale does. Generate TypeScript models in `web/src/contract/` and Kotlin models in `android/contract/`, checked in and covered by `generate.mjs --check` in CI; a whole number, and a whole number that may be absent, keep their types in both models, so a title's year reads as one, and so do a list that may be absent and a reference that may be absent. Tolerance cases in `shared/cases/contract-tolerance.json` run on both platforms: an unknown field is ignored, an unknown reason keeps its action, and an unknown action becomes `retry`. `shared/words/reasons.en.json` covers all 20 reasons, including sign-in redirect reasons, and all six actions; its working-name entries for design states without contract names are marked. `not-offered`, `unavailable`, `unknown-address` and `version-not-served` explicitly use the general message because the design gives them no specific sentence. Sign-in failures without a more specific approved state reuse the approved sign-in-failed title; `provider-refused`, `provider-cannot-renew` and `provider-did-not-ask` add the ask-operator sentence their contract action gives. `wrong-origin`, `device-not-found`, `request-timed-out` and `too-busy` use the general message and `reload` shows OK, each marked `designReview` for design to approve its own state. CI fails when a contract reason or action has no words. The identity check, refusal handling and request code are not in this slice. Repeat the pin on each `from:jellyscale` notice.
Check: every published example answer decodes on both platforms; the stale check fails on a hand edit and the coverage check fails on a missing word.

**10. Browsing.** Web screens from the approved `docs/design/web/` on real data, and `android/catalog/`: Recently added, Films and Shows in pages with letter positions and sorting, details, versions, tracks, chapters; title search and "Not watched yet" on the device (watched marks arrive with JS-309). Continue watching, mark watched and removal at the second stop. The web asks for the lists through the one client: `web/src/data/catalog.ts` pages with the server's own cursor until the list ends, asks for the letters by their order, and keeps a refusal's reason with an action this release can follow; an answer the contract does not describe fails without breaking. Before then the web is built on the contract's examples and only the library meets the test server; no development proxy signs in for the page.
Check: library tests against the test server; browser tests against the contract's examples, then the test server from JS-311; memory of a large device-side search measured on our emulator.

**11. Sign-in and approval.** Web, from `docs/design/web/account.md` and `docs/design/screens/01-sign-in.md`: sign in on the provider's page, with a cookie page scripts cannot read, returning to the page asked for; sign-out, an ended sign-in, the protection from other sites as the contract states it, and the approval page: the code typed or prefilled from the QR link, the asking device shown, fresh proof at the provider, never approving by itself. Both pages warn above the buttons when the browser reports no secure context (`window.isSecureContext`); provider sign-in over plain HTTP is unproven and asked in jellyscale#338. Octave asks for no name, password or passkey in any build. Session: the signed-in client, TV approval and several people on one TV if jellyscale allows it (unproven; the TV session files the question); no password path. Tell #398 when approval works.
Check: journeys against the test server; a scan of storage, response bodies and logs finds no credential or code; a security review (decision point 1).

**12. Playback.** Web, from `docs/design/web/player.md`, and `android/playback/`: play, resume, start over, version choice, reports every 10 s playing and 30 s paused (never over 45 s apart), noticing an ended playback, refusals with reasons, next episode. Port the old cases into `shared/` as written rules, not code.
Check: shared cases pass on both; on the test server, play, pause past the timeout, seek and resume on a second client; a recording shows the report timing.

**13. First release.** About and licence notices, source offer, release workflow, digest rebuild, measured gates, a screen-reader pass. It does not wait for default languages, the storage budget or admin screens (#435). Agree with jellyscale how it serves the build (filed as soon as both boards are searched, while JS-317 can still take it; comment on #318 where it already covers a point): unknown paths return the app, the policy headers, cache rules so an upgrade never strands an open page, and the approval link's code kept out of its logs. Answer #398 and #318.
Source offer for FFmpeg's LGPL: every Android release tag attaches `ffmpeg-7.1.6.tar.xz` (the version `android/player/src/main/cpp/CMakeLists.txt` pins) and that `CMakeLists.txt`, as `android/player/src/main/assets/ffmpeg/NOTICE.txt` promises, and the app's licence notices show that notice and `COPYING.LGPLv2.1`. Not done yet: no release workflow attaches them, no screen shows the notices, and the TV app's README doesn't mention them.
Check: two builds from the tag give one digest; jellyscale's test server image serves it at `/` and signs in, approves, browses and plays in Chromium.
Note: ask jellyscale to send `X-Content-Type-Options: nosniff` and `Referrer-Policy: no-referrer` with the build.
Note: platform checks are not required checks on `main` (a path-skipped workflow would block the merge); shipping waits for every check that runs.

**14. Complete.** Conversion notices and "how it plays", quality as offered, every subtitle kind the contract delivers, languages and remembered picks, autoplay with countdown and "Still watching?", Settings, chapters; then synopses, artwork, people and the TMDB logo and notice. Default languages and the storage budget join once the owner approves their admin design; genres and hand-made collections stay out (#435). New releases as jellyscale's features land; Kotlin libraries extended to match.
Check: "Done when" above, each line with its output.

## Safe to build before the contract, and not

- **Safe:** generators, tokens, words, components and screens on our own display types, the player engines, address and storage rules, wording and link-guard cases, CI and security gates.
- **Not until 9:** API types, request code, refusal decoding, a fake server shaped like the contract, mapping answers to screens. A capability declared in the new contract may be built against its examples before it is served.

## Gates and rules touched

- Web (4 onward): Core Web Vitals in the lab, WCAG 2.2 AA, keyboard-only, contrast, 200% zoom, reduced motion, captions, flashing, screen-reader pass per release, first-load size, player code only on opening a title.
- Credential and media link (6, 7, 11, 12): cookie unreadable by scripts on the web; one authenticated client; one origin; no redirect; nothing logged, stored or shown; no password path in any client or library, debug builds included; no third-party SDK, font host or script (#435).
- Playback (12): report timing, "Unknown" facts, no crash on unknown reasons.
- TV-facing libraries (5, 6, 12): memory limits, both ARM architectures, 16 KB pages, no debug tooling in release.
- Architecture: dependencies point only as `docs/architecture.md` says; nothing is shared at run time across platforms.

## Dependencies

Checked 2026-11-28 against the npm registry and GitHub API (none archived; all pushed in the last week unless dated). Re-check and pin at adoption.

| Dependency | Version (published) | Licence | Note |
|---|---|---|---|
| react, react-dom | 19.3.1 (10-14) | MIT | |
| react-aria-components | 1.22.1 (10-09) | Apache-2.0 | |
| react-router | 8.5.3 (11-24) | MIT | library mode |
| vite, @vitejs/plugin-react | 8.4.0 (11-26), 6.3.0 (11-09) | MIT | |
| typescript | 7.0.2 (07-08) | Apache-2.0 | **typescript-eslint needs <6.1**: likely pin 6.0.x; check at adoption |
| eslint, typescript-eslint | 10.16.0 (11-27), 8.74.0 (11-23) | MIT | |
| vitest, @testing-library/react, jsdom | 5.1.2, 16.3.3 (08-27), 31.0.1 | MIT | testing-library last pushed 08-27 |
| @playwright/test, @axe-core/playwright | 1.65.1, 4.14.1 | Apache-2.0, MPL-2.0 | test only |
| hls.js | 1.7.4 (10-28) | Apache-2.0 | lazy chunk; adopted 2026-11-29: npm latest 1.7.4 (published 2026-10-28), package and LICENSE Apache-2.0, `video-dev/hls.js` pushed 2026-11-23, not archived (GitHub API) |
| @tanstack/react-query | 5.108.4 (11-23) | MIT | add only when browsing needs it |
| openapi-typescript | 7.13.0 (02-11) | MIT | dev only; wants TypeScript 5; repository last pushed 09-25 |
| style-dictionary | 5.8.0 (11-03) | Apache-2.0 | only if it handles the design's resolver file (unverified); else a small script |
| pnpm | 12.23.0 (11-22) | MIT | with Node 24 |

Player library, checked 2026-11-28 (versions and licences from Google Maven and Maven Central POMs; repository state from the GitHub API):

| Dependency | Version (published) | Maintenance | Licence |
|---|---|---|---|
| Media3 (`exoplayer`, `datasource-okhttp`) | 1.11.1 (2026-09-11); 1.12 is a release candidate | `androidx/media` pushed 2026-11-27 | Apache-2.0 |
| OkHttp | 5.5.1 (2026-10-22) | `lysine-dev/okhttp` pushed 2026-11-28; it [moved from `square/` to the Commonhaus Foundation](https://jakewharton.com/the-lysine-contingency) with the same maintainers | Apache-2.0; its public suffix list is [MPL-2.0](https://publicsuffix.org/list/public_suffix_list.dat) |
| MockWebServer (`mockwebserver3`), tests only | 5.5.1 (2026-10-22) | same repository | Apache-2.0 |

`media3-ui` 1.11.1, for its subtitle view only (same repository, checked 2026-11-29: pushed 2026-11-27, not archived, Apache-2.0), brings AndroidX `recyclerview` 1.3.0, `core` and `customview` (Apache-2.0 by their POMs).

Bundled sound decoder, checked 2026-12-03 (FFmpeg's release page and signature, GitHub API, Google Maven and Maven Central POMs):

| Dependency | Version (published) | Maintenance | Licence |
|---|---|---|---|
| FFmpeg, built from source with only the `ac3`, `eac3`, `dca` and `truehd` decoders, `avcodec`, `swresample` and `avutil` | 7.1.6 (2026-12-01, the latest point release of the 7.1 branch), pinned by SHA-256 in `android/player/src/main/cpp/CMakeLists.txt`; the tarball's signature checked against FFmpeg's release key `FCF9 86EA 15E6 E293 A564 4F10 B432 2F04 D676 58D8` | `FFmpeg/FFmpeg` pushed 2026-12-03 | LGPL-2.1-or-later as built (no `--enable-gpl`; its `config.h` says so) |
| Media3's FFmpeg module, its Java classes and JNI wrapper copied unchanged from tag `1.11.1`; Media3 publishes no build of it | 1.11.1 | `androidx/media` pushed 2026-12-03 | Apache-2.0 |
| `media3-decoder` (its base classes) | 1.11.1 | same repository | Apache-2.0 |
| `androidx.annotation` (already brought by Media3; now compiled against) | 1.10.0 | Google Maven lists 1.11.0 | Apache-2.0 |
| `checker-qual`, compile only (already in the build) | 3.43.0 | `typetools/checker-framework` pushed 2026-12-03 | MIT |

Built with NDK r27d (27.3.13750724) and the SDK's CMake 3.31.5, pinned in `android/gradle/libs.versions.toml`. Both come preinstalled on GitHub's `ubuntu-22.04` runner image ([its README](https://github.com/actions/runner-images/blob/main/images/ubuntu/Ubuntu2204-Readme.md), read 2026-12-03), because AGP fails on a CMake version it can't find instead of installing it. If a new image drops either one, CI fails at `configureCMake` until the pin follows the image or a workflow installs the version. The libraries are built for `arm64-v8a`, `armeabi-v7a` and `x86_64` (emulators). Each library is linked for 16 KB pages and stripped in release: about 1.2 MB (arm64), 1.1 MB (armv7) and 1.3 MB (x86_64). FFmpeg is compiled with `-fstack-protector-strong -D_FORTIFY_SOURCE=2`. Each ABI and build type downloads its own copy of FFmpeg's source, checked against the pinned SHA-256. FFmpeg decodes what a file holds, so watch FFmpeg's [security page](https://ffmpeg.org/security.html) and take each 7.1.x point release that fixes a decoder we bundle; move to a newer branch before 7.1 stops getting releases. The app carries FFmpeg's notice and LGPL text in `android/player/src/main/assets/ffmpeg/`. Dolby Digital's and DTS's patents are a question for the owner before a store release; unverified here.

Media3 also brings Guava (Apache-2.0, `google/guava` pushed 2026-11-28) and `exifinterface` (Apache-2.0). Its manifest adds `ACCESS_NETWORK_STATE` and `WAKE_LOCK` to an app.

Contract models, checked 2026-11-28: `kotlinx-serialization-json` 1.13.0 and its Kotlin Gradle plugin (Kotlin 2.4.21), pinned in `android/gradle/libs.versions.toml` and in Gradle's verification metadata. Version and last-updated date are from Maven Central's metadata; maintenance and licence from the GitHub API: `Kotlin/kotlinx.serialization` pushed 2026-11-27, not archived, Apache-2.0. GPL-3.0-or-later compatible. TypeScript models and the pin script are small local scripts in `shared/tools/`, so they add no dependency.

**Check at adoption** (not checked today): coroutines, a picture loader, a QR library (TV), any new CI action, styled or image subtitle renderers. The Geist fonts were checked at adoption in milestone 2.

Toolkit: React with React Aria Components and Vite, chosen in a provisional ruling on #401, resting on the architecture proposal (`stack.md` §5, unmerged). No board comment records final approval for it: #389's numbered answers do not name it.

## Provisional rulings

Provisional; the owner can veto.

1. "Complete" is "Done when" above: jellyscale's first stage plus #400, and default languages and the storage budget once their admin design is approved (#435). Later stages are planned as they arrive.
2. Browsers: as under "Done when". Safari waits on an earlier relayed remark.
3. Plain HTTP: the web's sign-in and approval pages warn above the buttons when the browser reports no secure context; the words name the sign-in service, not a password (#435, #446).
4. No development-server sign-in proxy. It would hold the credential outside the browser's protected store and add a second signed-in path, for a gap the contract's examples cover.
5. Swift tokens and words come with the Apple app's first code.
6. The serving needs in milestone 13 may be filed on jellyscale's board, after searching both, in general wording, labelled `from:octave` and web.
7. The design may be approved in two parts (milestone 3); it was.
8. Models: no free model on security tests; Sonnet 5.5 for `change-review`, design fixes and player and playback tests; Session code is sign-in and has no password path.
9. **Replaces the password first stop and milestone 11 (#435, provisional; the owner can veto):** no client or library takes a name, password, passkey, sign-up or invitation, debug builds included; web and phones use the operator's page, a TV is approved. Default languages and the storage budget belong to completion, not the first web release. No admin screen is built before the owner approves its design.

## For the owner only

- Approve the admin screens' design before any is built (#435); approve any later change to a guiding document. The language, first-release screens, title menu and sign-in design are already approved (#433, #442, #446).
- A word for each run on a physical or household device.
- Say if approving a TV from an iPhone must work in the first release; as planned, Safari is not promised.
- Confirm or veto React with React Aria.
- Confirm or veto Sonnet 5.5 where no application code is written (security, player and playback tests, `change-review`, design fixes): the model rule above gives that work to free models; `AGENTS.md` already bars them from security code.
- The signing key's place and a Google Play account (TV session).
- To make the model rule above last beyond this plan: `AGENTS.md` still allows free models simple implementation, so changing it takes a proposal and your approval.
- Say so before the first web release is published, and try it in real use.

## Risks

- **The whole plan's middle waits on jellyscale.** Milestones 1–8 are the work available meanwhile.
- **A household with only iPhones** may be unable to approve a TV until Safari is tried.
- **The web meets the real server late** (second stop); the Catalog library and the contract fit review are the early warnings.
- **Admin screens wait on the owner's approval of their design** and are not in the first release (#435).
- **Three sign-in details wait on jellyscale** (#338: reason codes, no silent return to the last person, the provider's address), as do the title menu's place actions (#336); both requests are open.
- **The contract may not fit the screens or players** (media form, subtitles, browser protection). Raise needs on jellyscale's board while it specifies JS-301–311.
- **Codec gaps in test browsers** can hide playback faults; use installed Chrome and per-browser films.
- **Sample-data screens can drift** from what the server gives; keep the display types small.

## Progress

- [x] 1 · [x] 2 · [x] 3 · [x] 4 · [ ] 5 (5a) · [ ] 6 (6a) · [ ] 7 · [ ] 8 · [ ] 9 · [ ] 10 · [ ] 11 · [ ] 12 · [ ] 13 · [ ] 14
