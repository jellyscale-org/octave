# 04 A film's details

**What it is for.** One film: what it looks like, what it is, where the viewer is in it, and how it will play. For many people the picture or the trailer matters more than the words, so the picture comes first and is always whole. A show's page is screen 03; an episode's details live on its row and in its menu there.

**The web** has its own layout and controls: [Title pages on the web](../web/titles.md). This file's layout and input are the TV's and phones'.

## Commonest tasks

On the TV, from the page's opening focus on Resume. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Resume | 1 | Select |
| Turn English subtitles on | 5 | Down twice to Subtitles, Select, Down, Select |
| Change the audio to the next track | 4 | Down to Audio, Select, Down, Select |
| Choose another version | 6 | Down three times to Version, Select, Down, Select |
| Watch the trailer | 2 | Right to the tiles, Select |
| Start over | 3 | Right twice, Select |
| Mark as watched | 4 | Right three times, Select |
| Remove from Continue watching | 6 | Right four times to More, Select, Select |
| Clear your place | 10 | Right four times to More, Select, Down twice, Select, then Down, Select to confirm |
| Read the whole description, the cast and the facts | 2 | Up to the description's More, Select; or Right, Down |

A film with one version has no Version row. Until jellyscale serves trailers, Trailer doesn't appear, and every tile after it is one Right closer. Where the server can't keep your place when marking, a film where you have one has no Mark as watched, as a tile or in More: More is one Right closer, and Clear your place one Down closer.

## Layout

- **TV: the description above Resume, the tiles beside it.**
  - **The column** at the left holds, in this order:
    - the title (`title`, in Geist Serif and the display text colour; a long one set smaller is in the display weight, [foundations.md](../foundations.md) §3);
    - the fact line: year, running time and genre, then the age rating in an outlined box, each only where jellyscale reports it;
    - the description, in `body` and the text colour, about 50 characters a line, at most four lines (two with a long title), ending with More where it is cut;
    - clear space, then **the play group**, on the raised tone: Resume from 1:16:00 (or Play); then Audio, Subtitles and Version as choice rows, each giving the value that will play; then the place line with the time left and when it ends ("1 h 12 min left, ends at 10:52 PM").
  - **The picture**, 16:9 at the top right inside the safe area: whole, never cropped, and covered only while a menu the viewer opened is up (B13).
  - **The tiles**, under the picture beside the play group: Trailer, Start over, Mark as watched (Mark as not watched on a watched film) and More ([components](../components.md#button), tile), each present only where it applies.
  - **Below**, starting at the foot of the screen: the people in the film once jellyscale serves them (B17), or else the facts.
  - **About**, one press down: every person, the whole description, and the facts. The facts are Genre and Age rating once served, the original title where it differs, and the audio and the subtitles in the file ("None in this file" when it has none).
  - The TV has no "Before you press play": what will play is in the play group, and the facts are in About.
- **More like this** (Sample, once jellyscale serves it): a row of titles below the page, each with its reason ("Also adventure"). On the TV, until it is designed otherwise, it follows About, reached with Down from About's last line.
- **A long title** wraps in the column. Past three lines at `title` size it is set at `subheading` size instead, so the actions stay in view; it is never cut on this page.
- **A film with a poster but no 16:9 picture** shows its poster whole in the picture space, never cropped, centred on the placeholder tone ([foundations.md](../foundations.md) §6). Home's plate and wide cards do the same.
- **Below the note** (on the TV, below the actions and whole in About) are the people in the film once jellyscale serves them: each name with its role and photo, and a placeholder for a person without a photo ([components.md](../components.md), Person). They are shown, not opened: there is no person page, and a show's page has none. The page shows no chapters; the player jumps between them (screen 07, B19). The page never stretches to fill the space.
- **Phone:** the picture first, the whole width and uncropped; then the title and meta, the place line, Resume as a full-width primary button with the time left inside it, then Trailer, Start over, Subtitles and audio and More; then Before you press play and the note.
- **More is a square icon button** named "More". Every other button has a visible label.

## States

| State | Shows |
|---|---|
| `with-place` | A film with a place: Resume from 1:02:15 focused, 1 h 12 min left |
| `preview` | A trailer playing muted in the picture's place, where one may play by itself |
| `long-title` | An 84-character title, set smaller so the actions stay in view |
| `room` | The same layout on a phone |
| `more-menu` | Remove from Continue watching; Mark as watched; Clear your place (pattern: Sheet) |
| `not-started` | Play, and no Start over |
| `watched` | Watched, with a Japanese original title and audio |
| `loading` | The title, then placeholders (pattern: Loading) |
| `not-found` | not-found as a screen, with the film's plate (pattern: Message) |
| `error` | server-failure as a screen, naming the server (pattern: Message) |
| `no-artwork` | No picture at all: a wide type card in the picture's place (pattern: Type card) |
| Poster only | A poster and no 16:9 picture: the poster whole in the picture's place |
| `choice-open` | TV: Subtitles' menu open beside its row, the value in use checked and focused |
| `about` | TV: About focused as one reading block: the people, the whole description, the facts |
| `no-photo` | TV: two people without photos among the cast, shown by their initials |
| `not-reported` | TV: a film with no genre, age rating, cast or second version: the fact line, the tiles and About show only what is reported |

## Behaviours

| # | What happens | TV remote | Touch |
|---|---|---|---|
| B1 | The page opens with the primary action ready | Focus on the primary action | The top of the page |
| B2 | **The primary action says what will happen.** "Resume from 1:02:15" with the place; "Play" for a film not started or watched to the end. Resume plays from the place and Play from the start, with the viewer's saved subtitles and audio | Select | Tap |
| B3 | **The place line** shows how far the viewer got, in rose, with the time left. It is a progress bar to assistive technology ("Nine Winters North, 1 h 12 min left") | — | — |
| B4 | **Moving on the TV.** Up and Down move along the column: the description's More where the description is cut, Resume, then the choice rows. Right from Resume or a choice row reaches the tiles, along which Left and Right move; Left from the first tile returns to the control left. Down from the last choice row or from the tiles reaches About. Up from a tile does nothing, because the picture isn't focusable. Focus is the rose ring and nothing scales. Start over appears only when there is a place | D-pad | — |
| B5 | **Trailer** plays the trailer full screen in the ordinary player (screen 07), with sound and the device's captions. It appears only when the server has one beside the film. Back returns here | Select | Tap |
| B6 | **Previews follow "Play trailers by themselves"** (screen 08, B7; [motion.md](../motion.md), What plays by itself). Where a trailer may play by itself, after focus rests on the page for 3 s it plays once, without sound, in the picture's place, with a thin line showing how far it has played. Back stops it first and does nothing else; Play/Pause stops it too. Once stopped, or played to its end, it doesn't start again until the page is opened again. Trailer plays it with sound. Never with reduced motion or on a TV with large text, which the setting says, and it stops before the film starts. Until jellyscale serves trailers there is nothing to preview, and the setting doesn't show | Back stops it first; Play/Pause stops it | — |
| B7 | **More** holds what is done less often, in the [title menu](../title-menu.md)'s order: Remove from Continue watching while the film is on it, Mark as watched (or not watched), and Clear your place while the viewer has one. Removing keeps the place and says "Removed from Continue watching. Your place is kept.", with Undo on touch and the web where the server can put the title back ([components.md](../components.md), Toast). Clear your place asks first ([the confirmation](../title-menu.md#clear-your-place)) | Select opens a side sheet; Back closes it | A bottom sheet |
| B8 | **The whole title shows here,** however long, set smaller past three lines (see Layout): this page is about one film. Lists and cards are where titles are cut | — | — |
| B9 | **A long description.** On the TV it sits above Resume and stops at four lines (two with a title past one line), ending with an underlined More, which takes focus with the rose ring; selecting it scrolls to About, focused at the whole description (B4). On a phone it stops at three lines and ends with an underlined More, which expands it in place. A description that fits has no More. A show's note on the TV keeps its own rule: its More opens the whole note in a side sheet (screen 03) | Up from Resume reaches More; Select scrolls to About | Tap More |
| B10 | **Loading.** The title shows at once from the card. After `duration.patience`, placeholders appear for the meta, actions, note and picture. The place line waits for the answer, so it never jumps | — | — |
| B11 | **Refusals as a screen.** not-found and server-failure replace the page with the reason's words ([reasons.en.json](../../../shared/words/reasons.en.json)), next to the film's plate carried from the card. not-found offers Back and removes the film from lists on this device until they refresh. server-failure offers Try again. The button has focus | Back or Try again focused | The button |
| B12 | **No artwork.** A film with no picture at all gets a wide type card in the picture's place, showing only its initial on its own dark tint, because the heading already names it | — | — |
| B13 | **On the TV, Audio, Subtitles and Version** are rows showing the value that will play. Select opens a menu beside its row, over the picture or the tiles, on the value in use; choosing closes it and the row shows the new value, and Back closes it unchanged. Version shows for a film with more than one version, each with the facts the server reports; how each would play here is added once jellyscale serves it. **On phones,** Subtitles and audio opens the player's overlay (screen 07, B6) before playback, and Before you press play shows the result: "Audio: English 5.1, original. Subtitles: Off." Both read the viewer's languages and this film's remembered pick, the same ones the player uses | Select opens the row's menu | A bottom sheet |
| B14 | Back returns to where the viewer came from (Films, Home or Search), with the film's card focused | Back | System Back |
| B15 | **Ends at** counts from the viewer's place, or from the start, and moves on each minute ([voice.md](../voice.md#tonights-time)). It shows only when the film's running time is served | — | — |
| B16 | **Mark as watched (TV)** is a tile on the page as well as in More. It marks at once, shows "Marked as watched." for `duration.linger` ([components.md](../components.md), Toast), and becomes Mark as not watched, which undoes it; focus stays on it. It shows where the title menu would offer it (B7) | Select | — |
| B17 | **The people (TV).** Each person is a round photo with the name and role under it, in the server's order; a person credited twice shows once, with both roles. A person without a photo shows their initials on the placeholder tone ([components.md](../components.md), Person). Photos come only from the signed-in server. No photo takes focus: there is no person page, so selecting one would do nothing; every person is read in About | — | — |
| B18 | **Facts that aren't reported are hidden (TV).** The fact line, the tiles, the people and About show only what jellyscale reports: no "Unknown", no empty label and no placeholder. "Unknown" belongs to the player's info sheet | — | — |

## Words

| Group | Keys |
|---|---|
| Actions | `action.resume`, `action.play`, `action.trailer`, `action.startOver`, `action.subtitlesAndAudio`, `action.more`, `action.markWatched`, `action.markNotWatched`, `action.removeFromContinue`, `action.clearPlace`, `action.undo`, `action.back`, `action.tryAgain`, `settings.version` |
| Facts | `heading.beforeYouPlay`, `details.endsAt`, `details.fromYourPlace`, `details.ifYouStartNow`, `heading.audio`, `heading.subtitles`, `details.noSubtitlesInFile`, `details.originalTitle`, `details.languagesSummary`, `state.watched`, `format.hoursMinutesLeft`, `format.minutesLeft`, `format.duration`, `details.aboutFilm`, `details.audioInFilm`, `details.subtitlesInFilm`, `details.sourcesNote`, `heading.castAndCrew`, `a11y.ageRating`, `a11y.personNoPhoto` |
| Sample | `details.picture`, `details.genre`, `details.ageRating`, `heading.moreLikeThis`, `reason.also` |
| Previews | `settings.previews`, `settings.previewsHelp` |
| Messages | `toast.markedWatched`, `toast.removedFromContinue` |
| Reasons | `not-found` (kind film), `server-failure`, `forbidden` ([reasons.en.json](../../../shared/words/reasons.en.json)): working names until jellyscale's new contract publishes its own |

## What jellyscale must give

- A title's versions with every audio and subtitle track and its marks, and its running time, for Ends at.
- For Picture and Version, before play: how each version would play on this device. For Genre and Age rating: the film's genres and rating. For More like this: titles like it, with the reason. Each is Sample until served.
- A title's name and year, and a poster served without a sign-in.
- Its other facts (original and other titles, synopsis, genres and rating), its artwork (poster, backdrop, logo), and the people in it with their roles and photos, the app being told when a person has none.
- The viewer's place, played mark, and taking a title off Continue watching while keeping the place; the viewer's languages and remembered picks.
- Marking watched, removing from Continue watching and forgetting a place. Without one of them, More leaves it out ([title menu](../title-menu.md#what-jellyscale-must-give)).
- `not-found`, never `forbidden`, for a title hidden from the viewer, which `forbidden` would reveal.
- Each person once, with every role, and their photo from the server itself.

## Accessibility

- The heading is the film's title. The meta line is one sentence, so it reads naturally.
- The picture is decorative to screen readers unless the server gives it a description.
- On the TV the tiles are buttons named by their labels; their icons are decorative. The age rating's box is named "Age rating 12".
- On phones, Before you press play is a description list under its heading: "Audio, English 5.1, original". On the TV each choice row is a menu button named with its value ("Audio, English 5.1, original"), and About is a description list under its heading, each person read as "Ingrid Hale, Maren Voss", or "Ama Owusu, Kari, no photo".
- The primary action's name includes the time: "Resume from 1 hour 2 minutes 15 seconds".
- At 200% text on phones, the actions stay one column and the note wraps under the picture; nothing is cut.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): the picture gives way, poster or 16:9, and previews don't play; Trailer stays when there is one.
  - The page is one column: the title, the fact line, and the description at about 50 characters a line.
  - The description shows the whole lines that leave Resume on the first screen, with a chevron where more follow. Up from Resume reads it as one block; Up and Down scroll it by whole lines; Down from its last line, or Back, returns to Resume.
  - Clear space, then the play group, its choice rows wrapping their values under their names; a row's menu opens beside it, each choice whole.
  - The tiles follow in one row under the group, and Down from the last choice row reaches them. The people and About follow.

  The tiles are below the group, so their counts grow: the trailer 5, Start over 6, Mark as watched 7, Remove from Continue watching 9, Clear your place 13, About 5 Downs.
- A preview never plays with reduced motion, and never one that failed a flashing check. Until jellyscale says which trailers passed, previews start off on every device and play only if the viewer turns them on; the setting's help says Octave can't check them for flashing yet.

**On a low-memory TV,** a preview needs a small buffer of its own and stops before the film starts; Trailer uses the ordinary player.
