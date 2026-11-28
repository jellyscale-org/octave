# 002: Octave Web and the shared files, to completion

Platforms: web and shared (including the Android libraries the TV app uses). Not the TV, phone or Apple apps. Date: 2026-11-28. Approved by the Product Owner (provisional; the owner can veto, #401). It approves no design, release or guiding document.

## In plain words

- **What can be finished now:** test and app dependencies for Android, the design's colours, words, fonts and icons turned into code, the web app's empty shell with its security and speed checks, the video player on Android and on the web (with local test films), and the TV's server-address rules.
- **What waits for the owner:** web screens are built once the owner approves the design.
- **What waits for jellyscale:** its rebuilt server does not exist yet. Signing in, browsing and playing are built when it publishes its new contract and reaches its two stops. Nothing is built against its earlier contract (#397).
- **The order that matters:** web sign-in and the page that approves a TV come before the Android TV app ships (#398).
- **No dates.** jellyscale gives none.

## Done when

1. In installed Chrome and in Firefox, against jellyscale's test server, a viewer signs in, approves a TV, browses Films and Shows, finds a title by search, resumes from Continue watching, and watches with their audio and subtitles, including films the server converts.
2. Every refusal shows plain words and an action; an unknown one shows the general message.
3. jellyscale ships a pinned, licensed Octave Web release that rebuilds from its tag to the same digest (JS-317).
4. Every binding gate in `AGENTS.md` that applies to the web is shown to pass, with its output.
5. `shared/` holds the tokens, words, fonts, icons, pinned contract and test cases, with generated files checked in and CI failing when one is stale.
6. The TV app has the Player, Session, Contract, Catalog and Playback libraries it asked for (#410–#414).
7. Titles show synopses, wide artwork and people, with a placeholder for a missing photo, and an about section shows TMDB's logo and notice when the server says its data is in use (#400).

**Browsers the first release promises:** desktop Chrome and Firefox (checked in CI), and Chrome on Android once tried on our own emulator. Edge is not claimed until tried. Safari and Apple devices come later: no promise, testing or Safari-only work, and nothing that blocks them on purpose.

Beyond this plan until asked for: what jellyscale plans after its first stage (profiles, invitations, server search and filters, viewer-arranged Home, trailers, review scores, watching in step), and the phone and Apple apps. The one exception is the titles' information and TMDB credit right after stage 1 (#400).

## Where jellyscale stands (`origin/main` at `2479637`)

Nothing of the new server is built (`docs/status.md` in the jellyscale repository). `internal/contract/openapi.yaml` is still the earlier contract. Order is `tasks/order.txt` in the jellyscale repository.

| Point | Tasks | What it gives Octave |
|---|---|---|
| Contract first appears | JS-301 | Server identity, the published contract, one list of reasons |
| **First stop** | JS-307 (after 302–306) | A test server to run ourselves; password sign-in **for native apps**; Films, Shows, title details, letter positions, public posters, chapters (#328) |
| **Second stop** | JS-308–311 | Playing files as they are; one history and Continue watching (watched marks in lists, #327); **Octave Web's sign-in**; TV approval |
| Rest of stage 1 | JS-312–316, 318 | Conversions, subtitles, languages, storage budget |
| Web inside jellyscale | JS-317 | Needs our release: sign in, approve a TV, browse, play in Chromium |
| Right after | JS-330, 331 | Synopses, wide artwork, people; the TMDB credit |

The web cannot sign in until the second stop: the first stop's sign-in hands the app a credential a page could read.

## Order

Milestones 1, 2 and 4 start now, side by side, and so does the design fix in 3. 5 and 6 follow 1. 7 follows 4.

| # | Milestone | Waits on | Issues |
|---|---|---|---|
| 1 | Android dependencies | nothing (done, #416) | #408 |
| 2 | Design files become code | nothing | #409.4 |
| 3 | Design approved and merged | fixes, then **owner** | #409.1, .2, .5 |
| 4 | Web shell and gates | nothing | |
| 5 | Android Player library | 1 | #410 |
| 6 | Android Session, first half | 1 | #411 |
| 7 | Web player on local films | 4, 6 | |
| 8 | Web components and screens on sample data | 2, 3 (screens part), 4 | |
| 9 | Contract pinned and models generated | JS-301 published | #412 |
| 10 | Browsing: web and Catalog library | 8, 9; library JS-307; web on the real server and Continue watching JS-311 | #413 |
| 11 | Sign-in and TV approval: web and Session | 6, 8, 9; JS-307, then JS-311 | #398, #411 |
| 12 | Playback: web and Playback library | 5, 7, 9; JS-311 | #414 |
| 13 | First Octave Web release | 10, 11, 12 | #398, JS-317 |
| 14 | The rest of stage 1, and complete | JS-312–316, 330, 331 | #400 |

Every pull request is reviewed in a fresh context (`change-review`) and shipped with `ship`. UI work loads `frontend-design`, then `impeccable`.

## Models

The owner's rule, to spare usage limits: free models wherever no application code is written; Sonnet 5.5 writes application code, Opus 5.5 for sign-in, playback and the video player; otherwise Opus only at the decision points below.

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

**1. Android dependencies.** The work on `chore/tv-dependencies`, with its dependency record; reconcile the open Dependabot pull request #406.
Check: `./gradlew check assembleDebug assembleRelease` in `android/`, and CI.

**2. Design files become code.** Colour, spacing and message text are ordinary design files (#401), so `shared/tokens/`, `shared/words/` and `shared/brand/` from `design/language-clean` merge without waiting for 3. Add the fonts (the branch has none; Noto, OFL, check at adoption). One generator in `shared/tools/` writes CSS for the web and Kotlin and `strings.xml` into `android/design/`; it refuses a colour pair below its contrast threshold. Copy `server-name-vectors.json` and add wording cases (time left, episode labels). Reason keys are marked working names until 9. The wordmark goes on the owner's approval list; nothing published shows it before then. No Swift output until the Apple app's first code.
Check: `node shared/tools/generate.mjs --check` in CI fails on a hand edit; both outputs compile.

**3. Design approved.** Fix the open findings in `docs/proposals/design-language/checks/critic-large-text.md` (branch `design/language`, unmerged): 115% text loses content (H1), a long note can't be read (H2), M1–M7 and the lows. Apply the Product Owner's rulings on #401 (approval-only TV sign-in, QR, no new-episode count, no sort by year, no chapters on the film page, people, room for the TV controls of #409.2). Add the web's plain-HTTP warning. `platforms.md` names a TV UI library; remove it (#409.5). The TV session drafts its large layouts. Then the owner gets a short approval list with pictures, and the documents merge in their own pull request. It may go in two parts, the language and then the first-release screens, each with its own critic pass, approval and pull request; neither goes to the owner before the TV large-text fixes.
Check: a fresh critic reports no critical or high finding; the owner approves; the pull request merges.

**4. Web shell and gates.** `web/` (React, React Aria Components, Vite, TypeScript), `.github/workflows/web.yml`, an npm Dependabot entry, `web/README.md`. Single-page app, relative asset addresses so one build serves `/` or a prefix, hashed assets, no service worker. Lint forbids HTML injection, storage APIs and any network call outside the one client (same origin, `redirect: "error"`). Content-Security-Policy starting `default-src 'none'` with `'self'` sources, `frame-ancestors 'none'`, Trusted Types; prove it in the browser (the earlier spike's findings on hls.js's worker and React Aria's inline styles are unverified on today's versions). Size check: 200 kB of scripts and styles for signed-out and Home, player code separate. Lab Core Web Vitals and axe runs in installed Chrome. A release build holds no debug page.
Check: `pnpm check`, `pnpm e2e`, `pnpm budgets` in `web/`; a test page under the policy blocks an inline script and an other-origin request.

**5. Player library** (`android/player/`). Media3 behind an interface: capabilities, HDR10 and Dolby Vision, surround passthrough, frame-rate matching, picture shape, audio and subtitle tracks, subtitle style from the TV's caption settings, speed, given chapter positions, load errors and stalls as events, "Unknown" for anything unreported, buffers within the low-memory limit. HLS too. Takes an injected HTTP client (Session's, without the credential); follows no redirect; replaces Media3's logger; no media cache. Copy the engine and tests from `react-native-final` without the old bridge or Session imports, and the two vector files into `shared/`. Land it in small pull requests, original-file playback first so the TV session can start its picture and sound tests.
Check: `./gradlew :player:check`; instrumented tests on our own emulator play generated films; a redirect and a canary link in the log both fail. Hardware runs are the TV session's, each with the owner's word.

Landing order (#410):

- 5a: original files (`http`, `https`, `file`): start position, play, pause, seek, states and failures, no redirect, no cache, buffer cap. JVM tests with sound only.
- 5b: audio and subtitle choices, subtitle style, speed, chapter positions. Also report audio-focus suppression: while another app holds the focus for a moment, the state still says it plays.
- 5c: capabilities, HDR and Dolby Vision, surround, frame rate, "Unknown" facts.
- 5d: HLS, held to its link, with the vector files in `shared/`.
- Emulator tests with generated films, before milestone 5 is ticked.

**6. Session, first half** (`android/session/`). Server address and identity rules, plain HTTP only to this device or the home network after a warning, protected credential store, the one client, the media client without the credential, public pictures through it. First the manifest settings plan 001 requires (data extraction, cleartext), agreed with the TV session, and the `targetSdk` revisit. Address vectors into `shared/`. No sign-in calls yet.
Check: `./gradlew :session:check` runs the shared address cases and redirect, 3xx and status 0 tests.

Landing order (#411):

- 6a: address and plain-HTTP rules (`shared/cases/`), and the client that holds no credential, for media and public pictures. No new dependency: OkHttp, MockWebServer, JUnit and Robolectric as recorded for the Player.
- 6b: the protected credential store.
- With 11, once the contract is published: the signed-in client, server identity, refusals.

The app that takes `:session` must set `cleartextTrafficPermitted="true"` in its network security config, because Android cannot express the home network's ranges; the library holds plain HTTP to this device and the home network. Its data-extraction rules stay. The library declares `INTERNET`. The app shows the warning before it uses an address that needs one. That app makes no request except through a client from `:session` (no other HTTP client, URL connection or WebView), and hands Player only such a client.

`targetSdk` stays 36, revisited 2026-11-28: [targeting 37 blocks the home network](https://developer.android.com/privacy-and-security/local-network-permission) until the viewer grants `ACCESS_LOCAL_NETWORK`. Raising it needs that request in each app first.

Unproven: address classification and the cleartext setting on a device.

**7. Web player on local films.** `<video>`, with hls.js loaded only when needed; seek, audio switch, WebVTT, stall watchdog, keyboard controls, "Unknown" facts. A link guard (shared vectors) refuses any address outside the media link, so a link is never logged, stored or put in the address bar. Fixtures are made by script.
Check: `pnpm e2e` plays, seeks and switches tracks in Chrome and Firefox; a hostile playlist is refused.
Note: the link guard must also stop `window.open` and location navigation, which the Content-Security-Policy does not.

**8. Components and screens on sample data.** From the approved design: Home, Films and Shows, film and show pages, search, player controls, settings, sign-in, approve a TV. Screens take small display types we own, filled from sample data in a dev build; the contract is mapped onto them in 10–12.
Check: keyboard-only journeys, axe with no serious or critical finding, 200% zoom, reduced motion, light and dark; design review of screenshots.
Note: before any component that announces, solve React Aria's `innerHTML` assignment, which Trusted Types refuses; never with a default policy.

**9. Contract.** Pin jellyscale's `openapi.yaml` and examples in `shared/contract/` by its commit, with an update script; generate TypeScript and Kotlin (`android/contract/`), checked in. Tolerance cases: unknown field, reason and action. Re-key the reason words and fail CI on a reason without words. Repeat on each `from:jellyscale` notice.
Check: every example answer decodes on both platforms; the stale check fails on a hand edit.

**10. Browsing.** Web screens on real data, and `android/catalog/`: Recently added, Films and Shows in pages with letter positions and sorting, details, versions, tracks, chapters; title search and "Not watched yet" on the device (watched marks arrive with JS-309). Continue watching, mark watched and removal at the second stop. Before then the web is built on the contract's examples and only the library meets the test server; no development proxy signs in for the page.
Check: library tests against the test server; browser tests against the contract's examples, then the test server from JS-311; memory of a large device-side search measured on our emulator.

**11. Sign-in and approval.** Web: the cookie sign-in, sign-out, an ended sign-in, the protection from other sites as the contract states it, and the approval page: the code typed or prefilled from the QR link, the asking device shown, a fresh password check, never approving by itself. Both pages warn before a password is typed when the browser reports no secure context (`window.isSecureContext`); whether jellyscale's web sign-in works over plain HTTP is unproven, checked at contract fit. Session: password sign-in only in debug builds to development servers (JS-307), then TV approval and several people on one TV if jellyscale allows it (unproven; the TV session files the question). Tell #398 when approval works.
Check: journeys against the test server; a scan of storage, response bodies and logs finds no credential or code; a security review (decision point 1).

**12. Playback.** Web, and `android/playback/`: play, resume, start over, version choice, reports every 10 s playing and 30 s paused (never over 45 s apart), noticing an ended playback, refusals with reasons, next episode. Port the old cases into `shared/` as written rules, not code.
Check: shared cases pass on both; on the test server, play, pause past the timeout, seek and resume on a second client; a recording shows the report timing.

**13. First release.** About and licence notices, source offer, release workflow, digest rebuild, measured gates, a screen-reader pass. Agree with jellyscale how it serves the build (filed as soon as both boards are searched, while JS-317 can still take it; comment on #318 where it already covers a point): unknown paths return the app, the policy headers, cache rules so an upgrade never strands an open page, and the approval link's code kept out of its logs. Answer #398 and #318.
Check: two builds from the tag give one digest; jellyscale's test server image serves it at `/` and signs in, approves, browses and plays in Chromium.
Note: ask jellyscale to send `X-Content-Type-Options: nosniff` and `Referrer-Policy: no-referrer` with the build.
Note: before any web check is required on `main`, add a gate job that always reports.

**14. Complete.** Conversion notices and "how it plays", quality as offered, every subtitle kind the contract delivers, languages and remembered picks, autoplay with countdown and "Still watching?", Settings, chapters; then synopses, artwork, people and the TMDB logo and notice. New releases as jellyscale's features land; Kotlin libraries extended to match.
Check: "Done when" above, each line with its output.

## Safe to build before the contract, and not

- **Safe:** generators, tokens, words, components and screens on our own display types, the player engines, address and storage rules, wording and link-guard cases, CI and security gates.
- **Not until 9:** API types, request code, refusal decoding, a fake server shaped like the contract, mapping answers to screens. A capability declared in the new contract may be built against its examples before it is served.

## Gates and rules touched

- Web (4 onward): Core Web Vitals in the lab, WCAG 2.2 AA, keyboard-only, contrast, 200% zoom, reduced motion, captions, flashing, screen-reader pass per release, first-load size, player code only on opening a title.
- Credential and media link (6, 7, 11, 12): cookie unreadable by scripts on the web; one authenticated client; one origin; no redirect; nothing logged, stored or shown; no third-party SDK, font host or script.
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
| hls.js | 1.7.4 (10-28) | Apache-2.0 | lazy chunk |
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

Media3 also brings Guava (Apache-2.0, `google/guava` pushed 2026-11-28) and `exifinterface` (Apache-2.0). Its manifest adds `ACCESS_NETWORK_STATE` and `WAKE_LOCK` to an app.

**Check at adoption** (not checked today): kotlinx serialization and coroutines, the Kotlin contract generator, a picture loader, a QR library (TV), the Noto fonts, any new CI action, styled or image subtitle renderers.

Toolkit: React with React Aria Components and Vite, by Product Owner ruling on #401, resting on the architecture proposal (`stack.md` §5, unmerged). No board comment records the owner approving it: #389's numbered answers do not name it.

## Product Owner rulings

Provisional; the owner can veto.

1. "Complete" is "Done when" above: jellyscale's first stage plus #400. Later stages are planned as they arrive.
2. Browsers: as under "Done when". Safari waits, on the owner's earlier remark as relayed to the Product Owner.
3. Plain HTTP: the sign-in and approval pages warn (milestone 11).
4. No development-server sign-in proxy. It would hold the credential outside the browser's protected store and add a second signed-in path, for a gap the contract's examples cover.
5. Swift tokens and words come with the Apple app's first code.
6. The serving needs in milestone 13 may be filed on jellyscale's board, after searching both, in general wording, labelled `from:fluster` and web.
7. The design may be approved in two parts (milestone 3).
8. Models: no free model on security tests; Sonnet 5.5 for `change-review`, design fixes and player and playback tests; Session code is sign-in.

## For the owner only

- Approve the design (milestone 3), and any later change to a guiding document.
- Add the web and Android checks to `main`'s required checks (today only `checks` and `dependency-review`).
- A word for each run on a physical or household device.
- Say if approving a TV from an iPhone must work in the first release; as planned, Safari is not promised.
- Confirm or veto React with React Aria.
- Confirm or veto Sonnet 5.5 where no application code is written (security, player and playback tests, `change-review`, design fixes): your rule gives that work to free models; `AGENTS.md` already bars them from security code.
- The signing key's place and a Google Play account (TV session).
- To make the model rule above last beyond this plan: `AGENTS.md` still allows free models simple implementation, so changing it takes a proposal and your approval.
- Say so before the first web release is published, and try it in real use.

## Risks

- **The whole plan's middle waits on jellyscale.** Milestones 1–8 are the work available meanwhile.
- **A household with only iPhones** may be unable to approve a TV until Safari is tried.
- **The web meets the real server late** (second stop); the Catalog library and the contract fit review are the early warnings.
- **The design is the web's longest wait** that is ours to shorten: run 3 now.
- **The contract may not fit the screens or players** (media form, subtitles, browser protection). Raise needs on jellyscale's board while it specifies JS-301–311.
- **Codec gaps in test browsers** can hide playback faults; use installed Chrome and per-browser films.
- **Sample-data screens can drift** from what the server gives; keep the display types small.

## Progress

- [x] 1 · [ ] 2 · [ ] 3 · [x] 4 · [ ] 5 · [ ] 6 · [ ] 7 · [ ] 8 · [ ] 9 · [ ] 10 · [ ] 11 · [ ] 12 · [ ] 13 · [ ] 14
