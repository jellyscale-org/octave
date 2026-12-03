# Home on the web

What it is for, its rows, states and editor: [screen 05](../screens/05-home.md).

## Layout

- **The lead:** Continue watching's first title, large: its words, the title in Geist Serif, then its picture whole beside them, with its place line and when it ends, **Resume** as the primary button and **Details** as a secondary one. It does not follow focus or the pointer, and never plays a trailer. The lead's title is never in the rows, so its picture never repeats a card. A short, narrow window makes the picture smaller, and below 600 px puts it above the words, so that Resume stays on the first screen.
- **Rows** stack beneath it, each scrolling sideways. Continue watching uses large wide cards and holds the titles after the lead's, with "{count} more" in its heading; the others use large row posters.
- **What kind of night?** (Sample, screen 05 B18) sits below Continue watching, on a raised panel: the moods, the rule's sentence with Adjust, Adjust opening in place below it, then the titles that fit as a grid. On a phone the moods sit two to a line, so all of them show at once.
- **Show other picks,** once jellyscale serves Picked for today, sits in that row's heading. Focus then moves to the first of the new picks (screen 05, B7).

## Showing that a row scrolls

None of these needs hover, and no row shows a scrollbar.

- **One card is always cut at the window's edge** while more follow, at every width: cards widen or narrow from their token size so that about two fifths of the next one shows. The cut card is cut whole, caption and picture together, so nothing changes as the row scrolls; its name stays available to assistive technology ([components.md](../components.md#row)).
- **Back and forward arrows** beside the heading, round and outlined, shown wherever the device can hover, dimmed at the ends. Each pages by the whole cards in view.
- The heading gives **the count** ("12 titles"), with **See all**, which opens the collection as a filtered grid.

## Using a row

| With | What happens |
|---|---|
| Mouse | The arrows, Shift and the wheel. A plain wheel scrolls the page: a row never captures it |
| Trackpad or sideways wheel | Scrolls the row, which comes to rest with a card at its leading edge |
| Keyboard | One set per row ([README](README.md#keyboard)). Each card scrolls wholly into view as it takes focus. The arrow buttons are Tab stops |
| Touch | Swipe. No arrows |

With reduced motion, rows jump.

## Behaviours

- **Continue watching has two targets:** the picture resumes, and shows the play mark with focus or the pointer over it (always on touch); the title under it opens the title's page. The title is a visible link, at least 24 px tall.
- **The moods** are one Tab stop: Left and Right move between them without changing anything, and Enter or Space chooses. From a chosen mood, Tab reaches Adjust, then the titles. In Adjust, Enter or Show titles applies and Escape or Cancel closes it unchanged.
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

`action.resume`, `action.details`, `action.seeAll`, `action.showOtherPicks`, `action.scrollBack`, `action.scrollForward`, `filter.titleCount`, `home.moreCount`, and screen 05's moods.
