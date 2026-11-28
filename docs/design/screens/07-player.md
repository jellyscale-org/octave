# 07 The player

**What it is for.** Watching, with every control close at hand. The player follows Android TV's playback rules; Programme changes only its look: words on a solid band, never on the picture, and the viewer's place in pink. It is always dark, on every device. Whether Apple TV uses Apple's own player is open; this screen doesn't decide it.

## Commonest tasks, and the limits

On the TV, from the picture with nothing on screen. Every count includes the final Select. **These limits are requirements:** each app's tests check them.

| Task | Presses | Limit | How |
|---|---|---|---|
| Pause | 1 | 1 | Select |
| Skip 10 seconds | 1 | 1 | Left or Right |
| Open Subtitles and audio | 2 | 2 | Down, Select |
| Turn English subtitles on, start to finish | 4 | 4 | Down, Select, Down, Select |
| Open Audio | 3 | 5 | Down, Select, Right |
| Play the next episode | 3 | 5 | Down, Right, Select |
| Open Quality | 4, or 3 for a film | 5 | Down, Right twice, Select |
| Open How it plays | 5, or 4 for a film | 5 | Down, Right three times, Select |
| With the remote's own key: Captions, Audio, Info, Next | 1 | 1 | The key |

Every other control opens in 5 presses or fewer. The counts assume a remote with no Captions, Audio, Info or Next keys. Until jellyscale lets a viewer choose a quality, Quality is not in the band and How it plays is one press closer.

## Layout

- **The picture fills the screen.** Nothing is drawn on it.
- **The band** appears on request along the bottom, in solid ink (`sys.color.player.band`), never a gradient:
  - the title (`subheading`) and, for an episode, "Season 2, episode 4: Night Shift";
  - the timeline: a hollow track, the buffered part, the pink fill to the place, the thumb, and the times either side (elapsed, and remaining with a minus);
  - the transport: Back 10 seconds, Pause, Forward 10 seconds, as named icon buttons;
  - then, at the right, Subtitles and audio, Next episode (episodes only), Quality with its value ("Quality: Automatic"), and How it plays.
- **Subtitles and audio** is one overlay in the middle of the screen, over the scrim: Subtitles on the left and Audio on the right, each a list with a pink check on the track in use.
- **How it plays** is a side sheet from the right: the facts in words, then Quality.
- **Phone:** the picture turns to landscape with the phone; one tap shows the controls. The same controls in the same order; menus are bottom sheets.
- **Web:** the same band, 48 px from the edges, with a tooltip on every control that names its key.
- **Room for what follows.** The band and its sheets leave room for a version picker, playback speed, a sleep timer, chapters, Skip intro and Skip credits, subtitle size and style, and a settings sheet inside the player. The TV's design draws them, within the press limits above.

## States

| State | Shows |
|---|---|
| `down` | Down from the picture: the band, focus on Subtitles and audio |
| `subtitles` | Subtitles and audio, open on the subtitle in use |
| `controls` | The controls on a phone and on the web |
| `seek` | Seeking: the timeline focused, the old place marked |
| `info` | How it plays, open on the quality in use; a fact not reported says Unknown |
| Paused | The band, focus on Play (pattern: the band) |
| The countdown | Next episode in 10, Play now focused, Watch the credits (pattern: [components.md](../components.md), Countdown) |
| Still watching? | A dialog: Play S2 E7 focused, Back to the show (pattern: Sheet, centred) |
| Buffering | "Buffering…" on the band after `duration.patience`; the picture holds (pattern: Message, in place) |
| Can't play | The reason's words on the dark ground, with its action focused (pattern: Message, a whole screen) |
| Long title, right to left | The title stops at one line on the band, whole in How it plays; the timeline mirrors (pattern: the band) |

## Behaviours

| # | What happens | TV remote | Touch | Keyboard | Pointer |
|---|---|---|---|---|---|
| B1 | **Starting.** A title starts at the viewer's place with their saved subtitles and audio, and says "Resumed at 1:02:15" on the band for `duration.linger`. Octave never asks whether to resume | — | — | — | — |
| B2 | **Select pauses** and shows the band with focus on Play; Select again plays | Select | Tap the picture, then Pause | Space or K | Click the picture |
| B3 | **Left and Right skip 10 seconds** back and forward, playing or paused, and keep that state. Holding moves faster. The band shows the timeline while skipping | Left, Right; hold | Double-tap a side | Left and Right, J and L | — |
| B4 | **Down shows the band with focus on Subtitles and audio; Up shows it on the timeline.** Neither pauses (Android TV) | Down, Up | — | — | — |
| B5 | **Moving in the band.** Left and Right move along the transport and the buttons; Up reaches the timeline (from the buttons' first line, where large text wraps them); on the timeline, Left and Right seek and Select plays from there, with the old place marked until then | D-pad | Taps | Tab and the arrow keys | Click |
| B6 | **Subtitles and audio** opens on the subtitle in use. Down and Up move; Select applies the choice and closes; Right reaches Audio; Back closes unchanged. Either way focus returns to the button that opened it. A switch never pauses or restarts the picture | Select on the button | A bottom sheet | Enter; Escape closes | Click |
| B7 | **Only the viewer's languages** show in the lists when "Show only my languages in menus" is on (Settings); a last row, "3 more in other languages", shows the rest | — | — | — | — |
| B8 | **Quality** opens How it plays with focus on its Quality list. Automatic follows the connection; a chosen quality stays until the viewer chooses Automatic again | Select | Tap | Enter | Click |
| B9 | **How it plays** says what plays and how, in words: Picture, Audio, Subtitles, Frame rate, Connection, and whether it plays as it is or was converted for this device. Any fact the player did not report says "Unknown"; HDR shows only when the display reports it. Its facts can't be focused, so it opens on the quality in use; while there is no Quality, focus rests on the sheet as a whole, read as one. Back closes it with focus back where it was | Select; the Info key | Tap | Enter | Click |
| B10 | **Next episode** in the band plays it at once | Select; the Next key | Tap | Enter; Shift+N | Click |
| B11 | **The remote's own keys** work in one press: Captions turns subtitles on (the viewer's saved language, or the last one used) or off; Audio opens the overlay on Audio; Info opens How it plays; Next plays the next episode; Play/Pause, Rewind and Fast-forward do what they say | The keys | — | C turns subtitles on or off | — |
| B12 | **The band hides** after 5 s without a press, never while paused or while a menu is open. Back hides it at once | Back | Tap the picture | Escape | Moving the pointer shows it |
| B13 | **The countdown.** With "Play the next episode by itself" on, when an episode's credits start (or 20 s before its end where jellyscale doesn't mark them), the band shows "Next: S2 E5, The Long Wave" and "Next episode in 10", the number in pink, with Play now focused and Watch the credits beside it. At zero the next episode plays. One press stops it: Back or Watch the credits; the credits play on | Back stops; Select plays now | Watch the credits | Escape stops | Click |
| B14 | **Still watching?** When the next episode would start by itself and nothing was pressed through the last three episodes, it doesn't start. A dialog asks "Still watching?" with Play S2 E7 focused and Back to the show beside it. The place is kept | Select or Back | Tap | Enter or Escape | Click |
| B15 | **The end.** At the end of a film, or of an episode with nothing next or the countdown stopped, Octave returns to the title's page with the next thing to play focused | — | — | — | — |
| B16 | **Back with nothing on screen** stops playback and returns to the title's page, focused on Resume at the new place. Octave doesn't ask first | Back | System Back | Escape leaves full screen; the browser's Back leaves | — |
| B17 | **Telling the server.** Octave reports the place every 10 s (±2) while playing and every 30 s (±5) while paused, with no gap over 45 s while the app is in front | — | — | — | — |
| B18 | **When it can't play,** the reason's words replace the picture on the dark ground, with the reason's action focused ([reasons.en.json](../../../shared/words/reasons.en.json)). An unknown reason, action or field gets the general words; the screen never goes blank | The action is focused | The action | Focus on the action | — |
| B19 | **Chapters.** Where the film has them, the player jumps from chapter to chapter, an unnamed one reading "Chapter 4" (`format.chapterUntitled`) | Drawn with the TV's design | — | — | — |
| B20 | **Skip intro and Skip credits** show only where a chapter is named so | Select | Tap | Enter | Click |
| B21 | **Subtitle size and style, on the TV.** The player offers them. By default they are "Same as the TV" (its caption settings); a person's own choice applies to them on that TV. Subtitles that are pictures, or that carry their own styling, may not change. Phones and the web follow the device's caption settings | Drawn with the TV's design | — | — | — |
| B22 | **Speed and surround.** Changing the speed works while a sound system plays Dolby Atmos or DTS; the speed choices then warn "At other speeds your sound system loses Dolby Atmos and DTS." (`player.speedSurroundWarning`), and normal speed brings them back | Drawn with the TV's design | — | — | — |

## Words

| Group | Keys |
|---|---|
| The band | `action.subtitlesAndAudio`, `action.nextEpisode`, `action.quality`, `action.qualityWithValue`, `action.howItPlays`, `player.remaining`, `player.resumedAt`, `player.holdToScrub`, `player.toggleSubtitlesKey`, `state.buffering`, `state.seeking`, `state.switchingTrack` |
| Subtitles and audio | `heading.subtitlesAndAudio`, `heading.subtitles`, `heading.audio`, `player.tracksHintTv`, `player.captionSettings`, `tracks.off`, `tracks.originalLanguage`, `tracks.forDeaf`, `tracks.forced`, `tracks.audioDescription`, `tracks.channels`, `tracks.hiddenCount`, `action.showAllTracks`, `action.showFewerTracks` |
| How it plays | `heading.howItPlays`, `heading.quality`, `info.picture`, `info.frameRate`, `info.connection`, `info.hdr`, `info.unknown`, `info.asItIs`, `info.steady`, `player.playingAsItIs`, `player.convertedFor`, `quality.automatic`, `quality.original` |
| Chapters, skipping, subtitles and speed | `heading.chapters`, `player.chapter`, `format.chapterUntitled`, `action.skipIntro`, `action.skipCredits`, `player.subtitleSizeAndStyle`, `player.sameAsTv`, `player.speedSurroundWarning` |
| The next episode | `player.nextUp`, `player.nextIn`, `action.playNow`, `action.watchCredits`, `player.stillWatchingTitle`, `player.stillWatchingBody`, `action.playEpisode`, `action.backToShow` |
| Reasons | Every playback reason in [reasons.en.json](../../../shared/words/reasons.en.json) (working names until jellyscale's new contract publishes its own), and the general words for an unknown one |

## What jellyscale must give

- Starting a film a device plays as it is, converting what it can't, every text and image subtitle, and the viewer's languages choosing how every film starts, with a pick remembered.
- Each track's language and marks: default, forced, for the deaf or hard of hearing, audio description, commentary.
- Each version's chapters with start times and names, an unnamed one saying so, for B19 and B20.
- Every link, media and subtitles included, on the server's own address and answered without a redirect.
- One place per person and title, where another device starts within seconds, reported as often as B17 says.
- The next episode for a show, ready before Play.
- The picture following the connection, and a quality the viewer can pick; switching audio or subtitles quickly without costing the picture.
- Chapter pictures, previews while seeking, and marks for intros and credits. Without marks for credits, the countdown starts 20 s before the end (B13).
- Pictures taken from a film, such as previews while seeking, only as short-lived links given to a signed-in app. Octave treats them like a film's link: never logged, stored, shared or shown, and asked for again when one stops working.

## Accessibility

- Every control has a name; the transport's icons are named "Back 10 seconds", "Pause", "Forward 10 seconds", with tooltips on the web.
- The timeline is a slider whose value is read as time ("12 minutes 45 seconds of 51 minutes").
- Subtitles follow the device's caption settings, which "How subtitles look" in Settings opens, unless a viewer chose their own size and style on the TV (B21).
- The countdown is announced when it starts and when it ends, never every second; with reduced motion it still counts.
- Nothing flashes more than three times a second in anything Octave draws.
- On phones and the web at 200% text, the band's buttons wrap onto a second line; the timeline keeps the full width.
- On the TV at [large text](../foundations.md#larger-text-on-the-tv): the band grows upward and its buttons take two lines, Left and Right moving through them in order and Up and Down between the lines, so the press limits hold. Subtitles and audio takes the safe area, its two lists scrolling; How it plays opens the same way, its facts beside Quality. Subtitles follow their own settings, not the text size.
