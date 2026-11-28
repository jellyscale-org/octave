# Home on the web

What it is for, its rows, states and editor: [screen 05](../screens/05-home.md).

## Layout

- **The lead:** Continue watching's first title, large: its picture whole beside its words, **Resume** as the primary button and a **Details** link. It does not follow focus or the pointer. A short, narrow window makes the picture smaller so that Resume stays on the first screen.
- **Rows** stack beneath it, each scrolling sideways. Continue watching uses wide cards; the others use row posters.
- **Show other picks,** once jellyscale serves Picked for today, sits in that row's heading. Focus then moves to the first of the new picks (screen 05, B7).

## Showing that a row scrolls

None of these needs hover.

- **One card is always cut at the window's edge,** at every width: cards widen or narrow from their token size so that part of the next one shows. A cut card shows its picture only, never cut words; its name stays available to assistive technology.
- **Back and forward arrows** beside the heading, shown wherever the device can hover, dimmed at the ends. Each pages by the whole cards in view.
- The heading gives **the count** ("12 titles"), with **See all**, which opens the collection as a filtered grid.
- The system's thin scrollbar, where it shows one.

## Using a row

| With | What happens |
|---|---|
| Mouse | The arrows, the scrollbar, Shift and the wheel. A plain wheel scrolls the page: a row never captures it |
| Trackpad or sideways wheel | Scrolls the row |
| Keyboard | One set per row ([README](README.md#keyboard)). Each card scrolls wholly into view as it takes focus. The arrow buttons are Tab stops |
| Touch | Swipe. No arrows |

With reduced motion, rows jump.

## Behaviours

- **Continue watching has two targets:** the picture resumes; the title under it opens the title's page. The title is a visible link, at least 24 px tall.
- Anywhere else a card opens the title's page. Right-click and the keys of [the title menu](../title-menu.md) open the menu.
- Home's editor opens from Settings and from Change Home, with Move up and Move down beside each row, and drag as an extra.

## Commonest tasks

| Task | Clicks | Keys, from page load |
|---|---|---|
| Resume the latest | 1 | 4: Tab, Enter (skip), Tab, Enter |
| Resume the third in Continue watching | 1 | 11 |
| Open a Continue watching title's page | 1, on its title | — |
| Remove from Continue watching | 2: right-click, Remove | the menu key, Enter |
| See everything in a row | 1 | — |

## Words

`action.resume`, `action.details`, `action.seeAll`, `action.showOtherPicks`, `action.scrollBack`, `action.scrollForward`, `filter.titleCount`.
