# 03 Seasons and episodes

**What it is for.** A show's page answers two questions: what do I watch next, and which episode is which. jellyscale keeps one place per person and title, and works out each show's next episode. This page puts that next episode one press away and lists every episode the viewer may see.

**The web** has its own layout and controls: [Title pages on the web](../web/titles.md). This file's layout and input are the TV's and phones'.

## Commonest tasks

On the TV, with Season 2 open at the viewer's place, episode 4, from the page's opening focus on the action. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Play the next episode | 1 | Select |
| Play episode 6 of this season | 5 | Down twice into the list at episode 4, Down twice, Select |
| Play episode 2 of the next season | 5 | Down, Right, Down into the list, Down, Select |
| Change season from deep in a long season | 3 | Back to the seasons, Right, Down into the new season (B4) |
| Mark the episode in progress as watched | 6, or 5 holding Select on the row | Down twice into the list at episode 4, Right to More, Select, Down, Select |
| Watch two episodes tonight and stop after them | Drawn by the TV supplement | Tonight: 2 episodes, Stop after, then the action (B17) |

Where the server can't keep your place when marking, Mark as watched is absent on the episode in progress, so the last task isn't there. An episode has no Details, and Clear your place comes after Mark as watched, so neither moves it.

## Layout

- **TV: two columns.**
  - The left column holds:
    - the show's title (`title`, in Geist Serif) and one meta line (`lead`): genre, seasons, years;
    - the action, which names the episode it plays, with the time left beside it, and More;
    - the seasons;
    - the episodes as rows.
  - The right column is the **preview**, the plate (`sys.size.plate-width`): a 16:9 picture, then the words for whatever has focus. It is never focusable.
  - The list is the left column, so focus moves down one column only.
  - **This is the only screen where a list sits beside a plate.** Home stacks its collections as rows under the plate.
- **Tonight,** once episode running times are served (B17): under the action, a choice of 1, 2 or 3 episodes, the sentence that says which and when they finish, and "Stop after".
- **Phone: one column.** It holds the back link, the title and meta, the picture, the action as a full-width primary button, Tonight, the show's note, the seasons and the rows. Scrolling pins the show's name and the seasons under the status bar.
- **Each episode row holds:**
  - the episode's number, as a `numeral` in the display weight, in secondary text;
  - a 16:9 picture (TV only);
  - the title in `label` type: one line on the TV, where the preview shows the rest, and two lines elsewhere;
  - one meta line;
  - a More button.
- **The meta line says one thing.** It is one of:
  - "Watched" after a tick;
  - "38 min left, ends at 23:14", with the place line;
  - "New, 54 min" for an episode added since the viewer last watched;
  - the running time.
- **The viewer's place** is the one row with a raised ground (`comp.row.fill-current`), a rose numeral and a rose place line: rose means "here".
- **Margins.** Text and pictures stay inside the TV's 5% margin; only a focused row's fill reaches into it, so the text inside it stays put ([foundations.md](../foundations.md) §4).

## States

| State | Shows |
|---|---|
| `first-view` | Season 2, the viewer's place in it, focus on Resume S2 E4 |
| `focus-moved` | Focus on episode 5; the preview shows it |
| `season-switch` | Focus on Season 3; its episodes are New |
| `episode-menu` | Remove from Continue watching, Mark as watched, Resume, Start over and Clear your place for the viewer's episode |
| `loading` | The title, then placeholders |
| `empty` | A show with one season and nothing to play yet |
| `error` | server-failure while listing a season, with Try again |
| `watched` | A show watched to the end |
| `many-seasons` | 14 seasons and specials: the seasons list, and a very long episode title |
| `no-artwork` | A show with no pictures at all, not yet started |
| Numbers only | Episodes known by number, with no title, note or still; rows read "Episode 4". Pattern: List row, as `no-artwork` |

## Behaviours

| # | What happens | TV remote | Touch |
|---|---|---|---|
| B1 | The page opens on the season of the viewer's place (Season 1 for a show not started) | Focus on the action | The top of the page |
| B2 | **The action names what it plays.** It reads "Resume S2 E4" with the time left; "Play S1 E1" for a show not started; and "Play S1 E1" with "Watched" for a show watched to the end. The episode is the one jellyscale names as next | Select plays | Tap plays |
| B3 | **Seasons.** Up to five seasons are tabs with a rose bar under the selected one, and "6 episodes" beside them on the TV. With more than five, a Season button opens the list of seasons at the selected one, each with its state (Watched, In progress, or its episode count). One season shows no tabs. Specials come last | Side sheet (right overlay); Back closes it unchanged | Bottom sheet |
| B4 | **Moving between the parts.** Down goes from the action to the seasons, then into the list at the viewer's place (or the first episode); Up goes back the same way. On the seasons, Left and Right move focus at once. The list changes once focus rests for `duration.dwell` with a crossfade (`duration.crossfade`; none with reduced motion). Down from a tab always enters that tab's season: if the list hasn't changed yet, it changes at once, and focus lands on the viewer's place in that season or its first episode; while the season is still loading, Down does nothing. Nothing moves across the screen except what scrolls to keep focus in view ([motion.md](../motion.md)) | D-pad | Tap a tab; swipe the list sideways to change season |
| B5 | **The rows' meta line** follows the order in Layout. "New" marks episodes added after the viewer last watched this show, and is a word, never a dot alone | — | — |
| B6 | **The TV list moves a row at a time.** It keeps the next row in view below the focused one, so the viewer always sees where Down goes. Moving focus never waits for pictures | D-pad | The page scrolls |
| B7 | **The preview shows what has focus.** For a row or the action, the episode: its number, title, note, running time and place. For the seasons or a message, the show. It changes once focus rests for `duration.dwell`, so holding Down never makes it flicker. | — | No preview; the More button opens the episode sheet (B9) |
| B8 | **Choosing a row plays that episode**: from the viewer's place for the current one, otherwise from the start. Playing is screen 07 | Select | Tap the row |
| B9 | **The episode menu** is the episode's [title menu](../title-menu.md): Remove from Continue watching, Mark as watched (or Mark as not watched), Resume (or Play), Start over and Clear your place, each where it applies. It opens on its first item; Back closes it with focus back on the row's More button, or on the row when it was opened by holding Select. Marking changes the row at once and shows "Marked as watched." for `duration.linger`, with Undo on touch and the web where the server can restore what changed; on the TV the same menu then offers Mark as not watched ([components.md](../components.md), Toast). On phones the menu is a sheet with the episode's picture and note, so the note is never out of reach | Right from a row reaches its More button; holding Select opens the same menu as a side sheet | The row's More button (48 by 64 target) or a long press |
| B10 | **Loading.** The title shows at once, carried from the card the viewer chose. After `duration.patience`, placeholders in the page's shape appear, without shimmer | — | — |
| B11 | **An empty season** says "No episodes in this season yet" and that episodes appear as soon as they are added. With nothing to play, there is no action; the message takes screen-reader focus, and Back leaves | Back | System Back |
| B12 | **An error** replaces only the list: error.loadEpisodes, then the reason's words (here server-failure, naming the server), and Try again, which takes focus. The action and the seasons still work | Try again focused | Try again |
| B13 | **A long episode title** stops at one line on the TV and two lines elsewhere. The preview, the sheet and the row's accessible name always carry the whole title | — | — |
| B14 | **Missing pictures.** A row without a picture keeps the placeholder tone, with no icon and no text on it. The preview borrows the show's picture. A show with no pictures at all gets a type card: its title in the display weight on its own dark tint and its initial large behind it | — | — |
| B15 | **Back steps out a part at a time.** From inside the list, Back moves focus to the seasons (to the selected tab, or the Season button). A second Back returns to Shows with this show's card focused (screen 02 B1). Changing season costs three presses from anywhere in a long list: Back, Left or Right, Down | Back, then Back | System Back returns to Shows (the list is not a separate step on touch) |
| B16 | **The show's More** sits beside the action and opens a menu for the show: Remove from Continue watching while the show is on it, and Mark as watched once the server can mark a whole show. It doesn't show while it would be empty | Right from the action; Select | Tap |
| B17 | **Tonight.** A choice of 1, 2 or 3 episodes, counted from the one the action plays, in the order the player would play them; only as many as are left. 1 episode is chosen when the page opens. A sentence says which and when they finish, from the viewer's place: "E4 and E5, finished by 23:50". It appears only when every chosen episode's running time is served | Drawn by the TV supplement | Tap |
| B18 | **Stop after.** A switch under Tonight, off when the page opens: "Stop after E5", with "The next episode won't play by itself." under it. When on, the player says "Stops after E5" on its band, plays the chosen episodes, and after the last one shows no countdown and returns here, focused on the action (screen 07, B15). It lasts until that episode ends, the viewer changes it, or Octave closes, and is kept on this device only | Select | Tap |

## Words

| Group | Keys |
|---|---|
| Actions | `action.resumeEpisode`, `action.playEpisode`, `action.startOver`, `action.markWatched`, `action.markNotWatched`, `action.more`, `action.undo` |
| States | `state.watched`, `state.inProgress`, `state.youStoppedHere`, `toast.markedWatched`, `toast.markedNotWatched` |
| Tonight | `heading.tonight`, `tonight.episodeCount`, `tonight.finishedBy`, `tonight.stopAfter`, `tonight.stopAfterHelp`, `format.endsAt`, `format.episodeList` |
| Formats | `format.season`, `format.specials`, `format.seasonEpisode`, `format.episodeUntitled`, `format.newWithDuration`, `format.duration`, `format.episodeCount`, `format.seasonCount` |
| Messages | `heading.seasons`, `empty.seasonTitle`, `empty.seasonBody`, `error.loadEpisodes`, `details.holdForDescription` |
| Reasons | `server-failure` and `not-found` (kind show or episode), from [reasons.en.json](../../../shared/words/reasons.en.json): working names until jellyscale's new contract publishes its own |

## What jellyscale must give

- A show: its seasons in order, each with its number or its kind (specials), its episode count, and whether the viewer has watched all of it or part.
- A season's episodes, each with:
  - its number, title, running time and note, and its show's and season's names;
  - its 16:9 picture, with a placeholder colour;
  - the viewer's place in it, and whether it is played or part-way through;
  - whether it arrived after the viewer last watched the show, for "New".
- The show's next episode for the viewer, with the place in it.
- Marking an episode watched or not watched. Without it, the menu leaves the item out (B9).
- Pictures only from the signed-in server.

An episode without a title, note or picture of its own reads "Episode 4" in its row, has no note in the preview, and its still keeps the placeholder tone (B14).

## Accessibility

- The seasons are a tab list, with each tab's selected state read out. The Season button says "Season 9, 14 seasons and specials".
- Each row's accessible name reads "4, Night Shift, 38 minutes left, ends at 23:14, you stopped here".
- Tonight's choices are a group of radio buttons named "Tonight"; its sentence is announced when it changes. The More button's name is "More for episode 4".
- The place line is a progress bar with its value.
- The episode menu and sheets keep focus inside until closed; nothing behind the scrim can take focus.
- At 200% text, rows grow taller and the meta line wraps; nothing is cut.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): the preview gives way and the seasons and rows take the width; every title is whole. Episode pictures may give way where the words need their room.
  - The focused row's note, number and running time follow it; on the action, the episode it plays is the open row, or, when it is in another season, is named under the action.
  - While focus is on the seasons or a message, the show's note follows them.
  - Once focus is in the list, the title and action scroll away and the seasons stay above it.
  - The episode menu (B9) holds the note under its actions; a note too long for its row is read there.

  The press counts hold.
