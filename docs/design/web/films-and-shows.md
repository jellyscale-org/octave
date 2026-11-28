# Films and Shows on the web

What they are for, sorting, filters, states and words: [screen 02](../screens/02-films-and-shows.md). The web's sorts are B6's four and its filters B15's.

A list view, and sorts or filters beyond these, are not part of this design; their scope is the Product Owner's.

## Layout

- **Filters sit beside the grid,** every one with its count, applying as it is ticked. They scroll with the page.
- **One line above the grid:** the viewer's saved filters (pressed when what is ticked matches one), a removable tag for each filter in use, **Clear all** and **Save as…**. There is no All button and no separate Not watched yet button: Clear all shows everything, and Not watched yet is a tick among the filters.
- **The heading** gives the count ("96 of 1,204 films"), with Sort.
- **The grid** has as many `sys.size.poster-width` columns as fit. Each poster is a link with its caption.
- **The letter index** runs down the right edge **only while the list is sorted by title.** Where the window is too narrow or too short for it, a Jump to a letter menu takes its place.
- **A narrow window:** a Filters button, the saved filters, the tags and Clear all, wrapping. Filters opens a full-screen sheet whose primary button says how many titles are left ("Show 96 films"), with Save as… after it.
- **Long lists** scroll continuously; returning restores the place.

## Behaviours

- **Typing a letter jumps to it only while the letter index has focus.** It is a single-character key, so the [shortcuts setting](README.md#keyboard) turns it off.
- **Save as…** keeps what is ticked and the sort as a quick filter or, once jellyscale keeps a viewer's rows, a Home row (screen 05, B15).
- Saved filters and filtering appear as screen 02 says, once the server can serve them.

## Commonest tasks

| Task | Clicks | Taps, narrow |
|---|---|---|
| Not watched yet and French audio | 2 | 4: Filters, two ticks, Show |
| Remove one filter | 1, its tag | 1 |
| Jump to M, sorted by title | 1 | 2 |
| Jump to M, sorted otherwise | 3: sort by title, then M | 4 |
| Open the first film | 1 | 1 |

With the keyboard, from page load: 5 keys to open the first film (Tab, Tab, Enter on Skip to films, Tab, Enter).

## Words

`action.clearAll`, `action.saveAs`, `action.filters`, `action.showCount`, `action.jumpToLetter`, `action.sortBy`, `filter.remove`, `filter.moreGenresAndPeople`, `filter.ofTotal`.
