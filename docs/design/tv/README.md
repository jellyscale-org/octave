# Android TV design supplement

**Platform: Android TV.** Adds TV keys, focus, Back, press counts, new player controls and TV-only states to the [design language](../README.md). [The player](player.md) is separate. What is approved, proposed and still open is in [status.md](status.md).

## Everywhere

- **G1.** Focus never wraps. At an end, the press does nothing.
- **G2.** A held direction never leaves a sheet or ends on something off screen.
- **G3.** Returning to a screen restores focus to the item left. If it has gone, focus takes the item in its place, else the one before, else the screen's opening place.
- **G4.** A list that updates by itself never moves focus to another title.
- **G5.** No function needs a Menu or media key. Outside the player, media keys do nothing, except where a screen spec gives one a use.
- **G6.** After the Home button, returning shows the same screen and focus.

## Top bar

| # | From | Up | Down | Left | Right | Select |
|---|---|---|---|---|---|---|
| N1 | A tab | — | The screen's last focus, else its opening place | The tab before; from Home, — | The next tab, then the account button | Opens the tab's screen, focus on its opening place |
| N2 | Account button | — | As N1 | Search | — | Screen 09, B2 |

- **N3.** Moving along the tabs changes nothing until Select. A screen with nothing to press keeps focus on its tab.
- **N4.** Up from a screen's first line lands on its own tab; in Settings, on the account button.
- **N5.** Back from the top bar in Settings returns to where Settings was opened from, focus on the account button.

## Screens

| # | Screen and place | Keys |
|---|---|---|
| F1 | Films and Shows, a card with none below | Down: the last card of the next row; on the last row, — |
| F2 | Quick filters | Up: Sort. Down: the card last focused, else the first |
| F3 | Sort and Jump to a letter | Down: quick filters. Left and Right: each other. Up: top bar |
| F4 | Sort sheet | Select applies and closes, focus on the first card |
| F5 | Letter index | At the first and last letter, Up and Down stop. Right: — |
| S1 | A show's episode row, on More | Left: the row |
| Q1 | Search's letters | Up from the first line: top bar. Down from the last: — |
| Q2 | Voice | Closing the platform's voice input returns to Voice |
| M1 | A film's More sheet | After an action it closes, focus on More |

## Version picker

- **V1.** Only with more than one version: "Version: 1080p" after Subtitles and audio on a [film's page](../screens/04-title-details.md), and in the [episode menu](../screens/03-seasons-and-episodes.md) after Start over, else after Resume or Play, so before Clear your place.
- **V2.** It opens a side sheet, a list of choices (pattern: [Sheet](../components.md#sheet-and-scrim)), on the version in use. Each shows picture size, HDR, running time and audio languages, and nothing the server did not report.
- **V3.** Select chooses and closes, focus on Resume or Play (from the episode menu, on the menu's Resume or Play). Back closes, focus on Version.
- **V4.** Resume, Play and Start over use it. Resume keeps the place; a place past a shorter version's end starts at the beginning.

Film page with a place, no trailer: open the sheet 4 (Down three times, Select); play the next version 7 (then Down, Select, Select). With the button shown, Mark as watched takes one press more than screen 04 counts.

In the episode menu Version follows Start over, so Mark as watched keeps screen 03's count.

## Who's watching?

[Screen 09](../screens/09-whos-watching.md) gives its keys, focus and Back. Added:

- **W1.** Nothing of the previous person's shows after a choice, even for a frame.

## States only the TV has to place

| # | Given | Then |
|---|---|---|
| E1 | Octave opens | No splash is in the Back path |
| E2 | No network, and nothing loaded, on Home, Films or Shows | The reason `offline` shows, and the screen's top-bar tab has focus |
| E3 | No network, and nothing loaded, on a title's or show's page | The reason `offline` shows with nothing to press and no focus; Back leaves the page |
| E4 | No network, with content on screen | Focus stays |
| E5 | The network returns after E2 or E3 | The content loads without a press. Focus takes the screen's opening place, unless the viewer has moved it since |
| E6 | The server answers `unauthorized` while Octave is open | Playback stops first. The reason shows as a screen, Sign in focused |
| E7 | Select on E6's Sign in | Screen 09's code screen for that person (B9), New code focused |
| E8 | Back on E6, with two or more people on the TV, ended sign-ins included | Who's watching, that person focused |
| E9 | Back on E6, with one person on the TV | Leaves Octave |
| E10 | "Opening …" a title | Nothing to press, so no focus. Back cancels, focus where Play was pressed |

## Launcher banner and icon

A 320 by 180 px banner at xhdpi carrying the name, and an icon of at least 160 by 160 px at xhdpi ([TV-LB, TV-BN](https://developer.android.com/docs/quality-guidelines/tv-app-quality)). Both are built from the shared wordmark on the TV ground.
