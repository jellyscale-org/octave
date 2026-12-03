# Motion

How things change on screen, on every client. The durations and easings are tokens (`sys.motion.*`).

## The rule

Only scrolling moves anything across the screen: to keep focus in view, or because the viewer asked, as with a row's arrows on the web. What scrolls moves as one piece: a card's caption moves with its picture and never fades, hides or is redrawn on the way. Everything else changes in place:
- **rings and fills change** when focus moves (`sys.motion.duration.focus`);
- **plates and season lists crossfade** once focus has rested (`duration.dwell`, then `duration.crossfade`);
- **a trailer plays in its picture's frame** once focus has rested for 3 s, where one may play by itself (below), and the picture crossfades back when it ends or stops;
- **sheets, dialogs and the player's band fade in and out** (`duration.enter`, `duration.exit`).

Nothing scales, slides, bounces or tilts when focus moves, and results never fly or rise into place: a quick filter's or a mood's titles appear at once.

## Where each duration is used

| Token | What it times |
|---|---|
| `duration.focus` | A focus fill or ring appearing and leaving |
| `duration.enter`, `duration.exit` | A sheet, dialog, toast or the player's band appearing and leaving |
| `duration.dwell` | How long focus rests before a plate, a preview or a season's episodes follow it, so a held key never loads what it passes. Each move of focus cancels the change waiting for it, so what follows always ends on what has focus |
| `duration.crossfade` | A plate, a show's preview or a season's episodes changing |
| `duration.patience` | How long to wait before showing placeholders, so a quick answer never flashes them |
| `duration.linger` | How long a confirmation with Undo stays |

## Scrolling

- **Rows, grids and lists scroll to keep focus in view,** a whole row at a time on the TV, using the platform's own scrolling. On the web a row's sideways scroll stops with a card at its leading edge.
- **A row's or list's next item stays in view** past the focused one, so the viewer sees where the next press goes.
- **Moving focus never waits** for a scroll, a picture or the server.

## What plays by itself

- **Nothing plays, rotates or reorders unless the viewer asked,** except a trailer where focus rests, as below. Home keeps its order; Picked for today changes each morning and never while Octave is open.
- **A trailer plays by itself only where it can't flash, or where the viewer chose to risk it,** under "Play trailers by themselves" ([Settings](screens/08-settings.md), B7):
  - **Until jellyscale says whether each trailer passed a flashing check** (at most three flashes in any one second), the setting is off on every device. A viewer may turn it on; its help says Octave can't check trailers for flashing yet.
  - **Once jellyscale says so,** the setting is on by default on a TV and off on phones and the web, and only a trailer that passed plays by itself. One that failed, or isn't checked yet, never does, whatever the setting.
  - **Where one plays,** it plays once, without sound, in its picture's frame, after focus has rested for 3 s: in Home's plate ([Home](screens/05-home.md), B19) and on a film's page ([a film's details](screens/04-title-details.md), B6). Back stops it first, before doing anything else, and Play/Pause stops it too; once stopped, or played to its end, it doesn't play by itself again until Home or the page is opened afresh. Moving focus stops it. Then the picture returns. Never with reduced motion or at large text.
- **The next episode plays after a countdown** that one press stops, and "Still watching?" stops after three episodes in a row without a press ([the player](screens/07-player.md)).

## Reduced motion

When the device asks for less motion, the `motion-reduced` mode sets focus, enter, exit and crossfade to instant:
- plates and season lists change without a fade;
- sheets and the band appear and leave at once;
- scrolling jumps instead of gliding;
- previews never play.

Waits are not motion, so `dwell`, `patience` and `linger` stay. Countdowns still count, in words and numerals.

## Flashing

Nothing Octave draws flashes more than three times a second.
