# 03 Seasons and episodes

**What it is for.** A show's page answers two questions: what do I watch next, and which episode is which. jellyscale keeps one place per person and title, and works out each show's next episode. This page puts that next episode one press away and lists every episode the viewer may see.

**The web** has its own layout and controls: [Title pages on the web](../web/titles.md). This file's layout and input are the TV's and phones'.

## Commonest tasks

On the TV, with Season 2 open at the viewer's place, episode 4, from the page's opening focus on the action. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Play the next episode | 1 | Select |
| Play episode 6 of this season | 4 | Right into the list at episode 4, Down twice, Select |
| Play episode 2 of the next season | 6 | Right, Back to the seasons, Right, Down into the list, Down, Select |
| Change season from deep in a long season | 3 | Back to the seasons, Right, Down into the new season (B4) |
| Mark the episode in progress as watched | 5, or 4 holding Select on the row | Right into the list at episode 4, Right to More, Select, Down, Select |
| Stop after two episodes | 5 | Down to Stop after, Select, Down twice, Select (B19) |
| Turn subtitles on | 6 | Down three times to Subtitles, Select, Down, Select |

Where the server can't keep your place when marking, Mark as watched is absent on the episode in progress, so the last task isn't there. An episode has no Details, and Clear your place comes after Mark as watched, so neither moves it.

## Layout

- **TV: two columns.**
  - The left column holds, in this order:
    - the show's 16:9 picture;
    - its title (`title`, in Geist Serif) and one meta line (`lead`): seasons and years;
    - the show's note, at most three lines, ending with More where it is cut ([04](04-title-details.md), B9);
    - the action, which names the episode it plays, with the time left and when it ends under it;
    - Stop after (B19), Audio and Subtitles as choice rows, each giving its value.
  - The right column holds the seasons, ended by the show's More (B16), then the episodes as rows.
  - There is no preview: each row carries its own description.
  - A title or note too long for the column narrows the show's picture first.
- **Tonight** (phones), once episode running times are served (B17): under the action, a choice of 1, 2 or 3 episodes, the sentence that says which and when they finish, and "Stop after".
- **Phone: one column.** It holds the back link, the title and meta, the picture, the action as a full-width primary button, Tonight, the show's note, the seasons and the rows. Scrolling pins the show's name and the seasons under the status bar.
- **Each episode row holds:**
  - the episode's number, as a `numeral` in the display weight, in secondary text;
  - a 16:9 picture (TV only);
  - the title in `label` type, at most two lines;
  - one meta line;
  - on the TV, its description: two lines at the default size, three above it, and at large text whole or replaced by "Hold Select for the full description.";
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
| `first-view` | Season 2, the viewer's place in it, focus on Resume episode 4 |
| `focus-moved` | Focus on episode 5, its description on its row |
| `stop-after` | TV: Stop after set to 2 episodes, its finish time on its row, and "Stops after this one" on episode 5's row |
| `other-season` | TV: Season 3 open, the action reading "Resume season 2, episode 4" |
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
| B2 | **The action names what it plays.** It reads "Resume S2 E4" with the time left; "Play S1 E1" for a show not started; and "Play S1 E1" with "Watched" for a show watched to the end. The episode is the one jellyscale names as next. On the TV it says "episode": "Resume episode 4", and "Resume season 2, episode 4" while another season is open in the list | Select plays | Tap plays |
| B3 | **Seasons.** Up to five seasons are tabs with a rose bar under the selected one, and "6 episodes" beside them on the TV. With more than five, a Season button opens the list of seasons at the selected one, each with its state (Watched, In progress, or its episode count). One season shows no tabs. Specials come last | Side sheet (right overlay); Back closes it unchanged | Bottom sheet |
| B4 | **Moving between the parts.** On the TV, Up and Down move along the left column: the note's More where the note is cut, the action, Stop after, Audio and Subtitles. Right from any of them enters the list at the viewer's place (or the first episode), and Left from the list returns to the control left. Up from the list's first row reaches the seasons, and Down from them enters the list. On the seasons, Left and Right move focus at once; Left from the first returns to the left column, and Right from the last reaches the show's More. The list changes once focus rests for `duration.dwell`, with a crossfade (`duration.crossfade`; none with reduced motion). Down from a tab always enters that tab's season: if the list hasn't changed yet, it changes at once, and focus lands on the viewer's place in that season or its first episode; while the season is still loading, Down does nothing. Nothing moves across the screen except what scrolls to keep focus in view ([motion.md](../motion.md)) | D-pad | Tap a tab; swipe the list sideways to change season |
| B5 | **The rows' meta line** follows the order in Layout. "New" marks episodes added after the viewer last watched this show, and is a word, never a dot alone | — | — |
| B6 | **The TV list moves a row at a time.** It keeps the next row in view below the focused one, so the viewer always sees where Down goes. Moving focus never waits for pictures | D-pad | The page scrolls |
| B7 | **Each row describes itself** on the TV. There is no preview beside the list: a row's number, title, meta line and description are on the row | — | No preview; the More button opens the episode sheet (B9) |
| B8 | **Choosing a row plays that episode**: from the viewer's place for the current one, otherwise from the start. Playing is screen 07 | Select | Tap the row |
| B9 | **The episode menu** is the episode's [title menu](../title-menu.md): Remove from Continue watching, Mark as watched (or Mark as not watched), Resume (or Play), Start over and Clear your place, each where it applies. It opens on its first item; Back closes it with focus back on the row's More button, or on the row when it was opened by holding Select. Marking changes the row at once and shows "Marked as watched." for `duration.linger`, with Undo on touch and the web where the server can restore what changed; on the TV the same menu then offers Mark as not watched ([components.md](../components.md), Toast). On phones the menu is a sheet with the episode's picture and note, so the note is never out of reach | Right from a row reaches its More button; holding Select opens the same menu as a side sheet | The row's More button (48 by 64 target) or a long press |
| B10 | **Loading.** The title shows at once, carried from the card the viewer chose. After `duration.patience`, placeholders in the page's shape appear, without shimmer | — | — |
| B11 | **An empty season** says "No episodes in this season yet" and that episodes appear as soon as they are added. With nothing to play, there is no action; the message takes screen-reader focus, and Back leaves | Back | System Back |
| B12 | **An error** replaces only the list: error.loadEpisodes, then the reason's words (here server-failure, naming the server), and Try again, which takes focus. The action and the seasons still work | Try again focused | Try again |
| B13 | **A long episode title** stops at two lines. The row's accessible name, and the sheet on phones, always carry the whole title; at large text on the TV it is whole on its row | — | — |
| B14 | **Missing pictures.** A row without a picture keeps the placeholder tone, with no icon and no text on it. A show with no pictures at all gets a type card in the show's picture's place: its title in the display weight on its own dark tint and its initial large behind it | — | — |
| B15 | **Back steps out a part at a time.** From inside the list, Back moves focus to the seasons (to the selected tab, or the Season button). A second Back returns to Shows with this show's card focused (screen 02 B1). Changing season costs three presses from anywhere in a long list: Back, Left or Right, Down | Back, then Back | System Back returns to Shows (the list is not a separate step on touch) |
| B16 | **The show's More** opens a menu for the show: Remove from Continue watching while the show is on it, and Mark as watched once the server can mark a whole show. It doesn't show while it would be empty. On the TV it ends the seasons' line, in the rows' column of More buttons; on phones it sits beside the action | Right from the last season; Select opens a side sheet | Tap |
| B17 | **Tonight** (phones). A choice of 1, 2 or 3 episodes, counted from the one the action plays, in the order the player would play them; only as many as are left. 1 episode is chosen when the page opens. A sentence says which and when they finish, from the viewer's place: "E4 and E5, finished by 23:50". It appears only when every chosen episode's running time is served | — (the TV has Stop after, B19) | Tap |
| B18 | **Stop after.** A switch under Tonight, off when the page opens: "Stop after E5", with "The next episode won't play by itself." under it. When on, the player says "Stops after E5" on its band, plays the chosen episodes, and after the last one shows no countdown and returns here, focused on the action (screen 07, B15). It lasts until that episode ends, the viewer changes it, or Octave closes, and is kept on this device only | — (B19) | Tap |
| B19 | **Stop after (TV).** One choice, Off when the page opens: Off ("Plays on, one episode after another"), or after 1, 2 or 3 episodes, counted from the one the action plays, in the order the player plays them, across seasons, and only as many as are left. Each count gives what is left to watch and when it ends, over where it stops: "2 episodes: 1 h 16 min, ends at 12:36 AM" over "Stops after episode 5" ("Stops after season 3, episode 1" when it stops in another season). The row shows the choice over what is left to watch over when it ends ("2 episodes", "1 h 16 min", "Ends at 12:36 AM"), three lines at a fixed height, and the row of the episode it stops after says "Stops after this one". What is left to watch is the rest of a part-watched episode and the whole of each other ([voice.md](../voice.md#tonights-time)). Times move on each minute and show only when every chosen episode's running time is served | A choice row; Select opens its menu beside it, over the list | — |
| B20 | **What Stop after does (TV).** With Off, the next episode plays after the player's countdown (screen 07, B13 and B14). With a count, the player says "Stops after episode 5" on its band, plays to the end of that episode, shows no countdown and returns here, focused on the action (screen 07, B15). The stop lasts until that episode ends, the viewer changes it, or Octave closes, and is kept on this device only | — | — |

## Words

| Group | Keys |
|---|---|
| Actions | `action.resumeEpisode`, `action.playEpisode`, `action.startOver`, `action.markWatched`, `action.markNotWatched`, `action.more`, `action.undo`, `action.resumeEpisodeNumber`, `action.playEpisodeNumber`, `action.resumeSeasonEpisodeNumber`, `action.playSeasonEpisodeNumber` |
| States | `state.watched`, `state.inProgress`, `state.youStoppedHere`, `toast.markedWatched`, `toast.markedNotWatched` |
| Tonight | `heading.tonight`, `tonight.episodeCount`, `tonight.finishedBy`, `tonight.stopAfter`, `tonight.stopAfterHelp`, `format.endsAt`, `format.episodeList` |
| Stop after (TV) | `heading.stopAfter`, `stopAfter.off`, `stopAfter.playsOn`, `stopAfter.offHelp`, `stopAfter.choice`, `format.episodeCount`, `format.duration`, `stopAfter.thisOne`, `player.stopsAfterEpisode`, `player.stopsAfterSeasonEpisode`, `player.endsAt` |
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

An episode without a title, note or picture of its own reads "Episode 4" in its row, has no description on its row, and its still keeps the placeholder tone (B14).

## Accessibility

- The seasons are a tab list, with each tab's selected state read out. The Season button says "Season 9, 14 seasons and specials".
- Each row's accessible name reads "4, Night Shift, 38 minutes left, ends at 23:14, you stopped here", followed on the TV by its description.
- On phones, Tonight's choices are a group of radio buttons named "Tonight"; its sentence is announced when it changes. On the TV, Stop after is a menu button named with its value ("Stop after, 2 episodes, 1 hour 16 minutes, ends at 12:36 AM"), and its choices are radio items, each read with where it stops. The More button's name is "More for episode 4".
- The place line is a progress bar with its value.
- The episode menu and sheets keep focus inside until closed; nothing behind the scrim can take focus.
- At 200% text, rows grow taller and the meta line wraps; nothing is cut.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): the page is one column and the show's picture gives way; every title is whole. Episode pictures may give way where the words need their room.
  - The title, the note and the left column's controls come first. Down from Subtitles reaches the seasons, and the list follows them.
  - Each row's description is whole, or replaced by "Hold Select for the full description." and read whole in the episode menu (B9), which holds it under its actions.
  - Once focus is in the list, the column scrolls away and the seasons stay above it.

  Right no longer enters the list, so three counts change: episode 6 of this season takes 8, episode 2 of the next season 8, and marking the episode in progress 9. The rest hold.
