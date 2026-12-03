# Proposal: Home's plate, a picture that doesn't repeat the card, then the trailer

**Platform: shared** (Android TV's Home builds it; the trailer setting's rule changes on every client; phones and the web are otherwise checked and unchanged but for a sentence). Status: reviewed and approved on 2026-12-03. It changes nothing until it merges. Requirement: octave#518.

## What is wrong or missing

- **The plate repeats the focused card's picture.** Home's plate shows the focused title's 16:9 picture, which Continue watching's wide cards also show; a poster-only title gets its poster whole, the same picture as its poster card; a title with no picture gets the same type card as its card (`screens/05-home.md`, Layout and B4; `foundations.md` §6). jellyscale serves one picture per title today, usually a poster, so every plate repeats the card below it.
- **The plate has no motion of its own,** and the design has no rule for what fills it when the server has nothing different to show.
- **The rows' peek is mis-stated.** Screen 05 says about 40 px of the next row's pictures show below a poster row. Measured from the built TV app, the next row starts at y 1030, past the safe area's foot at y 1026: no peek inside the safe area, and only the top of a heading on screen. With a 24 px gap below the plate and no heading or focus room on the peeking row, about 12 px show inside the safe area and 66 px to the screen's edge (The geometry at 1080p).

## Where the exact new text is

On branch `design/hero-plate`, two commits, each touching only `docs/design/`:

1. `docs(shared): let a trailer play where focus rests only once it is known not to flash, or the viewer chose it`: `principles.md` (Calm), `motion.md` (the rule, What plays by itself), `screens/04-title-details.md` (B6, a state, Accessibility), `screens/08-settings.md` (the setting's default and help, B7, words).
2. `docs(shared): give Home's plate a 16:9 frame that never repeats the card, and play the trailer in it`: `screens/05-home.md` (purpose, Layout and its geometry, the peek, states, B4, B10, a new B19, words, what jellyscale must give, Accessibility, the phones' lead), `foundations.md` §6, `components.md` (Plate), `web/home.md` (the lead).

The research is committed separately, at `docs/proposals/hero-plate/checks/research.md`. `docs/design/tv/` and `shared/` are unchanged here.

## What it rests on, at its true strength

- **Decided from an interactive example** (2026-12-02 and 2026-12-03): the plate starts with a 16:9 picture that doesn't repeat the card; the title's trailer plays muted, once, in that same frame after focus rests, with a stop control, stopping when focus moves, never with reduced motion, one setting turning it off, the picture returning, nothing reflowing and never an all-words plate first; for a title with no other wide picture, the poster whole fills the frame, the one case that repeats the card.
- **Decided after review** (2026-12-03, octave#518): trailers don't play by default until jellyscale says whether each passed a flashing check (at most three flashes a second); they then play by default on a TV, and one that failed never plays by itself. Until then a viewer may turn them on. Back stops a playing trailer, and a stopped one doesn't restart. jellyscale is asked for that result (jellyscale#370, which builds on jellyscale#321, a film's trailer).
- **The research recommended something else, and it was set aside.** Both research rounds and the deeper report recommended a words-first plate: the title set as an opening title, with a picture only when it differs from the card's, and no motion. The example showed that plate beside the chosen one, and the chosen design leads with a picture and a trailer instead. The research's findings on repetition, coverage, geometry and motion still shape the rules: no repeat but in one case, today's frame size, muted, once, stoppable, never with reduced motion.
- Earlier candidates (a words-only title card, a title card with a picture beside it, frames from inside the film, today's plate) were compared in the same example and not chosen.
- **Research** (`checks/research.md`), at its strength:
  - **For a different picture:** Android TV's immersive list pairs a poster card with a separate 16:9 background picture (platform guidance, moderate); Jellyfin and Kodi show the focused item's backdrop, and Jellyfin never falls back to the poster (from their code, moderate); Netflix's research says a picture's effect depends on what complements it (company, old, moderate). No study compares a hero that repeats its card with one that doesn't.
  - **For trailers by themselves:** the large services fill their heroes with footage (Max, Netflix, Apple TV app, Prime Video; documented product behaviour, moderate).
  - **Against trailers by themselves:** viewers criticised Netflix's kinetic redesign and Netflix added an autoplay opt-out after complaints (press, weak to moderate); WCAG 2.2.2 asks for a way to stop anything that plays by itself for over five seconds, and 2.3.3 links motion to vestibular harm (standard, strong); Apple advises making motion optional and avoiding it on frequent interactions (platform guidance, strong). Hence: muted, once, Back stops it, moving stops it, never with reduced motion, one setting; and, for flashing (WCAG 2.3.1, strong), off by default until each trailer is known to pass.
  - **For keeping the frame at today's size:** at 1080p, two full rows don't fit under any plate at readable card sizes, and a taller 16:9 picture spends the peek first and then the row (arithmetic from the repository's tokens, strong; the geometry below).
  - **Coverage:** about 40% of TMDB's catalogue has a backdrop, against about 93% of popular shows (third-party dataset profiles, moderate). Libraries kept by Radarr, Sonarr, Kodi or Jellyfin often carry `fanart` and episode `-thumb` files (from those tools' code, moderate); hand-built ones mostly don't (inference). So the poster-whole case will be common.

## What changes, in short

- **A 16:9 frame from the first moment.** Home's plate on the TV is the focused title's words beside a 16:9 frame at `sys.size.plate-width` (576 × 324 at 1080p). The frame always holds a picture (or, while loading, the placeholder tone), never words, a time or a clock, with one exception below.
- **The frame's picture is never the card's own, but in one case:**

  | The focused card shows | The frame shows first |
  |---|---|
  | A poster | The title's wide picture |
  | A show's wide picture, in Continue watching | That episode's own still; else another wide picture of the show |
  | A film's wide picture, in Continue watching | Another wide picture of the film; else a chapter picture at or before the viewer's place |
  | Anything, for a title with no other picture | Its own one picture: the poster whole, or, for a title with a wide picture but no poster (a film in Continue watching, say), that wide picture. **The one case that repeats the card** |
  | A type card (no picture at all) | **Proposed, not decided:** a title card made for the frame (the title in Geist Serif on the raised tone, the year and running time). **The one exception to "no words in the frame":** there is nothing else to show |
  | An action card, a mood or Adjust | No picture: their words, the frame's place plain ground |

- **The words are secondary and never move,** 16 px apart: the title; what it is, or for an episode its number and name; the place line with time left and "ends at"; the reason for a pick; the note in the lines left; and a last line kept for "Trailer, without sound. Back stops it". They take 286 px of the plate's 324.
- **When a trailer may play by itself** (new rules in `motion.md`, one source for Home and a film's page):
  - until jellyscale says whether each trailer passed a flashing check, "Play trailers by themselves" is off on every device; a viewer may turn it on, and its help says Octave can't check trailers for flashing yet;
  - once jellyscale says so, it is on by default on a TV and off on phones and the web, and only a trailer that passed plays by itself; one that failed, or isn't checked yet, never does;
  - a viewer's own choice is kept when the default changes.
- **The trailer in Home's plate** (new B19 in screen 05): once focus has rested on the card for 3 s, it plays once, without sound, in the frame over its picture; nothing around it moves or changes size. **Back stops it first** and does nothing else (B10 gains this); Play/Pause stops it too. A trailer stopped, or played to its end, doesn't play by itself again for that title until Home is opened afresh. Moving focus stops it, and resting again later starts it from the beginning. The picture crossfades back. Never with reduced motion, at large text, in the background, or on a TV that can't play it beside Home: one that is a low-RAM device (`ActivityManager.isLowRamDevice()`), whose decoder for the trailer's format allows fewer than two instances at once (`MediaCodecInfo.CodecCapabilities.getMaxSupportedInstances()`), or on which the memory gates haven't been shown to hold with a trailer playing.
- **A film's page** follows the same rules (screen 04, B6): Back stops its preview first, and a stopped one doesn't start again until the page is opened again.
- **Calm** (principle 6) gains the one exception: a trailer known not to flash, or one the viewer chose to let play, where focus has rested.
- **Phones and the web:** the lead already never repeats a card, because its title is left out of the rows, so it keeps its picture. No trailer plays on the lead: there is no focus to rest, and it would start as Home opens. A film's page there plays a preview only as the rules above allow, off by default.

## The geometry at 1080p

Redone from the built TV app (`MainActivity.kt`, `TopBar.kt`, `home/HomeScreen.kt`, `home/Plate.kt`, `home/HomeRow.kt`, `home/Cards.kt`) and the TV tokens; strong:

| Part | Height | y at 1080p, proposed | Built today |
|---|---|---|---|
| Safe area's top inset | 54 | 0 to 54 | same |
| Top bar | 64 | 54 to 118 | same |
| Gap (`sys.space.m`) | 24 | 118 to 142 | same |
| Plate (the frame's height) | 324 | 142 to 466 | same |
| Gap to the rows | 24 (`sys.space.m`) | 466 to 490 | 40 (`sys.space.l`), rows from 506 |
| Focused poster row: heading 49.3, room for focus 16, poster 324, 16, title two lines 62.7, meta 32.4 | 500.4 | 490 to 990.4 | 506 to 1006.4 |
| Focused wide row: heading 49.3, 16, picture 198, place line 20, 16, 62.7, 32.4 | 394.4 | 490 to 884.4 | 506 to 900.4 |
| Safe area's foot | | 1026 | 1026 |

- **The peek inside the safe area.** Rows are 24 px apart.
  - **Below a focused poster row,** the next row starts at y 1014.4. Its heading isn't drawn and no room is kept for focus, so its pictures run from 1014.4: **about 12 px inside the safe area,** 66 px to the screen's edge. Most of that peek is in the bottom margin, which a TV that overscans may hide. Built today (a 40 px gap, the heading drawn, room kept for focus), the next row starts at y 1030.4, past the safe area's foot: **no peek inside the safe area,** and nothing but the top of a heading on screen.
  - **Below a focused wide row,** the next row's heading fits (y 908.4 to 957.7), and its pictures start at 973.7: **about 52 px inside the safe area,** 106 px to the edge. Built today: heading at 924.4 to 973.7, pictures from 989.7, about 36 px inside.
  - Screen 05's "about 40 px" is replaced by these figures, and its gap below the plate by `sys.space.m`.
- **A taller frame costs the rows:** at 640 × 360 a focused poster row no longer ends inside the safe area; at 768 × 432 its pictures shrink to three quarters with no peek; at 960 × 540 they fall below half size; at 1216 × 684 no row fits. So the frame stays at today's size.
- **The words fit beside the frame:** title 72, lead 44, place line 32, the reason or one line of note 42, the trailer line 32, with 16 between: 286 px of 324. A title on two lines needs the TV supplement's long-title rule.

## Affects

- **Approved behaviour changed:** principle 6 (Calm); `motion.md`, What plays by itself; screen 04 B6 (Back stops a preview; the flashing rule); screen 08 B7 and its help; screen 05 Layout (the frame, the gap below the plate, the peek figure), B4, B10 (Back stops a trailer first); `foundations.md` §6 (wide picture, still, poster in a 16:9 slot, memory); `components.md`, Plate.
- **Words:** new `home.trailerPlaying` ("Trailer, without sound. Back stops it"), `home.plateCardFacts` (the proposed title card), `settings.previewsHelpUnchecked`; changed `settings.previewsHelp`.
- **Review criteria:** F1 (anything that follows focus after a delay ends on what has focus) now covers the trailer; unchanged text.
- **Memory:** one picture at the frame's size, as today, plus a trailer's small buffer and a second video decoder while one plays, on the TV only.

## What jellyscale must serve

Searched jellyscale's `main` (`60a64d00`), its task list and its board. Already filed: jellyscale#321 (a film's trailer, when one is kept beside it) and jellyscale#370 (whether a trailer passes the flashing limit). The rest are filed as `from:octave` after approval.

1. **A title's trailer** (jellyscale#321). No task serves trailers yet; jellyscale already recognises trailer files beside the media, so as to keep them out of the listings (JS-303, done). Needed here too: a small size for a 576 × 324 frame, through the same short-lived links as the film. Unproven: how many libraries keep trailers beside their films.
2. **Whether each trailer passed a flashing check** (jellyscale#370): no more than three flashes in any one second (WCAG 2.2, 2.3.1), with "failed" and "not checked yet" stated. Until it is served, trailers play by themselves only where a viewer has turned them on. Unproven: whether a check is practical when files are read, what it costs, and which method is reliable.
3. **Pictures named by kind,** with absence stated (poster, wide picture, an episode's still), and **more than one wide picture** where the files have them, so the frame can pick one that isn't the card's. JS-330 (todo) reads poster, backdrop, logo and season and episode pictures beside the media; whether it keeps more than one backdrop is unverified. The published contract carries no picture field yet.
4. **Names common tools write:** `fanart` and `backdrop` for a wide picture, `<episode>-thumb` for an episode still (Radarr and Sonarr writers). JS-331 (todo, off by default) fills gaps from TMDB; prefer textless backdrops where TMDB marks them (a community convention, unverified).
5. **A chapter picture at or before the viewer's place,** through the short-lived links pictures made from a film already use (jellyscale's picture-access decision); chapter pictures sit in a later-stage placeholder.
6. **Pictures near the size drawn,** so the TV never decodes a 4K backdrop for a 576 px frame; whether jellyscale resizes is unverified.

Until 1 and 3 are served, every frame shows the title's one picture and no trailer plays; until 2 is served, a trailer plays by itself only where a viewer turned that on.

## For the TV supplement (listed only; the TV session's)

- `tv/README.md` and `tv/browse.md`: Back on Home while a trailer plays only stops it (B10, B19); Play/Pause stops it and does nothing else.
- `tv/browse.md` PL1: a title on two lines doesn't fit beside the frame at 324 px; set a long title at `subheading` within the words' height, and say how a long note is cut.
- PL2: above the default text size, the frame keeps 16:9 when it narrows, and the words take the height they need.
- PL4: the mood's plate keeps the frame's place as plain ground.
- RC5 and the peek: the gap below the plate becomes `sys.space.m`; under a poster row the next row's heading isn't drawn and no room is kept for focus. Fix the built `HomeScreen.kt` (the 40 px gap), `HomeRow.kt` and `Cards.kt` (the heading and focus room on the peeking row).
- **Tests to add, on an emulator before merge and on devices before release:**
  - focus timing with a trailer starting and stopping: moving focus within 100 / 150 ms of a key press (high and low reference TVs) while a trailer starts, plays and stops, and no frame in which focus, the words or the frame move;
  - three runs of 500 presses through Home with trailers playing, stopping by Back, Play/Pause and moving: no wrong, lost or invisible focus, no trailer playing after focus has left its title, and none restarting after it was stopped;
  - memory on the low-memory box with a trailer playing in the plate, three runs: no more than 280 MB in total and 200 MB of anonymous plus graphics memory; janky frames with a key held through Home while one plays.
- **Which TVs can play a trailer beside Home:** not a low-RAM device (`ActivityManager.isLowRamDevice()`), a decoder for the trailer's format allowing at least two instances at once (`MediaCodecInfo.CodecCapabilities.getMaxSupportedInstances()`), and the memory test above passed on that kind of TV. The Shield and the low-memory reference box are measured first; a TV not yet measured doesn't play one.
- RC6 and F1: a held key never starts a trailer; each move cancels the waiting one.
- Status rows for the plate's type, the peek and the trailer.

## For the phone and Apple apps (listed only)

- Phones and tablets: the lead unchanged; "Play trailers by themselves" off by default; a film's page as approved.
- Apple TV: the same rules as Android TV once its plan reaches Home; tvOS motion guidance asks for motion to be optional, which the setting meets.

## Unproven

- Whether trailers starting by themselves read as cinematic or as noise from the sofa.
- Whether a frame that sometimes shows a different picture and sometimes the poster whole looks uneven as focus moves.
- Flashing: until jellyscale serves a result, Octave can't check a trailer for flashing more than three times a second; a viewer who turns trailers on is told so. Whether jellyscale can check trailers at all is unproven.
- Whether viewers find Back to stop a trailer, and whether keeping a stopped trailer stopped until Home is opened afresh is understood.
- Whether `getMaxSupportedInstances()` is a reliable sign that a TV can play a second video beside Home; the memory test decides on each kind of TV.
- Memory, jank and dwell-to-settled time with a trailer playing on the low-memory box.
- How many titles in real libraries have a wide picture, a second one, episode stills or a trailer.
- Whether the proposed title card for a title with no picture is better than the type card it avoids repeating.
- Nothing here has been on a TV; the example ran in desktop Chromium and Firefox.

## For the owner

- Approve, or say what to change.
- One open choice: for a title with no picture at all, the proposed title card in the frame, or the type card (which repeats the card)?
