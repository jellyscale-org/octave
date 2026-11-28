# 02 Films and Shows

**What it is for.** Films and Shows are the two ways into the whole collection: everything the viewer may see, however the operator keeps the files, with no menu entry per library. Each is a grid sorted by title or by date added, with a jump to any first letter, and quick filters above it. Until jellyscale filters, the quick filters are All and, once the lists say what the viewer has watched, Not watched yet, filtered on the device over the whole list; saved filters and the filter sheet wait.

## Commonest tasks

On the TV, from the grid's first title. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Open the first title | 1 | Select |
| Show only what you haven't watched | 3 | Up, Right, Select |
| Back to everything | 3 | Up, Left, Select |
| A saved quick filter, the fourth in the row | 5 | Up, Right three times, Select |
| Jump to the films under M | 15 | Up twice, Right, Select, then Down ten times, skipping the letters with no films, Select |
| Make a new quick filter: Filters, tick French audio, Save as a quick filter | About 18, once | — |

Next time Films opens, the last quick filter is kept: no presses.

## Layout

- **Heading and grid.**
  - The page heading (`title` type) sits beside the count, with Sort and Jump to a letter at the right.
  - **Quick filters** sit in one row between the heading and the grid, one press up from it: All, Not watched yet, then, once jellyscale filters, up to four the viewer saved and Filters. The selected one has a check.
  - Below them is a poster grid: 6 columns on the TV (240 px posters, 32 px gutters), 2 on phones, 4 on tablets, and as many 176 px columns as fit on the desktop.
  - Each card is the poster with its caption beneath: the title in the display serif (at most two lines; three above the default text size on the TV), then one line of meta. That line is the year for films; for shows, "New episode" once jellyscale marks one, or else the number of seasons.
- **The letter index.**
  - It runs down the right edge on every form factor: `#` and A to Z in the display serif.
  - Letters with no titles are dimmed and skipped. The current letter is pink, with a pink bar beside it.
- **The TV grid.** One full row shows with the next row peeking below. The peeking row shows no captions, so no text is cut at the screen's edge.
- **The filter sheet** (TV and phone): every filter jellyscale offers, as ticks in one list that scrolls, with "Show 4 films" as the primary action and "Save as a quick filter" after it, both always in view.
- **Web:** every filter sits beside the grid with its count, applying as it is ticked, with the same quick filters above the grid and "Save as a quick filter" beside Sort. The grid has five columns beside the filters.
- **Phone:** the quick filters scroll sideways under the title; Filters opens the sheet.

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
| `filter-sheet` | Every filter, and Save as a quick filter |
| `filtered` | Phone and web with a filter chosen |
| A filter that finds nothing | "No films match these filters", with All focused to show everything again; pattern: Message, in place |

## Behaviours

| # | What happens | TV remote | Touch | Keyboard | Pointer |
|---|---|---|---|---|---|
| B1 | Opening Films or Shows focuses the first card, or restores the card the viewer left when they come back | Focus on the first card | — | Focus on the first card | — |
| B2 | Sorting follows the server's sort title: leading articles ("The", "A", "An") are ignored, so The Paper Orchard files under P | — | — | — | — |
| B3 | Moving through the grid: Left and Right within a row, Up and Down by row. The grid scrolls a whole row at a time and keeps the focused row fully in view | D-pad | Vertical scrolling | Arrow keys; Page Up and Page Down move a screen | Scroll wheel |
| B4 | **Focus is a pink ring and a pink caption.** The focused card gets a pink ring outside the poster, with a gap of ground between them, and its caption becomes a pink block. Nothing scales | — | (No focus while touching) | Same as the TV | Hover lightens the caption to the primary text colour only |
| B5 | **The letter index.** Choosing a letter scrolls the grid to the first title under it, using jellyscale's first-letter positions, so no page is loaded just to find it | Right from the last column enters the index, at the current letter. Up and Down move between letters and the grid follows; Select or Left returns to the first card of that letter | A finger dragged down the index shows the letter large and moves the grid; lifting stays there | Typing a letter jumps to it | Clicking a letter |
| B6 | Sort offers Title, A to Z; Title, Z to A; Newest added; Oldest added. The choice is kept for Films and for Shows separately, on this device | Select on Sort opens a side sheet; Back closes it unchanged | A bottom sheet | A menu button | A menu |
| B7 | Loading: nothing shows for `duration.patience`, then placeholders in the grid's shape, which never shimmer. Pages load ahead of the scroll, so the viewer never waits at the end of a row | — | — | — | — |
| B8 | Empty: the sentence says films appear as they are added, with no button; the viewer cannot add films from Octave. On the TV, focus rests on the top bar's Films tab | Focus on Films in the top bar | — | — | — |
| B9 | An error replaces the grid with the reason's words (here server-failure, naming the server) and Try again, which takes focus | Try again focused | Try again | Focus on Try again | — |
| B10 | A long title stops at two lines with an ellipsis; the whole title is in the card's accessible name | — | — | — | Hover shows the whole title in a tooltip |
| B11 | A title without artwork gets a type card: its title in the display serif on the placeholder tone, with its first letter large behind it. A title in another script uses the matching Noto face | — | — | — | — |
| B12 | Shows: the caption's meta line says "New episode" once jellyscale marks one, and otherwise the number of seasons. The mark is words, never a dot alone, and it gives no count | — | — | — | — |
| B13 | Select or tap on a card opens the title's page (screens 03 and 04). Back returns to the card | Select | Tap | Enter | Click |
| B14 | **Quick filters** apply at once when chosen, and the count says how many of the whole show ("19 of 28 films"). Up from the grid lands on the chosen filter. The last one chosen is kept on the device until jellyscale keeps it for the viewer. Until jellyscale filters, Not watched yet filters the list on the device; it appears only once the lists say what the viewer has watched | Up from the grid; Left and Right; Select | Tap | Arrow keys inside the row (one tab stop) | Click |
| B15 | **Filters** opens every filter as ticks in one list: Not watched yet, In progress, audio and subtitle languages, audio description, subtitles for the deaf or hard of hearing, 4K and HDR, genre and person. Ticks combine with AND, and the primary action says how many titles they leave ("Show 4 films") | A side sheet; Back closes it unchanged | A bottom sheet | A dialog | A dialog |
| B16 | **Save as a quick filter** keeps what is ticked as a quick filter, named from it ("French audio"), so nothing is typed with the remote. Renaming and ordering happen on a phone or the web. A saved filter can also be a Home row (screen 05) | Select | Tap | Enter | Click |
| B17 | **Saved filters follow the viewer** to every device, kept by jellyscale as collections that keep themselves up to date. At most four show as quick filters; the rest are in the sheet | — | — | — | — |
| B18 | **Jump to a letter** moves focus into the index at the current letter (B5) | Select | Tap the index | Enter, or type the letter | Click |
| B19 | **Back** from the grid goes to the top bar, then out of Octave, as on Home; from the quick filters or the index it returns to the grid | Back | System Back | Escape closes a sheet | — |

## Words

| Group | Keys |
|---|---|
| The page | `nav.films`, `nav.shows`, `heading.films`, `heading.shows`, `format.filmCount`, `format.showCount`, `state.newEpisode`, `format.seasonCount`, `sort.*`, `action.sortBy`, `action.jumpToLetter` |
| Filters | `filter.all`, `filter.notWatched`, `filter.inProgress`, `filter.audioIn`, `filter.subtitlesIn`, `filter.audioDescription`, `filter.forDeaf`, `filter.fourKHdr`, `filter.ofTotal`, `heading.filters`, `action.filters`, `action.showCount`, `action.saveQuickFilter` |
| Messages | `empty.filmsTitle`, `empty.filmsBody`, `empty.showsTitle`, `empty.showsBody`, `empty.filtered`, `error.loadFilms`, `error.loadShows`, `state.loading` |

## What jellyscale must give

- Films and Shows in pages, sorted by name or by date added, with where each first letter starts; names compared as people read them, leading articles included.
- Each title's poster, served without a sign-in at an address that changes when the picture does.
- The viewer's place for the place line, and whether each title is played or part-way through, a show being played when every episode it holds, specials aside, is.
- A mark for a new episode of a followed show, not a count. Without it, a show's caption gives its seasons (B12).
- Filters by what matters to viewers, among them unwatched, language, genre, 4K and HDR, audio description and subtitles for the deaf or hard of hearing; and saved filters as collections that keep themselves up to date.

## Accessibility

- The grid is a grid with rows and columns for screen readers.
- Each card's accessible name joins the title, the year or meta, and the time left ("Nine Winters North, 2021, 1 h 12 min left").
- The index is a list of links named "Jump to M".
- The quick filters are a group of toggle buttons, each reading its state; the count is announced when it changes.
- At 200% text on phones and the web, the grid drops to fewer columns and captions wrap; nothing is cut.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv):
  - two large cards across, each with its whole title and meta beside its poster; a title with no picture shows its initial, its title being beside it;
  - the heading, Sort, Jump to a letter and the quick filters wrap; once focus is below the first row (or the focused row doesn't fit under them) they scroll away, and Up from the first row brings them back;
  - where the quick filters take two lines, Up and Down move between the lines;
  - the letter index folds into three columns beside the grid, read down each in turn, so Up and Down move through it as before and Left returns to the grid;
  - sort and filter sheets take half the screen and scroll.

  Moving down a row passes two titles instead of six, so browsing takes about three times as many Downs. The counted tasks keep their presses, except that Jump to a letter takes one more Up when the chosen quick filter is on the second line.
- Moving a whole row at a time keeps focus from leaving the screen.
