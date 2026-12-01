# The player on the web

What it does, its words and server needs: [screen 07](../screens/07-player.md), B1, B7 to B9, B13 to B15 and B17 to B20. Its words sit on a solid band.

## Controls

- **The band** holds the title and "Stops after E5" when set, the timeline and times with "Ends at 23:14"; Back by the skip step, Pause, Forward by the skip step, each skip icon showing the step's number; Mute and volume; Subtitles and audio, Next episode, Quality with its value and How it plays; picture in picture and full screen.
- **Moving the pointer shows the band.** It hides after 5 s, never while paused, while a menu is open, or while the pointer or keyboard focus is on it.
- **A click on the picture** plays or pauses; a double click enters or leaves full screen. On touch, a tap shows or hides the band.
- **The timeline:** pointing at it shows the time and the chapter in a solid box, with a preview frame once jellyscale gives one. A click jumps; dragging scrubs.
- **Menus open beside their button.** Subtitles and audio opens on the subtitle in use (screen 07, B6). **A switch of subtitles or audio never pauses or restarts the picture.**
- **Subtitles look the way the device's caption settings say** (screen 07, B21).
- **Picture in picture** shows only where the browser has it.
- **Icons alone**, each named with a tooltip: the transport, Back, Mute, picture in picture and full screen ([foundations.md](../foundations.md) §7).
- **A narrow or zoomed window** keeps every control and the timeline preview; the four labelled buttons keep their words on more lines. The volume slider leaves only without hover; Mute stays.
- **Tab order:** Back to the title, the timeline, skip back, pause, skip forward, mute, volume, the labelled buttons, picture in picture, full screen.

## Starting and leaving

- Where the browser will not start a film with sound, as on a link opened directly, the player waits on Play.
- **Back to the show** (or Back to details) goes to that title's page. The browser's Back goes where the viewer came from; Octave does not intercept it.

## Keys

Single-character keys obey the [shortcuts setting](account.md#settings).

| Key | Does |
|---|---|
| Space or K | Play or pause. Space on a focused button presses it |
| Left, Right; J, L | Back or forward by the skip step (10 seconds unless changed in Settings) |
| Up, Down | Volume |
| M | Mute |
| F | Full screen |
| C | Subtitles on or off |
| Shift+N | Next episode |
| S | Skip intro, where a chapter is named so |
| ? | The list of shortcuts |
| Escape | Stop the countdown, close a menu, or hide the band; then leave full screen |

## Words

`action.mute`, `action.unmute`, `action.fullScreen`, `action.exitFullScreen`, `action.pictureInPicture`, `action.backToShow`, `action.backToDetails`, `player.volume`, `heading.shortcuts`, `shortcut.*`.
