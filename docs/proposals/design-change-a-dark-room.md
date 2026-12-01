# Proposal: design change A, the Dark room language and browsing

**Platform: shared** (every client; the web builds it first). Status: the owner approved change A on 2026-12-01 except its typeface, rejected Atkinson Hyperlegible Next ("Find a better font that isn't archived"; text in other scripts need not be considered for now) and chose Geist Serif and Geist. The owner then approved this revision, type text included. It changes nothing until it merges. Plan: `docs/plans/004-design-pivot.md`, step 4; tracked in octave#478.

## What is wrong or missing

- The approved language, Programme (indigo ink, paper and pink; Noto Serif Display; square plates), was seen built on the web and found poor: a blue-black ground unlike the TV's, titles in a thin display serif that misread at small sizes ("East" read as "Last"), oversized and sparse layouts, and visible row scrollbars (octave#401).
- The owner chose a new direction from interactive examples and saw it on their own TV. The design documents still describe Programme, so nothing can be built from the choice.
- The look check on the TV found two faults the documents must rule out: in Home's focused row, a card wholly on screen but reaching into the right safe-area margin showed no title or year; and titles and years seemed to redraw on every Right press (octave#478).
- The player's skip icons always show "10", though Settings lets a viewer choose another step (octave#401, the web player's follow-ups).

## Where the exact new text is

On branch `design/dark-room-a`, these four commits, each touching only `docs/design/`:

1. `docs(shared): make Dark room the design language` — `README.md`, `principles.md`, `foundations.md`, `platforms.md`, `motion.md`.
2. `docs(shared): give the components the Dark room look and Shelves rows` — `components.md`, `review-criteria.md`.
3. `docs(shared): add tonight's time, quick filters and moods to the voice` — `voice.md`.
4. `docs(shared): bring the screens and the web pages to Dark room` — `screens/02` to `screens/08`, `web/README.md`, `web/home.md`, `web/films-and-shows.md`, `web/titles.md`, `web/player.md`; and, words only ("display weight", "rose", "that script's face"), `screens/01` and `screens/09`.

`docs/design/tv/` and `shared/` are unchanged here. The research report is committed separately, at `docs/proposals/dark-room/checks/research.md`, as plan 004 asks.

## What it rests on, at its true strength

- **Chosen by the owner** from the examples (octave#401, 2026-11-30): Shelves (rows that scroll sideways without scrollbars), near-black, rose, Atkinson Hyperlegible Next (since replaced, below), large artwork. "I love the design." The updated examples: "The preview looks good!" (octave#478).
- **The typeface, chosen by the owner** (2026-12-01) from a comparison page of maintained faces: "Geist Serif and Geist", Geist Serif for large film and show titles only, Geist for everything else. The designer's recommendation, from a typeface research note: of 48 upstreams checked, few pass the maintenance bar and the I, l, 1 and zero checks; this pair shares one maker and is small on the web.
- **Seen on the owner's TV** (octave#478, 2026-12-01): the look-check build of Home in these colours, the earlier face and this art size "looks phenomenal. I love it", with the two caption findings above. Only Home and its top bar were seen; nothing else has been on a TV.
- **Wishes, scoped by the Product Owner** (provisional): quick filters and a Mood selector, as rules over titles' own facts, not AI; Sample features never in a release; first-release wins are Ends at, the quick filters Not watched yet, In progress, Under 1 h 40 and Finish by, Tonight with Stop after, and Before you press play with served facts only (plan 004).
- **Product Owner's reading, provisional:** dark only, with no light mode. The owner was told and did not object; they approve it here or not. The evidence on it runs both ways:
  - for: Apple allows a permanently dark appearance for apps that show immersive media; Android TV says to build from dark themes; the large streaming apps a 2023 review named had no light mode (not rechecked);
  - against: for people with normal vision, light text on dark reads worse, more so as text gets smaller, and one study found light mode better even at simulated night (second-hand); Nielsen Norman Group advises following the device's setting and offering a choice; Apple calls dark only a rare case and says people expect apps to respect their preference; YouTube and Jellyfin's web client offer a light theme;
  - no evidence either way that dark is less tiring.
- **The examples** (`docs/proposals/dark-room/` on branch `design/dark-room`) and three critic rounds (`checks/`). The examples are evidence, not text.
- **Neutral research** (`docs/proposals/dark-room/checks/research.md`, with each source's strength). What it supports and doesn't:
  - Supported: WCAG text and non-text contrast; for light text on dark, size and no thin weights; dark-first is an accepted platform choice for media (Apple, Android TV), which is acceptance, not proof of comfort; desktop users can miss sideways content without clear cues and non-drag controls.
  - Thin or contested: near-black against black or tinted grounds; accent saturation; hidden scrollbars; mood chips and quick filters for films (no direct evidence found).
  - Only viewers can tell: comfort over an evening, whether mouse users find the rest of a row, whether moods get used.

## What changes, in short

- **Name and aim.** The language is Dark room: made for watching with the lights down, so the pictures stay the brightest thing on screen.
- **Colour.** Dark only, on one neutral near-black ground with two raised tones; warm off-white text, a muted secondary, and a dimmer display text for large titles; rose for "here and now"; the primary action tinted, never filled; the place line's track at 3:1 or more. Light appearance and the device-setting switch are gone.
- **Type.** Geist Serif for a film's or show's title set large (28 px and up on phones and the web, 36 px on the TV); Geist Regular, SemiBold and Bold for everything else, never lighter than Regular. Geist's `ss05` serifed I keeps I, l and 1 apart; zeros are open; `tnum` for times; `ss09`'s slashed zero for the sign-in code only. One Latin subset of each; anything else falls back to the device, character by character. They replace the four Noto faces.
- **Shape.** Soft corners in three sizes; no shadows.
- **Artwork.** Large, shown whole; nothing on it but the play mark on a Continue watching card; type cards tinted from their title.
- **Focus.** A rose ring following the corners everywhere; the TV may fill list rows, menu items and keys where its supplement says.
- **Shelves.** No row scrollbar on any client; a cut card at the trailing edge; captions move with their cards and never blink.
- **The TV safe area, resolved with the look-check finding.** Below large text, every card in the focused row keeps its caption wherever it sits: wholly inside the safe area, reaching into a side margin, or cut by either edge, the caption cut with the picture. Focus rests only on a card wholly inside the safe area, so the caption that matters is always whole there. This replaces "only the right edge's cut card keeps its caption; the left edge's shows none", which made captions appear and vanish as a row moved. Review criteria T4 and T6 now check it, including pressing faster than the dwell.
- **Rows say why.** Headings carry their order or reason; picks give reasons, including "Because you watched" once served.
- **Tonight's time.** "Ends at" on Home's plate and lead, title pages, the current episode, mood results and the player; Finish by as a quick filter shared with the moods; formats in `voice.md`.
- **Quick filters.** Films and Shows: Not watched yet, In progress, Under 1 h 40 min (Films only), Finish by; they combine. All on the TV and phones, Clear all on the web. 4K or HDR and Genre are Sample. The web's filter sidebar, saved filters and Save as… wait for jellyscale's filters.
- **Moods (Sample).** "What kind of night?" below Continue watching: Any mood and five moods, the rule as one sentence with Adjust (genres, length, ages, Finish by), applied only on Show titles. Moods read only titles' facts, never anyone's viewing, so they reveal no history.
- **Before you press play** on a film's page: Ends at, Audio, Subtitles ("None in this file"), Original title; Picture, Genre and Age rating are Sample. Each fact once.
- **Tonight on a show:** 1, 2 or 3 episodes, when they finish, and Stop after, which the player shows and obeys.
- **Skip icons.** One pair for each step a viewer can choose (5, 10 and 30 seconds), each showing its number; the player shows the pair for the step in use. Settings offers exactly those three.
- **The Sample mark** is design only; a release build never shows a Sample feature.

## Decisions made here (the designer's; the owner's approval of A makes them binding)

| Decision | Why |
|---|---|
| Primary action tinted, not filled | Critic round 1: filled rose buttons were the brightest thing on screen (luminance about 0.46); the tint is about 0.02 and keeps rose words at about 7:1 |
| The play mark on Continue watching, the one thing on a picture | It is in the examples and in the TV build the owner judged; that card alone plays when chosen. No word, no other badge |
| Selected quick filters are rose-tinted with a check, not filled off-white | The examples filled them with the text colour, the brightest patch on the page; rose already means "selected" |
| Soft corners in three sizes, round icon ends | As in the examples and the TV look check (6 px cards, 10 px plates on the TV canvas); square corners belonged to Programme |
| No shadows | The examples' shadows don't show on near-black; tone and a subtle line separate layers |
| Captions in either side margin, cut by either edge | The owner's look-check finding; symmetric, so no right-to-left special case |
| Geist Serif only for a title set large, at 28 px (36 px on the TV) and up; smaller titles in Geist Bold | It has one weight and thin strokes; the old design's thin serif misread at 17 px |
| Ship one Latin subset of each face (basic Latin, Latin-1, Latin Extended-A, punctuation) and nothing else | English and everyday accented Latin first, as the owner asked; everything else is the device's |
| The moods' age limit is called "Ages" | It sets what the titles may be rated, not who is in the room |
| Under 1 h 40 min on Films only | Nearly every episode passes it, so on Shows it filters nothing useful |
| All stays on the TV and phones; Clear all on the web | Keeps the approved TV counts and the approved web layout; a TV row never changes shape when a filter is chosen |
| "Recently added" and "Picked for today" kept, so Home's row names differ from the examples | `voice.md` names one thing once; the examples' "New in your library" and "Picked for you" are not adopted ("for you" is a banned phrase) |
| Moods ignore viewing history | Critic round 2: excluding watched titles revealed them; this leaves nothing for proposal B to hide |
| No "arrive" animation for results | The motion rule: only scrolling moves things |

## Left out of A

- Everything about history on a shared screen, "Who's watching?", the profile menu, Watch with others, Go straight, device defaults, sign-out confirmations, and the viewing date in Before you press play: proposal B.
- What A adds or keeps that reveals a viewer's history, which B must say how to hide while watching with others:
  - Home: the lead or plate and Continue watching; Picked for today, its reasons ("Watched in 2021", "Because you watched …") and its leaving out titles with a place; Highly rated, not watched yet;
  - the quick filters Not watched yet and In progress, their counts, and Search's Not watched yet;
  - place lines, "ends at" counted from the viewer's place, Resume and "Resume from 1:02:15", "Watched" and "New" marks, and a show's current-episode row;
  - Tonight's episodes, counted from the viewer's place, and Before you press play's "from your place".
  Moods read no history, so they need nothing from B.
- Sign-in's screens: #435.
- From the examples, not adopted: the Look switcher and the Marquee and Wall directions; the "Shows you haven't started" row (no decision asks for it; it can be a saved filter row later).
- Theme words in `shared/words/` and the web's theme setting go in step 5; `screens/08` never had one.

## What it affects

### Step 5: tokens, fonts, words and icons (web session; values by Opus)

- **Tokens.** New `primitive/color` (a neutral ramp, rose, states); `semantic/handheld-dark` and `tv-dark` re-valued; `handheld-light` deleted and the resolver's appearance mode removed; `ref.radius.small`, `large`, `full`; `contrast-pairs.json` gains the display text, the place line's track, rose on its tint, the type card's words on its lightest tint, and the play mark; the generator still refuses a pair below its threshold. The starting values, from the examples and the TV build, with their computed contrast on the ground:

  | Role | Value | Contrast |
  |---|---|---|
  | Ground; raised; raised 2 | `#101010`; `#1a1a1a`; `#242424` | — |
  | Primary text | `#ece8e1` | 15.6:1 (12.7:1 on raised 2) |
  | Secondary text | `#aaa59d` | 7.8:1 (6.3:1 on raised 2) |
  | Display text | `#d9d4cc` | 12.9:1 |
  | Rose | `#f29ac0` | 9.2:1; 7.0:1 on its 16% tint |
  | Text on rose | `#2b0e1b` | 8.6:1 on rose |
  | Place line's track | `#74706a` | 3.9:1 |
  | Strong line | `#77726b` | 4.0:1 |

  Computed with the WCAG formula from these hex values; the generator's own check is what counts.
- **Fonts** (`shared/fonts/`, `shared/tools/subset-fonts.py`). Maintenance and licence check, 2026-12-01, from primary sources:
  - Upstream `vercel/geist-font`: not archived; maintained by Vercel, with named designers in Google Fonts' metadata. Font changes in the last 12 months: Geist built 2025-12-05, fixed 2026-01-30 and rebuilt 2026-04-02; Geist Serif added 2026-10-30 and fixed for Google Fonts review on 2026-11-06 (`a2026e99b3f1b36ffb6c0473fdf383e97d3f9d5a`); release v1.9.2 on 2026-11-06. Issues opened since 2025-12-01: 30, of which 10 are closed and 13 have replies; 14 issues were closed in that time.
  - Distribution `google/fonts`: `ofl/geist/` (Geist 1.800, weight axis 100 to 900, from upstream `a6d260e6cbc07eafdfad438f33601fe3c38b1e6f`; folder last changed at `121c8e30e20960139d24d1e93f350745205dd680`, 2026-11-06) and `ofl/geistserif/` (Geist Serif 1.003, one weight, a dot-shape axis `ELSH`; folder last changed at `5e0102e8ac5ead51ebb11e0964f1d1fea2f0b185`, 2026-11-14). SHA-256 of the files read: `Geist[wght].ttf` `73894e0448cae90a92b6c2f8732b7bb9acb7b94c418bff559dad4a18e1de9659`; `GeistSerif[ELSH].ttf` `fd2039ee75e966b3672dd61fa75dcc5395b3c7c296c1dbb1863ddcdfcafaf91b`.
  - Licence: SIL OFL 1.1 for both, with no Reserved Font Name in either OFL text, so subsets may keep the names.
  - Read from those files with fonttools 4.62.0, and rendered in headless Chrome: Geist has `ss05` ("Alt I", a serifed I), `ss09` ("Alt numbers": a slashed zero and another 1) and `tnum` (an open tabular zero); its default zero is open and narrower than O, its l tailed and its 1 flagged. Geist Serif's I, l and 1 differ as drawn, its zero is open and its figures are lining by default. Both have basic Latin and nearly all of Latin-1 and Latin Extended-A (the gaps are in `foundations.md` §3) and Vietnamese; Geist has Cyrillic; neither has Greek.
  - The step must: pin `google/fonts` by commit with each file's SHA-256, as for the Noto faces today; replace the Noto faces and their licences; make, by script, one subset per face of basic Latin, Latin-1 Supplement, Latin Extended-A and common punctuation, keeping `ss05`, `ss09`, `tnum` and the features shaping needs; for the web, Geist at weights 400 to 700 and Geist Serif, as woff2; for Android, the same subsets as font files; keep each OFL text beside its files and in both clients; measure the web bytes (the typeface research measured about 32 kB for Geist and 43 kB for Geist Serif in a similar Latin subset) and record them beside the 200 kB first-load budget for scripts and styles, which fonts must not push the first screen past in practice; pass the Core Web Vitals lab check (median of five, throttled) with Home's serif title, CLS included, using `font-display: swap` and metric-matched fallbacks; record this check in plan 002.
- **Words** (`shared/words/`): the keys these documents name that don't exist yet (Ends at, Finish by, the quick filters, Before you press play, Tonight and Stop after, the moods and Adjust, "Because you watched", "{count} more"), the moods' rules as shared data, and removing the theme words.
- **Icons** (`shared/brand/icons/`): round ends and joins across the set; skip back and skip forward for 5, 10 and 30 seconds replacing `rewind-10` and `forward-10`; the play mark. The wordmark is unchanged and still unapproved.

### The TV supplement (`docs/design/tv/`, the TV session's, after A)

- Draw the focused row's captions to the new rule, and verify and fix the likely cause read from the code, not yet run: captions shown only for a card wholly inside the safe area or past the edge (octave#478).
- Say where the TV fills a focused list row, menu item or letter key instead of the ring, within T2.
- Draw Finish by's side sheet, the moods row and its Adjust side sheet, Before you press play, Tonight and Stop after, with press counts where `screens/` says "drawn by the TV supplement".
- `status.md`: close the skip-step row (line 29), now settled.
- `player.md`: K1's "skip 10 seconds" becomes the skip step.
- Check every focus and text-size rule against Dark room's ring, radii and the Geist sizes at 115%, 130% and 200%, and Geist Serif's 36 px floor on Home's plate at large text.

### Other documents

`AGENTS.md`, `PRODUCT.md` and `title-menu.md` are unchanged. Plans 002, 003 and 018 change as plan 004 says.

## Unproven

- Comfort over a whole evening, bright posters in a dark room, and real video beside the interface: only Home has been on one TV.
- Whether real genre tags make moods feel right: a test on the dogfood collection comes before moods are built.
- Whether mouse users find the rest of a row without a scrollbar.
- Whether jellyscale's ratings support an age limit, and whether it serves running times and genres in the pinned contract.
- The examples' contrast figures were checked in the examples' CSS; the generated tokens are not yet made.
- Geist Serif on a TV: whether its thin strokes hold, light on near-black at sofa distance, at 36 px and up, on the Shield and a low-memory box; neither face has been on a TV.
- Geist Serif's thin strokes on phones and the web at 28 px, at 100% and 200% zoom, and whether a heavier title reads better.
- Whether Android and Apple apply `ss05`, `ss09` and `tnum` from Octave's subsets (Compose's and Apple's font feature settings; not tried). Without `ss05`, I, l and 1 still differ by Geist's tailed l and flagged 1.
- How a title that mixes in a system font for a missing character looks, and whether each platform's per-character fallback behaves as expected in Octave's builds.
- The web cost of two faces against one, and the memory of two bundled faces on the low-memory TV.
- Whether the server sends any of the facts the first-release wins need: running times, the place and tracks are not in the pinned contract yet, so Ends at, the quick filters, Tonight and Before you press play show nothing until they are.

## For the owner

Sign off the type text in `foundations.md` §3 (Geist Serif and Geist, as chosen). The rest of A is approved.
