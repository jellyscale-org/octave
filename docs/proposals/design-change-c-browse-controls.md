# Proposal: design change C, browse controls on Films and Shows

**Platform: shared** (every client; the web builds it first). Status: reviewed and approved on 2026-12-02. It changes nothing until it merges.

## What is wrong or missing

Found by trying the built web page on a phone, and by two research notes on filter, sort and fast-navigation controls:

1. **The controls crowd a phone's first screen.** At 390 px wide, the heading, Sort, Jump to a letter and the quick filters wrap into blocks that take about half of the first screen.
2. **Jump to a letter comes and goes.** On the web it shows only while the list is sorted by title, so it vanishes under any other order and feels unreliable. The TV and phones keep their letter index in every order, so the clients disagree. Nothing says what a letter does in another order.
3. **"Under 1 h 40 min" is a fixed band.** Its name is odd and its use unclear. Filters of that kind should be named filters, which exist only as someone makes them: the viewer, by saving one (B16, B17), or, once jellyscale offers them, whoever runs the server, who sets them up for everyone.
4. **Contradictions in the text:**
   - Finish by is called a toggle, yet it opens a list and its label changes. It is a menu button.
   - B17 doesn't say whether the four saved filters in the row also stay in the sheet.
   - Nothing says what a phone's controls do as the page scrolls.
   - The web's Clear all appears only while a filter is on, so the line changes shape with state.

## Where the exact new text is

On branch `design/browse-controls`, two commits, each touching only `docs/design/`:

1. `docs(shared): keep browse controls on one line, letters always there, and filters named` — `screens/02-films-and-shows.md`, `web/films-and-shows.md`.
2. `docs(shared): make Finish by a menu button and drop fixed filter bands` — `components.md` (Quick filter), `voice.md`.

## The recommendation

- **Letters are always there, in every order, on every client.** Choosing a letter while another order is on switches the list to Title, A to Z:
  - the switch is a sort choice like any other, so it is kept on the device as Sort keeps an order (B6), and choosing the earlier order in Sort undoes it;
  - it is shown, not only announced: Sort's label changes ("Sort: Title, A to Z"), and "Sorted by title, A to Z, to jump to M." shows under the count until the next change;
  - filters stay as they are;
  - on the TV, Jump to a letter enters the letters at the current letter in title order, and at the first letter with titles in any other order.
- **Phone letters meet the touch gate.** The letters down the edge are one drag target at least 48 dp (44 pt) wide, their letters drawn small inside it. Jump to a letter, in the line of controls, opens a grid of letters, each at least 48 dp (44 pt) square: the way to reach any letter with one tap, with no dragging and no small targets.
- **No fixed bands.** Under 1 h 40 min goes. Quick filters are Not watched yet, In progress and Finish by, then the **named filters as they exist**:
  - the viewer's saved ones, and, once jellyscale offers them, the ones whoever runs the server sets up for everyone;
  - at most four in the row, the viewer's own first, then those for everyone;
  - every one of them, the four included, also in the sheet, grouped "Your filters" and "For everyone";
  - with none, nothing stands in for them;
  - one on at a time, combining with the other quick filters.
- **Phones: one line.** The heading and count, then one line that scrolls sideways: Filters (with how many are on), "Sort: Title, A to Z", Jump to a letter, the quick filters, the named filters, each at least 48 dp (44 pt) tall. The line scrolls away with the page and comes back as soon as the viewer scrolls up. A narrow web window takes the same layout.
- **TV:** the heading line keeps Sort and Jump to a letter, both always there; the row is All, Not watched yet, In progress, Finish by, up to four named filters, then Filters. Its words are 24 px, and the row scrolls sideways to keep focus in view when it is wider than the screen.
- **Wide web windows:** Filters appears only while there are more than four named filters and jellyscale doesn't yet filter; it opens the filter column beside the grid with every named filter, each applying as it is clicked. Once jellyscale filters, that column is always there and Filters leaves the line.
- **Finish by is a menu button,** with a trailing chevron, its value in its label, and the check while a time is set.
- **Nothing in the controls appears or disappears with the page's state:** All starts the TV row; Clear all ends the web line, unavailable while nothing is on; on a phone it is in Filters. Phones and the web have no All: their way back to everything, also in the message when nothing matches, is Clear all.

## Options considered

An interactive example shows each one in place, on a phone, a computer and a TV-like screen driven by the arrow keys, with 0, 1, 4 and 20 named filters (outside the repository, for the owner).

| Letters | What it does | Jump to M while sorted by newest |
|---|---|---|
| **Always there; switch to title order (recommended)** | Always shown; a letter switches to title order and says so | Phone 2 taps (Jump to a letter, M) or a drag; web 1 click; TV 18 presses, entering the letters at # |
| Always there; dimmed in other orders | Shown dimmed; choosing one explains and offers Sort by title, which then jumps | Phone 3 taps; web 2 clicks; TV 19 presses |
| Find by letter; order unchanged | Finds the next title starting with that letter in the current order; again for the next | Phone 2 taps; web 1 click; TV 18 presses for the first |
| Today's web: shown only by title | Hidden in other orders | 4 taps: Sort, Title, Jump, M |

The TV counts are pressed through in the example, from the first poster, on its 48 sample titles, where every letter from # to M has films; sorted by title they start from the current letter instead (17 from A, 15 from C as screen 02 counts).

| Phone controls | What it does | Above the first poster in the example |
|---|---|---|
| As built today, its buttons made 48 px tall | Wrapping blocks of buttons | 229 to 284 px of 818 (28 to 35%) |
| One sideways row | One line, scrolls away with the page | 120 to 121 px (15%) |
| **One row, back on scroll-up (recommended)** | The same line, back when the viewer scrolls up | 125 to 126 px (15%) |
| One Filters and sort button | One button and Jump to a letter; what is on shows as removable tags | 120 to 121 px (15%) with nothing on |

Measured in Chromium (the lower figure) and Firefox; the wrapping layout differs most between them.

The example leaves out the site header and the browser's own bars, so a real phone's share is larger for every option; the comparison between them holds.

Why these:
- **Switching to title order** keeps one control in one place and makes a letter always work. The dimmed option costs one more tap, or press, for the same result, and finding in the current order lands on a title whose neighbours are unrelated, which suits a viewer who remembers a name, not one browsing.
- **One row, back on scroll-up** gives back most of the first screen and keeps the controls one small scroll away deep in a long list. Scrolling away alone sends the viewer back to the top for a second change; one button costs three taps for every quick filter.

## What it rests on, and how strongly

From the two research notes (2026-12-01), with their strengths:

- **Supported:**
  - A control that opens a list is a menu button, and a toggle's label must not change (WAI-ARIA Authoring Practices; Apple). Strong. So Finish by is a menu button.
  - A shown control that becomes unavailable should stay, dimmed, rather than vanish (Apple, menus), and removing a focused control loses focus (APG). Strong, by analogy.
  - A promoted filter should also stay in its normal place (Baymard). Medium. So the four stay in the sheet.
  - A sideways row of chips on a phone is accepted, with a cut item at the edge as the cue (Baymard, NN/g); WCAG 1.4.10 passes a sideways carousel inside a page if each item fits 320 px, and applying that to a chip row is an interpretation. Medium to strong.
  - Partly persistent headers, back on scroll-up, "work moderately well" and are commonest on phones (NN/g); Android's app bar offers that behaviour; a sticky bar must not hide the focused item (WCAG 2.4.11). Medium and strong.
  - A letter index belongs to an alphabetical order (Apple's section index; Jellyfin's TV grid shows its letter button only by name). Medium to strong.
- **Thin or missing:**
  - No evidence on whether viewers prefer a letter control that switches the order, one that is dimmed, or one that is hidden; how the letter control behaves under other orders is untested.
  - No evidence on how a client should show 0, 1 or 20 filters named by a server or a viewer, on their order, or on long or duplicate names. The nearest are Baymard's 6 to 8 controls for a toolbar and Apple's five items for a menu.
  - No evidence on fixed length bands against Finish by.
  - Server-set filters for everyone are expected from jellyscale but are in neither its published contract nor its board yet (searched: saved filters are jellyscale#319 and JS-327). Unverified.

## Unproven: only testing can answer

- Phone at 390 px and 200% text: do viewers find the controls past the edge of the line, and the line coming back on scroll-up, and does it lose less time than scrolling to the top?
- Do viewers expect a letter to switch the order, and do they notice that it did?
- With 0, 1, 4 and 20 named filters, do viewers find and understand them, and does a TV row of up to nine controls keep within the focus gates? On the TV, the fourth named filter takes 9 presses and Filters up to 10.
- Whether the four in the row should be the viewer's own first, as recommended, or those for everyone.
- Whether viewers find the letters' drag along the edge, and Jump to a letter beside Sort, on a phone.

## What it affects

- **Words** (`shared/words/`, step after approval): add `sort.current`, `letters.switchedToTitle`, `filter.yours`, `filter.forEveryone`, `action.filtersCount`; remove `filter.under`.
- **The web's Films and Shows page,** as built: the letters in every order, with the switch shown and kept; on narrow windows, the one-line layout with Jump to a letter and 48 px controls, the letters as a 48 px drag target and the line back on scroll-up; Clear all always present; Finish by's menu semantics; and no Under 1 h 40 min.
- **jellyscale:** the filters for everyone need its contract: a name, a rule and an order for each, sent to every device. To file as a request once this is approved, after searching both boards again.
- **The TV supplement** (`docs/design/tv/`, the TV session's, after C):
  - F3: Sort and Jump to a letter are always there; Sort's label shows the order in use.
  - A new rule for a letter chosen in another order: switch to title order, focus the first title under the letter; and where Jump to a letter enters the letters in another order (the first letter with titles).
  - The quick filter row: All, Not watched yet, In progress, Finish by, up to four named filters, Filters, in 24 px words, scrolling sideways to keep focus in view; Finish by's side sheet as a menu; F2's Up and Down from the row unchanged.
  - The new press counts in screen 02, and the row's length at large text.
- **Other screens:** Search keeps All and Not watched yet. Home's editor and saving a filter (screen 05, B15) are unchanged.

## For the owner

1. **Letters:** always there, switching to title order when chosen in another order (recommended), or dimmed in other orders, or finding by letter in the current order?
2. **Phone controls:** one sideways line that comes back on scroll-up (recommended), one that only scrolls away, or a single Filters and sort button?
