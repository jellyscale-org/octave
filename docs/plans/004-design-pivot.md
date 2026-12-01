# 004: The design pivot to "dark room" Shelves

Platform: shared (web first; Android TV and Apple follow). Date: 2026-11-30. Product Owner plan (provisional; the owner can veto, octave#401). Tracked in octave#478. It approves no design and no guiding-document change.

## In plain words

- The owner saw the built web app and found it poor, then chose a new direction from interactive browser examples (`docs/proposals/dark-room/` on branch `design/dark-room`). That direction replaces the approved "Programme" language on every client.
- Nothing seen on a TV yet. Nothing chosen from examples is approved until the owner approves the exact design-document change.
- The old approved design stays in force until its replacement merges. Until then no new visible screen work starts on any client; non-visual work carries on.

## The owner's direction (octave#401, 2026-11-30), at its true strength

**Chosen by the owner.** These are their six choices, listed by them from the browser examples:
1. Shelves (rows that scroll sideways, without scrollbars);
2. near-black;
3. rose;
4. Atkinson Hyperlegible Next (since replaced: the owner chose Geist Serif and Geist instead, in change A);
5. large artwork;
6. the profile menu on "Who's watching?" for "Watch with others", with an option for a single user to skip the question.

**Also from the owner:**
- Privacy comes before anything personal: on a shared screen, no history shows until the viewer chooses.
- Opus designs and builds what a viewer sees.
- Never test styling.
- The owner's answers and device defaults below.

**Not decided by the owner; my decisions, provisional:**
- **Dark only, no light mode.** This is the web session's reading of the owner saying they saw little use for light mode. They were told it was recorded as dark only and could object, and did not. Revisit if viewers ask. The owner approves it as part of change A.
- **Sign out in the profile menu.** The owner suggested it ("the menu may hold other things too, such as sign out"). I include it in B; the owner approves it there.
- **Quick filters and moods.** These were wishes: "some quick filters, too"; a Mood selector "would be amazing". I scope them below and in my earlier scope on octave#401; the owner approves them in A.

**The owner's answers and device defaults:**
- **While watching with others, viewing is saved as usual.** The place and watched marks update; the history is hidden only on screen. Nothing is needed from the server.
- **A shared screen asks "Who's watching?" even when one person is signed in.** "Go straight to my library" is that person's opt-out. This replaces "ask unless only one" (#407).
- **One Shield look-check run comes before the owner approves change A.** The time is still to be agreed with the owner.
- **Device defaults:**
  - TVs are shared.
  - Phones and tablets are personal by default, with an option to mark one shared.
  - The web asks at first sign-in whether this is the person's own device or others use it. If the question is dismissed, or the answer can't be read, the device is shared.

## Still to design for change B (not decided here)

- How the web's first-sign-in question meets sign-in on the provider's page (#435): where and when it asks, and what a viewer sees before answering.
- What happens when a second person signs in on a personal device.
- A family tablet: how it gets marked shared, and what it shows before that.
- Changing the answer later: on which screens, and whether a confirmation and warning are needed (round 3's finding on "Personal device").
- How "Go straight", the personal-device default and the re-ask triggers fit together on each platform.

## Decided here (provisional)

- **Two guiding-document changes, each through the full process.** Each gets a proposal with the exact new text, a fresh review, the owner's explicit approval, and its own pull request:
  - **A, Language and browsing:** foundations, components, platforms, voice, principles where needed; screens 02 to 08; `web/*.md`; title-menu order if touched.
  - **B, Shared screens and privacy:** screen 09, the Shared screen / Personal device setting in 08, the profile menu, and "Go straight to my library".
  - Sign-in stays its own change (#435).
  - B is split out so A is not held up by B's open questions.
- **The examples are the evidence, not the text.** The designer writes the exact document text from them. Critic round 3 (privacy menu) is the last critic round on the examples. Its unfixed findings go into A or B, or to the owner as known gaps.
- **Round 3's findings, all going to B and fixed before the owner sees it:**
  - **Back and Forward:** they must never replay an earlier choice's pages (high).
  - **Personal device:** anyone at the screen can switch it on with one click, and that shows the history at once. The fix fits the device defaults above (see "Still to design").
  - **One way to watch with others:** remove the top bar's "Hide my history" button. Watch with others stays in the profile menu, with the banner's link and the account menu to show the history again.
  - **Fix press and hold on touch.**
  - **Name the person in "Go straight to {name}'s library".**
  - Tell the owner that anyone, a child included, can sign a parent out of a shared screen. Preventing that needs a PIN.
- **Save the neutral research report** in the proposal folder (`checks/research.md`). Today it exists only in a session's temporary folder. Together with the owner's choices, it is the research that comes before changing an approved design.
- **Sample features never show in a release build.** Genres, moods, age ratings, picks and "more like this" stay in the design, marked Sample. They are built only when jellyscale serves their data.
- **The pinned contract (`shared/contract/`) holds only these operations:**
  - identity and contract;
  - me;
  - sign-in, its return, and sign-out;
  - adding a device.

  Browsing, running times, the viewer's place and tracks are jellyscale's first-stage plans (JS-306, JS-309 and others). They are not served yet.
- **The first releases' viewer wins,** each built only once its data is in the pinned contract and served:
  - Ends at (running time and place);
  - quick filters Not watched yet, In progress, Under 1 h 40 and Finish by;
  - Tonight on a show with "Stop after" (episode running times);
  - Before you press play, showing only facts that are served (tracks).
- **Moods stay rules over title facts, not AI.** Personal picks wait for "more like this" (my earlier scope on octave#401). Before moods are built, test whether genre tags make moods feel right, on the dogfood collection.
- **Correction for the designer:** "New in your library, newest first" is a first-stage plan (JS-306, sorting by date added), not a later one. Like every first-stage feature, it is gated on the pinned contract.

## What changes in `docs/design` (by proposal A or B only)

| Area | Change |
|---|---|
| `foundations.md` | Near-black ground, rose accent, a dimmer step for large display text, tinted primary action, progress track at 3:1 or more. Geist Serif and Geist replace the Noto faces. Large artwork. Light theme removed. |
| `platforms.md` | Every client is dark. Delete "phones, tablets and the web follow light or dark". |
| `components.md` | Rows without scrollbars: paging buttons, a cut card at the edge, Shift+wheel and keys. Quick-filter chips, the mood sentence with the Adjust sheet, the profile menu on a name, the Sample mark (design only). |
| `voice.md` | New words: Ends at, Finish by, Watch with others, Go straight to my library, the confirmations, mood sentences. |
| Screens 02–07 | Quick filters, the lead, Continue watching, moods below it, Before you press play, Tonight, the player's "ends at" and "Stop after". |
| Screens 08–09 (B) | Device defaults and the Shared screen / Personal device setting; the web's first-sign-in question; theme setting removed; the question first; the profile menu; Go straight; when it asks again; a sign-out confirmation. |
| `web/*.md`, `tv/*.md` | Web in A. The TV supplement is the TV session's, after the Shield check. |

## Tokens, fonts, words, icons (web session; after A merges)

- **Tokens** (`shared/tokens/`):
  - new `primitive/color`;
  - `semantic/handheld-dark` and `tv-dark` re-valued, `handheld-light` deleted;
  - `contrast-pairs.json` updated; the generator still refuses a pair below its threshold;
  - `primitive/typography` re-scaled;
  - the `contrast-more` and `motion-reduced` modifiers stay.
- **Fonts** (`shared/fonts/`, `shared/tools/subset-fonts.py`):
  - Geist Regular, SemiBold and Bold, and Geist Serif, replace the four Noto faces.
  - Record the maintenance and licence check from primary sources before adopting it. Pin the upstream by commit and hash.
  - Make the open-zero cut with a script from the pinned source. Never copy the examples' hand-made binaries. Keep the original OFL notice and add a line for the change.
  - Unverified: the upstream repository and its activity.
- **Words** (`shared/words/`): the new strings above. Remove the theme words.
  - Deferred until moods are built, because jellyscale serves no genres yet: the mood words (`heading.whatKindOfNight`, `mood.*`, `mood.rule`, `mood.fitCount`, `mood.noneFit`), Adjust's words (`action.adjust`, `action.showTitles`, `adjust.genres`, `adjust.length`, `adjust.ages`), "Over {length}" (only Adjust's length uses it; the quick filter is Under only) and the moods' rules as shared data.
- **Icons** (`shared/brand/icons/`): "more" (⋯) for the profile menu, and skip icons for 5, 10 and 30 seconds (an open follow-up). The wordmark is unchanged and still unapproved.
- **Outputs:** all are generated (`web/src/tokens.css`, `fonts.css`, `breakpoints.generated.ts`, `words.ts`; `android/design/`). Never edit them by hand.

## The built web app: keep, rework, throw away

- **Keep as is:** none of this code changes with the pivot.
  - Player logic: `web/src/player/` engine, `fileEngine`, `streamEngine`, `mediaFetch`, `linkGuard`, `keys`, `time`, `subtitleCues`, `useEngine`, `useVideoState`, `useWatchdog`, `useControls`, `labels`.
  - `web/src/contract/`, `web/src/data/` (sample data is extended), and the security policy, lint bans and budgets.
  - Menu behaviour: `focus.ts`, `menuDismiss.ts`, `menuItems.ts`, `menuPlacement.ts`, `singleKey.ts`, `rowWindow.ts`.
  - Every Android library: `player/`, `session/`, `contract/`.
- **Rework** (keep behaviour, change the look and layout):
  - `components/`: `Shell` gets the profile menu and loses the theme; `TitleRow` and `rowFit` become Shelves rows; `PosterGrid`, `Artwork`, `TitleMenu`, `ChoiceMenu`, `SearchBox`, `LetterIndex`, `BrowseFilters` (quick filters), `PlaceLine` (ends at); `Featured` becomes the Shelves lead.
  - `pages/`: Home, Browse, FilmPage, ShowPage, TitlePage, Search, Settings.
  - The player's visible parts: `Band`, `Timeline`, `IconButton`, `Popover`, `TracksMenu`, `HowItPlays`, `CantPlay`, `player.css`.
- **Throw away and rewrite:**
  - the page styles `app.css`, `home.css`, `browse.css`, `title.css`, `search.css`, `settings.css`, `menu.css`;
  - the sample artwork;
  - every light-theme path.
- **Tests:**
  - Keep the behaviour specs: browse, home, search, settings, title-menu, titles, player, policy, release, shell.
  - Keep the keyboard, 390-wide and 200%-zoom journeys in the layout specs.
  - Remove the remaining CSS assertions and the per-theme axe duplicates; run axe once per screen.
  - This cleanup is in progress on `test/drop-styling-tests`.
- **TV app (`android/app-tv/`, the TV session's):**
  - The shell and Home on sample data are built.
  - `HomeState`, focus handling and words stay.
  - `ui/theme/Theme.kt` follows the regenerated tokens.
  - `Cards`, `HomeRow`, `Plate`, `TopBar` and `Pictures` are reworked once the TV supplement is approved.
  - The format lab and the picture and sound work are untouched.

## Order and gates

| # | Step | Owner of the work | Model | Gate |
|---|---|---|---|---|
| 1 | Critic round 3 has landed. The designer fixes it once, as listed above, and saves the research report. | Web (designer) | Opus 5.5 | The designer's own browser checks show Back and Forward fixed. No further critic round on the examples. |
| 2 | The owner's answers are recorded (done, octave#401). | Product Owner | — | — |
| 3 | Shield look check: the existing TV sample Home in the candidate colours, font and art size, as a signed, non-debuggable build. | TV | Opus 5.5 | **One run, at a time agreed with the owner.** The owner judges it at couch distance; findings are written down. |
| 4 | Proposal A: exact text, then a fresh review, then the owner's explicit approval, then its own pull request. | Web | Opus 5.5 (design and review) | The owner approves A only after step 3 |
| 5 | Tokens, fonts, words and icons are generated. | Web | Opus 5.5 for values; free models for generator and font-script code | `node shared/tools/generate.mjs --check`, the contrast gate, CI, the font dependency record |
| 6 | **One web screen: Home (Shelves) on sample data,** with real components. | Web | Opus 5.5 | `pnpm check`, `pnpm e2e`, axe, `pnpm budgets`, lab Core Web Vitals (median of five, throttled); **the owner approves it running in a browser, never from pictures** |
| 7 | Proposal B goes through the same process as A. | Web | Opus 5.5 | Owner's explicit approval |
| 8 | The rest of the web screens. Then "Who's watching?" and the menu (B), which touches Session. | Web | Opus 5.5 | As in step 6; a keyboard-only journey for each; the owner sees each in a browser |
| 9 | TV supplement on the new language, then its critic, then the owner on the Shield. Then stage A of plan 018. | TV | Opus 5.5 | Plan 018's gates; Shield only with the owner's word |
| 10 | Apple C1 starts from the approved language. | Apple | Opus 5.5 | Plan 003's gates |

Carrying on meanwhile:
- Player slice 5c and Session 6b.
- Contract pinning.
- Playback rules.
- The TV's picture and sound tests.
- Removing styling tests.

## Effect on other plans (each session edits its own)

- **Plan 002 (web):**
  - Milestones 2 and 3 reopen for the new tokens, fonts, words, icons and the approved change.
  - Milestone 2's font record is replaced.
  - Milestone 8 restarts, with the Home-first gate. Its "light and dark" check becomes dark only, with no styling tests.
  - Milestone 7's player logic stands; its look moves to 8.
  - Add "Who's watching?" and the shared-screen setting (B) to 8 and 11.
  - Settings in 14 loses the theme.
- **Plan 018 (Android TV):**
  - The design step bases the supplement on A and B, not on the old proposal.
  - Add the Shield look check (step 3) before stage A.
  - "Who's watching?" gains the menu, opened by holding Select or by a visible Options control, and Go straight. Moods become a row with an Adjust side sheet.
  - Its Models line ("Sonnet 5.5 for screens") breaks the owner's rule. Screens are Opus 5.5.
  - The answer on #407 ("ask unless only one") is superseded: a TV is shared and asks even when one person is signed in, with "Go straight" as the opt-out.
  - Screenshot validation becomes behaviour and accessibility checks: the gallery's screenshot tests (line 44), and the screenshots for text size and contrast and for 200% text (lines 177 and 180). Examples:
    - focus and key tests;
    - every control reachable at 115%, 130% and 200% text;
    - the generator's contrast gate.

    The owner's sofa view and spot checks stay.
- **Plan 003 (Apple TV):**
  - C1 waits for A and B, not #433 or #442.
  - C1 and C2 move from Sonnet 5.5 to Opus 5.5.
  - C2's "UI tests and screenshots" (line 57) becomes UI behaviour, focus and accessibility tests, with no screenshots.
  - Swift tokens come from the regenerated sources.

## jellyscale

Searched both boards and jellyscale's `main` (`bc2ca60`).

**Already planned or answered:**
- Genres and age ratings read from files (JS-330).
- Browsing by genre (JS-337).
- Filters and "more like this" with the reason (JS-327).
- Profiles, an optional PIN, and limits by age rating (JS-326).
- Sorting by date added (JS-306).
- Several people's sign-ins on one TV (jellyscale#329, answered yes for TV).
- Saved filters and Home rows (jellyscale#319, requested).

**Nothing filed now. File these only when their trigger comes:**
- **"Any of these genres", running time and age rating in one server filter.** File only if the dogfood test shows moods work and filtering on the device doesn't scale.
- **A PIN that also guards a profile's history on a shared screen,** beyond JS-326's parental gate. File only if the owner asks for a lock.
- **Several people signed in to one browser.** Unverified; the web cookie session suggests one person per browser. Proposal B must state how the web question works with one sign-in until this is known.

## Risks and unverified

- Large, bright posters may glare in a dark room. Only the Shield check and real art can tell.
- Whether genre tags are rich enough for moods: unproven.
- How Geist Serif's thin strokes hold on a TV and at 28 px elsewhere: unproven (change A).
- The TV look-check build needs the signing key (plan 018, stage 0). If there is none, step 3 waits.
- Exceeding the two-round critic limit again would stall the work. Step 1 is the last round.

## Progress

- [ ] 1 · [x] 2 · [x] 3 · [x] 4 · [ ] 5 · [ ] 6 · [ ] 7 · [ ] 8 · [ ] 9 · [ ] 10
