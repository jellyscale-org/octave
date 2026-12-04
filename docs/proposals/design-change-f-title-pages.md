# Proposal: design change F, a film's page and a show's page on the TV

**Platform: Android TV**, in shared text: screens 03, 04 and 07, components, foundations, motion, voice, tokens and words. Every change here is the TV's. Phones and the web keep their layouts, Tonight and their words until the web session replaces them in its own proposal.

**Status:** approved (octave#545), except how Stop after shows its times (the time left beside the finish time, and whether it becomes a switch), which is not settled. It changes nothing in the shared text until it merges. The TV's own rules are in `docs/design/tv/browse.md`, "A film's page" and "A show's page".

## What is wrong or missing

Tried on a TV (octave#545):

- **The film page is scattered.** Actions sit top left, the note bottom middle and the facts bottom right. A changed audio or subtitle choice shows only in "Before you press play", far from where it is made.
- **The show page splits attention.** Resume is top left, the episodes middle left and the description in a preview far top right.
- **Tonight is confusing.** Its 1, 2 or 3 episodes and a separate Stop after switch read as one control, and its "won't play by itself" line shows while the switch is off.
- **Episodes are named "E4"**, and "Season 2, episode 4" repeats what the highlighted season and row already show.

The shared screens still give the TV the old layouts, the preview, Before you press play, Tonight and "E4".

## What is decided, and what this adds

Decided (octave#545):

- the film page: the description above Resume with clear space between; Resume and its choices in the left column; the action tiles beside it under the picture; the cast with headshots starting below, the full cast one press down; facts that aren't reported hidden; people's photos only through the server;
- show page B: the show and its choices at the left, the episodes with their descriptions at the right;
- one Stop after choice, Off or after 1, 2 or 3 episodes, showing the finish time for the pick;
- on the film page, Trailer, Start over, Mark as watched and More as tiles with an icon over the label, a new filled button kind, Resume or Play staying the one primary; Mark as watched is on the page as well as in More;
- "episode", not "E".

The total watching time left beside the finish time is recorded on octave#545 but not settled here: it is proposed below for approval, and it may become a switch between the finish time and the time left. Its words are kept in one key (`stopAfter.choice`) and the row's lines, so they can change alone.

Added here for approval:

- the film page's play group: Resume, then Audio, Subtitles and Version as rows showing what will play, then the place line and when it ends; a menu beside each row; About one press down;
- the film page's sizes, keys and larger text; the description's More scrolling to About; the headshots taking no focus, as the Person component already says; the round photo and its no-photo circle; the sources line's wording;
- Version shown for a film with more than one version, with the facts the server reports;
- the show's choice rows, each row's More, and the show's More at the end of the seasons' line;
- the season named in the action only when another season is open;
- every key and press count, and the larger-text layouts;
- how a finish time past midnight reads;
- the episode still at 240 px;
- the tile kind's sizes and rules, and three new icons: trailer, start over, and mark as not watched;
- the Stop after row as three lines at a fixed height.

Start over stays on the film page, so the title menu doesn't change.

## The exact new text

Links in the quoted text are written from this proposal; in place, they point to the same files from the edited document.

### Screen 03, `screens/03-seasons-and-episodes.md`

**Commonest tasks.** Replace the table with:

> | Task | Presses | How |
> |---|---|---|
> | Play the next episode | 1 | Select |
> | Play episode 6 of this season | 4 | Right into the list at episode 4, Down twice, Select |
> | Play episode 2 of the next season | 6 | Right, Back to the seasons, Right, Down into the list, Down, Select |
> | Change season from deep in a long season | 3 | Back to the seasons, Right, Down into the new season (B4) |
> | Mark the episode in progress as watched | 5, or 4 holding Select on the row | Right into the list at episode 4, Right to More, Select, Down, Select |
> | Stop after two episodes | 5 | Down to Stop after, Select, Down twice, Select (B19) |
> | Turn subtitles on | 6 | Down three times to Subtitles, Select, Down, Select |

Keep the sentence before the table and the paragraph after it.

**Layout.** Replace the bullet "TV: two columns." and its sub-bullets with:

> - **TV: two columns.**
>   - The left column holds, in this order:
>     - the show's 16:9 picture;
>     - its title (`title`, in Geist Serif) and one meta line (`lead`): seasons and years;
>     - the show's note, at most three lines, ending with More where it is cut ([04](../design/screens/04-title-details.md), B9);
>     - the action, which names the episode it plays, with the time left and when it ends under it;
>     - Stop after (B19), Audio and Subtitles as choice rows, each giving its value.
>   - The right column holds the seasons, ended by the show's More (B16), then the episodes as rows.
>   - There is no preview: each row carries its own description.
>   - A title or note too long for the column narrows the show's picture first.

In the bullet "Tonight,", replace "**Tonight,** once episode running times are served (B17):" with "**Tonight** (phones), once episode running times are served (B17):".

Replace "Each episode row holds:" and its list with:

> - **Each episode row holds:**
>   - the episode's number, as a `numeral` in the display weight, in secondary text;
>   - a 16:9 picture (TV only);
>   - the title in `label` type, at most two lines;
>   - one meta line;
>   - on the TV, its description: two lines at the default size, three above it, and at large text whole or replaced by "Hold Select for the full description.";
>   - a More button.

**States.** Replace the `first-view` and `focus-moved` rows, and add two:

> | `first-view` | Season 2, the viewer's place in it, focus on Resume episode 4 |
> | `focus-moved` | Focus on episode 5, its description on its row |
> | `stop-after` | TV: Stop after set to 2 episodes, its finish time on its row, and "Stops after this one" on episode 5's row |
> | `other-season` | TV: Season 3 open, the action reading "Resume season 2, episode 4" |

**Behaviours.** Replace B2, B4, B7, B13, B14 and B16 with these, and add B19 and B20:

> | B2 | **The action names what it plays.** It reads "Resume S2 E4" with the time left; "Play S1 E1" for a show not started; and "Play S1 E1" with "Watched" for a show watched to the end. The episode is the one jellyscale names as next. On the TV it says "episode": "Resume episode 4", and "Resume season 2, episode 4" while another season is open in the list | Select plays | Tap plays |
> | B4 | **Moving between the parts.** On the TV, Up and Down move along the left column: the note's More where the note is cut, the action, Stop after, Audio and Subtitles. Right from any of them enters the list at the viewer's place (or the first episode), and Left from the list returns to the control left. Up from the list's first row reaches the seasons, and Down from them enters the list. On the seasons, Left and Right move focus at once; Left from the first returns to the left column, and Right from the last reaches the show's More. The list changes once focus rests for `duration.dwell`, with a crossfade (`duration.crossfade`; none with reduced motion). Down from a tab always enters that tab's season: if the list hasn't changed yet, it changes at once, and focus lands on the viewer's place in that season or its first episode; while the season is still loading, Down does nothing. Nothing moves across the screen except what scrolls to keep focus in view ([motion.md](../design/motion.md)) | D-pad | Tap a tab; swipe the list sideways to change season |
> | B7 | **Each row describes itself** on the TV. There is no preview beside the list: a row's number, title, meta line and description are on the row | — | No preview; the More button opens the episode sheet (B9) |
> | B13 | **A long episode title** stops at two lines. The row's accessible name, and the sheet on phones, always carry the whole title; at large text on the TV it is whole on its row | — | — |
> | B14 | **Missing pictures.** A row without a picture keeps the placeholder tone, with no icon and no text on it. A show with no pictures at all gets a type card in the show's picture's place: its title in the display weight on its own dark tint and its initial large behind it | — | — |
> | B16 | **The show's More** opens a menu for the show: Remove from Continue watching while the show is on it, and Mark as watched once the server can mark a whole show. It doesn't show while it would be empty. On the TV it ends the seasons' line, in the rows' column of More buttons; on phones it sits beside the action | Right from the last season; Select opens a side sheet | Tap |
> | B19 | **Stop after (TV).** One choice, Off when the page opens: Off ("Plays on, one episode after another"), or after 1, 2 or 3 episodes, counted from the one the action plays, in the order the player plays them, across seasons, and only as many as are left. Each count gives what is left to watch and when it ends, over where it stops: "2 episodes: 1 h 16 min, ends at 12:36 AM" over "Stops after episode 5" ("Stops after season 3, episode 1" when it stops in another season). The row shows the choice over what is left to watch over when it ends ("2 episodes", "1 h 16 min", "Ends at 12:36 AM"), three lines at a fixed height, and the row of the episode it stops after says "Stops after this one". What is left to watch is the rest of a part-watched episode and the whole of each other ([voice.md](../design/voice.md#tonights-time)). Times move on each minute and show only when every chosen episode's running time is served | A choice row; Select opens its menu beside it, over the list | — |
> | B20 | **What Stop after does (TV).** With Off, the next episode plays after the player's countdown (screen 07, B13 and B14). With a count, the player says "Stops after episode 5" on its band, plays to the end of that episode, shows no countdown and returns here, focused on the action (screen 07, B15). The stop lasts until that episode ends, the viewer changes it, or Octave closes, and is kept on this device only | — | — |

In B17, replace "**Tonight.**" with "**Tonight** (phones).", and its TV cell "Drawn by the TV supplement" with "— (the TV has Stop after, B19)". In B18, replace its TV cell "Select" with "— (B19)".

**Words.** Add a row after Tonight:

> | Stop after (TV) | `heading.stopAfter`, `stopAfter.off`, `stopAfter.playsOn`, `stopAfter.offHelp`, `stopAfter.choice`, `format.episodeCount`, `format.duration`, `stopAfter.thisOne`, `player.stopsAfterEpisode`, `player.stopsAfterSeasonEpisode`, `player.endsAt` |

In the Actions row, add `action.resumeEpisodeNumber`, `action.playEpisodeNumber`, `action.resumeSeasonEpisodeNumber` and `action.playSeasonEpisodeNumber`.

**What jellyscale must give.** In the paragraph after the list, replace "has no note in the preview" with "has no description on its row".

**Accessibility.** Replace "Each row's accessible name reads "4, Night Shift, 38 minutes left, ends at 23:14, you stopped here"." with:

> - Each row's accessible name reads "4, Night Shift, 38 minutes left, ends at 23:14, you stopped here", followed on the TV by its description.

Replace "Tonight's choices are a group of radio buttons named "Tonight"; its sentence is announced when it changes." with:

> On phones, Tonight's choices are a group of radio buttons named "Tonight"; its sentence is announced when it changes. On the TV, Stop after is a menu button named with its value ("Stop after, 2 episodes, 1 hour 16 minutes, ends at 12:36 AM"), and its choices are radio items, each read with where it stops.

Replace the bullet "On the TV at large text" with its sub-bullets and the sentence "The press counts hold." with:

> - On the TV at [large text](../design/foundations.md#larger-text-on-the-tv): the page is one column and the show's picture gives way; every title is whole. Episode pictures may give way where the words need their room.
>   - The title, the note and the left column's controls come first. Down from Subtitles reaches the seasons, and the list follows them.
>   - Each row's description is whole, or replaced by "Hold Select for the full description." and read whole in the episode menu (B9), which holds it under its actions.
>   - Once focus is in the list, the column scrolls away and the seasons stay above it.
>
>   Right no longer enters the list, so three counts change: episode 6 of this season takes 8, episode 2 of the next season 8, and marking the episode in progress 9. The rest hold.

### Screen 04, `screens/04-title-details.md`

**What it is for.** Replace "an episode's details live in its preview and its sheet there" with "an episode's details live on its row and in its menu there".

**Commonest tasks.** Replace the table and the paragraph after it with:

> | Task | Presses | How |
> |---|---|---|
> | Resume | 1 | Select |
> | Turn English subtitles on | 5 | Down twice to Subtitles, Select, Down, Select |
> | Change the audio to the next track | 4 | Down to Audio, Select, Down, Select |
> | Choose another version | 6 | Down three times to Version, Select, Down, Select |
> | Watch the trailer | 2 | Right to the tiles, Select |
> | Start over | 3 | Right twice, Select |
> | Mark as watched | 4 | Right three times, Select |
> | Remove from Continue watching | 6 | Right four times to More, Select, Select |
> | Clear your place | 10 | Right four times to More, Select, Down twice, Select, then Down, Select to confirm |
> | Read the whole description, the cast and the facts | 2 | Up to the description's More, Select; or Right, Down |
>
> A film with one version has no Version row. Until jellyscale serves trailers, Trailer doesn't appear, and every tile after it is one Right closer. Where the server can't keep your place when marking, a film where you have one has no Mark as watched, as a tile or in More: More is one Right closer, and Clear your place one Down closer.

**Layout.** Replace the bullet "TV: the words make room for the picture." and its sub-bullets with:

> - **TV: the description above Resume, the tiles beside it.**
>   - **The column** at the left holds, in this order:
>     - the title (`title`, in Geist Serif and the display text colour; a long one set smaller is in the display weight, [foundations.md](../design/foundations.md) §3);
>     - the fact line: year, running time and genre, then the age rating in an outlined box, each only where jellyscale reports it;
>     - the description, in `body` and the text colour, about 50 characters a line, at most four lines (two with a long title), ending with More where it is cut;
>     - clear space, then **the play group**, on the raised tone: Resume from 1:16:00 (or Play); then Audio, Subtitles and Version as choice rows, each giving the value that will play; then the place line with the time left and when it ends ("1 h 12 min left, ends at 10:52 PM").
>   - **The picture**, 16:9 at the top right inside the safe area: whole, never cropped, and covered only while a menu the viewer opened is up (B13).
>   - **The tiles**, under the picture beside the play group: Trailer, Start over, Mark as watched (Mark as not watched on a watched film) and More ([components](../design/components.md#button), tile), each present only where it applies.
>   - **Below**, starting at the foot of the screen: the people in the film once jellyscale serves them (B17), or else the facts.
>   - **About**, one press down: every person, the whole description, and the facts. The facts are Genre and Age rating once served, the original title where it differs, and the audio and the subtitles in the file ("None in this file" when it has none).
>   - The TV has no "Before you press play": what will play is in the play group, and the facts are in About.

In the bullet "More like this", add: "On the TV, until it is designed otherwise, it follows About, reached with Down from About's last line."

In the bullet "Below the note", replace "**Below the note** are the people in the film" with "**Below the note** (on the TV, below the actions and whole in About) are the people in the film".

**States.** Add:

> | `choice-open` | TV: Subtitles' menu open beside its row, the value in use checked and focused |
> | `about` | TV: About focused as one reading block: the people, the whole description, the facts |
> | `no-photo` | TV: two people without photos among the cast, shown by their initials |
> | `not-reported` | TV: a film with no genre, age rating, cast or second version: the fact line, the tiles and About show only what is reported |

**Behaviours.** Replace B4 and B13 with:

> | B4 | **Moving on the TV.** Up and Down move along the column: the description's More where the description is cut, Resume, then the choice rows. Right from Resume or a choice row reaches the tiles, along which Left and Right move; Left from the first tile returns to the control left. Down from the last choice row or from the tiles reaches About. Up from a tile does nothing, because the picture isn't focusable. Focus is the rose ring and nothing scales. Start over appears only when there is a place | D-pad | — |
> | B13 | **On the TV, Audio, Subtitles and Version** are rows showing the value that will play. Select opens a menu beside its row, over the picture or the tiles, on the value in use; choosing closes it and the row shows the new value, and Back closes it unchanged. Version shows for a film with more than one version, each with the facts the server reports; how each would play here is added once jellyscale serves it. **On phones,** Subtitles and audio opens the player's overlay (screen 07, B6) before playback, and Before you press play shows the result: "Audio: English 5.1, original. Subtitles: Off." Both read the viewer's languages and this film's remembered pick, the same ones the player uses | Select opens the row's menu | A bottom sheet |

Replace B9 with:

> | B9 | **A long description.** On the TV it sits above Resume and stops at four lines (two with a title past one line), ending with an underlined More, which takes focus with the rose ring; selecting it scrolls to About, focused at the whole description (B4). On a phone it stops at three lines and ends with an underlined More, which expands it in place. A description that fits has no More. A show's note on the TV keeps its own rule: its More opens the whole note in a side sheet (screen 03) | Up from Resume reaches More; Select scrolls to About | Tap More |

Add:

> | B16 | **Mark as watched (TV)** is a tile on the page as well as in More. It marks at once, shows "Marked as watched." for `duration.linger` ([components.md](../design/components.md), Toast), and becomes Mark as not watched, which undoes it; focus stays on it. It shows where the title menu would offer it (B7) | Select | — |
> | B17 | **The people (TV).** Each person is a round photo with the name and role under it, in the server's order; a person credited twice shows once, with both roles. A person without a photo shows their initials on the placeholder tone ([components.md](../design/components.md), Person). Photos come only from the signed-in server. No photo takes focus: there is no person page, so selecting one would do nothing; every person is read in About | — | — |
> | B18 | **Facts that aren't reported are hidden (TV).** The fact line, the tiles, the people and About show only what jellyscale reports: no "Unknown", no empty label and no placeholder. "Unknown" belongs to the player's info sheet | — | — |

**What jellyscale must give.** Replace "For Picture, before play: how the film will play on this device." with "For Picture and Version, before play: how each version would play on this device." Add: "Each person once, with every role, and their photo from the server itself."

**Words.** In the Actions row add `settings.version`. In the Facts row add `details.aboutFilm`, `details.audioInFilm`, `details.subtitlesInFilm`, `details.sourcesNote`, `heading.castAndCrew`, `a11y.ageRating` and `a11y.personNoPhoto`; `details.genre` and `details.ageRating` move from the Sample row once jellyscale serves them.

**Accessibility.** Replace "Before you press play is a description list under its heading: "Audio, English 5.1, original"." with:

> - On the TV the tiles are buttons named by their labels; their icons are decorative. The age rating's box is named "Age rating 12".
> - On phones, Before you press play is a description list under its heading: "Audio, English 5.1, original". On the TV each choice row is a menu button named with its value ("Audio, English 5.1, original"), and About is a description list under its heading, each person read as "Ingrid Hale, Maren Voss", or "Ama Owusu, Kari, no photo".

Replace the four sub-bullets under "On the TV at large text" ("The title takes the width…" to "People, once served, follow the facts and are read with them."), and the sentence "The press counts hold." after them, with:

> - The page is one column: the title, the fact line, and the description at about 50 characters a line.
> - The description shows the whole lines that leave Resume on the first screen, with a chevron where more follow. Up from Resume reads it as one block; Up and Down scroll it by whole lines; Down from its last line, or Back, returns to Resume.
> - Clear space, then the play group, its choice rows wrapping their values under their names; a row's menu opens beside it, each choice whole.
> - The tiles follow in one row under the group, and Down from the last choice row reaches them. The people and About follow.
>
> The tiles are below the group, so their counts grow: the trailer 5, Start over 6, Mark as watched 7, Remove from Continue watching 9, Clear your place 13, About 5 Downs.

### Screen 07, `screens/07-player.md`

In the band, replace ""Stops after E5" when the viewer set it on the show's page (screen 03, B18)" with:

> "Stops after E5" when the viewer set it on the show's page (screen 03, B18); on the TV, "Stops after episode 5", or "Stops after season 3, episode 1" (B20)

### Components, `components.md`

**Button.** Add to Kinds:

> - tile: an icon over its label, on the control tone (`sys.color.surface.control`, the secondary button's fill and text, without its border), with small corners. The words are always under the icon, up to two lines, whole at large text. On the TV at least 120 px tall; tiles in a row share its width, 24 px apart. Never the primary; Resume or Play stays the one primary button. Used on a film's page on the TV, under the picture beside the play group (Trailer, Start over, Mark as watched, More).

In Parts, replace "optionally an icon before it" with "optionally an icon before it, or above it on a tile".

**Person.** Replace Parts and Used on with:

> - **Parts:** a person's photo from the signed-in server, with the name and role beneath it. On the TV the photo is round; a person credited twice shows once, with both roles.
> - **Used on:** a film's page: on the TV starting below the actions and whole in About, elsewhere below the note; not a show's page.

In States, add "loading (the placeholder tone in the photo's place)".

**List row.** Replace the Episode row bullet with these two:

> - **Choice row (TV):** a name and the value in use, with a down chevron; Select opens its menu (Sheet and scrim, menu at its control). Its value can take more lines at a fixed height, so choosing never moves what follows ("2 episodes", "1 h 16 min", "Ends at 12:36 AM").
> - **Episode row:** the episode's number as a numeral, a 16:9 still (TV; the web drops it in a narrow window), the title, one meta line, on the TV its description, and a More button. It is as tall as its still or its words, whichever is taller.

**Sheet and scrim, Kinds.** Add after "centred overlay on the TV (Subtitles and audio);":

> - menu at its control (TV): beside its control, over the picture or a list and never over the words of its own column, with the scrim over the rest of the page.

In **Used on**, add "a title page's choice rows (TV)".

**Band.** Replace ""Stops after E5" when the viewer set it" with ""Stops after E5" when the viewer set it (on the TV, "Stops after episode 5")".

**Facts list.** Replace the sentence that begins "On a film's page it is "Before you press play"" with:

> On a film's page on phones it is "Before you press play" ([screen 04](../design/screens/04-title-details.md)): Ends at, Audio, Subtitles, Original title, and, once served, Picture, Genre and Age rating. On the TV it is About's facts: Genre and Age rating once served, Original title, and the audio and the subtitles in the file, then the sources line. A fact the server doesn't report is left out, never shown as "Unknown", which is the info sheet's.

### Foundations, `foundations.md`

**Larger text on the TV.** In "At large text no word or function is lost; only pictures and previews give way", replace "and a show page's preview and, where the words need their room, its episode pictures" with "and a show page's picture and, where the words need their room, its episode pictures".

**§6, Artwork.** In the Wide picture row, replace "larger on a film's page, two-thirds of the width" with "larger on a film's page (1024 by 576 on the TV)".

**§7, Icons.** In "The set", after "film and show", add ", and on the TV's film page trailer, start over and mark as not watched (mark as watched uses check)". In "Words beside them", add at the end: "A tile's word is under its icon."

The three icons, for the web session to draw into `shared/brand/icons/` on the same grid and stroke:

| File | Shows |
|---|---|
| `trailer.svg` | A rounded frame with a small play triangle inside it |
| `start-over.svg` | Going back to the beginning: a bar at the left with a triangle pointing to it |
| `mark-not-watched.svg` | The check, struck through by a diagonal line |

### Motion, `motion.md`

In the table of durations, replace the `duration.crossfade` row's "A plate, a show's preview or a season's episodes changing" with "A plate or a season's episodes changing".

### Voice, `voice.md`

**Formats.** Add after "Episode, where there is room":

> | Episode, on the TV, where its season already shows | "episode" and its number | Resume episode 4 |
> | Episode, on the TV, where another season shows | "season", its number, "episode" and its number | Resume season 2, episode 4 |

In "When it ends", add to the Format cell "Past midnight it is the clock time alone, in the device's format, with no date and no "tomorrow": every end Octave shows is less than a day away", and to the Example cell "; ends at 00:36; ends at 12:36 AM".

**Tonight's time.** At the end of "Finish by", add: "A time past midnight reads as the clock time alone ("Finish by 12:00 AM")." After "Ends at", add:

> - **Stop after's time (TV)** is what is left to watch of the chosen episodes: the rest of a part-watched episode and the whole of each other, summed exactly and rounded once, only for display, as a running time. Its end is now plus that sum, worked out again each minute.

### Tokens, `shared/tokens/form-factor/tv.tokens.json`

| Token | Today | Proposed | Description |
|---|---|---|---|
| `sys.size.thumb-width` | 160 | 240 | "An episode row's 16:9 still (240 × 135), beside its two-line description." |

`sys.size.row-height` (118) stays the least height of a row.

### Words, `shared/words/vocabulary.en.json`

**Add:**

| Key | Text |
|---|---|
| `heading.stopAfter` | "Stop after" |
| `stopAfter.off` | "Off" |
| `stopAfter.playsOn` | "Plays on" |
| `stopAfter.offHelp` | "Plays on, one episode after another" |
| `stopAfter.choice` | "{episodes}: {length}, ends at {time}" |
| `stopAfter.thisOne` | "Stops after this one" |
| `player.stopsAfterEpisode` | "Stops after episode {episode}" |
| `player.stopsAfterSeasonEpisode` | "Stops after season {season}, episode {episode}" |
| `action.resumeEpisodeNumber` | "Resume episode {episode}" |
| `action.playEpisodeNumber` | "Play episode {episode}" |
| `action.resumeSeasonEpisodeNumber` | "Resume season {season}, episode {episode}" |
| `action.playSeasonEpisodeNumber` | "Play season {season}, episode {episode}" |
| `heading.castAndCrew` | "Cast and crew" |
| `details.genre` | "Genre" |
| `details.ageRating` | "Age rating" |
| `a11y.ageRating` | "Age rating {rating}" |
| `details.sourcesNote` | "Facts and pictures come from your server, which may take them from TMDB." Proposed wording only: who credits TMDB, and where, is the owner's decision |
| `details.aboutFilm` | "About this film" |
| `details.audioInFilm` | "Audio in this film" |
| `details.subtitlesInFilm` | "Subtitles in this film" |

**Reuse:**

- `format.episodeCount` ("2 episodes") for each Stop after count, and as `{episodes}` in `stopAfter.choice`;
- `format.duration` ("1 h 16 min") and `player.endsAt` ("Ends at {time}") under the Stop after row's choice;
- `player.stopsAfterEpisode` and `player.stopsAfterSeasonEpisode` under each count in the menu;
- `action.markWatched` and `action.markNotWatched` on the tile;
- `settings.version` ("Version") for the Version row;
- `details.endsAt` with `details.fromYourPlace` or `details.ifYouStartNow` for the play group's last line.

**Keep:** `heading.tonight` and `tonight.*`, `player.stopsAfter`, `heading.beforeYouPlay`, `details.languagesSummary` and `details.picture`, which phones and the web use until the web session replaces them.

## What it affects

- **The TV:** the film page and the show page as `tv/browse.md` gives them; the player's band (`tv/player.md`, T6); a film's page no longer opens Subtitles and audio as an overlay (`tv/player.md`, L6). The TV's built pages (held unmerged) are rebuilt.
- **Phones and the web:** nothing changes; every sentence they use stays. The tile kind and the three icons are there for the web session to use; it draws the icons, as it owns `shared/`. B2's TV wording and the new keys are there for them when the web session wants them.
- **Design change G** rewrites the Plate component, which still names a show's preview; the two can merge in either order.
- **No change:** the title menu (`title-menu.md`) keeps its order.

## Unproven

- Whether a menu beside its row is found as easily as a side sheet. It is not one of Android TV's [layout templates](https://developer.android.com/design/ui/tv/guides/styles/layouts), which list overlays from the left, right, centre and bottom; only testing on a TV can say.
- Whether choosing audio and subtitles before Play, rather than in the player, helps viewers; no study was found.
- Whether the show's More at the end of the seasons' line is read as the show's and not the season's.
- Android TV's [list guidance](https://developer.android.com/design/ui/tv/guides/components/lists) says to avoid buttons inside list items. Each row keeps its More so nothing needs holding Select (the TV's rule G7).
