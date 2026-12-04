# Proposal: design change G, the plates on Home and on Films and Shows

**Platform: shared** (screens 02 and 05, components, foundations, motion and tokens). Every layout change is **TV only**: the web and phones keep their own layouts, and the web session writes their text.

**Status:** the layout is decided (octave#545); one part, large text on Films and Shows, is not yet decided (see "Decisions this asks for"). This text awaits a fresh-context review and the owner's approval, and changes nothing until it merges. The TV's own rules are in `docs/design/tv/browse.md` (PL and LP).

## What is wrong or missing

- **Films and Shows show nothing of a title before it is opened.** The owner asked to see what a film is about while browsing.
- **Home's plate reads across too much of the screen.** Its note is 960 px wide: 76 to 78 characters a line on the approved mockup, past the 70 that foundations §4 allows. The built plate allows the same width (`android/app-tv/src/main/kotlin/dev/octave/tv/home/Plate.kt`).
- **Home's plate sits close to the row,** and its picture is small beside the space it leaves.
- **Decided:** a plate on Films and Shows as well as Home, with:
  - the words in a narrow first column, the note set larger;
  - a whole 16:9 picture beside them, level with the tabs;
  - 32 px of ground above the row;
  - on Films and Shows, a summary line in place of the filter line while focus is in the grid.
- **"Where one plays" in motion.md** names only Home's plate and a film's page, so a trailer on the lists has no place in the rules.

## The exact new text

Links in the quoted text are written from this proposal; in place, they point to the same files from the edited document.

### Screen 05, `screens/05-home.md`

**Layout.** Replace these bullets with the ones below:

- "The plate is a 16:9 frame with the focused title's words beside it."
- "The words sit at the leading side, secondary to the picture,"
- "At 1080p the plate is no taller than its frame,"
- the bullet beginning "Under it, one row with its heading", and its two peek sentences

Keep "The frame never repeats the focused card's picture" and its table.

> - **The plate is the focused title's words in a narrow first column, with a 16:9 picture beside them** (TV).
>   - **The words** start under the top bar, at the leading side, in this order:
>     - the title in Geist Bold at `subheading`, up to two lines;
>     - what it is (`body`; for a show's episode in Continue watching, "Season 2, episode 4: The Night Ferry");
>     - the place line, with the time left and when it ends, for Continue watching;
>     - the reason, for a pick;
>     - the note, in `lead` and the secondary text colour, held to `sys.size.note-measure` (about 45 to 52 characters a line) and at most four lines;
>     - a last line kept for "Trailer, without sound. Back stops it".
>
>     The words keep one place and width whatever the picture holds.
>   - **The picture** (`sys.size.plate-width`, 830 by 467 at 1080p) starts 50 px after the words' column. Its top is level with the top bar, which carries no wordmark (components, Top bar), and its right edge leaves the account button its column. It is there from the first moment the plate shows a title, holding a picture, and the title's trailer may later play in it (B19). The plate never starts as words alone, and never puts words, a time or a clock in the picture's place, but for the one exception in the table below.
>   - **The rows start 32 px under the plate's foot**: the picture's foot or the words', whichever is lower (y 521 at most at 1080p and the default size).
>   - Under it, one row with its heading, count and note, and the next row peeking in below.
>     - Below a focused wide row, the next row's heading and about 21 px of its pictures show inside the safe area.
>     - Below a focused poster row, the next row doesn't show.
>   - Row posters are `sys.size.row-poster-width` (198 by 297). Captions take up to two lines, three above the default text size.

**Accessibility.** In "On the TV at large text", keep the large cards. Add: "Each card's note is held to about 50 characters a line."

### Screen 02, `screens/02-films-and-shows.md`

**Commonest tasks.** Replace the two "Jump to the films under M" rows with:

> | Jump to the films under M, sorted by title, from the first title, under A | 20 | Right seven times, the last entering the letters at A, then Down twelve times, Select. Counted for a collection with no titles under `#` and films under every letter; each letter with no films is skipped, one Down fewer |
> | Jump to the films under M, sorted otherwise | 20 | Right seven times, the last entering the letters at the first letter with films (A, as above; with titles under `#` it is `#`, one Down more), then Down twelve times, Select. The list switches to title order (B5) |

Then replace "From anywhere in the grid, Right reaches the letters in one to six presses" with "From anywhere in the grid, Right reaches the letters in one to seven presses".

**Layout.** Add after the bullet "Heading and grid." and its sub-bullets:

> - **TV: a plate above the grid**, as Home's (screen 05, Layout):
>   - the focused title's words in a narrow first column, under a summary line, and its 16:9 picture beside them, level with the top bar;
>   - the grid 32 px under the plate.
>   - The words are its title, its facts, and its note in `lead` (at most four lines):
>     - for a film, the year and running time, and with Finish by when it ends;
>     - for a show, its seasons and years and "New episode" where jellyscale marks one.
>   - While focus is in the grid, the heading, the filter line, the count and Sort give way to the summary line, one line of secondary text heading the words. It reads "39 films. Sort: Title, A to Z", or with filters on, "Finish by 12:00 AM. 6 of 39 films. Sort: Title, A to Z".
>   - Up from the first row brings the filter line back under the top bar, with the count and Sort at its end. While focus is on it, the plate shows no title and its picture's place is plain ground.
>   - The plate is never focusable; its trailer plays as Home's (screen 05, B19).

Replace "The TV grid. One full row shows with the next row peeking below. The peeking row shows no captions, so no text is cut at the screen's edge." with:

> - **The TV grid.** Seven posters across (`sys.size.list-poster-width`, 210 by 315), from the left safe edge to the picture's right edge, the letter index in its column beside them. One row shows; the next doesn't peek.

In "On the TV at large text", replace "two large cards across, each with its whole title and meta beside its poster;" with:

> - one title a line: its poster, then its whole title, its facts and its note beside it, the note held to about 50 characters a line;

Replace "Moving down a row passes two titles instead of six, so browsing takes about three times as many Downs." with "Moving down a row passes one title instead of seven."

**Behaviours.** Replace B14's TV cell, "Up from the grid; Left and Right; Select. Finish by opens a side sheet of times; Back closes it unchanged", with:

> Up from the first row brings the filter line back; Left and Right; Select. Finish by opens a side sheet of times; Back closes it unchanged

Add:

> | B22 | **The plate (TV).** The plate follows focus after `duration.dwell`, as Home's (screen 05, B4): the words and the picture change together, and a pending change is cancelled whenever focus moves again. While focus is in the grid the summary line names the filters in use, the count and the order. Back stops a trailer first (screen 05, B19); with nothing playing, B19 applies | — | No plate |

**Words.** Add to the page's row: `filter.summary`, `filter.summaryNone`, `home.trailerPlaying`.

### Components, `components.md`

**Plate.** Replace "Parts", the size rule ("at the default text size on the TV, no taller than its frame, 324 px at 1080p; above it, it takes the height its words need;") and "Used on" with:

> - **Parts:** the focused title's words in a narrow first column, the note in `lead` held to `sys.size.note-measure`, and a 16:9 picture at `sys.size.plate-width` beside them, holding a picture, whole, and later the title's trailer. On Films and Shows a summary line heads the words.
> - at the default text size on the TV, as tall as its picture or its words, whichever is taller, with 32 px of ground under it; above it, it takes the height its words need, and the rows' pictures give way first;
> - **Used on:** Home, Films and Shows on the TV; a show's page and a film's page have their own pictures (screens 03 and 04).

### Foundations, `foundations.md`

**§3, Faces.** In the Geist Serif row and in "Where Geist Serif may appear", replace "Home's plate on the TV" with "Home's large cards at large text on the TV". The plate's title is Geist Bold at `subheading`.

**Larger text on the TV.** Replace "Home's plate takes the height its words need, and the rows start under it." with:

> - **A plate (Home, Films and Shows) takes the height its words need,** and the rows start 32 px under it.

Replace "Fewer to a view: Home shows one card, its words beside its picture; Films and Shows two across; search results one per row." with:

> - **Fewer to a view:** Home shows one card, its words beside its picture; Films and Shows one title a line, its words beside its poster; search results one per row.

**§4, Space and layout.** After "Measure. Reading text never runs past 70 characters a line.", add:

> A note beside a picture on the TV is held to about 50 (`sys.size.note-measure`).

**§6, Artwork.** In the Wide picture row, replace "The frame of Home's plate on the TV, when it isn't the focused card's own picture, and the plate beside a season's episodes (`sys.size.plate-width`)" with:

> The plates' picture on the TV, on Home, Films and Shows (`sys.size.plate-width`), and the show's picture on its page

Replace "Home's plate shows a different picture from its card" with "A plate shows a different picture from its card". In "Memory", replace "the plate decodes one picture at the frame's size" with "a plate decodes one picture at its picture's size".

### Motion, `motion.md`

In "What plays by itself", replace "in Home's plate ([Home](../design/screens/05-home.md), B19) and on a film's page ([a film's details](../design/screens/04-title-details.md), B6)" with:

> in Home's plate (05, B19), on a film's page (04, B6) and in a listing's details of the focused title (02)

Screen 08's B7 is unchanged.

### Tokens, `shared/tokens/form-factor/tv.tokens.json`

| Token | Today | Proposed | Description |
|---|---|---|---|
| `sys.size.plate-width` | 576 | 830 | "The plates' 16:9 picture (830 × 467) on Home, Films and Shows, beside the words' column and level with the top bar." |
| `sys.size.row-poster-width` | 216 | 198 | "A poster in one of Home's rows (198 × 297), so a focused row with two-line captions ends inside the safe area under the plate." |
| `sys.size.list-poster-width` | — | 210 | New: "A poster in the Films and Shows grid under the plate (210 × 315), seven across." |
| `sys.size.note-measure` | — | 768 | New: "The width of a note beside a picture: at `lead`, about 45 to 52 characters a line." |

`sys.size.poster-width` (240) stays for the grid without a plate, where a release build has none.

### Words, `shared/words/vocabulary.en.json`

| Key | Text |
|---|---|
| `filter.summary` | "{filters}. {count}. {sort}" |
| `filter.summaryNone` | "{count}. {sort}" |

`{count}` is `format.filmCount` or `filter.ofTotal`; `{sort}` is `sort.current`.

## Decisions this asks for

- **Not decided yet:** at large text, Films and Shows show one title a line, with its note, instead of two across without notes. Drawn only for the plate's layout. It costs browsing: a Down passes one title instead of two.
- **Beyond what was decided, needing approval:**
  - Home's plate title moves from Geist Serif to Geist Bold, as the lists' plate.
  - The plate's note gets a measure token.
  - Films and Shows posters go from 240 to 210 wide, seven across.

## What it affects

- **The TV:** Home and Films and Shows as `tv/browse.md` PL and LP give them, and F2 and F3 in `tv/README.md`. The built Home plate (`Plate.kt`) changes its widths, its title face, and its place against the top bar.
- **The web and phones:** nothing in their layouts. "Where one plays" now names the lists' details, so a web listing preview can be added under the same rule.
- **Tokens and words:** above; contrast pairs unchanged.

## Unproven

- Whether a 35 px note reads better than 28 px from the sofa.
- Whether a picture beside the tabs feels crowded at 115%.
- Memory with a trailer beside the grid on the low-memory TV: the same gate as Home's (05, B19).
- Android TV's [immersive list](https://developer.android.com/design/ui/tv/guides/components/immersive-list) scopes a focus-following preview to featured or promoted content, not whole libraries.
