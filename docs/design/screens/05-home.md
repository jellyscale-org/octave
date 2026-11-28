# 05 Home

**What it is for.** Home answers "what was I watching?" with one press, and "what could I watch?" with a few rows, which the viewer chooses once jellyscale keeps them. A plate across the top shows the focused title, and the rows sit beneath it.

## Commonest tasks

On the TV, from Home's opening focus. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Resume what you were watching | 1 | Select |
| Open the newest title in Recently added | 2 | Down, Select |
| Go to Films | 3 | Up, Right, Select |
| Open today's first pick, once jellyscale serves Picked for today | 3 | Down, Down, Select |

Once jellyscale keeps a viewer's rows, with the four default rows:
- Open Change Home: 5 (Down four times to the end, Select).
- In the editor, from its opening focus on Recently added (B12): switch Picked for today off, 2 (Down, Select); put a saved filter on Home, 5; move a row up past another, 6. From Settings' opening focus, switching a row off takes 6 (screen 08).
- Holding Select on a card (B6), from Home's opening focus: hide Picked for today, 7 (Down twice, hold Select, Down three times, Select).

## Layout

- **TV: the plate, then the rows.**
  - The plate shows the focused title: its title (`title`), what it is (`lead`), the place line and time left for Continue watching, the reason it is there for a pick, the note, and its picture at `sys.size.plate-width`. It has no buttons; Select acts on the card.
  - Under it, one row with its heading, count and note ("Changes each morning"), and the next row peeking in below. Captions take up to two lines, as on Films and Search (three above the default text size, where the plate also takes its words' height). Rows sit `sys.space.m` apart, so the next row shows its heading where the heading fits inside the safe area (below Continue watching), and otherwise only its pictures, about 40 px of them (below a poster row). Its captions never show.
  - A card the screen's right edge cuts shows its picture only, so no caption is ever cut; when focus reaches it, the row scrolls and its caption shows.
  - Below the last row, Change Home doesn't peek; it is one press down.
  - Continue watching uses wide cards (`sys.size.wide-card-width`) with the place line; the other rows use row posters (`sys.size.row-poster-width`).
- **The rows.** By default: Continue watching, Recently added, Picked for today, and Highly rated, not watched yet once the files carry scores.
  - **Each row appears only when jellyscale serves what it needs.** Octave never picks Picked for today itself.
  - A row is built in or one of the viewer's saved filters, which jellyscale keeps as collections. Built-in rows: Recently added, Picked for today, Highly rated, Films newest first, Shows newest first, and My list once there is one.
  - Continue watching is always first and can't be hidden. Home holds at most 10 rows.
  - Any row can be ordered "fresh each morning". Picked for today is the built-in one: titles not watched yet, or not for years, each with its reason, and nothing learned from other viewers.
- **After the last row,** once jellyscale keeps a viewer's rows: "Change Home", which opens the editor.
- **Phone and web: the lead.** There is no focus to follow, so the plate becomes the lead: Continue watching's first title, large, with Resume as the pink primary. The rows stack beneath it, each scrolling sideways. On the desktop each row has arrows that page a whole set and See all, which opens the collection as a grid.
- **The editor, "Home's rows"** (Settings > Home, or Change Home), once jellyscale keeps a viewer's rows: the rows on Home in order, numbered, then "Not on Home". Each row names its kind ("Built in. Fresh each morning", "Your filter. Newest added first") and has a switch; Continue watching says "Always first". Beside the list, the map shows Home as it will look. Phones show the list alone; the web shows it in Settings with Move up and Move down beside each row.

## States

| State | Shows |
|---|---|
| `opening` | Focus on Continue watching's first card; the plate shows it |
| `picks` | Picked for today; each card says why |
| `other-picks` | The row's last card, Show other picks |
| `rated` | Highly rated, not watched yet: each card gives its score, and the plate says where it came from |
| `rows` | Phone and web, scrolled past Continue watching |
| `tv-editor` | The editor, one press down from its opening focus |
| `tv-moving` | A row lifted and moved |
| `tv-cant-show` | A filter that can't show, and why |
| `card-menu` | Holding Select on a card: the menu open on its first item, the title's action, then the row's |
| `poster-only` | A title with a poster but no 16:9 picture: the poster whole on the plate and the wide cards |
| Large text | One card per view, its words beside its picture (B17) |
| `editor` | The editor on a phone, and in Settings on the web |
| `save-dialog` | Saving a filter as a Home row on the web |
| Loading | Placeholders in the rows' shape after `duration.patience` (pattern: [components.md](../components.md), Loading) |
| Nothing to continue | Continue watching says "Nothing to continue yet"; focus opens on the next row (pattern: Message, in place) |
| A row fails | That row's place holds its error and Try again; the other rows work (pattern: Message, in place) |
| Home fails | The reason's words as a screen, with Try again (pattern: Message, a whole screen) |
| An empty collection | Only Continue watching's empty line and "No films here yet" (pattern: Message) |
| Long text, no artwork, right to left | Captions stop at two lines and are cut at their end; type cards; rows start at the right (pattern: Card, Type card) |

## Behaviours

| # | What happens | TV remote | Touch | Keyboard | Pointer |
|---|---|---|---|---|---|
| B1 | Home opens on Continue watching's first card, so resuming is one press. With nothing to continue, it opens on the next row's first card | Focus on the card | The lead's Resume is the primary | Nothing is focused until the first Tab: the top bar, then Resume, then each row | — |
| B2 | **Moving.** Up and Down move between rows; Left and Right move within one and stop at its ends. A row is entered at the card it last had focused, or its first on first entry, never by geometry | D-pad | Scroll the page; swipe a row | Arrow keys; Tab moves between rows | Arrows page a set |
| B3 | **The rows scroll a whole row at a time,** so the focused row sits under the plate and the next row peeks below it: its heading where it fits inside the safe area, otherwise its pictures alone, never its captions | — | — | — | — |
| B4 | **The plate follows focus** after `duration.dwell`: the title, words and picture change together with a crossfade, and without one under reduced motion. A pending change is cancelled whenever focus moves again, so the plate always ends on the focused title. Moving focus never waits for it. For an action (Show other picks, Change Home) the plate shows the action's words and leaves the picture space plain; a row's error stays in its row, and the plate keeps what it showed | — | No plate: the lead stays | Follows focus | Follows focus, never hover |
| B5 | **Select on a card.** In Continue watching it resumes at once, from the viewer's place; elsewhere it opens the title's page (screens 03 and 04) | Select | Tap | Enter | Click |
| B6 | **Holding Select on a card** opens its menu as a side sheet, focused on its first item: the title's action (Mark as watched, or Remove from Continue watching), then the row's under its name: Move this row up, Move this row down, Hide this row, Change Home… Continue watching's row offers only Change Home… Nothing behind the scrim shows focus. Back closes it unchanged, with focus back on the card; after Mark as watched, focus stays on the card; after Remove from Continue watching, on the card that took its place (the new last one, or the next row once none is left); after Move, on the moved row's card; after Hide, on the next row; Change Home… opens the editor on that row. Holding Select on an action card acts like Select. Until jellyscale keeps a viewer's rows, the menu holds only the title's action, and the row's name and actions don't show | Hold Select | Long press | The context-menu key or Shift+F10 | Right-click |
| B7 | **Picked for today,** once jellyscale serves it, holds eight titles chosen afresh each morning, never while Octave is open. Each card's meta says why ("Not watched yet", "Watched in 2021"); the plate says it in full. Its last card, Show other picks, shows eight others at once, and focus moves to the first of them | Select on the last card | Show other picks under the row | The same | Show other picks in the row's heading |
| B8 | **Highly rated, not watched yet** appears only when the files beside the titles carry scores. Each card gives its score ("Score 8.4"); the plate says where it came from | — | — | — | — |
| B9 | **A row with nothing to show hides itself,** except Continue watching, which says "Nothing to continue yet" | — | — | — | — |
| B10 | **Up from the first row reaches the top bar,** on the current tab. Back from anywhere scrolls to the top and focuses the top bar; a second Back leaves Octave (Android TV's rule) | Up; Back, Back | System Back leaves | Up from the first row reaches Resume, then the top bar; Shift+Tab | — |
| B11 | **Change Home** after the last row opens the editor (B12), once jellyscale keeps a viewer's rows | Select | A button under the last row | Enter | Click |
| B12 | **The editor.** It opens on Recently added, the first row that can change (Continue watching can't be switched off or moved, so it isn't focusable); opened from a card's menu, it opens on that card's row. Select switches a row on or off, at once, and the map changes with it. With 10 rows on Home, switching another on says "Home holds 10 rows. Switch one off to add another." Back returns to where the editor was opened, with focus where it was | Select | The switch | Space or Enter | Click |
| B13 | **Moving a row.** Right reaches Move; Select lifts the row; Up and Down move it; Select puts it down; Back puts it back where it was | Right, Select, Up or Down, Select | Drag by the handle, or Move up and Move down | Move up and Move down | Drag, or the arrows (WCAG 2.5.7) |
| B14 | **A filter that can't show** names something the server no longer has, such as a removed genre. It stays in the list, can't be switched on, and says why and where to fix it. A filter that finds nothing today just stays hidden on Home | Focusable; Select does nothing | The switch is disabled | The same | The same |
| B15 | **Making a row.** Filters become rows where filtering is easiest: on the web, in the save dialog (name, quick filter or Home row, and the row's order, including fresh each morning); on a phone, from Films' filter sheet; on the TV, from the filter sheet, named from what is ticked (screen 02 B16) | — | — | — | — |
| B16 | **A viewer's rows follow them** to every device, kept by jellyscale. Until it keeps them, there is no Change Home, no editor and no row actions in the card menu, and Home is the same for everyone. Nothing reorders by itself | — | — | — | — |
| B17 | **Large text on the TV** ([large text](../foundations.md#larger-text-on-the-tv)). The large preview gives way, and the plate and the row become one: each card is the plate for its title, one per view, its picture beside its whole title, facts and reason, and its note under them; the next card's picture peeks in the margin, and the row's heading gives the focused card's place ("2 of 5"). Left and Right still move one title and Up and Down one row, so every count holds. Focus is the ring on the picture and the pink block behind the title. The next row's heading and pictures peek where they fit. A note too long for the screen says "Hold Select for the full description.", and the card menu holds it under its actions. The editor's map gives way, and its list scrolls by whole rows | The D-pad, as above | — | — | — |

## Words

| Group | Keys |
|---|---|
| Rows | `heading.continueWatching`, `heading.recentlyAdded`, `heading.pickedForToday`, `heading.highlyRated`, `home.changesEachMorning`, `home.scoresSource` |
| Cards and the plate | `home.pickNotWatched`, `home.pickWatchedIn`, `home.pickWhyNotWatched`, `home.pickWhyWatchedIn`, `home.ratedWhy`, `home.ratedScore`, `format.minutesLeft`, `format.hoursMinutesLeft`, `format.episodeShort`, `state.newEpisode`, `home.cardPosition`, `details.holdForDescription` |
| Actions | `action.resume`, `action.showOtherPicks`, `action.changeHome`, `action.seeAll`, `action.markWatched`, `action.removeFromContinue`, `action.moveRowUp`, `action.moveRowDown`, `action.hideRow`, `action.changeHomeMore` |
| The editor | `heading.homeRows`, `heading.homePreview`, `heading.notOnHome`, `home.rowsOnHome`, `home.builtIn`, `home.yourFilter`, `home.alwaysFirst`, `home.freshEachMorning`, `home.newestFirst`, `home.byTitle`, `home.whenScores`, `home.full`, `home.movingRow`, `home.cantShow`, `action.move`, `action.moveUp`, `action.moveDown`, `state.on`, `state.off` |
| Messages | `empty.continueTitle`, `empty.continueBody`, `error.loadContinue`, `toast.markedWatched`, `toast.removedFromContinue` |
| Reasons | `server-failure`, `no-answer` ([reasons.en.json](../../../shared/words/reasons.en.json)): working names until jellyscale's new contract publishes its own |

## What jellyscale must give

- Continue watching, with each show's next episode, newest first and the same on every device; and taking a title off it while keeping the place.
- Recently added: Films and Shows sorted by when titles were added, a show placed by its newest episode.
- Posters served without a sign-in, and 16:9 pictures and notes. Without a 16:9 picture, the plate and the wide cards show the poster whole ([foundations.md](../foundations.md) §6).
- A viewer's Home rows, each built in or a saved filter, the same on every device.
- Picked for today, each title with its reason. Octave doesn't pick it on the device.
- Review scores with their source.
- Whether a saved filter can still be answered, and what it names that the server no longer has.

## Accessibility

- Each row is a list with its heading as its name; each card's name joins the title, its meta and the time left ("Saltmarsh Radio, season 2, episode 4, 38 minutes left").
- The plate is not focusable; screen readers get the same facts from the focused card.
- The editor's rows read their number, name, kind and state ("3, Picked for today, built in, fresh each morning, on"). Moving announces the new place.
- On the web, every drag has Move up and Move down beside it (WCAG 2.5.7).
- At 200% text on phones and the web, captions wrap to more lines and the lead's note moves under its picture; titles break only between words, hyphenating a word too long for its line; nothing is cut. The TV follows B17.
- With reduced motion, the plate changes without a crossfade.
