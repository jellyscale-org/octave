# Browsing on the TV

**Platform: Android TV.** Adds to [Home](../screens/05-home.md), [Films and Shows](../screens/02-films-and-shows.md), [a film's details](../screens/04-title-details.md) and [seasons and episodes](../screens/03-seasons-and-episodes.md). Their rules apply unless a rule here says otherwise. Focus is [the ring](README.md#focus).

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

- **PL1.** The title is set in Geist Serif at `title`, in the display text colour, for up to two lines. A title that needs more is set at `subheading` in Geist Bold, up to three lines, then cut at its end; the plate never pushes the row off screen.
- **PL2.** At any text size, Geist Serif is never under 36 px. Above the default size the plate takes its words' height and the pictures give way first ([foundations.md](../foundations.md#larger-text-on-the-tv)): the row's pictures to three quarters, then the plate's picture narrows, then the row's pictures shrink further.
- **PL3.** At large text there is no separate plate: each large card carries its title in Geist Serif at `title`, whole, wrapping as it needs, then its facts, reason and note beside its picture ([05](../screens/05-home.md), B17). A title past three lines is set at `subheading` in Geist Bold, still whole.
- **PL4.** On a mood choice or Adjust, the plate shows the mood's name in the display weight and how many titles fit ("7 titles fit"), its picture space left as plain ground, not the placeholder tone, so it never reads as a picture still loading. The rule's sentence is the line below the choices, so it isn't repeated.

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

- **QF1. Quick filters keep their width.** Every chip has room for its check: unchosen, that room is split either side of its label, so choosing one moves nothing on the row. Finish by is as wide as its longest label. The same holds for mood choices and Tonight's counts.
- **QF2.** Select on a toggle applies it at once; focus stays on the chip, and the grid below changes. Down then reaches the grid's first card (G3).
- **QF3. Whole chips only.** A line of chips (quick filters, mood choices) shows only the chips that fit whole inside the safe area. Where more follow, the `next` icon in secondary text ends the line, inside the safe area; it takes no focus. Right from the last chip shown scrolls the line by whole chips until the next one is whole, and focus moves to it. Its words stay 24 px or more.
- **QF4.** While Finish by is set, a card's meta line takes two lines, breaking after its comma ("1 h 32 min," then "ends at 23:14"), so when it ends is never cut.

### Finish by

- **FB1.** Select on Finish by opens a side sheet headed "Finish by": "Any time", then five times half an hour apart ([voice.md](../voice.md#tonights-time)), each a row with a check on the one in use. It opens on that one.
- **FB2.** Select chooses the time and closes the sheet; focus returns to Finish by, which now reads "Finish by 23:30" with its check, and each card's meta line gives the running time and when it ends ("1 h 32 min, ends at 23:14"). Choosing "Any time" takes it off.
- **FB3.** Back closes the sheet unchanged, focus on Finish by.
- **FB4.** A time that passes while the sheet is open leaves the list at the next minute; one in use that passes returns to "Any time" and the grid follows, focus staying where it is (G4).

From the grid's first title, only what finishes by the first time offered: 7 (Up, Right three times to Finish by, Select, Down, Select), as screen 02 counts. The third time: 9.

## A film's page: Before you press play

- **BP1.** Under the picture, beside the note: the heading "Before you press play", then one fact a line, its name in secondary text and its value in primary text: Ends at ("23:14, from your place"), Audio, Subtitles ("None in this file" when the file has none), Original title where it differs. Picture, Genre and Age rating are Sample. Each fact appears once on the page. A value takes the lines it needs, never cut. While watching with others, screen 09's B4 applies to the page and its facts: Play instead of Resume, no place line and no Start over, and Ends at counted from the start ("00:08, if you start now").
- **BP2.** Below large text, the facts take no focus: they are read on sight, and a screen reader reads them with the page. Ends at moves on each minute.
- **BP3.** After Subtitles and audio closes (player [L6](player.md#subtitles-and-audio-size-and-style)), focus returns to that button and the Audio and Subtitles facts show the result.
- **BP4.** At large text the facts take the picture's place with the note ([04](../screens/04-title-details.md), Accessibility). Where they don't fit, Right from the actions or Down past More focuses them as one reading block with the ring; Up and Down scroll by whole lines; Left or Back returns to the action that was focused.
- **BP5. Room below large text.** The facts and the note sit inside the safe area. When they need more height than is left under the picture (up to seven facts, or an Audio value of several languages), the picture narrows, staying 16:9, whole and at the top right, until they fit: pictures give way before words ([foundations.md](../foundations.md#larger-text-on-the-tv)). The note keeps screen 04's limit and More (B9).

From the page's opening focus: see what plays and when it ends, 0; turn English subtitles on and see the result, 6 (Down three times, Select, Down, Select), or 5 until there are trailers.

## A show's page: Tonight

Shown only when every chosen episode's running time is served ([03](../screens/03-seasons-and-episodes.md), B17 and B18).

- **TN1. One line under the action:** "Tonight", the choices 1, 2 and 3 (only as many as are left), the word "episodes", then the Stop after switch, "Stop after E4", with its word On or Off. Each choice is named in full for a screen reader ("2 episodes"). Under the line, the sentence "E4, finished by 22:58", and Stop after's help, "The next episode won't play by itself." (03, B18). The line fits the left column at the default text size.
- **TN2.** The choices are radio choices drawn as quick filters: the chosen one has the check and rose words on the rose tint. 1 episode is chosen when the page opens.

| # | From | Up | Down | Left | Right | Select |
|---|---|---|---|---|---|---|
| TN3 | The action or More | — | Tonight, on the chosen count | As screen 03 | As screen 03 | As screen 03 |
| TN4 | A count | The action | The seasons | The count before; from the first, — | The next count, then Stop after | Chooses it; focus stays. The sentence and Stop after's episode follow |
| TN5 | Stop after | The action | The seasons | The last count | — | Switches it on or off, in place |
| TN5a | The seasons | Tonight, on the chosen count | As screen 03 | As screen 03 | As screen 03 | As screen 03 |

- **TN6.** Back from Tonight does what Back from the action does: it leaves the page.
- **TN7.** Choosing a count never plays and never moves focus. Stop after names the last chosen episode; turning it on sets the player's stop ([player](player.md#sleep-timer), T6).
- **TN8.** Above the default text size, where the line no longer fits, it wraps, the choices whole: Left and Right still move through them in order, then to Stop after; Up and Down move between its lines, and leave it only from its first and last.

From the action: watch two episodes tonight and stop after them, 8 (Down, Right, Select, Right twice to Stop after, Select, Up, Select), or 7 when only two episodes are left. While Tonight shows, everything below the action is one Down further than screen 03 counts: play episode 6 of this season 6; episode 2 of the next season 6; mark the episode in progress as watched 7, or 6 holding Select on the row.
