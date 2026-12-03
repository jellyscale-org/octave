# Films and Shows on the web

What they are for, sorting, filters, states and words: [screen 02](../screens/02-films-and-shows.md). The web's sorts are B6's four and its filters B15's.

A list view, and sorts or filters beyond these, are not part of this design; their scope is the Product Owner's.

## Layout

- **The heading** gives the count ("96 of 1,204 films"), with Sort, which shows the order in use ("Sort: Title, A to Z").
- **Quick filters, one line above the grid:** Not watched yet, In progress and Finish by, each once its data is served (screen 02, B14); then the named filters as they exist, at most four (screen 02, B17); then **Filters**, while there are more named filters than the line holds and jellyscale doesn't yet filter; then **Clear all**. Clear all is always there and is unavailable while nothing is on, so the line never changes shape. There is no All button. The line wraps.
- **Filters, on a wide window,** opens the filter column beside the grid: the named filters, all of them, in "Your filters" and "For everyone", each applying as it is clicked; Escape or Close shuts it, with focus back on Filters.
- **Once jellyscale filters,** that column is always there, and Filters leaves the line: every filter sits beside the grid with its count, applying as it is ticked, and scrolls with the page; the named filters head that list, in "Your filters" and "For everyone". The quick filters' line then also holds a removable tag for each other filter in use, and **Save as…**; Not watched yet and In progress stay quick filters and are not repeated as ticks.
- **The grid** has as many large `sys.size.poster-width` columns as fit. Each poster is a link with its caption.
- **The letter index** runs down the right edge **in every order** (screen 02, B5): choosing a letter in another order switches to title order, which is kept like any sort and undone with Sort, and Sort's label and a line under the count say so. There is no Jump to a letter button at any width: the index is how letters are chosen.
  - **Each letter is a whole target:** at least 24 by 24 px where the pointer can hover, and 48 by 48 px where it can't, as on a tablet's browser.
  - **A short window keeps the index, folded:** where one column of letters doesn't fit beside the grid's visible height, it becomes two columns, then three, read down each in turn; if three don't fit, it scrolls inside itself, staying beside the grid. 200% zoom does the same, until the window is narrow enough for the narrow layout.
  - **Keyboard and screen readers:** the index is a navigation region named "Letters", one Tab stop after the grid, with arrows inside ([README](README.md#keyboard)). Because the grid keeps loading as it scrolls, nothing after it can be relied on in reading order, so "Skip to letters" joins Films' and Shows' skip links at the top of the page, hidden until it has keyboard focus, as they are; screen readers also reach the region by its name.
  - **Arrows in a folded index:** Up and Down move through every letter in reading order, from the foot of one column to the head of the next; Left and Right move to the same row of the neighbouring column, and stop at the outer columns; Home and End go to the first and last letter with titles.
- **A narrow window**, no wider than `ref.breakpoint.width.content-narrow-max`, takes the phone's layout (screen 02, Layout and B21): the heading and count on one line, then one line of controls that scrolls sideways, Filters first, then Sort, the quick filters and the named filters, each at least 48 px tall; the letter strip down the right edge, of a fixed height and place that scrolling never changes and with all 27 letters drawn on any upright phone at the default text size, one target at least 48 px wide where touch and pointer choose the letter at the spot on lift, as screen 02's Letter index says, an exception to the 48 px rule for each target ([README](README.md#pointer-touch-and-size)); and the line comes back when the viewer scrolls up. Filters opens a full-screen sheet, the named filters first, whose primary button says how many titles are left ("Show 96 films"), with Save as… and Clear all after it.
- **The strip with a keyboard, in the narrow layout:** its letters are buttons only for the keyboard and screen readers, letters with no titles skipped; it is the "Letters" region, one Tab stop with arrows inside, like the index; the focused letter shows the rose ring and the large letter beside the strip, Enter or Space chooses it, and "Skip to letters" reaches it from the top of the page.
- **Long lists** scroll continuously; returning restores the place.

## Behaviours

- **Typing a letter jumps to it only while the letter index has focus.** It is a single-character key, so the [shortcuts setting](README.md#keyboard) turns it off.
- **Save as…** keeps what is ticked and the sort as a quick filter or, once jellyscale keeps a viewer's rows, a Home row (screen 05, B15).
- Saved filters and filtering appear as screen 02 says, once the server can serve them.

## Commonest tasks

| Task | Clicks | Taps, narrow |
|---|---|---|
| Not watched yet | 1 | 1 |
| What finishes by the first time offered | 2: Finish by, the time | 2 |
| Not watched yet and French audio, once jellyscale filters | 2 | 4: Filters, two ticks, Show |
| Remove one filter | 1, its tag | 1 |
| A named filter in the line | 1 | 1 |
| A named filter past the fourth | 2: Filters, the filter; 1 once jellyscale filters and the column is always there | 3: Filters, the filter, Show |
| Jump to M, sorted by title | 1, on M in the index | 1, a tap on M's spot in the strip, or a drag to M |
| Jump to M, sorted otherwise | 1, and the order switches to title | 1, and the order switches to title |
| Open the first film | 1 | 1 |

With the keyboard, from page load: 5 keys to open the first film (Tab, Tab, Enter on Skip to films, Tab, Enter).

## Words

`filter.notWatched`, `filter.inProgress`, `filter.finishBy`, `filter.finishByAny`, `filter.yours`, `filter.forEveryone`, `action.filtersCount`, `sort.current`, `letters.switchedToTitle`, `action.clearAll`, `action.saveAs`, `action.filters`, `action.showCount`, `nav.skipToLetters`, `action.sortBy`, `filter.remove`, `filter.moreGenresAndPeople`, `filter.ofTotal`.
