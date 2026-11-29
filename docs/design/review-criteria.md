# Review criteria

What a design review checks. A reviewer in a fresh session uses it before design work is approved; each criterion can be checked from the files or a screenshot.

## What to read

- the screen's spec in [screens/](screens/) and the [component inventory](components.md);
- the mockups and pictures that come with the change, and anything that shows behaviour over time.

The reviewer reports and never edits the work. The designer never reviews their own work.

## How to review

1. **Run the checks the change comes with** (contrast, words, layout) and quote their summaries. Where it brings none, check contrast against `shared/tokens/contrast-pairs.json` and words against `shared/words/`.
2. **Look at every state at its true size** (the TV at 1920 by 1080) and take screenshots before judging. Where a prototype or build shows behaviour, press through it: with few and many titles, at 200% text, on the web with the keyboard alone, and faster than `sys.motion.duration.dwell`.
3. **Judge each criterion pass or fail,** with evidence: the file, the state, or a screenshot.
4. **Give each failure a severity:**
   - **critical:** breaks a binding gate or a recorded decision;
   - **high:** a viewer cannot do one of the commonest tasks, or a Programme rule is visibly broken;
   - **medium:** the work disagrees with its spec or with another screen;
   - **low:** polish.
5. **Suggest a fix for each failure, but never choose between options.**
6. **Stop after two revision rounds** for a screen, and say which round this is.

## Criteria

### R. Research and navigation
- **R1.** The spec names the 3 to 5 commonest viewer tasks on the screen.
- **R2.** It gives the presses each of those tasks takes, from the screen's opening focus with the final Select included; for the web, clicks, taps and keys. Recount at least two of them. The same task costs the same in every spec that counts it. Where the server may lack a feature, it gives the count without it too.
- **R3.** Every claim about a platform or the server has a source, or says "unverified".
- **R4.** Behaviour follows the platform's convention: convention for how things work, Programme for how they look.

### T. The TV
- **T1.** No text under 24 px at 1080p.
- **T2.** Focus rings are at least 3 px; a focused row, tab or button is the pink fill.
- **T3.** Every state shows exactly one focus, and nothing behind a scrim shows focus. A state with no focus fails unless nothing on it can be pressed, and the spec says why.
- **T4.** Text and controls stay inside the safe area: 96 px at the sides, 54 at top and bottom. Only pictures, such as the cards a row cuts at the screen's edge, a focused row's fill, and the captions T6 lets the edge cut may reach past it ([foundations.md](foundations.md) §4).
- **T5.** Every journey works with the D-pad, Select and Back, and the spec says what Back does in every state.
- **T6.** Nothing scales or slides when focus moves; lists, rows and grids scroll only to keep focus in view. A row that peeks in shows no caption. The screen's edge cuts text in one place only: below large text, a card the right edge cuts in the focused row (the left edge, right to left) shows its caption, cut by the edge. A card the other edge cuts shows no caption.

### C. Contrast and colour
- **C1.** All text reaches 4.5:1 against what is behind it, large text included. The one exception: the words of an inactive control (an index letter with no titles, a disabled button) reach 3:1, so the dimming itself says "not now".
- **C2.** Focus rings, the place line, and borders that carry meaning reach 3:1.
- **C3.** No text sits on a picture. Words sit on solid ground; the player's words sit only on its solid bands.
- **C4.** Pink means only "here and now": focus, your place, the selected thing, a running countdown, and the primary action on touch screens and the web.
- **C5.** A state colour (notice, positive, danger) always comes with words.

### A. Accessibility, every client
- **A1.** Every control has a name. Only the icons [foundations.md](foundations.md) §7 lists may be alone, each named, with a tooltip on the web.
- **A2.** Touch targets are at least 48 dp on Android and 44 pt on Apple; web targets at least 24 by 24 px (WCAG 2.5.8).
- **A3.** Every web journey works with the keyboard alone, and anything dragged can also be done without dragging (WCAG 2.5.7).
- **A4.** The spec says how the screen wraps at 200% text and 200% web zoom, and what the TV does at [large text](foundations.md#larger-text-on-the-tv): no word or function lost (no word cut, clamped, hidden, overlapping, covered or missing, apart from the caption T6 lets the edge cut, below large text), focus always on something wholly inside the safe area, and only the pictures and previews it names giving way. A new or changed TV screen is drawn at 115%, 130% and 200%.
- **A5.** The spec says what changes with reduced motion, and subtitles follow the device's caption settings, unless a viewer chose their own on the TV.
- **A6.** Nothing flashes more than three times a second. Nothing that moves or makes sound starts by itself unless the viewer turned it on, and then a press stops it.
- **A7.** No poster or card carries a button. Every title action in the [title menu](title-menu.md) is also on the title's page. The press that opens or closes a menu does nothing else.

### O. Octave Web
- **O1.** Nothing is found, shown or done only by hover.
- **O2.** Every view has an address, and Back, refresh and opening in a new tab work ([web](web/README.md#addresses-and-back)).
- **O3.** At 200% zoom and 320 px wide no function is lost and the page doesn't scroll sideways.
- **O4.** A sideways row shows there is more without hover, and works by mouse, trackpad, keyboard and touch ([Home on the web](web/home.md)).
- **O5.** Single-character shortcuts can be turned off.

### F. Focus over time
- **F1.** Anything that follows focus after a delay (the plate, a season's list, a preview) ends on what has focus, however fast the presses come: a pending change is cancelled when focus moves. Check it by pressing faster than the dwell where it runs; otherwise check that the spec says so.
- **F2.** Every screen, sheet, menu and editor says where focus opens, and its press counts start there.
- **F3.** The spec says where focus goes after Back, after a sheet or menu closes, and after each action in it (Move, Hide, Show other picks, Mark as watched), and the mockup or build agrees.

### P. Programme, not generic
- **P1.** Titles and numerals are in the display serif; the interface's words in the sans; a title's note in the reading serif, except on the TV.
- **P2.** Corners are square, with no shadows and no gradient scrims. Layers separate by tone and by the scrim behind a sheet.
- **P3.** Pictures sit beside words as plates. A missing picture becomes a type card, never a broken image or an icon.
- **P4.** Quiet buttons are underlined text. One primary action per screen is focused on the TV, or most prominent on touch, when the screen opens.
- **P5.** The generic test: name at least three Programme traits visible on the TV screen, and list any generic pattern seen. Generic patterns include text over hero art, rounded cards with shadows, pill buttons, auto-advancing carousels, gradient overlays and badges on artwork. A screen that could be any streaming app with the logo swapped fails.

### W. Words
- **W1.** Words are plain: no code, status number or technical term in a main sentence. Every reason has a sentence and an action.
- **W2.** The server's name follows [voice.md](voice.md): cleaned, shortened, kept apart from Octave's sentences, never interpreted.
- **W3.** Words follow [voice.md](voice.md): sentence case, no exclamation marks, no blame, and one name for each thing on every screen and client, such as "Subtitles and audio".

### S. States and data
- **S1.** The spec lists the loading, empty, error, long-text, missing-artwork and right-to-left states. Each has a mockup or names the approved pattern it follows.
- **S2.** An unknown reason, action or field shows the general message, never a crash or a blank screen.
- **S3.** The player's info sheet says "Unknown" for anything the engine did not report, and shows HDR only when the display reports it.
- **S4.** Everything the screen needs from jellyscale is listed in its spec under "What jellyscale must give", with what Octave shows without it. When that changes a recorded decision, ask before changing it.

### D. Decisions and scope
- **D1.** The work matches every recorded decision, and reopens none unless asked.
- **D2.** A question to the owner shows the options side by side, with a recommendation and at most three questions. An option that changes what the viewer sees is drawn, never only described; a TV option can be shown full screen at 1080p.
- **D3.** Nothing goes beyond [PRODUCT.md](../../PRODUCT.md): films and shows only.
- **D4.** A smaller flow (a dialog, an empty or error state) has no mockup of its own unless no approved pattern fits; it names the pattern it follows.

### X. Safety and the public repository
- **X1.** No real names, addresses, credentials or titles. Every title, name and picture is invented, and no mockup loads anything from the network.
- **X2.** No third-party service or SDK, and no token in any address.

## The drift check, on a screen's pull request

Once a native screen exists, the reviewer compares it with the pictures approved for it, kept on its issue:
- **N1.** Put the approved picture and the native screenshot side by side, in the same state and form factor.
- **N2.** List every difference.
- **N3.** Mark each one that changes what the viewer sees or does; only those go to the owner.
- **N4.** Check that every colour, size and duration comes from generated token code, never typed by hand.

## The report

- **A table:** criterion, result, evidence, severity, suggested fix.
- **The checks' summaries.**
- **The last line:** "Ready for the owner" or "Revise", with the round number.
