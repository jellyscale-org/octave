# Android TV design supplement

**Platform: Android TV.** Adds TV keys, focus, Back, press counts, new player controls and TV-only states to the [design language](../README.md). Its parts:
- this page: rules for every screen, focus, the top bar, the version picker, TV-only states, and the launcher banner;
- [browsing](browse.md): Home's rows and captions, the moods, Films and Shows, a film's page and a show's Tonight;
- [shared screens](shared-screens.md): Who's watching?, each person's menu, the account menu, coming back and "Still here?";
- [the player](player.md).

What is approved, proposed and still open is in [status.md](status.md).

## Everywhere

- **G1.** Focus never wraps. At an end, the press does nothing.
- **G2.** A held direction never leaves a sheet or ends on something off screen.
- **G3.** Returning to a screen restores focus to the item left. If it has gone, focus takes the item in its place, else the one before, else the screen's opening place.
- **G4.** A list that updates by itself never moves focus to another title.
- **G5.** No function needs a Menu or media key. Outside the player, media keys do nothing, except where a screen spec gives one a use.
- **G6.** After the Home button, a TV that goes straight to its one person's library shows the same screen and focus on return. A shared TV asks who's watching first ([shared screens](shared-screens.md#coming-back)).
- **G7. Holding Select.** Select acts when it is released. Held past the system's long-press time, it opens the item's menu instead, while the key is still down; that release and the held key's repeats choose nothing, and the menu takes keys only from the next press. Everything in a menu opened by holding can also be done without holding: on the title's page, by More or Options, or in Home's editor.

## Focus

| # | Rule |
|---|---|
| FO1 | **The ring** (`sys.focus.ring-width` outside a gap of `sys.focus.ring-offset`) shows focus on everything: pictures, cards, buttons, tabs, quick filters, mood choices, people's tiles and their Options, fields, the account button, the timeline, episode rows, and the rows of menus, sheets, Settings' panes and Search's letters. Its corners are the item's corners widened by the gap and the ring, so the two stay concentric: small, large and full alike |
| FO2 | **No fill.** The shared design lets the TV fill a list row, menu item or letter key instead; the TV doesn't use it, because a rose row (luminance about 0.46) would be the brightest thing on a sheet, against review criterion C6. Approved: menus and lists on the TV take the ring, never a rose fill |
| FO3 | A row in a sheet or list takes the ring round the whole row, inside the sheet's content width; its check, chevron or switch keep their own colours |
| FO4 | A dialog's buttons (Cancel, Keep going, Sign out) take the ring, as buttons, though the dialog sits over a sheet |
| FO5 | The ring meets review criterion T2: 4 px, past 3:1 on the ground and both raised tones (7.5:1 or more) |
| FO6 | Focus never rests on anything not wholly inside the safe area. What has focus is always whole and never under a scrim. The ring itself, being neither text nor a control, may reach the side margin by its gap and width (8 px) round something at the safe area's edge |

## Top bar

| # | From | Up | Down | Left | Right | Select |
|---|---|---|---|---|---|---|
| N1 | A tab | — | The screen's last focus, else its opening place | The tab before; from Home, — | The next tab, then the account button | Opens the tab's screen, focus on its opening place |
| N2 | Account button | — | As N1 | Search | — | The account menu, as a side sheet ([AM1](shared-screens.md#the-account-menu)) |

- **N3.** Moving along the tabs changes nothing until Select. A screen with nothing to press keeps focus on its tab.
- **N4.** Up from a screen's first line lands on its own tab; in Settings, on the account button. While watching with others or going straight, a line comes first ([WL5, GS2](shared-screens.md#while-watching-with-others)).
- **N5.** Back from the top bar in Settings returns to where Settings was opened from, focus on the account button.
- **N6.** While watching with others, the account button shows the person's initial with the "hidden" mark, and the line sits under the bar ([WL1](shared-screens.md#while-watching-with-others)).

## Screens

| # | Screen and place | Keys |
|---|---|---|
| F1 | Films and Shows, a card with none below | Down: the last card of the next row; on the last row, — |
| F2 | Quick filters | Up: Sort. Down: the card last focused, else the first |
| F3 | Sort, always there beside the heading and alone: there is no Jump to a letter button. Its label names the order in use | Down: quick filters. Left and Right: —. Up: top bar |
| F4 | Sort sheet | Select applies and closes, focus on the first card |
| F5 | Letter index, entered with Right from the last card of any row, a short last row's included: at the focused title's letter in title order | At the first and last letter, Up and Down stop. Right: — (at large text, F7). Back: the card left (02, B5) |
| F6 | Letter index, sorted other than by title | Right enters at the first letter with titles, and the grid stays as it is while Up and Down move. Select switches to title order and focuses that letter's first title; Left returns to the card it came from, nothing changed (02, B5) |
| F7 | Letter index at large text, folded into three columns: `#` to H, I to Q, R to Z | Up and Down: every letter with titles in reading order, from the foot of one column to the head of the next. Right and Left: the same row's letter in the next or previous column, or where it has no titles the nearest letter there with titles, the earlier on a tie; a column with none is passed over. Left from the first column: as Left in one column. Back: the card left |
| F8 | Letter index, for a screen reader | A group named "Letters", each letter a button named "Jump to M", read after Sort and the quick filters and before the grid. At large text, where the heading and quick filters scroll with the grid, it is read before them too |
| S1 | A show's episode row, on More | Left: the row |
| Q1 | Search's letters | Up from the first line: top bar. Down from the last: — |
| Q2 | Voice | Closing the platform's voice input returns to Voice |
| M1 | A film's More sheet | After an action it closes, focus on More |

The quick filters, Finish by, the moods, Before you press play and Tonight are in [browsing](browse.md).

## Version picker

- **V1.** Only with more than one version: "Version: 1080p" after Subtitles and audio on a [film's page](../screens/04-title-details.md), and in the [episode menu](../screens/03-seasons-and-episodes.md) after Start over, else after Resume or Play, so before Clear your place.
- **V2.** It opens a side sheet, a list of choices (pattern: [Sheet](../components.md#sheet-and-scrim)), on the version in use. Each shows picture size, HDR, running time and audio languages, and nothing the server did not report.
- **V3.** Select chooses and closes, focus on Resume or Play (from the episode menu, on the menu's Resume or Play). Back closes, focus on Version.
- **V4.** Resume, Play and Start over use it. Resume keeps the place; a place past a shorter version's end starts at the beginning.

Film page with a place, no trailer: open the sheet 4 (Down three times, Select); play the next version 7 (then Down, Select, Select). With the button shown, Mark as watched takes one press more than screen 04 counts.

In the episode menu Version follows Start over, so Mark as watched keeps screen 03's count.

## States only the TV has to place

| # | Given | Then |
|---|---|---|
| E1 | Octave opens | No splash is in the Back path |
| E2 | No network, and nothing loaded, on Home, Films or Shows | The reason `offline` shows, and the screen's top-bar tab has focus |
| E3 | No network, and nothing loaded, on a title's or show's page | The reason `offline` shows with nothing to press and no focus; Back leaves the page |
| E4 | No network, with content on screen | Focus stays |
| E5 | The network returns after E2 or E3 | The content loads without a press. Focus takes the screen's opening place, unless the viewer has moved it since |
| E6 | The server answers `unauthorized` while Octave is open | Playback stops first. The reason shows as a screen, Sign in focused |
| E7 | Select on E6's Sign in | Screen 09's code screen for that person (B13), New code focused |
| E8 | Back on E6, on a shared TV, one person included, ended sign-ins included | Who's watching?, that person focused |
| E9 | Back on E6, on a TV that goes straight | Leaves Octave |
| E10 | "Opening …" a title | Nothing to press, so no focus. Back cancels, focus where Play was pressed |

## Launcher banner and icon

A 320 by 180 px banner at xhdpi carrying the name, and an icon of at least 160 by 160 px at xhdpi ([TV-LB, TV-BN](https://developer.android.com/docs/quality-guidelines/tv-app-quality)). Both are built from the shared wordmark on the TV ground.
