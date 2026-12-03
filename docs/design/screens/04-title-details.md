# 04 A film's details

**What it is for.** One film: what it looks like, what it is, where the viewer is in it, and how it will play. For many people the picture or the trailer matters more than the words, so the picture comes first and is always whole. A show's page is screen 03; an episode's details live in its preview and its sheet there.

**The web** has its own layout and controls: [Title pages on the web](../web/titles.md). This file's layout and input are the TV's and phones'.

## Commonest tasks

On the TV, from the page's opening focus on Resume. Every count includes the final Select.

| Task | Presses | How |
|---|---|---|
| Resume | 1 | Select |
| Watch the trailer | 2 | Down, Select |
| Start over | 3 | Down twice, Select |
| Open Subtitles and audio | 4 | Down three times, Select |
| Mark as watched | 7 | Down four times to More, Select, Down, Select |
| Remove from Continue watching | 6 | Down four times to More, Select, Select |
| Clear your place | 10 | Down four times to More, Select, Down twice, Select, then Down, Select to confirm |

Until jellyscale serves trailers, Trailer doesn't appear and everything below it is one press closer: Start over 2, Subtitles and audio 3, Mark as watched 6, Remove from Continue watching 5, Clear your place 9. Where the server can't keep your place when marking, More has no Mark as watched on a film where you have one: Clear your place takes 9, or 8 until there are trailers. The whole picture is always in view.

## Layout

- **TV: the words make room for the picture.**
  - **The picture** is 1216 by 684 px, two-thirds of the width, at the top right inside the safe area: whole, never cropped, and never covered.
  - **The words column**, 464 px at the left, holds the title (`title`, in Geist Serif and the display text colour; a long one set smaller is in the display weight, [foundations.md](../foundations.md) §3), one meta line (year and running time), the place line with the time left, and the actions as one column: Resume from 1:02:15 (or Play), Trailer, Start over, Subtitles and audio, More.
  - **Under the picture:** the note, at most three lines (four above the default text size), and beside it **Before you press play**, the facts a viewer checks before starting, each once:
    - Ends at: "23:14, from your place", or "23:14, if you start now";
    - Audio, and Subtitles: only the tracks in the file; "None in this file" when it has none;
    - the original title, when it differs;
    - once served (Sample until then): Picture, how it will play on this device ("4K HDR, plays as the original file"); Genre; Age rating.
- **More like this** (Sample, once jellyscale serves it): a row of titles below the page, each with its reason ("Also adventure").
- **A long title** wraps in the column. Past three lines at `title` size it is set at `subheading` size instead, so the actions stay in view; it is never cut on this page.
- **A film with a poster but no 16:9 picture** shows its poster whole in the picture space, never cropped, centred on the placeholder tone ([foundations.md](../foundations.md) §6). Home's plate and wide cards do the same.
- **Below the note** are the people in the film once jellyscale serves them: each name with its role and photo, and a placeholder for a person without a photo ([components.md](../components.md), Person). They are shown, not opened: there is no person page, and a show's page has none. The page shows no chapters; the player jumps between them (screen 07, B19). The page never stretches to fill the space.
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

## Behaviours

| # | What happens | TV remote | Touch |
|---|---|---|---|
| B1 | The page opens with the primary action ready | Focus on the primary action | The top of the page |
| B2 | **The primary action says what will happen.** "Resume from 1:02:15" with the place; "Play" for a film not started or watched to the end. Resume plays from the place and Play from the start, with the viewer's saved subtitles and audio | Select | Tap |
| B3 | **The place line** shows how far the viewer got, in rose, with the time left. It is a progress bar to assistive technology ("Nine Winters North, 1 h 12 min left") | — | — |
| B4 | **The actions are one column on the TV.** Up and Down move along it; Right from it does nothing, because the picture isn't focusable; Down past More reaches the note when it is cut. Focus is the rose ring and nothing scales. Start over appears only when there is a place | D-pad | — |
| B5 | **Trailer** plays the trailer full screen in the ordinary player (screen 07), with sound and the device's captions. It appears only when the server has one beside the film. Back returns here | Select | Tap |
| B6 | **Previews follow "Play trailers by themselves"** (screen 08, B7; [motion.md](../motion.md), What plays by itself). Where a trailer may play by itself, after focus rests on the page for 3 s it plays once, without sound, in the picture's place, with a thin line showing how far it has played. Back stops it first and does nothing else; Play/Pause stops it too. Once stopped, or played to its end, it doesn't start again until the page is opened again. Trailer plays it with sound. Never with reduced motion or on a TV with large text, which the setting says, and it stops before the film starts. Until jellyscale serves trailers there is nothing to preview, and the setting doesn't show | Back stops it first; Play/Pause stops it | — |
| B7 | **More** holds what is done less often, in the [title menu](../title-menu.md)'s order: Remove from Continue watching while the film is on it, Mark as watched (or not watched), and Clear your place while the viewer has one. Removing keeps the place and says "Removed from Continue watching. Your place is kept.", with Undo on touch and the web where the server can put the title back ([components.md](../components.md), Toast). Clear your place asks first ([the confirmation](../title-menu.md#clear-your-place)) | Select opens a side sheet; Back closes it | A bottom sheet |
| B8 | **The whole title shows here,** however long, set smaller past three lines (see Layout): this page is about one film. Lists and cards are where titles are cut | — | — |
| B9 | **A long note** stops at three lines (four above the default text size on the TV) and ends with an underlined More. The note then becomes focusable, and its focus is the rose ring. Selecting it opens the whole note in a side sheet (TV) or expands it in place (phone). A note that fits is not focusable | Down from More; Select opens it | Tap More |
| B10 | **Loading.** The title shows at once from the card. After `duration.patience`, placeholders appear for the meta, actions, note and picture. The place line waits for the answer, so it never jumps | — | — |
| B11 | **Refusals as a screen.** not-found and server-failure replace the page with the reason's words ([reasons.en.json](../../../shared/words/reasons.en.json)), next to the film's plate carried from the card. not-found offers Back and removes the film from lists on this device until they refresh. server-failure offers Try again. The button has focus | Back or Try again focused | The button |
| B12 | **No artwork.** A film with no picture at all gets a wide type card in the picture's place, showing only its initial on its own dark tint, because the heading already names it | — | — |
| B13 | **Subtitles and audio** opens the player's overlay (screen 07, B6) before playback, and Before you press play shows the result: "Audio: English 5.1, original. Subtitles: Off." These read the viewer's languages and this film's remembered pick | Select opens the overlay | A bottom sheet |
| B14 | Back returns to where the viewer came from (Films, Home or Search), with the film's card focused | Back | System Back |
| B15 | **Ends at** counts from the viewer's place, or from the start, and moves on each minute ([voice.md](../voice.md#tonights-time)). It shows only when the film's running time is served | — | — |

## Words

| Group | Keys |
|---|---|
| Actions | `action.resume`, `action.play`, `action.trailer`, `action.startOver`, `action.subtitlesAndAudio`, `action.more`, `action.markWatched`, `action.markNotWatched`, `action.removeFromContinue`, `action.clearPlace`, `action.undo`, `action.back`, `action.tryAgain` |
| Facts | `heading.beforeYouPlay`, `details.endsAt`, `details.fromYourPlace`, `details.ifYouStartNow`, `heading.audio`, `heading.subtitles`, `details.noSubtitlesInFile`, `details.originalTitle`, `details.languagesSummary`, `state.watched`, `format.hoursMinutesLeft`, `format.minutesLeft`, `format.duration` |
| Sample | `details.picture`, `details.genre`, `details.ageRating`, `heading.moreLikeThis`, `reason.also` |
| Previews | `settings.previews`, `settings.previewsHelp` |
| Messages | `toast.markedWatched`, `toast.removedFromContinue` |
| Reasons | `not-found` (kind film), `server-failure`, `forbidden` ([reasons.en.json](../../../shared/words/reasons.en.json)): working names until jellyscale's new contract publishes its own |

## What jellyscale must give

- A title's versions with every audio and subtitle track and its marks, and its running time, for Ends at.
- For Picture, before play: how the film will play on this device. For Genre and Age rating: the film's genres and rating. For More like this: titles like it, with the reason. Each is Sample until served.
- A title's name and year, and a poster served without a sign-in.
- Its other facts (original and other titles, synopsis, genres and rating), its artwork (poster, backdrop, logo), and the people in it with their roles and photos, the app being told when a person has none.
- The viewer's place, played mark, and taking a title off Continue watching while keeping the place; the viewer's languages and remembered picks.
- Marking watched, removing from Continue watching and forgetting a place. Without one of them, More leaves it out ([title menu](../title-menu.md#what-jellyscale-must-give)).
- `not-found`, never `forbidden`, for a title hidden from the viewer, which `forbidden` would reveal.

## Accessibility

- The heading is the film's title. The meta line is one sentence, so it reads naturally.
- The picture is decorative to screen readers unless the server gives it a description.
- Before you press play is a description list under its heading: "Audio, English 5.1, original".
- The primary action's name includes the time: "Resume from 1 hour 2 minutes 15 seconds".
- At 200% text on phones, the actions stay one column and the note wraps under the picture; nothing is cut.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): the picture gives way, poster or 16:9, and previews don't play; Trailer stays when there is one.
  - The title takes the width, at subheading size past 45 characters, with the meta and place line under it.
  - The actions keep their column at the left; the note and facts take the picture's place at the right.
  - When they don't fit there, Right from the actions, or Down past More, focuses them, and Up and Down scroll; the note is never cut, so B9's More doesn't apply.
  - People, once served, follow the facts and are read with them.

  The press counts hold.
- A preview never plays with reduced motion, and never one that failed a flashing check. Until jellyscale says which trailers passed, previews start off on every device and play only if the viewer turns them on; the setting's help says Octave can't check them for flashing yet.

**On a low-memory TV,** a preview needs a small buffer of its own and stops before the film starts; Trailer uses the ordinary player.
