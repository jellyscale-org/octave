# 02 Films and Shows

**What it is for.** Films and Shows are the two ways into your whole library: everything the viewer may see, however the operator keeps the files, with no menu entry per folder. On the TV, once jellyscale serves them, Collections is a third: one list of the collections whoever runs the server makes, each opening its titles as a grid like these, with its name as the heading. Each is a grid of large posters sorted by title or by date added, with a jump to any first letter, and quick filters above it. Until jellyscale filters, the quick filters run on the device over the whole list, each once the lists carry what it reads (B14); saved filters and the filter sheet wait.

**The web** has its own layout and controls: [Films and Shows on the web](../web/films-and-shows.md). This file's layout and input are the TV's and phones'.

## Commonest tasks

On the TV, from the grid's first title. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Open the first title | 1 | Select |
| Show only what you haven't watched | 3 | Up, Right, Select |
| Back to everything | 3 | Up, Left, Select |
| Only what finishes by the first time offered, once running times are served | 7 | Up, Right three times to Finish by, Select, Down, Select |
| The first named filter, once there is one | 6 | Up, Right four times, Select |
| The fourth named filter | 9 | Up, Right seven times, Select |
| Jump to the films under M, sorted by title, from the first title, under A | 20 | Right seven times, the last entering the letters at A, then Down twelve times, Select. Counted for a library with no titles under `#` and films under every letter; each letter with no films is skipped, one Down fewer |
| Jump to the films under M, sorted otherwise | 20 | Right seven times, the last entering the letters at the first letter with films (A, as above; with titles under `#` it is `#`, one Down more), then Down twelve times, Select. The list switches to title order (B5) |
| Make a new quick filter: Filters, tick French audio, Save as a quick filter | About 18, once | — |

Next time Films opens, the last quick filter is kept: no presses. From anywhere in the grid, Right reaches the letters in one to seven presses (one at large text, one title a line); there is no button to go up to first.

## Layout

- **Heading and grid.**
  - **On phones,** the page heading (`title` type) sits beside the count, with Sort at the right, always there, showing the order in use ("Sort: Title, A to Z"). Sort stays beside the title, apart from the quick filters, because sorting reorders the list while filtering narrows it, and the filter row can grow to about nine controls.
  - **On the TV,** the selected tab names the page, and the heading is read by screen readers only. The filter line sits under the top bar with the count and Sort at its end; while focus is in the grid, it gives way to the plate's summary line (B22).
  - No client has a Jump to a letter button: the letters are chosen from the index itself.
  - **Quick filters** sit in one row above the grid, one press up from it ([components.md](../components.md#quick-filter)): All, Not watched yet, In progress, Finish by, then the named filters as they exist, at most four (B17), then Filters once jellyscale filters or more than four named filters exist. Each selected one has a check. The row scrolls sideways to keep focus in view; its words are never under 24 px. There are no fixed filters by length or other bands: a filter of that kind is a named filter.
  - Below them is a grid of large posters: 7 columns on the TV (`sys.size.poster-width`), 2 on phones and 4 on tablets.
  - Each card is the poster with its caption beneath: the title in the display weight (at most two lines; three above the default text size on the TV), then one line of meta. That line is the year for films; for shows, "New episode" once jellyscale marks one, or else the number of seasons. While Finish by is set, it is the running time and when it ends ("1 h 32 min, ends at 23:14").
- **The letter index.**
  - It runs down the right edge on every form factor and in every order: `#` and A to Z in the display weight. It never appears or disappears with the order or a filter.
  - **On a phone** it is **the letter strip**: one control down the edge, at least 48 dp wide (44 pt on Apple), its letters drawn small inside it. Its height and place are fixed, so scrolling never grows, shrinks or moves it: it is centred on the screen where that keeps it clear of the header and the line of controls, even at the top of the page, and otherwise starts level with the top of the grid, within a thumb's reach. Touch and pointer act on the strip as a whole, never on a letter's own box: like a slider, it is one target, so it meets the 48 dp (44 pt) touch size as a whole. Each letter's own spot is the strip's height shared by 27, about 16 dp on a typical phone, so an unsteady finger can land a letter off.
  - **Choosing on lift:** while the finger is down, the letter under it shows large beside the strip; in title order the grid follows it as a preview. Lifting chooses that letter; a tap is the same, down and up at one spot. Sliding the finger off the strip sideways before lifting cancels, and the grid goes back to where it was. A spot whose letter has no titles chooses the next letter that has some, and the large letter shows that one.
  - **In another order** the grid doesn't move while the finger is down; lifting, a single tap included, switches to Title, A to Z and goes to the letter (B5). The line under the count then reads "Sorted by title, A to Z, to jump to M." with **Back to Newest added** after it, which restores the earlier order and the place in it; Sort undoes it too.
  - **Android's back gesture:** the strip sits inside the system's gesture insets, clear of the edge where a swipe goes back, so a drag that starts on it is never taken for Back. Whether that inset leaves the strip easy to reach on our phones needs a device test.
  - No button opens the letters anywhere.
  - **Short phones and large text:** on any upright phone at the default text size the strip draws all 27 letters. Only where 27 letters can't be drawn readably in it (a phone held sideways, very large text), it draws every second letter with a dot between, then every third; every letter still has its spot, and the large letter grows with the text size. On a phone it never folds into columns, which would take the grid's width.
  - **On a tablet** each letter is a whole target: at least 48 dp on Android and 44 pt on Apple. Where one column of them doesn't fit beside the grid's visible height, the index folds into two columns, then three, read down each in turn; if three don't fit, it scrolls inside itself, staying beside the grid. Larger text grows the letters and their targets, and folds the index the same way ([components.md](../components.md#letter-index)).
  - **On the TV** each letter is a focus stop in 24 px text or larger, entered with Right from the grid's last column (B5); at large text the index folds into three columns (Accessibility).
  - Letters with no titles are dimmed and skipped. The current letter is rose, with a rose bar beside it.
- **The TV plate and grid.**
  - Above the grid is a plate, as Home's (screen 05, Layout): the focused title's words in a narrow first column, and its 16:9 picture beside them, level with the top bar.
  - The words are a summary line (B22), the title, its facts and its note in `lead`, with the line rule of Home's (screen 05, Layout). A film's facts are its year and running time, with when it ends while Finish by is set; a show's are its seasons and years, and "New episode" where jellyscale marks one.
  - The grid starts 32 px under the plate: seven posters across, from the left safe edge to the picture's right edge, the letter index in its column beside them. One row shows; the next doesn't peek.
- **The filter sheet** (TV and phone): the named filters first, in two groups, "Your filters" and "For everyone", each in its own order; then Not watched yet, In progress and Finish by; then every other filter jellyscale offers, as ticks, in one list that scrolls; then "Show 4 films" as the primary action, "Save as a quick filter" and "Clear all", always in view. On a phone, Sort follows the filters in the list.
- **Tablet:** as a phone, but the index holds whole letters (above), not the strip. The rest of a tablet's layout is designed with its app.
- **Phone:** the heading and count on one line; under it, **one line of controls that scrolls sideways**: Filters first (with the number of filters on, "Filters (2)"), Sort with the order in use ("Sort: Title, A to Z"), Not watched yet, In progress, Finish by, then the named filters, at most four. Each control is at least 48 dp (44 pt) tall. There is no All: Clear all is in Filters, and in the message when nothing matches. The letter strip runs down the right edge (Letter index, above). For what the line does as the page scrolls, see B21.

## States

| State | Shows |
|---|---|
| `first-view` | Sorted by title; focus on the first card |
| `focus-moved` | Focus deep in the grid; the index follows |
| `letter-jump` | Focus in the index; the grid shows that letter |
| `sort` | The sort sheet |
| `loading` | Placeholders in the grid's shape, after `duration.patience` |
| `empty` | "No films here yet" |
| `error` | server-failure while listing, with Try again |
| `crowded` | 12,408 films; a very long title; a Japanese title; type cards |
| `shows` | The Shows grid, with new-episode marks |
| `quick-filters` | Focus on Not watched yet, one press up from the grid |
| `not-watched` | Not watched yet chosen: the count of the whole, and titles already started keep their place line |
| `finish-by` | Finish by 23:30 chosen with In progress: each caption says when it ends |
| `named-filters` | With none, one, four and twenty named filters: none, one or four in the row, and all of them in the sheet |
| `letter-other-order` | Sorted by newest added, M chosen: the list in title order at M, Sort saying so |
| `phone-scrolled` | Phone, deep in the list after scrolling up a little: the controls' line back at the top |
| `sample-filters` | Design only: 4K or HDR and Genre after the named filters, marked Sample ([components.md](../components.md#sample-mark)) |
| `filter-sheet` | Every filter, and Save as a quick filter |
| `filtered` | Phone and web with a filter chosen |
| `plate` | TV: focus on the second card, the plate showing it under "39 films. Sort: Title, A to Z" |
| `filter-line` | TV: focus on All, the filter line back under the top bar, the plate's picture place plain ground |
| A filter that finds nothing | "No films match these filters", with the way back to everything: All focused on the TV; on phones and the web, a Clear all button in the message; pattern: Message, in place |

## Behaviours

| # | What happens | TV remote | Touch |
|---|---|---|---|
| B1 | Opening Films or Shows focuses the first card, or restores the card the viewer left when they come back | Focus on the first card | — |
| B2 | Sorting follows the server's sort title: leading articles ("The", "A", "An") are ignored, so The Paper Orchard files under P | — | — |
| B3 | Moving through the grid: Left and Right within a row, Up and Down by row. The grid scrolls a whole row at a time and keeps the focused row fully in view | D-pad | Vertical scrolling |
| B4 | **Focus is a rose ring.** The focused card gets a rose ring outside the poster, following its corners, with a gap of ground between them. Its caption doesn't change. Nothing scales | — | (No focus while touching) |
| B5 | **The letter index.** Choosing a letter scrolls the grid to the first title under it, using jellyscale's first-letter positions, so no page is loaded just to find it. In an order other than by title, choosing a letter first switches the list to Title, A to Z. The switch is a sort choice like any other: it is kept as B6 keeps a sort, and choosing the earlier order in Sort undoes it. It is shown, not only announced: Sort's label changes, and "Sorted by title, A to Z, to jump to M." shows under the count until the next change, and is announced. Filters stay as they are | Right from the last card of a row enters the index, even a short last row's: in title order at the focused title's letter, and in any other order at the first letter with titles. In title order, Up and Down move between letters and the grid follows, and Select or Left returns to the first card of that letter. In any other order the grid stays as it is while Up and Down move; Select switches to title order and focuses that letter's first title, and Left returns to the card it came from, nothing changed | Phone: a tap on the strip goes to the letter at that spot; a finger dragged along it shows the letter large and moves the grid, and lifting stays there. Tablet: tap a letter |
| B6 | Sort offers Title, A to Z; Title, Z to A; Newest added; Oldest added. The choice is kept for Films and for Shows separately, on this device | Select on Sort opens a side sheet; Back closes it unchanged | A bottom sheet |
| B7 | Loading: nothing shows for `duration.patience`, then placeholders in the grid's shape, which never shimmer. Pages load ahead of the scroll, so the viewer never waits at the end of a row | — | — |
| B8 | Empty: the sentence says films appear as they are added, with no button; the viewer cannot add films from Octave. On the TV, focus rests on the top bar's Films tab | Focus on Films in the top bar | — |
| B9 | An error replaces the grid with the reason's words (here server-failure, naming the server) and Try again, which takes focus | Try again focused | Try again |
| B10 | A long title stops at two lines with an ellipsis; the whole title is in the card's accessible name | — | — |
| B11 | A title without artwork gets a type card: its title in the display weight on its own dark tint, with its first letter large behind it. A title in another script uses that script's face | — | — |
| B12 | Shows: the caption's meta line says "New episode" once jellyscale marks one, and otherwise the number of seasons. The mark is words, never a dot alone, and it gives no count | — | — |
| B13 | Select or tap on a card opens the title's page (screens 03 and 04). Back returns to the card | Select | Tap |
| B14 | **Quick filters** apply at once when chosen, combine with each other, and the count says how many of the whole show ("19 of 28 films"). On the TV, All takes every other filter off, and with none on, All is selected; phones and the web have no All, and Clear all does the same (Layout, and [the web](../web/films-and-shows.md)). Up from the grid lands on the first filter in use, or All. The filters in use are kept on the device until jellyscale keeps them for the viewer. Until jellyscale filters, they filter the whole list on the device, and each appears only once the lists carry what it reads: Not watched yet and In progress, what the viewer has watched and where they are; Finish by, running times (for a show, its next episode's). Finish by is a menu, not a toggle: it opens a list of times on the one in use. 4K or HDR and Genre are Sample until the server serves them ([components.md](../components.md#sample-mark)) | Up from the first row brings the filter line back; Left and Right; Select. Finish by opens a side sheet of times; Back closes it unchanged | Tap; Finish by opens a bottom sheet |
| B15 | **Filters** opens the named filters first, then every filter as ticks in one list: Not watched yet, In progress, audio and subtitle languages, audio description, subtitles for the deaf or hard of hearing, 4K and HDR, genre and person. Ticks combine with AND, and the primary action says how many titles they leave ("Show 4 films") | A side sheet; Back closes it unchanged | A bottom sheet |
| B16 | **Save as a quick filter** keeps what is ticked as a quick filter, named from it ("French audio"), so nothing is typed with the remote. Renaming and ordering happen on a phone or the web. A saved filter can also be a Home row (screen 05) | Select | Tap |
| B17 | **Named filters, as they exist.** A named filter is one the viewer saved (B16), which follows them to every device, or, once jellyscale offers them, one whoever runs the server set up for everyone, which jellyscale sends to every device. Each keeps itself up to date. The row shows at most four: the viewer's own first, then those for everyone, each in its own order. Every one of them, the four included, is also in the sheet. With none, nothing stands in for them. A name is untrusted words, shown whole ([voice.md](../voice.md#other-untrusted-words)); a long one makes its chip wider, and the row scrolls to keep focus in view. One named filter is on at a time: choosing another replaces it, and it combines with the other quick filters | Select | Tap |
| B18 | **No Jump to a letter button,** on any client: the letters are the index itself (B5), on a phone the strip | Right from the last column | Tap or drag the strip (phone); tap a letter (tablet) |
| B19 | **Back** from the grid goes to the top bar, then out of Octave, as on Home; from the quick filters or the index it returns to the grid | Back | System Back |
| B20 | **Holding Select on a card** opens its [title menu](../title-menu.md). Cards carry no buttons | Hold Select | Press and hold |
| B21 | **The phone's line of controls as the page scrolls.** It scrolls away with the page. As soon as the viewer scrolls up, it comes back at the top of the screen, on the ground colour with a line beneath, and it goes again when they scroll down. It never covers the focused item, and with reduced motion it appears without sliding. The heading doesn't come back | — | Scroll |
| B22 | **The TV plate.** It follows focus after `duration.dwell`, as Home's (screen 05, B4): the words and the picture change together, and a pending change is cancelled whenever focus moves again. While focus is in the grid, a summary line heads the words: the filters in use by their chips' names, joined as a list ([voice.md](../voice.md), Lists), then the count, then the order ("Not watched yet and Finish by 12:00 AM. 6 of 39 films. Sort: Title, A to Z"; with no filter, "39 films. Sort: Title, A to Z"). After a letter switches the order (B5), it reads "Sorted by title, A to Z, to jump to M." until the next change. While focus is on the filter line, the plate shows no title and its picture's place is plain ground. With nothing to list, there is no plate. A trailer plays in it as in Home's (screen 05, B19); Back stops it first, and with nothing playing, B19 applies | Up from the first row; Down returns to the card left | No plate |

## Words

| Group | Keys |
|---|---|
| The page | `nav.films`, `nav.shows`, `heading.films`, `heading.shows`, `format.filmCount`, `format.showCount`, `state.newEpisode`, `format.seasonCount`, `sort.*`, `action.sortBy`, `sort.current`, `action.jumpToLetter`, `letters.switchedToTitle`, `filter.summary`, `filter.summaryNone` |
| Filters | `filter.all`, `filter.notWatched`, `filter.inProgress`, `filter.finishBy`, `filter.yours`, `filter.forEveryone`, `action.filtersCount`, `action.clearAll`, `filter.finishByAny`, `format.endsAt`, `filter.genre`, `filter.audioIn`, `filter.subtitlesIn`, `filter.audioDescription`, `filter.forDeaf`, `filter.fourKHdr`, `filter.ofTotal`, `heading.filters`, `action.filters`, `action.showCount`, `action.saveQuickFilter` |
| Messages | `empty.filmsTitle`, `empty.filmsBody`, `empty.showsTitle`, `empty.showsBody`, `empty.filtered`, `error.loadFilms`, `error.loadShows`, `state.loading` |

## What jellyscale must give

- Films and Shows in pages, sorted by name or by date added, with where each first letter starts; names compared as people read them, leading articles included.
- Each title's poster, served without a sign-in at an address that changes when the picture does.
- The viewer's place for the place line, and whether each title is played or part-way through, a show being played when every episode it holds, specials aside, is.
- Each film's running time, and each show's next episode with its running time, for Finish by and "ends at". Without them Finish by doesn't appear.
- The filters whoever runs the server sets up for everyone, each with its name, its rule and its place in their order, sent to every device. Until jellyscale sends them, none show.
- A mark for a new episode of a followed show, not a count. Without it, a show's caption gives its seasons (B12).
- Filters by what matters to viewers, among them unwatched, language, genre, 4K and HDR, audio description and subtitles for the deaf or hard of hearing; and saved filters that keep themselves up to date.
- For the TV's Collections: each collection with its name, its place in their order and how many films and shows it holds, and each one's titles in pages, sorted as Films and Shows are. Until jellyscale serves them, no Collections tab shows.

## Accessibility

- The grid is a grid with rows and columns for screen readers.
- Each card's accessible name joins the title, the year or meta, and the time left ("Nine Winters North, 2021, 1 h 12 min left").
- The index is a group named "Letters", each letter a button named "Jump to M". **It comes before the grid in reading and accessibility order** while it shows at the right, because a grid that keeps loading would leave anything after it out of reach. On the web, where source order is screen order, "Skip to letters" is that route instead ([the web](../web/films-and-shows.md)); a screen reader reaches it in reading order or as a group, with no button needed. On a phone the strip is that group too, an accessibility container named "Letters": for a screen reader and a keyboard it holds a button named "Jump to M" for each letter that has titles, reached by swiping or arrows; letters with none are skipped, as focus skips them. A finger uses the strip as one control, so no separate or hidden copy is needed. A tablet's keyboard or switch reaches the letters as it reaches any button.
- The quick filters are a group. Not watched yet, In progress and the named filters are toggle buttons, each reading its state, with a name that never changes. Finish by is a menu button: it says it opens a menu and whether it is open, and its name carries the time chosen ("Finish by 23:30"). Filters names how many filters are on. The count is announced when it changes.
- At 200% text on phones and the web, the grid drops to fewer columns and captions wrap; nothing is cut.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv):
  - one title a line: its poster, then its whole title, its facts and its note beside it, the note held to about 50 characters a line; a title with no picture shows its initial, its title being beside it;
  - the quick filters and Sort wrap above the first title, the named filters whole; once focus is below the first row (or the focused row doesn't fit under them) they scroll away, and Up from the first row brings them back;
  - where the quick filters take two lines, Up and Down move between the lines;
  - the letter index folds into three columns beside the grid, read down each in turn. Up and Down move through every letter in that order, from the foot of one column to the head of the next; Right moves to the same row of the next column; Left moves to the previous column, and from the first column returns to the grid, as Left does in one column (B5); Back returns to the grid from any letter;
  - sort and filter sheets take half the screen and scroll.

  Moving down passes one title instead of seven, so browsing takes about seven times as many Downs. The counted tasks keep their presses, except that the letters are one Right away, so M takes 14: Right, Down twelve times, Select.
- Moving a whole row at a time keeps focus from leaving the screen.
