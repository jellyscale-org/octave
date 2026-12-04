# 005: A working app first

Platform: shared (Android TV and the web first). Date: 2026-12-04. Product plan (provisional; the owner can veto, octave#401). Tracked in octave#556.

## In plain words

- We have spent too long refining designs. The priority now is a working app: Home, the Films and Shows lists, the film and show pages, playback, and playback settings.
- Android TV and the web come first. Android phones and the Apple apps wait until a feature works on both.
- Every new task is ranked against the list below. A task that moves no item on it is parked, unless it fixes a security hole, a breach of a safety rule, a crash, a broken binding gate, a bug that stops a listed screen working, or CI or a dependency that holds up a listed item.
- Groundwork for a listed item (libraries, contract models, data layers) runs in parallel, as `AGENTS.md` already says.
- Choosing how many episodes to play (Stop after, Tonight, Finish by) is parked on every client. Where it is already built it stays as it is; no new work goes into it.

## Where we are

Checked on 2026-12-04 against `main`, the open branches, both boards and jellyscale `main` (d28a329e).

| Area | Web | Android TV |
|---|---|---|
| Home | Built, sample data only | Built (Dark room), sample data only |
| Films and Shows lists | Built on sample data; the data layer for the server's lists is on `main` but no screen uses it (#546) | Built on sample data; the Kotlin lists request is committed on an unpushed branch (#413) |
| Film and show pages | Built on sample data; nothing reads `getTitle` yet (#548) | Rebuilt to the approved design on sample data, in pull request #543, not merged |
| Playback | Player built (original file and converted stream), on test films only | Player library in progress (#410); no player screen in the app |
| Playback settings | Built: skip step, next episode on or off | None |
| Sign-in | Built against a fake of the contract (#504) | None; a TV can sign in only by approval, which jellyscale has not built |

**What jellyscale serves.** Its contract has identity, phone and web sign-in, devices, the Films and Shows lists and title details. Posters are `null`. There is no playback, no watch history and no TV approval in the contract yet.

**A server we can run.** jellyscale's development server is on its `main` (JS-307, #562): on our own machine, with made-up films and ready-made people, signing in from a browser or a phone emulator, not from a TV. It serves sign-in, the lists and title details; no posters and no playback yet. Our pinned contract predates title details, so it is pinned again first.

**The blocker.** Playback (JS-308) is now one task after the development server in jellyscale's order (`tasks/order.txt`); TV approval (JS-311) still follows JS-354 and watch history (JS-309). Our request for both to come forward is open (jellyscale#383).

## The delivery list

In order. Each item lands on its own; sample data stays in development builds only.

From the contract (#546, #548): lists carry no counts and don't say whether a title can play, so cards show neither; a title page shows a film or episode with `ready: false` as not playable yet. A version's `label` tells cuts and parts apart. After a letter jump, earlier titles load by paging backwards from the letter before (unproven against a server).

### Web (web session)

1. **Films and Shows lists from the server** (#546): built and reviewed; it merges once the owner has looked at the letter strip.
2. **Run against the development server** (#562): pin the contract again, let a development build reach the server's `/api`, and try sign-in and the lists in a browser; record what was and wasn't proven.
3. **Film and show pages from the server** (#548): `getTitle` data layer, then the pages; versions, tracks and seasons as the contract gives them. Then try them against the development server.
4. **Home from the server:** Recently added from the lists sorted by date added. Continue watching waits for watch history (JS-309).
5. **Play from the server** once JS-308 is in the contract: the player's source comes from the server's playback answer, with playback reports every 10 s. The request says what the browser plays, as the contract asks (#562).
6. **Approve a TV's code** (#398) once JS-311 is in the contract; TV item 6 needs it.
7. **Playback settings:** keep today's; add start languages when jellyscale serves them (JS-316).

### Android libraries (web session)

1. **Catalog library** (#413): the lists are on `main`; add `getTitle`, with refusals. This is on the TV's critical path; it comes before web item 4.
2. **Playback library** (#414), once JS-308 is in the contract.
3. **Session library** sign-in by approval (#411), once JS-311 is in the contract.

### Android TV (TV session)

1. **Film and show pages** (#543, #545): review and ship #543.
2. **Home's focus bug** (#460): ship the fix on its branch; it breaks a binding gate.
3. **Play a film in the app** (#554): a player screen on the Player library, playing the test films, with pause, seek, audio and subtitles.
4. **Settings with playback settings** (#555): the same playback settings as the web, plus version and licences.
5. **Home, lists and title pages from the Catalog library**, against the contract's examples, on an emulator (plan 018, stage B).
6. **Sign in by approval and play from the server** once JS-311 and JS-308 are served (#414), approved from the web (web item 6).

**First:** item 1. The Home and list plates (#528) and Collections stay held.

**Libraries the TV can use today:**

| Library | State | Use it for |
|---|---|---|
| Player (`:player`) | On `main`, in progress (#410) | Item 3, with local test films |
| Contract (`:contract`) | On `main`: models and answer readers | Stage B against the contract's examples |
| Session (`:session`) | On `main`: server address and one client limited to that origin; no sign-in, no signed-in requests | Naming the server only |
| Catalog lists (`:catalog`) | Lists and letters on `main`; no `getTitle` yet (#413) | Nothing yet; it reaches a server only through Session's signed-in client, which waits for TV approval (JS-311) |
| Playback | Not started (#414) | Nothing until JS-308 |

### Shared

- **CI that fails for no reason** (#542): neither failure is a required check on GitHub, but we merge only on green CI, so each holds up a merge until the check is run again.

## Parked

Each comes back once the delivery list is done, or as noted.

- Stop after, Tonight and Finish by, on every client (#545 for the TV).
- Design refinements beyond what is already approved: the plate's picture and the row below it (#528), the Hero's picture (#518), how many rows Home shows (#520), Collections (design change H), moods (#552).
- Trailers (#529).
- Picture and sound fixes until a film plays from the server: frame-rate matching (#531, #535), channel and Atmos wording (#536, #537), speed while sound passes through (#530), Dolby Vision profile 7.
- The device list and signing a device out (#469), and the web's own device list. It is in the contract, and jellyscale needs it in Octave before its test installation moves to the new server, at the end of its first stage.
- Android phones, the Apple apps and the Apple TV plan (#428).

## Who does what

- **Product Owner:** keeps this order on the board, ranks each new task against it, and parks what doesn't move it.
- **Web session:** the web items, every Android library and `shared/`.
- **TV session:** the Android TV items in `android/app-tv/`.
- **Lead engineer:** any question about fitting the contract.
- **Owner:** approves guiding-document changes, and tries the TV build on the TV at an agreed time.
