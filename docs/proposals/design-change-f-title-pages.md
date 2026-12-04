# Proposal: design change F, a film's page and a show's page

**Platform: shared** (screens 03, 04 and 07, components, voice and words). Every layout change is **TV only**: the web and phones keep their own layouts, and the web session writes their text.

**Status:** the layouts and choices are decided (octave#545). This text awaits a fresh-context review and the owner's approval, and changes nothing until it merges. The TV's own rules are in `docs/design/tv/browse.md` (FP and SP).

## What is wrong or missing

Tried on a TV (octave#545):

- **The film page is scattered.** Actions sit top left, the note bottom middle, and the facts bottom right. A changed audio or subtitle choice shows only in "Before you press play", far from where it is made.
- **The show page splits attention.** Resume is top left, the episodes middle left, and the description in a preview far top right.
- **Tonight is confusing.** Its 1, 2 or 3 episodes and a separate Stop after switch read as one control, and its "won't play by itself" line shows while the switch is off.
- **Episodes are named badly.** They are called "E4", and "Season 2, episode 4" repeats what the highlighted season and row already show.

Decided:

- a film's page as one column with Resume and the choices that shape it together;
- a show's page in two columns, the show and its choices at the left and the episodes at the right;
- one Stop after choice in place of Tonight.

The shared screens still describe the old TV layouts, Before you press play on the TV, Tonight and its switch, and "E4".

The web session also asked, and this change does:

- keep the word "Version", not "Quality", since it also covers cuts;
- keep every episode row's More button, so nothing is reachable only by holding Select;
- name the season in the action only when another season is open;
- say how a finish time past midnight reads.

Start over stays on the film page on every client, so the title menu is unchanged.

## The exact new text

Links in the quoted text are written from this proposal; in place, they point to the same files from the edited document.

### Screen 03, `screens/03-seasons-and-episodes.md`

**Commonest tasks.** Replace the sentence and table with:

> On the TV, with Season 2 open at the viewer's place, episode 4, from the page's opening focus on the action. Every count includes the final Select.
>
> | Task | Presses | How |
> |---|---|---|
> | Play the next episode | 1 | Select |
> | Play episode 6 of this season | 4 | Right into the list at episode 4, Down twice, Select |
> | Play episode 2 of the next season | 6 | Right, Back to the seasons, Right, Down twice, Select |
> | Change season from deep in a long season | 3 | Back to the seasons, Right, Down into the new season (B4) |
> | Mark the episode in progress as watched | 5 | Right into the list at episode 4, Right to More, Select, Down, Select |
> | Stop after two episodes | 5 | Down to Stop after, Select, Down twice, Select (B17) |
> | Turn subtitles on | 6 | Down three times to Subtitles, Select, Down, Select |

Keep the paragraph after the table.

**Layout.** Replace the bullet "TV: two columns." and its sub-bullets, and the bullet "Tonight", with:

> - **TV: two columns.**
>   - The left column holds, in this order:
>     - the show's 16:9 picture;
>     - its title (`title`, in Geist Serif) and one meta line (`lead`): seasons and years;
>     - the show's note, three lines and then More (04, B9);
>     - the play group on the raised tone: the action, which names the episode it plays ("Resume episode 4"), the time left and when it ends; then Stop after (B17), Audio and Subtitles as choice rows, each giving its value.
>   - The right column holds the seasons and the episodes as rows.
>   - There is no preview: each row carries its own description. Right from the left column enters the list at the viewer's place.

Replace "Phone: one column. It holds the back link, the title and meta, the picture, the action as a full-width primary button, Tonight, the show's note, the seasons and the rows." with:

> - **Phone: one column.** It holds the back link, the title and meta, the picture, the action as a full-width primary button, Stop after, the show's note, the seasons and the rows. (The web session proposes the phone's and the web's text.)

Replace "Each episode row holds:" and its list with:

> - **Each episode row holds:**
>   - the episode's number, as a `numeral` in the display weight, in secondary text;
>   - a 16:9 picture (TV and web), the show's picture when the episode has none;
>   - the title in `label` type;
>   - one meta line;
>   - its description: two lines at the default size, three above it on the TV, and whole at large text, or replaced there by "Hold Select for the full description.";
>   - a More button, on every client.

**States.** Replace these rows:

> | `first-view` | Season 2, the viewer's place in it, focus on Resume episode 4 |
> | `focus-moved` | Focus on episode 5; its row's description is read on the row |
> | `stop-after` | Stop after set to 2 episodes: its value and finish time on its control, and "Stops after this one" on episode 5's row |
> | `other-season` | Season 3 open: the action reads "Resume season 2, episode 4" |

**Behaviours.** Replace B2, B7, B17 and B18 with:

> | B2 | **The action names what it plays.** It reads "Resume episode 4" with the time left; "Play episode 1" for a show not started; and "Play episode 1" with "Watched" for a show watched to the end. The episode is the one jellyscale names as next. When another season is open in the list, the action names its season too: "Resume season 2, episode 4" | Select plays | Tap plays |
> | B7 | **Each row describes itself.** There is no preview beside the list; a row's description, its number, title and meta line are on the row. On the TV the description takes two lines, three above the default size | — | The More button opens the episode sheet (B9) |
> | B17 | **Stop after.** One choice, Off when the page opens: Off ("Plays on, one episode after another"), or after 1, 2 or 3 episodes, counted from the one the action plays, in the order the player plays them, across seasons, and only as many as are left. Each count says where and when it stops: "Stops after episode 5, at 12:36 AM". The control shows the choice and its finish time ("2 episodes, ends at 12:36 AM"), and the row of the episode it stops after says "Stops after this one". Times move on each minute and appear only when every chosen episode's running time is served | A choice row in the play group; Select opens its menu | A choice; the web and phones show it their own way |
> | B18 | **What Stop after does.** With Off, the next episode plays after the player's countdown (screen 07, B13 and B14). With a count, the player says "Stops after episode 5" on its band, plays to the end of that episode, shows no countdown and returns here, focused on the action (screen 07, B15). The stop lasts until that episode ends, the viewer changes it, or Octave closes, and is kept on this device only | — | — |

**Words.** Replace the Tonight row with:

> | Stop after | `heading.stopAfter`, `stopAfter.off`, `stopAfter.playsOn`, `stopAfter.offHelp`, `stopAfter.count`, `stopAfter.countHelp`, `stopAfter.thisOne`, `player.endsAt`, `format.episodeList` |

In the Actions row, add `action.resumeEpisodeNumber`, `action.playEpisodeNumber`, `action.resumeSeasonEpisodeNumber` and `action.playSeasonEpisodeNumber`.

**Accessibility.** Replace "Tonight's choices are a group of radio buttons named "Tonight"; its sentence is announced when it changes." with:

> - Stop after is a menu button named with its value ("Stop after, 2 episodes, ends at 12:36 AM"); its choices are radio items, each read with its help.

In "On the TV at large text", replace "the preview gives way" with "the show's picture gives way", and add:

> - Down from Subtitles reaches the seasons, so Right no longer enters the list. The counts become: episode 6 of this season 8, episode 2 of the next season 8, marking the episode in progress 9.

### Screen 04, `screens/04-title-details.md`

**Commonest tasks.** Replace the table and the two paragraphs after it with:

> | Task | Presses | How |
> |---|---|---|
> | Resume | 1 | Select |
> | Turn English subtitles on | 5 | Down twice to Subtitles, Select, Down, Select |
> | Change the audio to the next track | 4 | Down to Audio, Select, Down, Select |
> | Choose another version | 6 | Down three times to Version, Select, Down, Select |
> | Watch the trailer | 5 | Down four times, Select |
> | Start over | 6 | Down four times, Right, Select |
> | Mark as watched | 9 | Down four times, Right twice to More, Select, Down, Select |
> | Remove from Continue watching | 8 | Down four times, Right twice to More, Select, Select |
> | Clear your place | 12 | Down four times, Right twice to More, Select, Down twice, Select, then Down, Select to confirm |
>
> Without Version (one version, or until jellyscale serves versions), everything after it is one press fewer. Until jellyscale serves trailers, Trailer doesn't appear. Where the server can't keep your place when marking, More has no Mark as watched on a film where you have one.

**Layout.** Replace the bullet "TV: the words make room for the picture." and its sub-bullets with:

> - **TV: one column beside the picture.**
>   - **The picture** is 1152 by 648 px, at the top right inside the safe area: whole, never cropped, and covered only while a menu the viewer opened is up (B13).
>   - **The column**, 528 px at the left, holds, in this order:
>     - the title (`title`, in Geist Serif and the display text colour; a long one set smaller is in the display weight, [foundations.md](../design/foundations.md) §3);
>     - one meta line: year and running time, then the place line and the time left;
>     - **the play group**, on the raised tone: Resume from 1:16:00 (or Play), then Audio, Subtitles and Version as choice rows, each giving the value that will play, then "Ends at 10:52 PM, from your place" (or "if you start now");
>     - Trailer and Start over as quiet buttons, then More;
>     - the note, at most three lines (four above the default text size), ending with More where it is cut.
>   - **About**, below, one Down past the last action: the people in the film once jellyscale serves them, the whole note, and the facts. The facts are the original title where it differs, and the audio and the subtitles in the file ("None in this file" when it has none). Genre and Age rating are Sample until served.
>   - There is no "Before you press play" on the TV: what will play is in the play group, and the facts are in About.

In "Below the note are the people in the film", replace "Below the note" with "On the TV in About, and elsewhere below the note,".

Replace "More is a square icon button named "More". Every other button has a visible label." with:

> - **More is a square icon button** named "More". Every other button and choice row has a visible label.

**States.** Add:

> | `choice-open` | Subtitles' menu open beside its row, the value in use checked and focused |
> | `about` | About focused as one reading block: the people, the whole note, the facts |

**Behaviours.** Replace B4 and B13 with:

> | B4 | **The column is one path on the TV.** Up and Down move along it: Resume, the choice rows, then Trailer, Start over and More (along which Left and Right move), then the note's More where it is cut, then About. Right from the column does nothing, because the picture isn't focusable. Focus is the rose ring and nothing scales. Start over appears only when there is a place | D-pad | — |
> | B13 | **Audio, Subtitles and Version** show the value that will play. On the TV, Select opens a menu beside its row, over the picture, on the value in use; choosing closes it and the row shows the new value, and Back closes it unchanged. These are the viewer's remembered picks for this film, the same ones the player uses (screen 07, B6). Version shows once jellyscale serves versions and how each would play here, and until then only with more than one version | Select opens the menu | A bottom sheet |

**What jellyscale must give.** Replace "For Picture, before play: how the film will play on this device." with "For Version: each version, and how it would play on this device."

**Words.** In the Actions row add `heading.version`. Replace the Facts row with:

> | Facts | `details.endsAt`, `details.fromYourPlace`, `details.ifYouStartNow`, `heading.audio`, `heading.subtitles`, `heading.version`, `details.noSubtitlesInFile`, `details.originalTitle`, `details.aboutFilm`, `details.audioInFilm`, `details.subtitlesInFilm`, `heading.cast`, `state.watched`, `format.hoursMinutesLeft`, `format.minutesLeft`, `format.duration`; and on phones until the web session decides, `heading.beforeYouPlay`, `details.languagesSummary` |

In the Sample row, replace `details.picture` with `heading.version`.

**Accessibility.** Replace "Before you press play is a description list under its heading: "Audio, English 5.1, original"." with:

> - On the TV each choice row is a menu button named with its value ("Audio, English 5.1, original"). About is a description list under its heading. Phones keep their own text, from the web session.

Replace the TV large-text bullets ("The title takes the width…" to "People, once served, follow the facts and are read with them.") with:

> - The title takes the width, at subheading size past 45 characters, with the meta line under it.
> - The play group and the buttons keep their column at the left; the note takes the picture's place at the right.
> - Where the note doesn't fit there, Right from the column focuses it as one reading block; Up and Down scroll by whole lines; Left or Back returns. The note is never cut, so B9's More doesn't apply.
> - Choice rows wrap their values under their names.
> - About follows, and is read in order.

### Screen 07, `screens/07-player.md`

In the band, replace ""Stops after E5" when the viewer set it on the show's page (screen 03, B18)" with:

> "Stops after episode 5" when the viewer set it on the show's page (screen 03, B17)

### Components, `components.md`

**List row.** Replace the Setting row and Episode row bullets with:

> - **Setting row:** name, value, and a chevron or a switch.
> - **Choice row:** a name and the value in use, with a down chevron; Select opens its menu (Sheet and scrim, menu at its control). Its value can take a second line, at a fixed height, so choosing never moves what follows ("2 episodes" over "Ends at 12:36 AM").
> - **Episode row:** the episode's number as a numeral, a 16:9 still (TV and web), the title, one meta line, its description, and a More button on every client.

**Sheet and scrim, Kinds.** Add after "centred overlay on the TV":

> - menu at its control, on the TV and for a pointer: beside its control on the TV, over the picture or a list and never over the words of its own column; under its control for a pointer; with the scrim over the rest of the page. On touch the bottom sheet is used instead.

### Voice, `voice.md`

**Formats.** Add these rows after "Episode, where there is room":

> | Episode, where its season already shows | "episode" and its number | Resume episode 4 |
> | Episode, where another season shows | "season", its number, "episode" and its number | Resume season 2, episode 4 |

In "When it ends", add to the Format cell:

> Past midnight it is the clock time alone, in the device's format, with no date and no "tomorrow": every end Octave shows is less than a day away

and add the example "ends at 00:36; ends at 12:36 AM".

**Tonight's time.** At the end of "Finish by", add: "A time past midnight reads as the clock time alone ("Finish by 12:00 AM")."

### Tokens, `shared/tokens/form-factor/tv.tokens.json`

| Token | Today | Proposed | Why |
|---|---|---|---|
| `sys.size.thumb-width` | 160 | 240 | An episode row's still on the show page's right column, beside its two-line description |

### Words, `shared/words/vocabulary.en.json`

**Add:**

| Key | Text |
|---|---|
| `heading.stopAfter` | "Stop after" |
| `stopAfter.off` | "Off" |
| `stopAfter.playsOn` | "Plays on" |
| `stopAfter.offHelp` | "Plays on, one episode after another" |
| `stopAfter.count` | "{count, plural, one {# episode} other {# episodes}}" |
| `stopAfter.countHelp` | "Stops after episode {episode}, at {time}" |
| `stopAfter.thisOne` | "Stops after this one" |
| `action.resumeEpisodeNumber` | "Resume episode {episode}" |
| `action.playEpisodeNumber` | "Play episode {episode}" |
| `action.resumeSeasonEpisodeNumber` | "Resume season {season}, episode {episode}" |
| `action.playSeasonEpisodeNumber` | "Play season {season}, episode {episode}" |
| `heading.version` | "Version" |
| `heading.cast` | "Cast" |
| `details.aboutFilm` | "About this film" |
| `details.audioInFilm` | "Audio in this film" |
| `details.subtitlesInFilm` | "Subtitles in this film" |

**Reuse:**

- `player.endsAt` ("Ends at {time}") on the Stop after row;
- `player.stopsAfter` ("Stops after {episode}"), now given "episode 5" instead of "E5";
- `details.endsAt` with `details.fromYourPlace` or `details.ifYouStartNow` for the play group's last line.

**Remove**, once no client uses them: `heading.tonight`, `tonight.episodeCount` (moved to `stopAfter.count`), `tonight.finishedBy`, `tonight.stopAfter` and `tonight.stopAfterHelp`.

`heading.beforeYouPlay` and `details.languagesSummary` stay until the web session decides the phone's and the web's film page.

## What it affects

- **The TV:** the film page and the show page as `tv/browse.md` FP and SP give them. The player's band says "Stops after episode 5" (`tv/player.md`, T6). A film's page no longer opens Subtitles and audio as an overlay (`tv/player.md`, L6).
- **The web and phones:** Stop after replaces Tonight, rows carry their description and keep More, the action names the season only when another is open, and "Version" is the word. Their layouts are the web session's to write.
- **Word clients:** the new keys and the reused ones above; `player.stopsAfter`'s argument changes from "E5" to "episode 5".
- **No change:** the title menu (`title-menu.md`) keeps its order, and Start over stays on the film page.

## Unproven

- Whether a menu beside its row is found as easily as a side sheet. It is not one of Android TV's [layout templates](https://developer.android.com/design/ui/tv/guides/styles/layouts), which list overlays from the left, right, centre and bottom; only testing on a TV can say.
- Whether choosing audio and subtitles before Play, rather than in the player, helps viewers; no study was found.
- Android TV's [list guidance](https://developer.android.com/design/ui/tv/guides/components/lists) says to avoid buttons inside list items. The More button stays in each row for the web and so nothing needs holding Select.
