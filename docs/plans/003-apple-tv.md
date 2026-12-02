# 003: Octave for Apple TV

**Platform: Apple TV.** A native Swift and SwiftUI app on jellyscale's own API. iPhone and iPad are only the fallback, which is not triggered. Tracked in octave#428; rests on the [provisional ruling](https://github.com/jellyscale-org/octave/issues/401#issuecomment-7246224230) (the owner can veto), and for sign-in and administration on the [ruling on #435](https://github.com/jellyscale-org/octave/issues/435#issuecomment-7247898753) (also provisional). Date: 2026-11-28. It approves no design, release or guiding document.

## For the owner

- **What can be finished now:** the groundwork. A placeholder app that shows its name, safety defaults, release checks, automated builds on a simulator, and notes on how to run them. It is not a client: nothing signs in, browses or plays.
- **What holds the client back:** an Apple TV design, not yet written, needs your approval (the shared design it starts from is on `main`: design changes A, B and C); each feature being proven on Android TV and the web first ([AGENTS.md](../../AGENTS.md)); Swift libraries that nobody has scheduled; jellyscale's new server, which is not built.
- **No dates.** Apple TV still reaches viewers later ([PRODUCT.md](../../PRODUCT.md)), and jellyscale has promised it nothing.

## Done when

### Groundwork (can be completed now)

- [x] This plan is on `main` and linked from #428, and the web session has acknowledged the layout there.
- [x] `apple/Octave.xcodeproj`, hand-kept with no generator, holds one tvOS target (minimum tvOS 26.0, provisional), with sources, `README.md` and scripts in `apple/app-tv/` and any ignore file inside `apple/`. An iOS target can be added later; none exists.
- [x] CI (`.github/workflows/apple-tv.yml`, following the root [README](../../README.md) rules, macOS image and Xcode pinned) builds for simulator and device, launches the app on the simulator and keeps a screenshot, shown in the pull request.
- [x] The app has no third-party code, entitlements, network code or App Transport Security exception. No wordmark or icon artwork.
- [x] CI's unsigned Release build fails on a transport-security exception, an embedded third-party framework or debug tooling, as far as a Debug build's dylibs and debug or test libraries show it (statically linked code and compile conditions do not show to such a check).
- [x] Swift tokens and words are requested (#428) and the player question is filed (jellyscale#331). Their delivery and answer are not part of this list.
- [x] Reviewed with `change-review` and merged with green CI. No tests for static content; build and release checks are not tests.

### The client (blocked)

- [ ] On a real Apple TV, a viewer signs it in by approving it from another device (it never asks for a name or password), browses, finds a title, resumes, and watches with their audio and subtitles, converted films included.
- [ ] Every sign-in state that [the sign-in screen](../design/screens/01-sign-in.md) gives a TV shows its words. The identity provider not answering is never shown as being signed out, and signs nobody out.
- [ ] On a shared screen, which an Apple TV is, [Who's watching?](../design/screens/09-whos-watching.md) holds: nothing of a person's history shows before a choice, not for one frame, and watching with others hides it while viewing is still saved.
- [ ] Every app behaviour has an integration test that fails without it. No test covers styling or compares screenshots. Every control can be reached and used with the remote at large text, and each screen has one accessibility check.
- [ ] TMDB's logo and notice show when the server says its data is in use, and a person with no photo has a placeholder (#400).
- [ ] Every binding gate below passes, with its output.
- [ ] A dogfood week passes with no crash.
- [ ] It is distributed by a route the owner has approved.

**Scope** is what Android TV and the web have proved and an approved Apple TV design draws. [Who's watching?](../design/screens/09-whos-watching.md) and the [profile menu](../design/profile-menu.md) are every client's ([change B](../proposals/design-change-b-shared-screens.md), #506). Neither names Apple TV; we read it as one of their TVs: shared, asking when Octave starts, and meant to hold several sign-ins (not yet shown to work for Apple TV, see Unverified). Like every feature, it is built only once Android TV and the web have proved it.

**Sign-in and administration (#435):** sign-in is only through the operator's identity provider, which the TV's approval rests on. No password, sign-up or invitation sign-in is built, debug builds included. Apple TV has no admin area. Genres and, later, hand-made collections come after jellyscale's first stage; they join only once Android TV and the web have proved them. A feature the design marks Sample, or its mark, never appears in a release build.

## Milestones

**Validation:** there is no Mac on the development machine, so CI is the evidence: `gh pr checks <number>` shows every `apple-tv-…` job green. From the first test, the job also runs `xcodebuild test` on the "Apple TV 4K (3rd generation) (at 1080p)" simulator. Every pull request is reviewed in a fresh context (`change-review`, on the model `AGENTS.md` sets for that work) and shipped with `ship`. Pull requests with visible changes still show screenshots to people; no check compares them. UI work, the placeholder included, loads `frontend-design`, then `impeccable`.

**Models** follow [AGENTS.md](../../AGENTS.md), which wins over this plan. Opus 5.5 or better for design, design review and building what a viewer sees; Opus 5.5 for all sensitive work (sign-in, playback, the player and security code), its final review included; free models first for everything else, in the order `AGENTS.md` gives. Claude models run through Claude Agent. The models in the groundwork table are what was planned when it was built.

**Nothing visible is designed or built from the replaced design.** Its replacement is on `main` (changes A, B and C).

### Groundwork

| # | Milestone | Validation | Model |
|---|---|---|---|
| G1 | Plan, layout posted and acknowledged | `gh issue view 428 --comments` shows the plan link and acknowledgement | Opus 5.5 (planner) |
| G2 | Placeholder target, safety defaults, README | `apple-tv-…` simulator and device builds; launch screenshot | Sonnet 5.5, or free for the placeholder and README |
| G3 | Release checks and workflow | Release check passes in CI; a planted exception, once, makes it fail | Sonnet 5.5 (security checks) |
| G4 | Review and merge | No critical, high or medium finding open; `gh pr checks` green | Sonnet 5.5 |

### Client

| # | Milestone | Waits on | Validation | Model |
|---|---|---|---|---|
| C1 | Design supplement, focus and remote map, player-control options, and Apple TV's keys and focus for Who's watching? and the profile menu: what [change B](../proposals/design-change-b-shared-screens.md) lists for the Android TV supplement (the visible Options control, holding Select, the account menu as a side sheet, the "Watching with others" line, "Still here?", coming back to the app) and an ended sign-in; going straight (asking first, Cancel focused), asking each time, a second person signing in, and their places in Settings ([screen 09](../design/screens/09-whos-watching.md)); covering the page before the system pictures it for the app switcher; whether tvOS's own user profiles bear on the question. And the browse controls of [change C](../proposals/design-change-c-browse-controls.md): letters in every order and the quick and named filter row (named filters need server work that is requested or not yet filed). Also, for Apple TV, what [change A](../proposals/design-change-a-dark-room.md) asks of the Android TV supplement: [row captions within the TV safe area](../design/foundations.md) (80 by 60 points) with focus only on a card wholly inside it, rows without scrollbars, the rose focus ring and any filled focus, the quick filters, moods, Before you press play, Tonight and Stop after with press counts, the 5, 10 and 30 second skip steps, and every focus and text-size rule at large text | No shared design change: [Dark room](../design/README.md) (#486), change B (#506), change C (#497) and the identity-provider [sign-in design](../design/screens/01-sign-in.md) are on `main`. What remains is order: plan 004 lists C1 after the TV supplement and the owner's check of it on the Shield, so ask the Product Owner before starting ahead of that. Not started | `design-critic` reports no critical or high finding; owner approves | Opus 5.5 |
| C2 | Look and feel on sample data | C1; from the web session, after its [design change A step](../proposals/design-change-a-dark-room.md) remakes the sources: Swift tokens and words, and the Geist and Geist Serif subsets with their licence texts and the icons for Apple. That step names web and Android outputs only, so nobody has scheduled the Apple outputs yet; they are requested on #428 | UI behaviour, focus and accessibility tests, with no screenshot checks; focus runs | Opus 5.5 |
| C3 | Server address and sign-in by TV approval: the TV shows a code, with QR, and never opens the provider's page; no password in any build. The code is set as [the type rules](../design/foundations.md) give for the sign-in code, its slashed zero included. Several people: each sign-in kept separately in the protected store, with only the name of whoever chose last beside them; Add a person, an ended sign-in, signing one person out ([screen 09](../design/screens/09-whos-watching.md)) | Proof on Android TV and web; Swift Session; JS-311 (a TV cannot sign in at JS-307); Octave Web's approval page (#398); C1 for the [sign-in screen](../design/screens/01-sign-in.md); the plain-HTTP question below | Tests against the contract's examples, then its test server from JS-311; redirect and planted-secret scans | Opus 5.5 |
| C4 | Browsing, search, title pages, public pictures without the credential (#399) | Proof; contract models (JS-301 pinned); Swift Catalog; a real server only from JS-311 | Tests against the contract's examples, then its test server from JS-311 | Opus 5.5 for screens and the network path; else free models first |
| C5 | Playback and its reports. When the question comes back: the film pauses and reports its place first, picture in picture closes, and the system's media controls lose its title and artwork. On a shared screen the page is covered before the system pictures it, where the platform allows; where it does not, the picture may show history | First, the player check in Risks; proof; Swift Player and Playback; JS-311 | Tests against the test server; report timing recorded | Opus 5.5 |
| C6 | Converted playback, subtitles, languages, next episode | Proof; JS-312 to JS-316; jellyscale#331 answered | As C5 | Opus 5.5 for playback, the player and what a viewer sees; else free models first |
| C7 | Artwork, people, TMDB credit (#400), accessibility, release, dogfood week | JS-317, JS-330, JS-331; owner's device, account, publishing permission, app id | Gates below; dogfood log | Opus 5.5 for sensitive work and what a viewer sees; else free models first |

jellyscale gives its two stops no date (#397). A TV cannot sign in at the first (JS-307), so until TV approval (JS-311) it builds against the contract's examples (#435). Reason codes and operations come with the contract. #435 rests on jellyscale-org/jellyscale#334, since merged with the same files the ruling read; it changes no contract. Nothing is built against the earlier contract.

## Who writes what

- **Apple session:** `apple/app-tv/`, the Apple TV app target and its scheme in the Xcode project, any ignore file inside `apple/`, `.github/workflows/apple-tv.yml`, Apple TV plans, decisions and design supplement, and its Dependabot entry once a Swift manifest exists. Project-level build settings stay empty; who edits the project file is agreed again before a second target, a Swift package or any project-level setting is added (#428).
- **Web session:** `shared/`, every Swift library, package, shared build file and dependency, root files (`.gitignore` included) and the design language ([architecture](../architecture.md)). [Its plan](002-web-and-shared.md) excludes the Apple apps, so none of this is scheduled. The Apple session writes no library to get round the wait.

## Gates that apply on Apple TV

Binding from the first build ([AGENTS.md](../../AGENTS.md)). A simulator proves nothing about decoders, HDR, speed or memory on a device.

- **Remote:** every journey works with directions, Select and Back; no wrong, lost or invisible focus in 3 runs of 500 presses, on the simulator before merge and on a device before release.
- **Seeing and hearing:** text 24 px or more at 1080p, focus ring 3 px or more; contrast 4.5:1, and 3:1 for large text, rings and meaningful borders; every control named; a VoiceOver pass each release; reduced motion and captions honoured; at most 3 flashes a second; nothing lost at the largest standard Dynamic Type.
- **Playback:** reports every 10 s (±2) playing and 30 s (±5) paused, never over 45 s; "Unknown" for unreported facts; HDR only when the display reports it; an unknown reason, action or field shows the general message.
- **Safety:** every line of the Safety section of `AGENTS.md`, among them: one authenticated client, one origin, 3xx and status 0 are errors, credential only in the protected store, no token or media link in logs or screens, no third-party SDK, no debug tooling in release, signing keys outside every checkout.
- **Crashes:** none in the dogfood week.
- **Speed and memory:** the targets name Android reference devices and stay provisional. Whether the low-memory limit applies to Apple TV is a question for the Product Owner, due before C2.

## Dependencies

The groundwork adopts **no third-party code**. It pins only tools and CI steps; re-check at adoption.

| What | Pin | Maintenance check (2026-11-28) |
|---|---|---|
| `macos-26` runner, Xcode 26.6, tvOS 26.5 simulator | Xcode and the runner label named in the workflow, the simulator runtime in the launch script; the label's image can change | [Image readme](https://github.com/actions/runner-images/blob/main/images/macos/macos-26-arm64-Readme.md), image 20261123.0526.1: Xcode 26.6 is the default and lists that simulator |
| `actions/checkout` | v7.0.1 by commit, as `ci.yml` | GitHub API: MIT, not archived, pushed 2026-10-17 |
| `actions/upload-artifact` (keeps the screenshot) | v7.0.2 by commit | GitHub API: MIT, not archived, v7.0.2 released 2026-10-07 |

## Risks

| Risk | Response |
|---|---|
| Whether Apple's player can refuse redirects and keep media links out of system surfaces, as Safety requires, is unverified | Check it before the Player interface is designed. Apple's [HLS authoring specification](https://developer.apple.com/streaming/hls-authoring-specification-for-apple-devices.html) 8.18 bars redirects for media requests (ads excepted), which does not show the player refuses them. jellyscale#326 asks for none |
| Plain HTTP to the home network needs a transport-security setting; [Apple says](https://developer.apple.com/documentation/bundleresources/information-property-list/nsapptransportsecurity/nsallowslocalnetworking) iOS 17 blocks IP addresses by default; tvOS is unverified | Settle with Session, not now |
| Converted streams or subtitles may not suit Apple's player; the same specification (1.5) requires fragmented MP4 for HEVC | Asked in jellyscale#331 |
| CI may not accept a hand-written project | After two real attempts, back to the Product Owner |
| jellyscale has not decided on Apple TV | No effect on groundwork; watch its board |
| The client waits indefinitely | Report groundwork as groundwork, never as the client |

**The iPhone and iPad fallback** triggers only if the owner or a platform rule rules Apple TV out; CI cannot build or run the tvOS target after two real attempts and iOS could; or iPhone and iPad reach a stage Apple TV cannot. Record the trigger on #428 before switching; until then, no iOS target. A barrier shared by both never counts.

## Open questions for the owner

1. Does the fallback trigger only under the conditions above?
2. Is there a Mac you can use? There is no Apple TV for now (#401), so device stages wait.
3. When there is an Apple Developer Program account (none for now, #401), where do signing keys live?
4. May GPL code be published through Apple's stores (#401)? As copyright holder, only you can say; settle it before any upload, TestFlight included.
5. Apple's player controls or Octave's (#401)? Not needed until C1.
6. Only if you want Apple TV sooner: a `PRODUCT.md` proposal here, and a decision on jellyscale's side.

Still yours as they come: approval of the Apple TV design, any guiding-document change, the permanent app id, and your word for each device run.

## Unverified

That CI builds and launches a hand-written Xcode project; how Apple's player handles redirects, media links, MKV and subtitle files outside the stream; tvOS transport security for home-network addresses; what Dynamic Type and caption settings tvOS offers an app; running the focus runs and a VoiceOver pass on a simulator; signing and installing without a Mac; the new contract's shape; whether sign-in through the identity provider works over plain HTTP; whether Apple applies the fonts' `ss05`, `ss09` and `tnum` features from Octave's subsets, and how its fallback for missing characters looks; Geist Serif on any TV; whether tvOS's user profiles bear on Who's watching?, whether an app can cover its screen before tvOS pictures it for the app switcher, whether jellyscale's several sign-ins on one TV (jellyscale#329) holds for Apple TV; how holding Select and picture in picture behave with the Apple remote and tvOS.

## Progress

- [x] G1 · [x] G2 · [x] G3 · [x] G4 · [ ] C1 · [ ] C2 · [ ] C3 · [ ] C4 · [ ] C5 · [ ] C6 · [ ] C7
