# 05 Home

**What it is for.** Home answers "what was I watching?" with one press, and "what could I watch tonight?" with a few rows that each say why they are there, which the viewer chooses once jellyscale keeps them, and with moods once jellyscale serves genres. A plate across the top shows the focused title in a picture, then its trailer, and the rows sit beneath it.

**The web** has its own layout and controls: [Home on the web](../web/home.md). This file's layout and input are the TV's and phones'.

## Commonest tasks

On the TV, from Home's opening focus. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Resume what you were watching | 1 | Select |
| Open the newest title in Recently added | 2 | Down, Select |
| Go to Films | 3 | Up, Right, Select |
| Open today's first pick, once jellyscale serves Picked for today | 3 | Down, Down, Select |
| See what fits a mood, once jellyscale serves genres (Sample) | Drawn by the TV supplement | Down to the moods, Right to the mood, Select (B18) |

Once the moods row is on Home it sits second, so every count above that passes it takes one Down more.

Once jellyscale keeps a viewer's rows, with the four default rows:
- Open Change Home: 5 (Down four times to the end, Select).
- In the editor, from its opening focus on Recently added (B12): switch Picked for today off, 2 (Down, Select); put a saved filter on Home, 5; move a row up past another, 6. From Settings' opening focus, switching a row off takes 6 (screen 08).
- Holding Select on a card (B6), the hold counting as one press. On the film in Continue watching, from Home's opening focus: remove it, 2 (hold, Select); mark it watched, 3; open its page, 4. On a title not on Continue watching: mark it watched, 2. Hide Picked for today, from Home's opening focus, 9 (Down twice, hold, Down five times, Select).
  - Where the server can't keep your place when marking, Mark as watched is absent on a part-watched title: on the film in Continue watching, remove it, 2, and open its page, 3.
  - Without a title's page there is no Details: hiding Picked for today takes 8. Clear your place comes after every other title action, so it moves only the row's actions, on a title where you have a place.

## Layout

- **TV: the plate, then the rows.**
  - **The plate is a 16:9 frame with the focused title's words beside it.** The frame, `sys.size.plate-width` (576 × 324 at 1080p), sits at the trailing edge of the safe area. It is there from the first moment the plate shows a title, holding a picture, and the title's trailer may later play in it (B19). The plate never starts as words alone, and never puts words, a time or a clock in the frame's place, but for the one exception in the table below.
  - **The words sit at the leading side, secondary to the picture,** 16 px apart: the title (`title`, in Geist Serif and the display text colour); what it is (`lead`), which for a show's episode in Continue watching is its number and name ("S2 E4, The Night Ferry"); the place line with the time left and when it ends for Continue watching ("38 min left, ends at 23:14"); the reason it is there, for a pick; the note in the lines left (at the default size one line, or none beside a reason); and a last line kept for "Trailer, without sound. Back stops it" while one plays. At 1080p they take 286 px of the plate's 324. The words keep one place and width whatever the frame holds. The plate has no buttons; Select acts on the card.
  - **The frame never repeats the focused card's picture, but in one case:**

    | The focused card shows | The frame shows first |
    |---|---|
    | A poster | The title's wide picture |
    | A show's wide picture, in Continue watching | That episode's own still; without one, another wide picture of the show |
    | A film's wide picture, in Continue watching | Another wide picture of the film; without one, a chapter picture at or before the viewer's place |
    | Anything, for a title with no other picture | Its own one picture: the poster whole, centred on the placeholder tone; for a title with a wide picture but no poster (a film in Continue watching, say) that same wide picture. **This is the one case that repeats the card's picture,** kept because a frame with a picture is better than an all-words plate |
    | A type card: a title with no picture at all | **Proposed, not yet decided:** a title card made for the frame, the title in Geist Serif on the raised tone with the year and running time under it; not the type card, so it doesn't repeat the card. **This is the one exception to "no words in the frame":** with no picture, there is nothing else to show there |
    | An action card, a mood or Adjust | No picture: the action's or the mood's words, the frame's place plain ground |

    Never a logo, a tint, a blur, scaling, or anything drawn on the picture.
  - **At 1080p the plate is no taller than its frame,** measured from the built layout: the safe area's 54 px top inset, the top bar (64 px, to y 118) and `sys.space.m` put the plate at y 142 to 466. **The rows start `sys.space.m` below it, at y 490,** not `sys.space.l` below it as built today (y 506). A focused poster row (its heading 49 px, 16 px for focus, the 324 px poster, 16 px, a two-line caption of 95 px) ends at y 990; a focused wide row (198 px picture, and the place line's 20 px) ends at y 884. The safe area ends at y 1026. A taller frame spends the rows: at 360 px a focused poster row no longer ends inside the safe area, at 432 px its pictures must shrink to three quarters, and at 540 px below half size.
  - Under it, one row with its heading, count and note ("Changes each morning"), and the next row peeking in below. Captions take up to two lines, as on Films and Search (three above the default text size, where the plate also takes its words' height). Rows sit `sys.space.m` apart. **Below a focused wide row,** the next row's heading fits inside the safe area (y 908 to 958) and its pictures start at y 974: about 52 px of them inside the safe area, 106 px to the screen's edge. **Below a focused poster row,** the next row starts at y 1014; its heading isn't drawn and no room is kept for it or for focus, so about 12 px of its pictures are inside the safe area and 66 px reach the screen's edge. That peek is mostly in the bottom margin, which a TV that overscans may hide; with the built layout's 40 px gap there is no peek inside the safe area at all. Its captions never show.
  - **Every card in the focused row keeps its caption,** wherever it sits: wholly inside the safe area, wholly on screen but reaching into the side margin, or cut by either edge of the screen, its caption cut with its picture. As the row scrolls, captions move with their cards and never blink, fade or redraw ([components.md](../components.md#row)). Focus only rests on a card wholly inside the safe area, so the focused card's caption is always whole.
  - Below the last row, Change Home doesn't peek; it is one press down.
  - Continue watching uses large wide cards (`sys.size.wide-card-width`) with the place line and the play mark; the other rows use large row posters (`sys.size.row-poster-width`).
- **The rows.** By default: Continue watching; What kind of night? (the moods, Sample, B18); Recently added, "Newest first"; Picked for today (Sample until jellyscale serves it); and Highly rated, not watched yet once the files carry scores. Every heading says what the row holds and why or in what order.
  - **Each row appears only when jellyscale serves what it needs.** Octave never picks Picked for today itself.
  - A row is built in or one of the viewer's saved filters, which jellyscale keeps as collections. Built-in rows: Recently added, Picked for today, Highly rated, Films newest first, Shows newest first, and My list once there is one.
  - Continue watching is always first and can't be hidden. Home holds at most 10 rows.
  - Any row can be ordered "fresh each morning". Picked for today is the built-in one: titles not watched yet, or not for years, each with its reason, and nothing learned from other viewers.
- **After the last row,** once jellyscale keeps a viewer's rows: "Change Home", which opens the editor.
- **Phones: the lead.** There is no focus to follow, so the plate becomes the lead: Continue watching's first title, large, with its place line and when it ends, and Resume as the primary. The rows stack beneath it, each scrolling sideways; Continue watching's row holds the others, never the lead's title again, so the lead's picture never repeats a card. No trailer plays on the lead: there is no focus to rest, and it would start as Home opens.
- **The editor, "Home's rows"** (Settings > Home, or Change Home), once jellyscale keeps a viewer's rows: the rows on Home in order, numbered, then "Not on Home". Each row names its kind ("Built in. Fresh each morning", "Your filter. Newest added first") and has a switch; Continue watching says "Always first". Beside the list, the map shows Home as it will look. Phones show the list alone.

## States

| State | Shows |
|---|---|
| `opening` | Focus on Continue watching's first card; the plate shows it |
| `picks` | Picked for today; each card says why |
| `mood` | A mood chosen: its sentence, Adjust, and the titles that fit with when each ends (Sample) |
| `adjust` | Adjust open on the moods (Sample) |
| `mood-empty` | No title fits: "No titles fit. Adjust the mood or choose another." with Adjust focused (pattern: Message, in place) |
| `other-picks` | The row's last card, Show other picks |
| `rated` | Highly rated, not watched yet: each card gives its score, and the plate says where it came from |
| `rows` | Phone and web, scrolled past Continue watching |
| `tv-editor` | The editor, one press down from its opening focus |
| `tv-moving` | A row lifted and moved |
| `tv-cant-show` | A filter that can't show, and why |
| `card-menu` | Holding Select on a card: the title menu open on its first item, then the row's actions |
| `poster-only` | A title with a poster but no other wide picture: the poster whole on the wide cards and in the plate's frame, the one case where the plate repeats the card |
| `plate-picture` | The frame holding a picture that differs from the focused card's, the words beside it |
| `plate-trailer` | The trailer playing muted in the frame, the words where they were, the last line saying Back stops it |
| `plate-no-picture` | A title with no picture: the frame's title card (proposed) |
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

| # | What happens | TV remote | Touch |
|---|---|---|---|
| B1 | Home opens on Continue watching's first card, so resuming is one press. With nothing to continue, it opens on the next row's first card | Focus on the card | The lead's Resume is the primary |
| B2 | **Moving.** Up and Down move between rows; Left and Right move within one and stop at its ends. A row is entered at the card it last had focused, or its first on first entry, never by geometry | D-pad | Scroll the page; swipe a row |
| B3 | **The rows scroll a whole row at a time,** so the focused row sits under the plate and the next row peeks below it: its heading where it fits inside the safe area, otherwise its pictures alone, never its captions | — | — |
| B4 | **The plate follows focus** after `duration.dwell`: the words and the frame's picture change together with a crossfade, and without one under reduced motion. While the picture loads, the frame shows the placeholder tone, never words. A pending change is cancelled whenever focus moves again, so the plate always ends on the focused title. Moving focus never waits for it. For an action (Show other picks, Change Home) the plate shows the action's words and leaves the frame's place plain; a row's error stays in its row, and the plate keeps what it showed | — | No plate: the lead stays |
| B5 | **Select on a card.** In Continue watching it resumes at once, from the viewer's place; elsewhere it opens the title's page (screens 03 and 04) | Select | Tap |
| B6 | **Holding Select on a card** opens its [title menu](../title-menu.md): the title's actions, then, once jellyscale keeps a viewer's rows, the row's under its name: Move this row up, Move this row down, Hide this row, Change Home… Continue watching's row offers only Change Home… Nothing behind the scrim shows focus. Holding Select on an action card acts like Select | Hold Select | Press and hold |
| B7 | **Picked for today,** once jellyscale serves it, holds eight titles chosen afresh each morning, never while Octave is open. Each card's meta says why ("Not watched yet", "Watched in 2021", and once jellyscale finds titles like one this viewer watched, "Because you watched East of the Orchard"); the plate says it in full. Picks never include a title the viewer has a place in. Its last card, Show other picks, shows eight others at once, and focus moves to the first of them | Select on the last card | Show other picks under the row |
| B8 | **Highly rated, not watched yet** appears only when the files beside the titles carry scores. Each card gives its score ("Score 8.4"); the plate says where it came from | — | — |
| B9 | **A row with nothing to show hides itself,** except Continue watching, which says "Nothing to continue yet" | — | — |
| B10 | **Up from the first row reaches the top bar,** on the current tab. Back from anywhere scrolls to the top and focuses the top bar; a second Back leaves Octave (Android TV's rule). While a trailer plays in the plate, the first Back only stops it (B19) | Up; Back, Back | System Back leaves |
| B11 | **Change Home** after the last row opens the editor (B12), once jellyscale keeps a viewer's rows | Select | A button under the last row |
| B12 | **The editor.** It opens on Recently added, the first row that can change (Continue watching can't be switched off or moved, so it isn't focusable); opened from a card's menu, it opens on that card's row. Select switches a row on or off, at once, and the map changes with it. With 10 rows on Home, switching another on says "Home holds 10 rows. Switch one off to add another." Back returns to where the editor was opened, with focus where it was | Select | The switch |
| B13 | **Moving a row.** Right reaches Move; Select lifts the row; Up and Down move it; Select puts it down; Back puts it back where it was | Right, Select, Up or Down, Select | Drag by the handle, or Move up and Move down |
| B14 | **A filter that can't show** names something the server no longer has, such as a removed genre. It stays in the list, can't be switched on, and says why and where to fix it. A filter that finds nothing today just stays hidden on Home | Focusable; Select does nothing | The switch is disabled |
| B15 | **Making a row.** Filters become rows where filtering is easiest: on the web, in the save dialog (name, quick filter or Home row, and the row's order, including fresh each morning); on a phone, from Films' filter sheet; on the TV, from the filter sheet, named from what is ticked (screen 02 B16) | — | — |
| B16 | **A viewer's rows follow them** to every device, kept by jellyscale. Until it keeps them, there is no Change Home, no editor and no row actions in the card menu, and Home is the same for everyone. Nothing reorders by itself | — | — |
| B17 | **Large text on the TV** ([large text](../foundations.md#larger-text-on-the-tv)). The large preview gives way, and the plate and the row become one: each card is the plate for its title, one per view, its picture beside its whole title, facts and reason, and its note under them; the next card's picture peeks in the margin, and the row's heading gives the focused card's place ("2 of 5"). Left and Right still move one title and Up and Down one row, so every count holds. Focus is the ring on the picture alone. The next row's heading and pictures peek where they fit. A note too long for the screen says "Hold Select for the full description.", and the card menu holds it under its actions. The editor's map gives way, and its list scrolls by whole rows | The D-pad, as above | — |
| B19 | **The trailer in the plate.** A trailer plays by itself only as [motion.md](../motion.md) (What plays by itself) allows: until jellyscale says whether a trailer passed a flashing check, only if the viewer turned "Play trailers by themselves" on (screen 08, B7); after that, by default on a TV, and only a trailer that passed. Where it may, once focus has rested on the card for 3 s, it plays once, without sound, in the frame over its picture. Nothing around it moves or changes size: the words stay, and their last line says "Trailer, without sound. Back stops it". **Back stops it first** and does nothing else; Play/Pause stops it too; Select acts on the card as always. A trailer stopped by Back or Play/Pause, or played to its end, doesn't play by itself again for that title until Home is opened afresh (from another tab, or when Octave starts). Moving focus stops it too, and resting on the title again later starts it from the beginning. When it ends or stops, the picture crossfades back. Never with reduced motion, at large text, while Octave is in the background, or on a TV that can't play it beside Home. **A TV can play it beside Home** when it isn't a low-RAM device (Android's `ActivityManager.isLowRamDevice()`), its decoder for the trailer's format allows two instances at once (`MediaCodecInfo.CodecCapabilities.getMaxSupportedInstances()`), and the memory gates have been shown to hold with a trailer playing on that kind of TV. A title with no trailer keeps its picture | Back stops it first; Play/Pause stops it | No plate, no trailer |
| B18 | **What kind of night?** (Sample until jellyscale serves genres, and until a test on a real collection shows its genre tags make moods feel right.) Below Continue watching, the moods as one row of choices ([components.md](../components.md#mood-choice-sample)), Any mood first and chosen. Choosing a mood shows its rule as one sentence with Adjust after it ("Comedy, family or animation, under 1 h 40 min, for any age. 7 titles fit.", [voice.md](../voice.md#tonights-time)), then the titles that fit, each caption giving its running time and when it ends. Adjust opens the rule's four parts: genres (any of them), length, ages (any age, or an age limit, once jellyscale serves ratings) and Finish by, shared with Films and Shows. They apply only on Show titles. A mood reads only the titles' own facts, never what anyone watched | Left and Right move along the moods without changing anything; Select chooses; Down reaches Adjust, then the titles. Adjust opens a side sheet; Back closes it unchanged | Tap a mood; Adjust opens a bottom sheet |

## Words

| Group | Keys |
|---|---|
| Rows | `heading.continueWatching`, `heading.recentlyAdded`, `heading.pickedForToday`, `heading.highlyRated`, `home.changesEachMorning`, `home.scoresSource` |
| Cards and the plate | `home.trailerPlaying`, `home.plateCardFacts`, `home.pickNotWatched`, `home.pickWatchedIn`, `home.pickBecauseYouWatched`, `format.endsAt`, `home.pickWhyNotWatched`, `home.pickWhyWatchedIn`, `home.ratedWhy`, `home.ratedScore`, `format.minutesLeft`, `format.hoursMinutesLeft`, `format.episodeShort`, `state.newEpisode`, `home.cardPosition`, `details.holdForDescription` |
| Moods | `heading.whatKindOfNight`, `mood.*`, `mood.rule`, `mood.fitCount`, `mood.noneFit`, `action.adjust`, `action.showTitles`, `action.cancel`, `adjust.genres`, `adjust.length`, `adjust.ages`, `filter.finishBy`, `format.endsAt` |
| Actions | `action.resume`, `action.showOtherPicks`, `action.changeHome`, `action.seeAll`, `action.markWatched`, `action.removeFromContinue`, `action.moveRowUp`, `action.moveRowDown`, `action.hideRow`, `action.changeHomeMore` |
| The editor | `heading.homeRows`, `heading.homePreview`, `heading.notOnHome`, `home.rowsOnHome`, `home.builtIn`, `home.yourFilter`, `home.alwaysFirst`, `home.freshEachMorning`, `home.newestFirst`, `home.byTitle`, `home.whenScores`, `home.full`, `home.movingRow`, `home.cantShow`, `action.move`, `action.moveUp`, `action.moveDown`, `state.on`, `state.off` |
| Messages | `empty.continueTitle`, `empty.continueBody`, `error.loadContinue`, `toast.markedWatched`, `toast.removedFromContinue`, `toast.clearedPlace` |
| Reasons | `server-failure`, `no-answer` ([reasons.en.json](../../../shared/words/reasons.en.json)): working names until jellyscale's new contract publishes its own |

New words: `home.trailerPlaying` "Trailer, without sound. Back stops it"; `home.plateCardFacts` "{year}, {runningTime}" (the frame's title card, proposed).

## What jellyscale must give

- What [the title menu](../title-menu.md#what-jellyscale-must-give) needs.
- Continue watching, with each show's next episode, newest first and the same on every device; and taking a title off it while keeping the place.
- Recently added: Films and Shows sorted by when titles were added, a show placed by its newest episode.
- Posters served without a sign-in, and 16:9 pictures and notes. Without a 16:9 picture, the wide cards and the plate's frame show the poster whole ([foundations.md](../foundations.md) §6).
- Each picture named by its kind (poster, wide picture, an episode's still), with its absence stated, and more than one wide picture where the files have them, so the frame can show one that isn't the card's; each offered near the size it is drawn.
- An episode's own still and name, and, for a film, a chapter picture at or before the viewer's place through the short-lived links that pictures made from a film use.
- A title's trailer, at a small size for the frame, through the same short-lived links as the film.
- A viewer's Home rows, each built in or a saved filter, the same on every device.
- Picked for today, each title with its reason. Octave doesn't pick it on the device.
- Running times, for "ends at" and the moods' length and Finish by.
- For the moods: each title's genres, filtering by any of several genres, and age ratings, for the ages part. Until then the moods are Sample.
- Review scores with their source.
- Whether a saved filter can still be answered, and what it names that the server no longer has.

## Accessibility

- Each row is a list with its heading as its name; each card's name joins the title, its meta and the time left ("Saltmarsh Radio, season 2, episode 4, 38 minutes left").
- The plate is not focusable; screen readers get the same facts from the focused card. The frame's picture and trailer are decoration: they have no name and nothing is announced when a trailer starts or stops.
- A trailer never plays with reduced motion, and never one that failed a flashing check. Until jellyscale says which trailers passed, none plays unless the viewer turns the setting on, and its help says Octave can't check them for flashing yet. Back stops one first.
- The moods are a group of toggle buttons named "What kind of night?", one pressed at a time, each reading its state; the rule's sentence and its count are announced when they change.
- The editor's rows read their number, name, kind and state ("3, Picked for today, built in, fresh each morning, on"). Moving announces the new place.
- On the web, every drag has Move up and Move down beside it (WCAG 2.5.7).
- At 200% text on phones and the web, captions wrap to more lines and the lead's note moves under its picture; titles break only between words, hyphenating a word too long for its line; nothing is cut. The TV follows B17.
- With reduced motion, the plate changes without a crossfade.
