# Browsing on the TV

**Platform: Android TV.** Adds to [Home](../screens/05-home.md), [Films and Shows](../screens/02-films-and-shows.md), [a film's details](../screens/04-title-details.md) and [seasons and episodes](../screens/03-seasons-and-episodes.md). Their rules apply unless a rule here says otherwise; where they differ, the rule here applies on the TV. Focus is [the ring](README.md#focus).

## Rows and captions

Every row of cards on the TV: Home's rows, a mood's titles and More like this.

| # | Rule |
|---|---|
| RC1 | **Every card in the focused row keeps its caption,** wherever the card sits: wholly inside the safe area, wholly on screen but reaching into a side margin, or cut by either edge of the screen. The edge cuts the caption where it cuts the picture. Approved, and kept at the screen's edges although Android TV's quality list asks for no text cut off by them (TV-OV) |
| RC2 | **A caption is drawn once, with its card, and moves with it.** No caption shows, hides, fades or changes because of where its card sits or what has focus. Focus changes only the ring: a focused card's words, their colour and the ground under them stay as they were |
| RC3 | **A type card's words** follow its card, cut by the edge with it; where its slot is too small for its words it shows only its initial, wherever it sits |
| RC4 | **Focus rests only on a card wholly inside the safe area.** Left or Right scrolls the row, in the same step as focus moves, just far enough that the newly focused card is whole inside its inset; the card beyond it is then cut or in the margin, with its caption |
| RC5 | **Rows below the focused one show their pictures only,** with the next row's heading where it fits inside the safe area. When Down or Up makes another row the focused one, its captions arrive with it as it scrolls into place, all at once; the row it leaves loses its captions at once. Nothing is shown or hidden card by card |
| RC6 | **Faster than the dwell,** a held Left or Right moves focus card by card and the row scrolls with it; captions only move. The plate catches up once focus rests ([05](../screens/05-home.md), B4) |
| RC7 | **Captions above the default text size** take up to three lines. Below large text a long title is cut at its end with an ellipsis; the whole title is in the card's name |

## Home's plate

- **PL1. The words in a narrow first column, the picture beside them.** At the default text size:
  - The words start under the top bar at y 142, at the left safe edge, in this order:
    - the title in Geist Bold at `subheading`, up to two lines;
    - what it is, in `body` (for an episode in Continue watching, "Season 2, episode 4: The Night Ferry");
    - the place line with the time left and when it ends;
    - the reason, for a pick;
    - the note in `lead`, in secondary text, held to 768 px (about 45 to 52 characters a line), at most four lines (five above the default size, PL2) and cut at the end of its last.
  - The words' last line is kept for "Trailer, without sound. Back stops it" (05, B19). It is empty while no trailer plays, so nothing moves when one starts.
  - The picture is 16:9, 830 by 467, whole, 50 px after the words' column (x 914 to 1744).
    - Its top is at y 54, level with the tabs; the top bar carries no wordmark (README, N8).
    - Its right edge leaves the account button its column.
  - The plate's foot is the picture's or the words', whichever is lower (y 521 at most at this size). The rows start 32 px under it.
  - Row posters are 198 by 297. Continue watching keeps its wide cards.
  - Below a focused Continue watching row, the next row's heading and about 21 px of its pictures show inside the safe area. Below a focused poster row, nothing shows.
- **PL2. Larger text.**
  - Above the default size the plate takes its words' height, the picture keeping its size and place.
  - The rows' pictures give way first: Continue watching's cards and the row posters shrink to three quarters until the focused row's captions end inside the safe area.
  - The note takes up to five lines. Where the focused row's captions would still pass the safe area with the row's pictures at three quarters, the note gives lines back, to three at least, and the row's pictures take the largest size that then fits. On Home at 115% it keeps all five.
  - Where the last tab would end within 32 px of the picture (a longer translation at 115%), the picture starts under the top bar, at y 142, on that device. The rows then move down by the difference.
- **PL3.** At large text there is no separate plate: each large card carries its title in Geist Serif at `title`, whole, wrapping as it needs, then its facts, reason and note beside its picture ([05](../screens/05-home.md), B17). A title past three lines is set at `subheading` in Geist Bold, still whole. The note is held to about 50 characters a line.
- **PL4.** On a mood choice or Adjust, the plate shows the mood's name in the display weight and how many titles fit ("7 titles fit"), its picture space left as plain ground, not the placeholder tone, so it never reads as a picture still loading. The rule's sentence is the line below the choices, so it isn't repeated.

From Home's opening focus every count of screen 05 holds: Up from the first row still reaches the current tab.

## The moods (Sample)

Shown only once jellyscale serves genres and the dogfood test passes ([05](../screens/05-home.md), B18). Second on Home, below Continue watching.

- **MO1. One block, three lines:** the heading "What kind of night?" and the choices (Any mood, then the five moods, whole chips only, QF3); the rule's sentence with Adjust, a quiet button, after it; the titles that fit. With Any mood chosen, the block holds only its heading and choices.
- **MO2. As focus goes down the block,** the line with focus sits under the plate, and the lines above it scroll away, but the sentence: on the titles, the sentence stays above them as their heading.

| # | From | Up | Down | Left, Right | Select | Back |
|---|---|---|---|---|---|---|
| MO3 | A mood choice | Continue watching | Adjust; with Any mood chosen, the next row | Along the choices, changing nothing; at the ends, — | Chooses it; focus stays | Top bar, as from any row |
| MO4 | Adjust | The chosen mood | The titles' first card, or last focused | — | Opens the Adjust sheet | As MO3 |
| MO5 | A mood's title | Adjust | The next row | Along the titles | The title's page | As MO3 |

- **MO6. The Adjust sheet** is a side sheet headed with the mood's name. It holds four setting rows, each with its value: Genres ("Comedy, family or animation"), Length ("Under 1 h 40 min"), Ages ("Any age"), Finish by ("any time"); then "Show 7 titles" (the primary), pinned at its foot. It opens on Genres.
- **MO7.** Select on a row shows its choices in the sheet, on the one in use: Genres as ticks, which combine; Length, Ages and Finish by as single choices. Select on a single choice chooses it and returns to the four rows, focus on that row. In Genres, Select ticks or unticks, and Back returns to the four rows, focus on Genres. The count on the primary follows each change.
- **MO8.** "Show 7 titles" applies the rule and closes the sheet, focus on the titles' first card. Back from the four rows closes the sheet unchanged, focus on Adjust. With nothing fitting, the primary reads "No titles fit" and does nothing; it stays focusable and says why.
- **MO9.** Finish by is the same choice as on Films and Shows ([voice.md](../voice.md#tonights-time)); changing it here changes it there.

With the moods row on Home, every count that passes it takes one Down more ([05](../screens/05-home.md)): open the newest in Recently added 3, not 2. See what fits a mood: 3 (Down, Right, Select). Change a mood's length and show its titles: 13 (Down, Right, Select, Down, Select; then Down, Select, Down, Select, Down three times, Select).

## Films and Shows

- **QF1. Quick filters keep their width.** Every chip has room for its check: unchosen, that room is split either side of its label, so choosing one moves nothing on the row. Finish by is as wide as its longest label. The same holds for mood choices.
- **QF2.** Select on a toggle applies it at once; focus stays on the chip, and the grid below changes. Down then reaches the grid's first card (G3).
- **QF3. Whole chips only.** A line of chips (quick filters, mood choices) shows only the chips that fit whole inside the safe area. Where more follow, the `next` icon in secondary text ends the line, inside the safe area; it takes no focus. Right from the last chip shown scrolls the line by whole chips until the next one is whole, and focus moves to it. Its words stay 24 px or more.
- **QF4.** While Finish by is set, a card's meta line takes two lines, breaking after its comma ("1 h 32 min," then "ends at 23:14"), so when it ends is never cut.

### Finish by

- **FB1.** Select on Finish by opens a side sheet headed "Finish by": "Any time", then five times half an hour apart ([voice.md](../voice.md#tonights-time)), each a row with a check on the one in use. It opens on that one.
- **FB2.** Select chooses the time and closes the sheet; focus returns to Finish by, which now reads "Finish by 23:30" with its check, and each card's meta line gives the running time and when it ends ("1 h 32 min, ends at 23:14"). Choosing "Any time" takes it off.
- **FB3.** Back closes the sheet unchanged, focus on Finish by.
- **FB4.** A time that passes while the sheet is open leaves the list at the next minute; one in use that passes returns to "Any time" and the grid follows, focus staying where it is (G4).

From the grid's first title, only what finishes by the first time offered: 7 (Up, Right three times to Finish by, Select, Down, Select), as screen 02 counts. The third time: 9.

### The plate on Films and Shows

- **LP1. Home's plate above the grid.**
  - The same plate as Home (PL1): the words at the left, the 830 by 467 picture at x 914 and y 54, its right edge level with the grid's last poster.
  - The grid starts 32 px under the plate's foot (y 553).
  - The words are a summary line (LP2), the title, its facts ("2019, 1 h 54 min", with Finish by "2020, 1 h 41 min, ends at 11:21 PM") and the note, with the trailer's line kept last.
- **LP2. A summary line instead of the filter line.**
  - While focus is in the grid, the filter line, the count and Sort give way to one line of secondary text heading the words.
  - It reads "39 films. Sort: Title, A to Z", or with filters on, "Not watched yet and Finish by 12:00 AM. 6 of 39 films. Sort: Title, A to Z": the filters in use by their chips' names, joined as a list ([voice.md](../voice.md), Lists), then the count, then the order.
- **LP3. Up from the first row.**
  - Up brings the filter line back under the top bar, with focus on the first filter in use, or All (02, B14).
  - While focus is on the line, the plate shows no title and its picture's place is plain ground, as Home's plate does for an action.
  - The count and Sort end the line; Right from the last chip reaches Sort.
  - Down returns to the card left, and the plate comes back.
  - Up from the line reaches the current tab (F2).
- **LP4. The grid.**
  - Seven posters across, 210 by 315, from x 96 to x 1744, evenly spaced (about 30 px).
  - The letter index keeps its column at x 1784, from y 142 beside the picture and the grid (F5).
  - One row shows; the next doesn't peek.
- **LP5. A trailer** plays in the plate's picture exactly as in Home's (05, B19), under "Play trailers by themselves". Back stops it first; with nothing playing, Back goes to the top bar (02, B19).
- **LP6. Room.**
  - At the default size, with a two-line title and Finish by (QF4), the focused row's captions end at y 1012.
  - Above the default size, PL2 applies. Measured at 115% with a long note:
    - without Finish by, five lines don't fit even with 158 px posters (the captions would end at y 1046), so the note keeps four: the plate's foot is at y 565, the grid at y 597, and the posters, 200 by 300, end their captions at y 1022;
    - with Finish by and a two-line title, the note keeps three: the plate's foot is the picture's (y 521), the grid at y 553, and the posters, 158 by 237, end their captions at y 1026, the safe area's foot. Smaller posters don't help: their captions wrap onto more lines.
- **LP7. Shows.** The plate's facts give the seasons and years, and "New episode" where jellyscale marks one. With Finish by, the time counts the show's next episode ([voice.md](../voice.md#tonights-time)).
- **LP8. Large text.**
  - From 130% there is no plate. Each title takes a line: its poster, then its title, facts and note, whole, beside it, the note held to about 50 characters a line.
  - The filters and Sort wrap above the first title, and scroll away once the focused title no longer fits under them. Up from the first title brings them back.
  - Down and Up move a title at a time, and Right from any title enters the letters (F5, F7), so the films under M take 14: Right, Down twelve times, Select.

From the grid's first title, with seven across:
- jump to the films under M, sorted by title: 20 (Right seven times, the last entering the letters, then Down twelve times, Select);
- only what isn't watched yet: 3 (Up, Right, Select);
- only what finishes by the first time offered: 7 (Up, Right three times to Finish by, Select, Down, Select).

## A film's page

- **FP1. One column beside the picture.** At the left, from y 54, 528 px wide:
  - the title (`title`, as screen 04);
  - the year and running time, the place line and the time left, on one line;
  - the play group (FP2);
  - the tiles: Trailer, Start over, Mark as watched and More (FP6);
  - the note: three lines, four above the default size, then More (04, B9).

  The 16:9 picture, 1152 by 648, sits at the top right (x 672, y 54), whole. "Before you press play" is not on the TV's page: its facts are in the play group and in About (FP8).
- **FP2. The play group.** On the raised tone, with large corners:
  - Resume or Play, the page's primary, the group's full width;
  - Audio, Subtitles and Version as choice rows, each giving its name and the value that will play, with a down chevron;
  - "Ends at 10:52 PM, from your place", or "if you start now", which moves on each minute.

  Version shows for a film with more than one version, each with the facts the server reports; how each would play here is added once jellyscale serves it (README, V1). Audio says "None in this file" where the file has none; Subtitles "Off" or "None in this file".

| # | From | Up | Down | Left | Right | Select | Back |
|---|---|---|---|---|---|---|---|
| FP3 | Resume or Play | — | Audio | — | — | Plays (04, B2) | Leaves the page (04, B14) |
| FP4 | A choice row | The row above, or Resume | The row below; from the last, Trailer | — | — | Opens its menu (FP7) | Leaves the page |
| FP5 | A tile | The last choice row | The note's More where the note is cut, else About | The tile before; from the first, — | The tile after; from the last, — | As screen 04, B5, B7 and B16 | Leaves the page |

- **FP6. The tiles.** One row of tile buttons under the play group, from the column's left edge, 12 px apart, each a quarter of the column (123 by at least 144 px): an icon (36 px) over its label, which takes up to two lines, on the control tone with small corners; focus is the ring. Resume or Play stays the one primary.
  - Trailer, once jellyscale serves trailers; Start over, while there is a place; Mark as watched, or Mark as not watched on a watched film, absent where the title menu leaves it out; More. A tile that doesn't apply is absent, and the rest keep their size from the left.
  - Mark as watched marks at once, says "Marked as watched." for `duration.linger`, and becomes Mark as not watched; focus stays on it.
  - Above the default size a label wraps within its tile; from 130% the tiles take two rows of two where their labels don't fit, and Left and Right still move through them in order, so the counts hold (foundations, larger text).

- **FP7. A choice's menu** is a menu at its control ([components](../components.md#sheet-and-scrim)):
  - It opens beside its row, over the picture, on the raised tone, with the value in use focused and checked, and the scrim over the rest of the page. The picture is covered only while a menu the viewer opened is up.
  - Up and Down move. Select chooses, closes, and returns focus to the row, which now shows the new value; Back closes unchanged.
  - A choice made here is the same remembered pick the player uses (07, B6), and a change in the player shows here.
  - From 130% it opens beside its row over the note's place (FP11), as wide as that place. Each choice is whole, wrapping as it needs; where they don't all fit, the menu scrolls by whole items, with a chevron where more follow. At 200% it keeps the same keys.
- **FP8. About.**
  - Down from the tiles, or from the note's More where the note is cut, scrolls the page until About sits at the top of the safe area, and focuses it as one reading block with the ring.
  - It holds the people in the film once jellyscale serves them, the whole note, and the facts: the original title where it differs, the audio and the subtitles in the file, then Genre and Age rating once served.
  - Up and Down scroll it by whole lines. Up from its first line, or Back, returns to the button left.
- **FP9.** A trailer plays in the picture's frame exactly as screen 04's B6 says.
- **FP10.** While watching with others, screen 09's B4 applies: Play instead of Resume, no place line and no Start over, and Ends at counted from the start.
- **FP11. Larger text.**
  - At 115% the picture narrows, staying 16:9, until the column fits.
  - From 130% the picture gives way:
    - the title takes the width;
    - the play group and the buttons keep the left;
    - the note takes the picture's place at the right.
  - Where the note doesn't fit there, Right from the group or the buttons focuses it as a reading block. Up and Down scroll by whole lines; Left or Back returns.
  - Choice rows wrap their values under their names, never cut.

From Resume, on a film with a place, every count including the final Select:

| Task | Presses | How |
|---|---|---|
| Resume | 1 | Select |
| Subtitles to English | 5 | Down twice, Select, Down, Select |
| Audio to the next track | 4 | Down, Select, Down, Select |
| Another version | 6 | Down three times, Select, Down, Select |
| Trailer | 5 | Down four times, Select |
| Start over | 6 | Down four times, Right, Select |
| Mark as watched | 7 | Down four times, Right twice, Select |
| Remove from Continue watching | 9 | Down four times, Right three times to More, Select, Select |
| About: the whole note, the people and the facts | 6 | Down six times, the note's More then About; 5 when the note fits |

Without Version, every count after it is one fewer. Until jellyscale serves trailers, Trailer doesn't show and every tile after it is one Right closer.

## A show's page

- **SP1. Two columns.**
  - At the left, 528 px wide, in this order:
    - the show's 16:9 picture, 464 by 261;
    - the title (`title`);
    - the seasons and years;
    - the show's note: three lines, then More (04, B9);
    - the play group: Resume episode 4 (or Play episode 1), "22 min left, ends at 11:42 PM", then Stop after, Audio and Subtitles as choice rows.
  - At the right, from x 672: the seasons, ended by the show's More where it shows (03, B16), in the rows' column of More buttons; then the episode rows of the season open.
  - A title or note that would push Subtitles past the safe area narrows the show's picture first, as at 115% (SP13).
- **SP2. Stop after.** One choice, Off when the page opens.
  - The row is three lines at a fixed height, so choosing never moves the rows below: "Off" over "Plays on"; or "2 episodes" over the time left to watch, "1 h 16 min", over "Ends at 12:36 AM".
  - Its menu (FP7, opening over the list, 760 px wide) offers:
    - Off ("Plays on, one episode after another");
    - 1, 2 or 3 episodes, each with what is left to watch and when it ends ("2 episodes: 1 h 16 min, ends at 12:36 AM"), over where it stops ("Stops after episode 5", or "Stops after season 3, episode 1" in another season): only as many as are left, counted from the one the action plays, in the order the player plays them, across seasons.
  - The time left to watch is the rest of a part-watched episode and the whole of each other, summed exactly and rounded once, only for display ([voice.md](../voice.md#tonights-time)); the end is now plus that sum. Without every chosen episode's running time, a count shows only "2 episodes" and where it stops.
  - The episode it stops after shows "Stops after this one" in its row.
  - The times move on each minute.
  - With Off, the next episode plays after the player's countdown (07, B13 and B14). With a count, it sets the player's stop (player, T6).
  - It lasts until that episode ends, the viewer changes it, or Octave closes, and is kept on this device only.
- **SP3. The action names the season only when another season is open in the list:** "Resume episode 4"; with Season 3 open, "Resume season 2, episode 4". Rows give their number beside the name, never "S2 E4".
- **SP4. An episode row** holds:
  - its number;
  - its still, or the placeholder tone where it has none (03, B14);
  - its name and one meta line;
  - its description: two lines, three above the default size; at large text whole, or "Hold Select for the full description.";
  - its More button.

  The viewer's place is the row on the raised tone.

| # | From | Up | Down | Left | Right | Select | Back |
|---|---|---|---|---|---|---|---|
| SP5 | The note's More, where the note is cut | — | Resume or Play | — | The list, as SP6 | Opens the whole note in a side sheet (04, B9) | Leaves the page |
| SP6 | Resume or Play | The note's More where the note is cut, else — | Stop after | — | The list, at the viewer's place or the first episode | Plays (03, B2) | Leaves the page |
| SP7 | Stop after, Audio, Subtitles | The row above, or Resume | The row below; from Subtitles, — | — | The list, as SP6 | Opens its menu (FP7, over the list) | Leaves the page |
| SP8 | An episode row | The row above; from the first, the seasons | The row below | The left column's control last focused | Its More | Plays it (03, B8) | The seasons (03, B15) |
| SP9 | A row's More | — | — | Its row | — | The episode's menu (03, B9) | The seasons |
| SP10 | The seasons | — | The list, as 03 B4 | The season before; from the first, the left column's control last focused | The next season; from the last, the show's More | — | Leaves the page |
| SP11 | The show's More | — | The list, as from the seasons | The last season | — | Its menu, a side sheet (03, B16) | Leaves the page |

- **SP12.** There is no preview beside the list (03, B7): each row carries its own description.
- **SP13. Larger text.**
  - At 115% the show's picture narrows first, then the list shows fewer rows.
  - From 130% the page is one column. The picture gives way, and the title, note and play group come first. Down from Subtitles reaches the seasons, which follow below with a chevron where more follow.
  - Once focus is in the list, the column scrolls away and the seasons stay on top. Episode stills give way where the words need their room.

From Resume, with Season 2 open at episode 4:

| Task | Presses | How | From 130% |
|---|---|---|---|
| Resume | 1 | Select | 1 |
| Stop after 2 episodes | 5 | Down, Select, Down twice, Select | 5 |
| Episode 6 of this season | 4 | Right, Down twice, Select | 8 |
| Episode 2 of the next season | 6 | Right, Back, Right, Down twice, Select | 8 |
| Subtitles on | 6 | Down three times, Select, Down, Select | 6 |
| Read episode 6's description | 3 | Right, Down twice | 7 |
| Mark episode 4 as watched | 5 | Right, Right to More, Select, Down, Select | 9 |
