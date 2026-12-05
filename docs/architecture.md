# Architecture

## Layout

- `shared/`: what more than one platform reads: the pinned server contract, design tokens, words, written rules, test cases and their generators.
- `android/`: one Gradle build, with an `app-tv` and an `app-mobile` module and the libraries they share.
- `apple/`: the iOS and iPadOS app and its Swift packages; Apple TV adds an app target.
- `web/`: the web app.
- `docs/`: guiding documents and `decisions/`. `plans/`, `design/` and `proposals/` are under `docs/` in the private repository `jellyscale-org/octave-docs` (`octave-docs`).
- Create a folder or module with its first code.
- Keep each app's commands and test setup in a `README.md` in its own folder.
- Keep each plan in `octave-docs: docs/plans/` and name its platform in it.

## Ownership

- The web session edits `shared/`, `web/`, every shared component and library on any platform (including every library module under `android/`, and those the TV app uses, except those the next line gives the TV session), shared build files, root files and the design language.
- Until `android/app-mobile/` exists, the TV session edits `android/session/`, `android/catalog/` and `android/playback/`.
- The TV session edits `android/app-tv/`, the phone session `android/app-mobile/`, the Apple session its app targets; each asks the web session for shared changes.
- Each platform session also edits its own workflow, plans, decisions and design supplement, and its own entry in `dependabot.yml`.
- Ask for a shared change through a plan or the issue board.

## Domains

- Contract: the pinned server contract and how to read it.
- Session (core): the server, who is signed in, the credential, and the signed-in network path.
- Playback (core): one viewing, from Play to stop, and its reports to the server.
- Player (core): the platform's video engine; it shows the picture and reports what happened.
- Catalog: what the viewer browses, and their place in it as the server gives it.
- Design language: tokens, words and component rules.
- App shell: each app's screens, navigation and input.
- Distribution: builds, signing and releases.

## Dependency rules

- Depend only this way: App shell to Catalog, Playback and Session; Catalog and Playback to Session; Playback to Player through its interface.
- Session, Playback and Catalog may read Contract; App shell may construct Player and show its picture.
- Keep Contract free of requests, platform APIs and credentials.
- Let only Session hold the account credential; give other domains no way to read it.
- Fetch public pictures through Session's client, without the credential.
- Treat a temporary picture link like a media link.
- Give Player a media link, track choices and a start position; let it know nothing of accounts or titles, and call no API.
- Let the server decide what continues, what is next, what a viewer may see and how a title plays.
- Construct clients, stores and engines only where the app starts.

## Sharing

- Share no run-time code across Android, Apple and the web.
- Generate contract models, design tokens and words from one source in `shared/`.
- Check generated files in; fail CI when one is stale.
- Share behaviour as written rules with test cases in `shared/`; each platform implements them and runs the cases.
- Never edit a generated file by hand.
