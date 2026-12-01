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
   - **high:** a viewer cannot do one of the commonest tasks, or a Dark room rule is visibly broken;
   - **medium:** the work disagrees with its spec or with another screen;
   - **low:** polish.
5. **Suggest a fix for each failure, but never choose between options.**
6. **Stop after two revision rounds** for a screen, and say which round this is.

## Criteria

### R. Research and navigation
- **R1.** The spec names the 3 to 5 commonest viewer tasks on the screen.
- **R2.** It gives the presses each of those tasks takes, from the screen's opening focus with the final Select included; for the web, clicks, taps and keys. Recount at least two of them. The same task costs the same in every spec that counts it. Where the server may lack a feature, it gives the count without it too.
- **R3.** Every claim about a platform or the server has a source, or says "unverified".
- **R4.** Behaviour follows the platform's convention: convention for how things work, Dark room for how they look.

### T. The TV
- **T1.** No text under 24 px at 1080p.
- **T2.** Focus is the rose ring, at least 3 px, or the focus fill where the TV supplement gives one; either reaches 3:1, and focused words keep 4.5:1.
- **T3.** Every state shows exactly one focus, and nothing behind a scrim shows focus. A state with no focus fails unless nothing on it can be pressed, and the spec says why.
- **T4.** Text and controls stay inside the safe area: 96 px at the sides, 54 at top and bottom. Only pictures, such as the cards a row cuts at the screen's edge, a focused row's fill, and the focused row's captions T6 lets into the side margins may reach past it ([foundations.md](foundations.md) §4). Focus is always on something wholly inside it.
- **T5.** Every journey works with the D-pad, Select and Back, and the spec says what Back does in every state.
- **T6.** Nothing scales or slides when focus moves; lists, rows and grids scroll only to keep focus in view. A row that peeks in shows no caption. The screen's edge cuts text in one place only: below large text, every card in the focused row keeps its caption wherever it sits, in a side margin or cut by either edge, and the edge cuts the caption with the picture. Press Left and Right through a long row faster than `sys.motion.duration.dwell`: no caption may appear, vanish, fade or be redrawn as the row moves.

### C. Contrast and colour
- **C1.** All text reaches 4.5:1 against what is behind it, large text included. The one exception: the words of an inactive control (an index letter with no titles, a disabled button) reach 3:1, so the dimming itself says "not now".
- **C2.** Focus rings, the place line, and borders that carry meaning reach 3:1.
- **C3.** No text sits on a picture. Words sit on solid ground; the player's words sit only on its solid bands.
- **C4.** Rose means only "here and now": focus, your place, the selected thing, a running countdown, and the primary action, which is tinted, never filled.
- **C5.** A state colour (notice, positive, danger) always comes with words.
- **C6.** The pictures are the brightest thing on screen: no light surface, filled rose control or large block of primary text outshines the artwork beside it.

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
- **O4.** A sideways row shows there is more without hover and without a scrollbar, and works by mouse, trackpad, keyboard and touch ([Home on the web](web/home.md)).
- **O5.** Single-character shortcuts can be turned off.

### F. Focus over time
- **F1.** Anything that follows focus after a delay (the plate, a season's list, a preview) ends on what has focus, however fast the presses come: a pending change is cancelled when focus moves. Check it by pressing faster than the dwell where it runs; otherwise check that the spec says so.
- **F2.** Every screen, sheet, menu and editor says where focus opens, and its press counts start there.
- **F3.** The spec says where focus goes after Back, after a sheet or menu closes, and after each action in it (Move, Hide, Show other picks, Mark as watched), and the mockup or build agrees.

### P. Dark room, not generic
- **P1.** Geist Serif appears only for a film's or show's title set large, never below 28 px (36 px on the TV); everything else is Geist, never lighter than Regular, with the serifed I; times in tabular figures; only the sign-in code has a slashed zero.
- **P2.** Corners follow the radius sizes, with no shadows, gradients or scrims over pictures. Layers separate by tone and by the scrim behind a sheet.
- **P3.** Pictures are large and whole, with their words beneath or beside them. Nothing is on a picture but the play mark on a Continue watching card. A missing picture becomes a type card, never a broken image or an icon.
- **P4.** Quiet buttons are underlined text. One primary action per screen, tinted, is focused on the TV, or most prominent elsewhere, when the screen opens.
- **P5.** Every row's heading says what it holds and why or in what order; a pick or a mood shows its reason or rule.
- **P6.** The generic test: name at least three Dark room traits visible on the screen, such as when a title ends, a row that says why, a title set in Geist Serif, the tinted primary, or the pictures as the brightest thing, and list any generic pattern seen. Generic patterns include text over hero art, cards with shadows, auto-advancing carousels, gradient overlays, badges on artwork, a filled bright primary button and a visible row scrollbar. A screen that could be any streaming app with the logo swapped fails.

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
