# Proposal: design change G, the plates on Home and on Films and Shows on the TV

**Platform: Android TV**, in shared text: screens 02 and 05, components, foundations, motion, tokens and words. Every change here is the TV's; phones and the web keep their layouts.

**Status:** awaiting a fresh-context review and the owner's approval; it changes nothing until it merges. The TV's own rules are in `docs/design/tv/browse.md`, "Home's plate" and "The plate on Films and Shows".

## What is wrong or missing

- **Films and Shows show nothing of a title before it is opened** (octave#545).
- **Home's plate reads across too much of the screen.** Its note is 960 px wide: 76 to 78 characters a line on the approved mockup, past the 70 that foundations §4 allows. The built plate allows the same width (`android/app-tv/src/main/kotlin/dev/octave/tv/home/Plate.kt`).
- **Home's plate sits far from its row,** and its picture is small beside the space it leaves.
- **"Where one plays" in motion.md** names only Home's plate and a film's page, so a trailer on the lists has no rule.

## What is decided, and what this adds

Decided (octave#545):

- on Films, Shows and Home, the words in a larger, narrow column with a whole 16:9 picture beside them, rising level with the top bar, and the row closer under them;
- while focus is in the grid, a one-line summary in place of the filter line, which Up brings back;
- from 130% text, Films and Shows show one title a line with its description.

Added here for approval:

- the sizes as measured: the picture 830 by 467, the note held to about 50 characters a line, the rows 32 px under the plate, Home's row posters 198 wide and the Films and Shows posters 210 wide, seven across;
- Home's plate title in Geist Bold, as the lists', instead of Geist Serif;
- one rule for the plates' note: four lines at the default size, five above it, and where the focused row's captions still pass the safe area with the row's pictures at three quarters, it gives lines back, to three at least (measured at 115% on Films: four lines without Finish by, three with Finish by and a two-line title);
- the summary line's words and order;
- trailers in the lists' plate, under the same setting as Home's.

## The exact new text

Links in the quoted text are written from this proposal; in place, they point to the same files from the edited document.

### Screen 05, `screens/05-home.md`

**Layout.** Replace these bullets with the one below:

- "The plate is a 16:9 frame with the focused title's words beside it.";
- "The words sit at the leading side, secondary to the picture,";
- "At 1080p the plate is no taller than its frame,";
- the bullet beginning "Under it, one row with its heading".

Keep "The frame never repeats the focused card's picture" and its table, with "frame" read as the plate's picture.

> - **The plate is the focused title's words in a narrow first column, with a 16:9 picture beside them** (TV).
>   - **The words** start under the top bar at the leading side, in this order:
>     - the title in Geist Bold at `subheading`, up to two lines;
>     - what it is (`body`; for a show's episode in Continue watching, "Season 2, episode 4: The Night Ferry");
>     - the place line, with the time left and when it ends, for Continue watching;
>     - the reason, for a pick;
>     - the note, in `lead` and the secondary text colour, held to `sys.size.note-measure` (about 45 to 52 characters a line): four lines at the default size and five above it, giving lines back as [foundations.md](../design/foundations.md#larger-text-on-the-tv) says;
>     - a last line kept for "Trailer, without sound. Back stops it".
>
>     The words keep one place and width whatever the picture holds.
>   - **The picture** (`sys.size.plate-width`, 830 by 467 at 1080p) starts 50 px after the words' column. Its top is level with the top bar, which carries no wordmark ([components](../design/components.md#top-bar)), and its right edge leaves the account button its column. It holds a picture from the moment the plate shows a title, and the title's trailer may later play in it (B19). It never starts as words alone, and never holds words, a time or a clock, but for the one exception in the table below.
>   - **The rows start 32 px under the plate's foot:** the picture's foot or the words', whichever is lower (y 521 at most at 1080p and the default size).
>   - Under it, one row with its heading, count and note, and the next row peeking in below. Below a focused wide row, the next row's heading and about 21 px of its pictures show inside the safe area; below a focused poster row, the next row doesn't show.
>   - Row posters are `sys.size.row-poster-width` (198 by 297). Captions take up to two lines, three above the default text size, where the plate also takes its words' height.

**Behaviours.** At the end of B17's first cell, add: "Each card's note is held to about 50 characters a line."

### Screen 02, `screens/02-films-and-shows.md`

**Commonest tasks.** Replace the two "Jump to the films under M" rows with:

> | Jump to the films under M, sorted by title, from the first title, under A | 20 | Right seven times, the last entering the letters at A, then Down twelve times, Select. Counted for a library with no titles under `#` and films under every letter; each letter with no films is skipped, one Down fewer |
> | Jump to the films under M, sorted otherwise | 20 | Right seven times, the last entering the letters at the first letter with films (A, as above; with titles under `#` it is `#`, one Down more), then Down twelve times, Select. The list switches to title order (B5) |

Replace "From anywhere in the grid, Right reaches the letters in one to six presses (one or two at large text, two cards across)" with "From anywhere in the grid, Right reaches the letters in one to seven presses (one at large text, one title a line)".

**Layout.** Replace the bullet "Heading and grid." and its three sub-bullets before "Each card is the poster" with:

> - **Heading and grid.**
>   - **On phones,** the page heading (`title` type) sits beside the count, with Sort at the right, always there, showing the order in use ("Sort: Title, A to Z"). Sort stays beside the title, apart from the quick filters, because sorting reorders the list while filtering narrows it, and the filter row can grow to about nine controls.
>   - **On the TV,** the selected tab names the page, and the heading is read by screen readers only. The filter line sits under the top bar with the count and Sort at its end; while focus is in the grid, it gives way to the plate's summary line (B22).
>   - No client has a Jump to a letter button: the letters are chosen from the index itself.
>   - **Quick filters** sit in one row above the grid, one press up from it ([components.md](../design/components.md#quick-filter)): All, Not watched yet, In progress, Finish by, then the named filters as they exist, at most four (B17), then Filters once jellyscale filters or more than four named filters exist. Each selected one has a check. The row scrolls sideways to keep focus in view; its words are never under 24 px. There are no fixed filters by length or other bands: a filter of that kind is a named filter.
>   - Below them is a grid of large posters: 7 columns on the TV (`sys.size.poster-width`), 2 on phones and 4 on tablets.

Replace "The TV grid. One full row shows with the next row peeking below. The peeking row shows no captions, so no text is cut at the screen's edge." with:

> - **The TV plate and grid.**
>   - Above the grid is a plate, as Home's (screen 05, Layout): the focused title's words in a narrow first column, and its 16:9 picture beside them, level with the top bar.
>   - The words are a summary line (B22), the title, its facts and its note in `lead`, with the line rule of Home's (screen 05, Layout). A film's facts are its year and running time, with when it ends while Finish by is set; a show's are its seasons and years, and "New episode" where jellyscale marks one.
>   - The grid starts 32 px under the plate: seven posters across, from the left safe edge to the picture's right edge, the letter index in its column beside them. One row shows; the next doesn't peek.

**States.** Add:

> | `plate` | TV: focus on the second card, the plate showing it under "39 films. Sort: Title, A to Z" |
> | `filter-line` | TV: focus on All, the filter line back under the top bar, the plate's picture place plain ground |

**Behaviours.** Replace B14's TV cell, "Up from the grid; Left and Right; Select. Finish by opens a side sheet of times; Back closes it unchanged", with:

> Up from the first row brings the filter line back; Left and Right; Select. Finish by opens a side sheet of times; Back closes it unchanged

Add:

> | B22 | **The TV plate.** It follows focus after `duration.dwell`, as Home's (screen 05, B4): the words and the picture change together, and a pending change is cancelled whenever focus moves again. While focus is in the grid, a summary line heads the words: the filters in use by their chips' names, joined as a list ([voice.md](../design/voice.md), Lists), then the count, then the order ("Not watched yet and Finish by 12:00 AM. 6 of 39 films. Sort: Title, A to Z"; with no filter, "39 films. Sort: Title, A to Z"). After a letter switches the order (B5), it reads "Sorted by title, A to Z, to jump to M." until the next change. While focus is on the filter line, the plate shows no title and its picture's place is plain ground. With nothing to list, there is no plate. A trailer plays in it as in Home's (screen 05, B19); Back stops it first, and with nothing playing, B19 applies | Up from the first row; Down returns to the card left | No plate |

**Words.** In the page's row add `filter.summary` and `filter.summaryNone`.

**Accessibility.** In "On the TV at large text", replace the sub-bullet "two large cards across, each with its whole title and meta beside its poster; a title with no picture shows its initial, its title being beside it;" with:

> - one title a line: its poster, then its whole title, its facts and its note beside it, the note held to about 50 characters a line; a title with no picture shows its initial, its title being beside it;

Replace "the heading, Sort and the quick filters wrap" with "the quick filters and Sort wrap above the first title". Replace the paragraph "Moving down a row passes two titles instead of six…" with:

> Moving down passes one title instead of seven, so browsing takes about seven times as many Downs. The counted tasks keep their presses, except that the letters are one Right away, so M takes 14: Right, Down twelve times, Select.

### Components, `components.md`

**Card.** In "Large card (TV, large text)", replace "two across in grids" with "one a line on Films and Shows, its note beside it".

**Plate.** Replace Parts and States with:

> - **Parts:** the focused title's words in a narrow first column, the note in `lead` held to `sys.size.note-measure`, and a 16:9 picture at `sys.size.plate-width` beside them, level with the top bar, holding a picture, whole, and later the title's trailer. On Films and Shows a summary line heads the words.
> - **States:** showing a title (a picture from the first moment), changing (a crossfade after `duration.dwell`, none with reduced motion), a picture loading (its place in the placeholder tone, never words), a poster whole (no other 16:9 picture), a trailer playing, a title card in the picture's place (no picture at all, proposed for Home), and no title (an action, a mood, or Films and Shows' filter line), its picture's place plain ground.

In Rules, replace "on Home, the frame never shows the focused card's own picture" with "the picture never repeats the focused card's own picture", and "the frame holds a picture, never words" with "the picture's place holds a picture, never words". Replace the last two rules with:

>   - at the default text size on the TV, as tall as its picture or its words, whichever is taller, with 32 px under it; above it, it takes the height its words need, and the rows' pictures give way first;
>   - at large text on the TV it gives way: on Home its words join the focused card; on Films and Shows each title takes a line with its words.

Replace Used on with:

> - **Used on:** Home, Films and Shows on the TV.

**Grid.** In Parts, replace "six on the TV" with "seven on the TV, under the plate".

### Foundations, `foundations.md`

**§3, Faces.** In the Geist Serif row, replace "Home's plate on the TV" with "Home's large cards at large text on the TV". The plates' titles are Geist Bold at `subheading`.

**Larger text on the TV.** Replace the bullet "Home's plate takes the height its words need, and the rows start under it. Where the focused row's captions…" with:

> - **A plate (Home, Films and Shows) takes the height its words need,** and the rows start 32 px under it; its note takes up to five lines. Where the focused row's captions would then pass the safe area, pictures give way before words: the row's pictures shrink, at most to three quarters, while the plate's picture keeps its size beside the words. Where the captions still pass it, the note gives lines back, to three at least, and the row's pictures take the largest size that then fits.

After "At large text no word or function is lost; only pictures and previews give way…", add the bullet:

> - **The plates give way:** Home's words join its focused card; on Films and Shows each title takes a line, with its words beside its poster.

Replace "Fewer to a view: Home shows one card, its words beside its picture; Films and Shows two across; search results one per row." with:

> - **Fewer to a view:** Home shows one card, its words beside its picture; Films and Shows one title a line; search results one per row. Browsing costs more presses there, and each screen says which counts change.

**§4, Space and layout.** After "Measure. Reading text never runs past 70 characters a line.", add: "A note beside a picture on the TV is held to about 50 (`sys.size.note-measure`)."

**§6, Artwork.** In the Wide picture row, replace "The frame of Home's plate on the TV, when it isn't the focused card's own picture, and the plate beside a season's episodes (`sys.size.plate-width`)" with "The plates' picture on the TV, on Home, Films and Shows (`sys.size.plate-width`), and the show's picture on its page". Replace "Home's plate shows a different picture from its card" with "A plate shows a different picture from its card". In "Memory", replace "the plate decodes one picture at the frame's size" with "a plate decodes one picture at its picture's size".

### Motion, `motion.md`

In "What plays by itself", in "Where one plays", replace the clause from "in Home's plate" to "B6)" (with its two links) with:

> in Home's plate (05, B19), on a film's page (04, B6) and in a listing's details of the focused title (02, TV only)

In the same bullet, replace "until Home or the page is opened afresh" with "until the screen is opened afresh". Screen 08's B7 is unchanged.

### Tokens, `shared/tokens/form-factor/tv.tokens.json`

| Token | Today | Proposed | Description |
|---|---|---|---|
| `sys.size.plate-width` | 576 | 830 | "A plate's 16:9 picture (830 × 467) on Home, Films and Shows, beside the words' column and level with the top bar." |
| `sys.size.row-poster-width` | 216 | 198 | "A poster in one of Home's rows (198 × 297), so a focused row with two-line captions ends inside the safe area under the plate." |
| `sys.size.poster-width` | 240 | 210 | "A poster in the Films and Shows grid (210 × 315), seven across under the plate." |
| `sys.size.note-measure` | — | 768 | New: "The width of a note beside a picture: at `lead`, about 45 to 52 characters a line." |

### Words, `shared/words/vocabulary.en.json`

| Key | Text |
|---|---|
| `filter.summary` | "{filters}. {count}. {sort}" |
| `filter.summaryNone` | "{count}. {sort}" |

**Change** `settings.previewsHelp` to: "On a film’s page, and on the TV’s Home, Films and Shows, a title’s trailer plays once, without sound, in place of its picture. Never with reduced motion, or on a TV with large text."

`{filters}` is the chips' names in use (`filter.notWatched`, `filter.finishBy` and the rest), in the row's order, joined by the platform's list format for the locale ("Not watched yet and Finish by 12:00 AM"). `{count}` is `format.filmCount` or `format.showCount`, or with filters on, `filter.ofTotal` with that count as its total ("6 of 39 films"). `{sort}` is `sort.current`.

## What it affects

- **The TV:** Home, Films and Shows as `tv/browse.md` gives them, and F2 and F3 in `tv/README.md`. The built Home plate (`Plate.kt`) changes its widths, its title's face and its place beside the top bar. The top bar loses its wordmark (design change H); the two can merge in either order, but the picture rises beside the tabs only once both have.
- **Phones and the web:** nothing.
- **Design change F** also edits screen 03's and the foundations' show-page text; the two don't touch the same sentences.

## Unproven

- Whether a 35 px note reads better than 28 px from the sofa.
- Whether a picture beside the tabs feels crowded at 115%.
- Memory with a trailer beside the grid on the low-memory TV: the same gate as Home's (05, B19).
- Android TV's [immersive list](https://developer.android.com/design/ui/tv/guides/components/immersive-list) scopes a focus-following preview to featured or promoted content, not whole libraries.
