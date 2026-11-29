# Components

Every component the screens use: its parts, its states, the tokens it reads and where it appears. Each app's component gallery shows each one in every state listed here. This page names tokens (`shared/tokens/`) and never restates their values.

## States

Every component shows only the states that apply to it, always the same way:

| State | How it looks | Notes |
|---|---|---|
| Rest | The component's own fill, or none | — |
| Focus | Rows, tabs, buttons, chips and keys fill with pink (`sys.color.focus.fill`), with text on focus. Pictures, fields and the timeline get a pink ring (`sys.focus.ring-width`) outside a gap of ground (`sys.focus.ring-offset`). On the TV a focused card's words don't change | Nothing scales or moves ([motion.md](motion.md)). The TV always shows focus; touch never does; the web shows it for the keyboard only |
| Pressed | Touch and pointer: the focus fill while held. Remote and keyboard: focus alone; the action answers at once | A button that starts something keeps its name as a verb: "Signing in…" ([voice.md](voice.md)) |
| Selected | A pink check, or a pink bar under a tab or quick filter | Selected is never shown by colour alone |
| Current | The viewer's place: the current-row ground (`comp.row.fill-current`) with a pink numeral and place line; the current letter in pink with a bar; the current tab with a pink bar | Pink means "here" |
| Disabled | `comp.button.disabled-*` | Focus skips it, unless it must say why it can't act (a filter that can't show) |
| Loading | Nothing for `duration.patience`, then placeholders in the component's shape (`sys.color.surface.placeholder`), never shimmering. On the TV nothing shows focus until the content arrives, and then focus takes the screen's opening place; until then only Back acts | — |
| Empty | A Home row hides itself. A grid or list says why in a sentence, and what will fill it | — |
| Error | The reason's words in place of the content ([reasons.en.json](../../shared/words/reasons.en.json)), with its action focused | An unknown reason gets the general words |

**Circumstances.** Each component is also shown with long text (a 40% longer translation and an 84-character title), missing artwork, a right-to-left interface, 200% text, reduced motion and more contrast, in light and dark (except the TV and the player), on each form factor.

## Navigation

### Top bar
- **Parts:** the wordmark; tabs for Home, Films, Shows and Search ([Search](screens/06-search.md) matches on the device until jellyscale searches); the account button at the right, which opens Settings, or [Who's watching?](screens/09-whos-watching.md) on a TV with two or more people.
- **States:** a tab at rest, focused (pink block), current (primary text with a pink bar beneath); the account button at rest and focused.
- **Tokens:** `sys.size.nav-height`, `sys.size.avatar`, `sys.size.target-min`, `sys.color.accent.mark`. The avatar is drawn at its own size inside a target of at least `sys.size.target-min`.
- **Large text on the TV:** `sys.large-text.nav-height` and `sys.large-text.avatar`; the wordmark keeps its size.
- **Used on:** Home, Films and Shows, Search and Settings on the TV, which reaches it with Up from the first row; Back from a top-level screen focuses it first. The web has its own [header](web/README.md#every-page).

### Bottom bar
- **Phones only, and tentative** until the phone app is planned. Home, Films, Shows and Search, each an icon (home, film, show, search) over its name, above the system's home indicator.
- **Parts:** the ground (`sys.color.ground`) with a subtle line above (`sys.color.line.subtle`); four equal targets at least `sys.size.target-min` tall, each name bold at the `meta` size (`sys.type.meta`).
- **States:** the current tab in primary text with a pink bar above it (`sys.color.accent.mark`), the others in secondary text; pressed (the focus fill).
- **Used on:** Home, Films, Shows and Search. A title's or a show's page has Back instead. Settings opens from the account button on Home.

### Tabs
- **Parts:** labels in `card-title`, a line beneath the set, a pink bar under the selected tab.
- **States:** rest, focused, selected, focused and selected.
- **Rules:** up to five tabs; past five, a button opens the list instead (screen 03). Left and Right move focus at once; the content follows after `duration.dwell`.
- **Used on:** a show's seasons.

### Letter index
- **Parts:** `#` and A to Z in the display serif, down the trailing edge.
- **States:** a letter with titles, a letter with none (dimmed, skipped by focus), current (pink with a bar), focused.
- **Large text on the TV:** three columns beside the grid, read down each in turn.
- **Used on:** Films and Shows.

## Actions

### Button
- **Kinds:** primary, secondary, quiet (underlined text, like a link in print).
- **Parts:** a label in `label` type, optionally an icon before it. Height `sys.size.control`; square corners.
- **States:** rest, focused, pressed, disabled, working (the verb that keeps its name).
- **Rules:** one primary per screen, focused on the TV or most prominent on touch when the screen opens. At 200% text a label wraps and the button grows taller; it is never cut. On the TV, primary and secondary look alike at rest and differ in prominence only by place; on touch the primary is pink.
- **Tokens:** `comp.button.*`.
- **Used on:** every screen.

### Icon button
- **Allowed only for:** the player's transport, Back and More, and on the web also the row arrows and the player's Mute, picture in picture and full screen ([foundations.md](foundations.md) §7). Each has an accessible name, and a tooltip on the web.
- **States:** rest, focused, pressed, disabled.
- **Size:** at least `sys.size.target-min` on every form factor.

### Quick filter
- **Parts:** a short label; a check when selected.
- **States:** rest, focused, selected, focused and selected.
- **Rules:** one row of at most six: All, Not watched yet, and up to four the viewer saved, then Filters. Selecting one applies it at once. Saved filters and Filters appear once jellyscale filters; until then Not watched yet filters on the device, once the lists say what the viewer has watched (screens 02 and 06). Where large text wraps the row, Up and Down move between its lines ([large text](foundations.md#larger-text-on-the-tv)).
- **Used on:** Films and Shows, and Search's results.

### Switch
- **Parts:** the setting's name, the word On or Off, and the switch drawn after it.
- **States:** on, off, focused, disabled.
- **Rules:** acts in place with Select or a tap, with no confirmation. The word always changes with it.
- **Used on:** Settings, Home's editor.

## Pictures

### Card
- **Kinds:**
  - poster (2:3, `sys.size.poster-width`) in grids;
  - row poster (`sys.size.row-poster-width`) in Home's rows;
  - wide card (16:9, `sys.size.wide-card-width`) in Continue watching.
- **No buttons:** selecting a card does one thing, and the rest is in the [title menu](title-menu.md).
- **Parts:** the picture, whole; then a caption beneath it: the title in `card-title` (at most two lines; three above the default text size on the TV) and one line of meta. A wide card adds the place line under its picture.
- **States:** rest, focused (a pink ring on the picture; except on the TV, also a pink caption block), pressed, loading (the placeholder tone), a wide card with only a poster (the poster whole on the placeholder tone), missing artwork (a type card), watched, in progress (the place line), new ("New" in words), long title (two lines and an ellipsis; the whole title in its accessible name).
- **Rules:** nothing is drawn on the picture: no text, badge or scrim. A cut title or meta line is cut at its end, even an English one in a right-to-left interface ([voice.md](voice.md), Other untrusted words).
- **Large card (TV, large text):** the picture beside its words, nothing clamped: one per view on Home (`sys.large-text.plate-width`), two across in grids and one per row in search (`sys.large-text.card-poster-width` or smaller). Focus is the ring on the picture alone. A title with no picture shows only its initial in a small slot, its title being beside it, and the ring goes round the slot.
- **Tokens:** `comp.card.*`, `sys.focus.*`.

### Person plate (TV)
- **Parts:** a square on the placeholder tone with the person's initial in the display serif, their name beneath in `subheading`. "Add a person" is the same square, outlined, with a plus sign.
- **States:** rest, focused (as a card), watching now (a pink bar and "Watching now"), sign-in ended ("Sign in again" under the name), long name (two lines; whole at large text), peeking (no words).
- **Used on:** [Who's watching?](screens/09-whos-watching.md).

### Type card
- **What it is:** the designed state for a title with no picture at all; a 16:9 slot with only a poster shows the poster whole instead ([foundations.md](foundations.md) §6). The title in the display serif on the placeholder tone, with its initial large behind it, in the slot's own shape.
- **Rules:** never an icon or a broken image. A title in another script uses the matching Noto face. Its accessible name says "no picture" (`a11y.typeCard`). Where the TV's edge cuts the card, or it peeks in a row below, its slot shows only its initial, never cut words; the caption beneath follows the [Row](#row) rules.
- **Action card:** an action at the end of a row ("Show other picks") has no picture, so its words are set like a type card, never with an icon. With no meta line, its name may take the caption's two lines and is never cut. Holding Select on it acts like Select.

### Person
- **Parts:** a person's photo kept beside the files, with the name and role beneath it.
- **No photo:** jellyscale says when a person has none. The photo's space then shows the person's initials in the display serif on the placeholder tone, like a type card, and the accessible name says "no photo" (`a11y.personNoPhoto`).
- **States:** shown, no photo, long name (two lines). People are shown, never opened: there is no person page.
- **Used on:** a film's page, below the note, and not a show's page.

### Plate
- **Parts:** a 16:9 picture at `sys.size.plate-width`, whole, with the focused title's words beside or above it.
- **States:** showing a title, changing (a crossfade after `duration.dwell`, none with reduced motion), a poster whole (no 16:9 picture), a type card (no picture), loading.
- **Rules:**
  - never focusable;
  - the title, words and picture change together, never one without the others;
  - a pending change is cancelled whenever focus moves again, so the plate always ends on what has focus;
  - for an action card or Change Home, it shows the action's words and leaves the picture space in the placeholder tone, with no icon;
  - a row's error stays in its row; the plate keeps what it showed;
  - above the default text size it takes the height its words need;
  - at large text on the TV it gives way: on Home its words join the focused card, on a show's page they follow the focused row, on a film's page they take its place.
- **Used on:** Home, a show's page (its preview), a film's page (larger there: two-thirds of the width).

## Collections

### Row
- **Parts:** a heading in the display serif, an optional count and note ("Changes each morning"), then cards in one line.
- **Peek:** on the TV the next row always peeks in below the focused one: its heading where the heading fits inside the safe area, otherwise its pictures alone, and never its captions.
- **States:** focused card, loading, empty (the row hides itself on Home), error (its own message and Try again in the row's place), crowded (20 and more cards: the count in the heading).
- **End items:** a row may end with one action card: "Show other picks" on Picked for today; after Home's last row, "Change Home", once jellyscale keeps a viewer's rows (screen 05).
- **Rules:** Left and Right stop at the ends. A row remembers its last focused card. The rows scroll a whole row at a time so the focused row sits under the plate. On the TV below large text, a card the screen's right edge cuts in the focused row (the left edge, right to left) shows its caption, laid out as on any card and cut by the edge. A card the other edge cuts shows its picture only.
- **Large text on the TV:** one large card per view; the heading gives the focused card's place (`home.cardPosition`); the next card's picture peeks in the margin.
- **Used on:** Home.

### Grid
- **Parts:** posters in columns (six on the TV, two on phones, four on tablets, as many `sys.size.poster-width` columns as fit on the web), with the letter index at the trailing edge.
- **States:** first view, deep in the grid, loading, empty, error, crowded (thousands of titles, long titles, other scripts, type cards).
- **Rules:** scrolls a whole row at a time; the row that peeks in below shows no captions.
- **Used on:** Films and Shows.

### List row
One component with several layouts:
- **Setting row:** name, value, and a chevron or a switch.
- **Track row:** a track's name and a pink check on the one in use.
- **Filter row:** a filter's name and a tick box.
- **Editor row:** the row's number in the display serif, its name and kind ("Built in. Fresh each morning"), Move, and a switch.
- **Episode row:** the episode's number as a numeral, a 16:9 still (TV and web), the title, one meta line and a More button.

**States:** rest, focused (pink block), current (the viewer's place), selected (check or tick), disabled (a filter that can't show: focusable, says why), lifted (being moved: Up and Down move it, Select puts it down, Back puts it back), loading, long text.

**Size:** at least `sys.size.target-min` tall, so a row in a phone's sheet is a 48 dp target.

**Large text on the TV:** names and values wrap, values moving under their names; a list draws whole rows only, with a chevron where more follow.

**Tokens:** `comp.row.*`, `sys.size.row-height`, `sys.size.thumb-width`, `sys.size.target-min`.

## The title menu

[title-menu.md](title-menu.md): what can be done with a title, on every client, and the Clear your place confirmation.

## Layers

### Sheet and scrim
- **Kinds:**
  - side sheet, from the right on the TV, or from the left in a right-to-left interface (`sys.size.sheet-width`), whose content keeps the safe area's 96 px from the screen's edge;
  - centred overlay on the TV (Subtitles and audio);
  - bottom sheet on phones;
  - dialog or menu on the web.
- **Parts:** a heading, its content, and the scrim (`comp.sheet.scrim`) between it and the page.
- **States:** open, closing, with a focused row, with a long list (it scrolls inside).
- **Rules:**
  - focus moves into the sheet and stays there, and nothing behind the scrim shows focus;
  - every sheet and menu states where focus opens: a menu on its first item, a list of choices on the one in use;
  - Back, Escape, or a tap on the scrim closes it unchanged, with focus back on what opened it; after an action, the screen's spec says where focus goes;
  - fades in and out with `duration.enter` and `duration.exit`.
- **Large text on the TV:** a side sheet takes `sys.large-text.sheet-width`, half the screen; centred overlays take the safe area. A menu of a card or row carries that item's note under its actions.
- **Used on:** sort, filters, the [title menu](title-menu.md), More, the player's menus, the plain-address warning, Still watching?

### Reading block
- **TV, large text:** words with nothing to press after them, focused as one block with the pink ring; Up and Down scroll it by whole lines or items, with a chevron where more follow.
- **In a menu,** a note that doesn't fit below the actions shows the whole lines that do; while it is read the actions scroll away, and Up from its start brings them back.
- **Used on:** a film's note and facts, the sign-in steps, a note in a card's menu.

### Toast
- **Parts:** one sentence and, on touch and the web, Undo where the server can restore what changed; a pink bar at its leading edge.
- **States:** shown for `duration.linger`, Undo focused (keyboard), gone.
- **Rules:** a toast never takes focus. On the TV it carries no Undo, because nothing could reach it without stealing focus; the same menu, opened again, offers the opposite action. Screen readers announce it once.
- **Used on:** Mark as watched, Remove from Continue watching, Clear your place (no Undo).

## Progress and time

### Place line
- **Parts:** a track (`comp.progress.track`) and a pink fill (`comp.progress.fill`), `sys.size.progress` thick, with the time left in words beside or under it.
- **States:** none, part-way, nearly done, focused (inside a focused block it takes the text-on-focus colour).
- **Rules:** to assistive technology it is a progress bar with its value ("1 h 12 min left").

### Timeline
- **Parts:** a hollow track, the buffered part, a pink fill to the place, a thumb, and the times either side.
- **States:** playing, paused, seeking (the old place stays marked), focused (a ring), buffering.
- **Rules:** Left and Right skip 10 s; holding moves faster. Preview frames appear once jellyscale gives them.
- **Used on:** the player.

### Countdown
- **Parts:** "Next episode in 8" with the number in the display serif, in pink while it runs; Play now and Watch the credits.
- **States:** running, stopped.
- **Rules:** one press stops it (Back, or Watch the credits). With reduced motion it still counts, in words and numerals. Screen readers announce it when it starts and when it ends, never every second.
- **Used on:** the player.

## The player

### Band
- **Parts:** the title and episode, the timeline and times, the transport (Back 10 seconds, Pause, Forward 10 seconds), then Subtitles and audio, Next episode (episodes only), Quality, and How it plays.
- **States:** hidden, shown on the timeline (Up), shown on Subtitles and audio (Down), paused, a menu open.
- **Rules:** solid ink (`sys.color.player.band`), never a gradient; always dark. Its words sit only on it. It hides after 5 s without a press, never while paused or while a menu is open.

## Words and messages

### Message
- **Parts:** a heading or sentence, the reason's words, and one action.
- **Kinds:** a whole screen (sign-in refusals, a film that can't be found), or in place of a list or row (an error loading episodes).
- **States:** with an action focused; with a countdown ("Octave tries again in 34 seconds").
- **Rules:** never a code or status number; an unknown reason gets the general words.

### Field
- **Parts:** a visible label, the box and help text or the error beneath.
- **States:** rest, focused (pink ring), filled, error (the danger rule and the words, tied to the field), disabled.
- **Used on:** typing a server's address, typing a TV's code, the web's search field.

### Facts list
- **Parts:** a description list of label and value: Audio, Subtitles, Original title; in How it plays, Picture, Audio, Subtitles, Frame rate, Connection.
- **Rules:** a value the player did not report says "Unknown"; HDR appears only when the display reports it.

### Code
- **Parts:** the sign-in code in the display serif, a QR code beside it, and the address to type it at.
- **Rules:** the code never wraps; a new one replaces it when it runs out. The QR code opens the server's approval page in the phone's browser with the code filled in, and never approves by itself.

### Credit
- **What it is:** The Movie Database's logo, its own file and never redrawn, with its notice: "This product uses the TMDB API but is not endorsed or certified by TMDB." (`credits.tmdbNotice`).
- **Rules:** shown in Settings > About Octave > Credits whenever the server says The Movie Database's data is in use, as TMDB's terms require.

### Tooltip
- **The web, with a pointer or keyboard.** Names an icon-only control and its key ("Subtitles and audio. C turns subtitles on or off"). Never the only place a fact appears.

### Wordmark
- **Drawn outlines** ([wordmark.svg](../../shared/brand/wordmark.svg)), never a font. At the top left inside the safe area.

## Home's editor

Used once jellyscale keeps a viewer's rows (screen 05).

### Map
- **What it is:** "Home, as it will look": Home's rows as plain strips in order, beside the editor list, changing as rows are switched and moved.
- **Rules:** never focusable; text in `meta` at the least.
