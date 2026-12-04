# The TV player

**Platform: Android TV.** Adds to [screen 07](../screens/07-player.md). Its behaviours, limits and large-text rules apply unless a rule here says otherwise.

## The band

- Top to bottom: the title lines, with "Stops after episode 5" when the viewer set it, and **Chapters** at their right when the title has chapters; Skip intro or Skip credits on a line of its own, only while it applies; the timeline, with "Ends at 23:14" beside the time remaining; the buttons.
- The transport's skip buttons show the pair for the skip step in use, 5, 10 or 30 seconds, each with its number, and are named by it ("Back 30 seconds").
- Buttons, in order: Subtitles and audio, Next episode (episodes only), **Playback**, How it plays.
- Focus in the player is the ring, on its lists' rows too ([focus](README.md#focus)).
- **Playback** is screen 07's settings sheet inside the player. It holds speed and the sleep timer only.
- At large text every title line stays.

## Keys with nothing on screen

Nothing shows focus, because each key of screen 07 acts directly. Added:

| # | Key | What happens |
|---|---|---|
| P1 | Play, Pause | Plays, pauses |
| P2 | Previous | Start of this title |
| P3 | Home | Pauses and reports. Returning shows the band paused; on a shared TV, Who's watching? comes first, and choosing the same person returns here ([coming back](shared-screens.md#coming-back)) |
| P4 | Left or Right again, while a skip shows the timeline | Skips again at once. Nothing takes focus until Up, which focuses what Up from the picture would |

## Moving in the band

| # | From | Up | Down | Left, Right | Back |
|---|---|---|---|---|---|
| P5 | Timeline | Skip when it shows, else Chapters, else — | Play | As screen 07, B5 | Drops a seek not yet chosen and hides the band |
| P6 | Transport or a button | From the first line, the timeline | — | At an end, — | Hides the band |
| P7 | Chapters | — | Skip when it shows, else the timeline | — | Hides the band |

Where large text wraps the buttons, Up and Down move between the lines, as screen 07 says.

- **P8.** An overlay or sheet opened by a remote key closes to the picture.
- **P9.** While a skip shows the timeline, nothing has focus and each skip has already happened. This is not screen 07's seek state, where the timeline has focus and the old place stays marked until Select. Select pauses and Down shows the band, both as from the picture; Back hides the timeline (screen 07, B12).
- **P10.** Back can hide the band while paused, leaving the paused picture alone on purpose. Select then plays.
- **P11.** On the timeline with no seek waiting, Select plays from the current place: a paused title plays, and a playing one carries on.

## Chapters

- **C1.** The timeline marks each chapter's start. The title lines name the one playing: `player.chapter`, or `format.chapterUntitled` alone when it has no name.
- **C2.** The list is a side sheet. Each row has the chapter's number, its name (`format.chapterUntitled` when it has none) and its start time. It opens on the chapter playing, which has the check. Playback carries on.
- **C3.** Up and Down move; Left and Right do nothing.
- **C4.** Select jumps to the chapter's start, keeps playing or paused, closes the list and hides the band.
- **C5.** Back closes the list, focus on Chapters.
- **C6.** No chapters: no button, no marks, and Up from the timeline does nothing.
- **C7.** A screen reader reads "Chapter 2 of 8, The causeway, starts at 9 minutes 12 seconds", and leaves the name out when there is none.

## Subtitles and audio: size and style

In the player the overlay has two more columns, **Size** and **Style**.

- Size: Same as the TV, Small, Normal, Large, Very large: from Android TV's [caption sizes](https://android.googlesource.com/platform/packages/apps/TvSettings/+/refs/heads/main/Settings/res/values/arrays.xml), as a share of [Media3's default text size](https://github.com/androidx/media/blob/release/libraries/ui/src/main/java/androidx/media3/ui/SubtitleView.java).
- Style: Same as the TV, White with outline, White on black, Yellow on black.
- **L1.** Right goes Subtitles, Audio, Size, Style; Left goes back. Arriving in a column lands on its value in use. Up and Down stay in the column.
- **L2.** A language or audio pick closes the overlay. A size or style change applies at once and keeps it open; Back then closes and keeps the change.
- **L3.** A sample line under the columns is drawn at the chosen size and style, whatever the interface text size, across a light and a dark ground.
- **L4.** With picture subtitles the size and style values keep focus, do nothing and say why.
- **L5.** At large text one column shows at a time under the four headings. L1 holds. This replaces screen 07's two lists side by side.
- **L6.** A film's page no longer opens this overlay: its Audio, Subtitles and Version rows each open their own menu ([browsing](browse.md#a-films-page), FP6). Size and style are chosen in the player only.

## Playback

A centred overlay with two rows of choices, styled as [quick filters](../components.md#quick-filter).

- Speed: 0.75×, Normal, 1.25×, 1.5×, 2×.
- Sleep timer: Off, Stop after this episode (episodes only), 15, 30 and 60 minutes.
- **R1.** Opens on the speed in use. Left and Right move along a row; Down and Up change row, landing on that row's chosen value. Where large text wraps a row, Left and Right go through its choices in order and Up and Down move between its lines ([large text](../foundations.md#larger-text-on-the-tv)); only Down from its last line, or Up from its first, changes row.
- **R2.** Select applies at once and the overlay stays open. Back closes and keeps it.
- **R3.** A speed lasts until the viewer leaves the player, so it carries into the next episode.
- **R4.** Screen 07's surround warning (B22) shows only while sound passes to a sound system.
- **R5.** Where the TV cannot decode the sound in use, the other speeds keep focus, do nothing and say why.

## Sleep timer

- **T1.** A timer counts clock time from when it is set, paused or not, and ends when the viewer leaves the player. The band shows the time left.
- **T2.** A minute before the end, a line on a solid band says so. It takes no focus and changes no key.
- **T3.** At the end Octave pauses, reports the place and lets the screen sleep. A centred dialog, as Still watching?, shows Resume, focused, and Back to the show (Back to details for a film). Resume plays with the timer off. Back does what the second button does.
- **T4.** Stop after this episode: no countdown and no next episode, and the band says so. At the end Octave returns to the show's page with the next episode's action focused. Next episode, chosen by the viewer, clears it.
- **T5.** A timer that ends during a countdown wins.
- **T6.** Stop after, set on the show's page ([browsing](browse.md#a-shows-page), SP2), works as T4 at the end of the episode it stops after: the band says "Stops after episode 5" from the first episode on ("Stops after season 3, episode 1" when it stops in another season). The timer's list keeps its approved choices; while the page's stop is set, none of them is checked, and choosing any of them, Off included, replaces it.
- **T7.** Next episode clears only a stop on the episode playing ("Stop after this episode", or the page's stop when it ends with this episode). A stop on a later episode stays: with "Stops after episode 5" set during episode 4, Next episode plays episode 5 and stops after it. Playing an episode past the stop, from the show's page or by Next episode, clears it.

## Skip intro and Skip credits

- **K1.** With nothing on screen, the button shows at the lower right **without focus**, over the line "Up, then Select to skip". Select still pauses, and Left and Right still skip by the skip step ([TV-PC](https://developer.android.com/docs/quality-guidelines/tv-app-quality)).
- **K2.** While it applies, Up from the picture shows the band with focus on Skip, in place of screen 07's timeline. Down, or Select to pause, show the band as screen 07 does, with Skip on its line.

| # | From Skip | What happens |
|---|---|---|
| K3 | Up | Chapters, so Up, Up, Select still opens the chapter list |
| K4 | Down | The timeline |
| K5 | Left, Right | Nothing |
| K6 | Select | Jumps to the next chapter's start, or the end when there is none, keeps playing or paused, and hides the band |
| K7 | Back | Hides the band. While it still applies, the button returns, without focus |

- **K8.** No skip button shows while an overlay or sheet is open, the chapter list included. Closing it returns focus as C5 and P8 say, and the button returns if it still applies.
- **K9.** When its chapter ends, the button leaves. If it had focus, focus moves to the timeline, where P11 applies.
- **K10.** The band hides after 5 s as usual, with Skip focused too.

## The countdown, and Skip credits

- **CD1.** The countdown (screen 07, B13) and Still watching? (B14) replace Skip credits: where either takes the credits, no Skip credits shows, also after the viewer stops the countdown. Skip credits shows only where neither will: a film, autoplay off, nothing next, or Stop after this episode.
- **CD2.** In the countdown, Left and Right move between Play now and Watch the credits and don't seek. Up and Down do nothing.
- **CD3.** The countdown never reaches zero unseen. While an overlay or sheet is open, it holds, or waits to start, and nothing plays next, even if the episode ends. Once that closes, it shows with Play now focused and carries on.

## Presses

From nothing on screen, every count with its final Select, without Quality.

| Task | Episode | Film | How, for an episode |
|---|---|---|---|
| Open the chapter list, during an intro too | 3 | 3 | Up, Up, Select |
| Jump to the next chapter | 5 | 5 | Then Down, Select |
| Skip intro or credits | 2 | 2 | Up, Select |
| Open Playback, speed focused | 4 | 3 | Down, Right twice, Select |
| Set 1.25× from Normal | 6 | 5 | Then Right, Select |
| Reach the sleep timer | 5 | 4 | Open Playback, Down |
| Stop after this episode, from Off | 7 | — | Reach the timer, Right, Select |
| 15 minutes, from Off | 8 | 6 | Reach the timer, Right to it, Select |
| Reach subtitle size | 4 | 4 | Down, Select, Right twice |
| Reach subtitle style | 5 | 5 | One more Right |
| Open How it plays | 5 | 4 | Down, Right three times, Select |

Every control is reached within screen 07's limit of 5. Choosing a value can take more.
