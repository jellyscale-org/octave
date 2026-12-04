# Components

Every component the screens use: its parts, its states, the tokens it reads and where it appears. Each app's component gallery shows each one in every state listed here. This page names tokens (`shared/tokens/`) and never restates their values.

## States

Every component shows only the states that apply to it, always the same way:

| State | How it looks | Notes |
|---|---|---|
| Rest | The component's own fill, or none | — |
| Focus | A rose ring (`sys.focus.ring-width`) outside a gap of ground (`sys.focus.ring-offset`), following the corners of what it surrounds: pictures, buttons, tabs, quick filters, fields and the timeline. A focused card's words don't change. On the TV, list rows, menu items and the letter keys may fill instead (`sys.color.focus.fill`, with text on focus), where the TV supplement says so | Nothing scales or moves ([motion.md](motion.md)). The TV always shows focus; touch never does; the web shows it for the keyboard only |
| Pressed | Touch and pointer: a raised tone while held. Remote and keyboard: focus alone; the action answers at once | A button that starts something keeps its name as a verb: "Signing in…" ([voice.md](voice.md)) |
| Selected | A rose check; a rose bar under a tab; a quick filter or mood choice with a check, rose words and border on a rose tint | Selected is never shown by colour alone |
| Current | The viewer's place: the current-row ground (`comp.row.fill-current`) with a rose numeral and place line; the current letter in rose with a bar; the current tab with a rose bar | Rose means "here" |
| Disabled | `comp.button.disabled-*` | Focus skips it, unless it must say why it can't act (a filter that can't show) |
| Loading | Nothing for `duration.patience`, then placeholders in the component's shape (`sys.color.surface.placeholder`), never shimmering. On the TV nothing shows focus until the content arrives, and then focus takes the screen's opening place; until then only Back acts | — |
| Empty | A Home row hides itself. A grid or list says why in a sentence, and what will fill it | — |
| Error | The reason's words in place of the content ([reasons.en.json](../../shared/words/reasons.en.json)), with its action focused | An unknown reason gets the general words |

**Circumstances.** Each component is also shown with long text (a 40% longer translation and an 84-character title), missing artwork, a right-to-left interface, 200% text, reduced motion and more contrast, on each form factor.

## Navigation

### Top bar
- **Parts:**
  - on the TV: tabs for Home, Films, Shows, Collections and Search ([Search](screens/06-search.md) matches on the device until jellyscale searches), then the account button at the right, which opens the [account menu](profile-menu.md). The bar carries no wordmark, so the tabs end before a plate's picture beside them;
  - Collections opens one list of every collection, never a tab each. It shows only while jellyscale serves at least one collection; without it the bar holds the other four, and Search takes its place;
  - while watching with others, the [line](screens/09-whos-watching.md#while-watching-with-others) under the bar.
- **States:** a tab at rest (secondary text), focused (the rose ring), current (primary text with a rose bar beneath); the account button at rest, focused, and watching with others (a "hidden" mark on the initial).
- **Tokens:** `sys.size.nav-height`, `sys.size.avatar`, `sys.size.target-min`, `sys.color.accent.mark`. The avatar is drawn at its own size inside a target of at least `sys.size.target-min`.
- **Large text on the TV:** `sys.large-text.nav-height` and `sys.large-text.avatar`.
- **Used on:** Home, Films and Shows, Search and Settings on the TV, the same on each, so the tabs never move; Up from the first row reaches it, and Back from a top-level screen focuses it first. The web has its own [header](web/README.md#every-page).

### Bottom bar
- **Phones only, and tentative** until the phone app is planned. Home, Films, Shows and Search, each an icon (home, film, show, search) over its name, above the system's home indicator.
- **Parts:** the ground (`sys.color.ground`) with a subtle line above (`sys.color.line.subtle`); four equal targets at least `sys.size.target-min` tall, each name bold at the `meta` size (`sys.type.meta`).
- **States:** the current tab in primary text with a rose bar above it (`sys.color.accent.mark`), the others in secondary text; pressed (a raised tone).
- **Used on:** Home, Films, Shows and Search. A title's or a show's page has Back instead. Settings opens from the account menu on Home.

### Tabs
- **Parts:** labels in `card-title`, a line beneath the set, a rose bar under the selected tab.
- **States:** rest, focused, selected, focused and selected.
- **Rules:** up to five tabs; past five, a button opens the list instead (screen 03). Left and Right move focus at once; the content follows after `duration.dwell`.
- **Used on:** a show's seasons.

### Letter index
- **Parts:** `#` and A to Z in the display weight, down the trailing edge.
- **States:** a letter with titles, a letter with none (dimmed, skipped by focus), current (rose with a bar), focused.
- **Size:** each letter is a whole target: at least 48 dp on Android and 44 pt on Apple; on the web 24 by 24 px with a pointer that can hover and 48 by 48 px without. On a phone, where 27 such letters can't fit, the index is instead the letter strip: one control at least 48 dp (44 pt) wide, where a tap or a drag chooses the letter at that spot, like a slider ([screen 02](screens/02-films-and-shows.md)). Touch and pointer act on it as a whole, choosing on lift; its letters are buttons only for screen readers and keyboards. It is the one exception to whole-letter targets: it counts as one target under WCAG 2.2 ([Understanding 2.5.8](https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html), note 1), and a tap is the way without dragging (2.5.7). Each letter's own spot stays small, about 20 dp.
- **Folding:** where one column of whole letters doesn't fit beside the grid's visible height, at any text size, the index folds into two columns, then three, read down each in turn; if three don't fit, it scrolls inside itself. It never becomes a button or a menu.
- **No button** opens it, on any client: the TV enters it with Right from the grid's last column, and a pointer, a touch, a keyboard or a screen reader reaches its letters directly.
- **Used on:** Films and Shows.

## Actions

### Button
- **Kinds:**
  - primary: rose words and a rose border on a dark rose tint, never a rose fill;
  - secondary: words in the text colour, outlined in the strong line colour;
  - quiet: underlined text;
  - tile: an icon over its label, on the control tone (`sys.color.surface.control`, the secondary button's fill and text, without its border), with small corners. The words are always under the icon, up to two lines, whole at large text. On the TV at least 120 px tall; tiles in a row share its width, 24 px apart. Never the primary; Resume or Play stays the one primary button. Used on a film's page on the TV, under the picture beside the play group (Trailer, Start over, Mark as watched, More).
- **Parts:** a label in `label` type, optionally an icon before it, or above it on a tile. Height `sys.size.control`; small corners.
- **States:** rest, focused, pressed, disabled, working (the verb that keeps its name).
- **Rules:** one primary per screen, focused on the TV or most prominent elsewhere when the screen opens. At 200% text a label wraps and the button grows taller; it is never cut.
- **Tokens:** `comp.button.*`.
- **Used on:** every screen.

### Icon button
- **Allowed only for:** the player's transport, Back and More, and on the web also the row arrows and the player's Mute, picture in picture and full screen ([foundations.md](foundations.md) §7). Each has an accessible name, and a tooltip on the web.
- **States:** rest, focused, pressed, disabled.
- **Size:** at least `sys.size.target-min` on every form factor.

### Quick filter
- **Parts:** a short label, outlined, with full corners; a check before the label when selected.
- **States:** rest, focused, selected (the check, rose words and border on a rose tint), focused and selected.
- **Kinds:**
  - a toggle (Not watched yet, In progress): selecting it applies it at once, and selecting it again takes it off. Its label never changes;
  - a named filter: a toggle named by the viewer who saved it or by whoever runs the server ([screen 02](screens/02-films-and-shows.md), B17). One is on at a time;
  - Finish by: a menu button, not a toggle, with a trailing chevron. It opens a list of times ([voice.md](voice.md#formats)) and reads "Finish by: any time" until a time is chosen, then "Finish by 23:30", with the check, while a time is set.
- **Rules:**
  - The filters in use combine: a title shows only if it passes all of them.
  - No fixed bands, such as a length limit: a filter of that kind is a named filter.
  - Shown as they exist: a filter the server can't answer, or a named filter that doesn't exist, leaves no gap and no stand-in.
  - The way back to everything never appears or disappears: All starts the row on the TV; Clear all ends the line on the web, unavailable while nothing is on; on a phone it is in Filters.
  - Each filter appears only once the server serves what it reads ([screen 02](screens/02-films-and-shows.md)); a Sample filter never appears in a release build.
  - Where large text wraps the row, Up and Down move between its lines ([large text](foundations.md#larger-text-on-the-tv)).
- **Used on:** Films and Shows, and Search's results.

### Mood choice (Sample)
- **What it is:** the choice of a mood under "What kind of night?" on Home ([screen 05](screens/05-home.md)): Any mood, then each mood by name, as toggle buttons of which one is pressed at a time.
- **Parts:** the choices as one row, like quick filters; then the mood's rule as one sentence with Adjust after it; then the titles that fit.
- **States:** rest, focused, chosen (as a selected quick filter), Adjust open.
- **Rules:**
  - Moving along the choices changes nothing; Select, Enter, Space, a click or a tap chooses, so the titles never jump while the viewer moves past them.
  - Adjust opens the rule's four parts as choices (genres, length, ages, Finish by), and applies them only on Show titles. Back or Escape closes it unchanged.
  - A mood reads only the titles' own facts, never what anyone watched.
- **Tokens:** as the quick filter.

### Sample mark
- **Design only.** In design documents and examples, a feature that needs something the server can't serve yet carries a dashed tag, "Sample", that says what it needs.
- **A release build never shows a Sample feature or the mark.** The feature is built only once the pinned contract has its data and the server serves it, and then without the mark.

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
- **Parts:** the picture, whole, with small corners; then a caption beneath it: the title in `card-title` (at most two lines; three above the default text size on the TV) and one line of meta in secondary text. A wide card adds the place line under its picture, and in Continue watching the play mark ([foundations.md](foundations.md) §6).
- **States:** rest, focused (the rose ring on the picture; the caption unchanged), pointer over it on the web (the picture a little brighter and the title underlined), pressed, loading (the placeholder tone), a wide card with only a poster (the poster whole on the placeholder tone), missing artwork (a type card), watched, in progress (the place line), new ("New" in words), long title (two lines and an ellipsis; the whole title in its accessible name).
- **Rules:** nothing is drawn on the picture but the play mark: no text, badge, scrim or gradient. A cut title or meta line is cut at its end, even an English one in a right-to-left interface ([voice.md](voice.md), Other untrusted words). A card's caption is part of the card: it is never hidden, faded or redrawn because of where the card sits in its row ([Row](#row)).
- **Large card (TV, large text):** the picture beside its words, nothing clamped: one per view on Home (`sys.large-text.plate-width`), one a line on Films and Shows, its note beside it, and one per row in search (`sys.large-text.card-poster-width` or smaller). Focus is the ring on the picture alone. A title with no picture shows only its initial in a small slot, its title being beside it, and the ring goes round the slot.
- **Tokens:** `comp.card.*`, `sys.focus.*`.

### Person plate
- **Parts:** a square on the placeholder tone with the person's initial in the display weight, their name beneath in `subheading`, and its Options control (the "more" icon, at least `sys.size.target-min`). "Add a person" (TV) is the same square, outlined, with a plus sign.
- **States:** rest, focused (as a card), Options focused, its menu open, sign-in ended ("Sign in again" under the name, TV), long name (two lines; whole at large text and 200%), peeking (no words, TV).
- **Used on:** [Who's watching?](screens/09-whos-watching.md).

### Type card
- **What it is:** the designed state for a title with no picture at all; a 16:9 slot with only a poster shows the poster whole instead ([foundations.md](foundations.md) §6). The title in the display weight on a dark tint drawn from the title, with its initial large behind it in a lighter tint, in the slot's own shape and corners.
- **Rules:** never an icon or a broken image. A title in another script uses that script's face ([foundations.md](foundations.md) §3). Its accessible name says "no picture" (`a11y.typeCard`). Where a picture slot is too small for its words, or the card peeks in a row below, the slot shows only its initial, the title being in the caption. A screen's edge cuts the card as it cuts a picture, words and all, so the card never changes as its row moves. On a title's own page, where the heading already names it, it shows only its initial.
- **Action card:** an action at the end of a row ("Show other picks") has no picture, so its words are set like a type card, never with an icon. With no meta line, its name may take the caption's two lines and is never cut. Holding Select on it acts like Select.

### Person
- **Parts:** a person's photo from the signed-in server, with the name and role beneath it. On the TV the photo is round; a person credited twice shows once, with both roles.
- **No photo:** jellyscale says when a person has none. The photo's space then shows the person's initials in the display weight on the placeholder tone, like a type card, and the accessible name says "no photo" (`a11y.personNoPhoto`).
- **States:** shown, no photo, loading (the placeholder tone in the photo's place), long name (two lines). People are shown, never opened: there is no person page.
- **Used on:** a film's page: on the TV starting below the actions and whole in About, elsewhere below the note; not a show's page.

### Plate
- **Parts:** the focused title's words in a narrow first column, the note in `lead` held to `sys.size.note-measure`, and a 16:9 picture at `sys.size.plate-width` beside them, level with the top bar, holding a picture, whole, and later the title's trailer. On Films and Shows a summary line heads the words.
- **States:** showing a title (a picture from the first moment), changing (a crossfade after `duration.dwell`, none with reduced motion), a picture loading (its place in the placeholder tone, never words), a poster whole (no other 16:9 picture), a trailer playing, a title card in the picture's place (no picture at all, proposed for Home), and no title (an action, a mood, or Films and Shows' filter line), its picture's place plain ground.
- **Rules:**
  - never focusable; the frame's picture and trailer are decoration;
  - the picture never repeats the focused card's own picture, except a title's one picture when it has no other ([05](screens/05-home.md), Layout);
  - the picture's place holds a picture, never words, except a title card for a title with no picture at all (proposed);
  - the words and the picture change together; the words never move when the picture changes or a trailer starts;
  - a pending change is cancelled whenever focus moves again, so the plate always ends on what has focus;
  - for an action card or Change Home, it shows the action's words and leaves the frame's place plain, with no icon;
  - a row's error stays in its row; the plate keeps what it showed;
  - at the default text size on the TV, as tall as its picture or its words, whichever is taller, with 32 px under it; above it, it takes the height its words need, and the rows' pictures give way first;
  - at large text on the TV it gives way: on Home its words join the focused card; on Films and Shows each title takes a line with its words.
- **Used on:** Home, Films and Shows on the TV.

## Rows and lists

### Row
A shelf: cards in one line that scrolls sideways, with no scrollbar on any client.
- **Parts:** a heading in the display weight that says what the row holds, with its order or reason where it has one ("Newest first", "Changes each morning") and an optional count; then the cards.
- **Peek:** on the TV the next row always peeks in below the focused one: its heading where the heading fits inside the safe area, otherwise its pictures alone, and never its captions.
- **States:** focused card, loading, empty (the row hides itself on Home), error (its own message and Try again in the row's place), crowded (20 and more cards: the count in the heading).
- **End items:** a row may end with one action card: "Show other picks" on Picked for today; after Home's last row, "Change Home", once jellyscale keeps a viewer's rows (screen 05).
- **Showing there is more.** While more cards follow, one is always cut at the row's trailing edge, at every width: cards widen or narrow a little from their token size so that part of the next one shows. The cut card shows its caption too, cut by the same edge.
- **Captions never blink.** In a row that shows captions (every row on phones and the web; the focused row on the TV), every card shows its caption wherever it sits: wholly in view, in the TV's side margin, or cut by either edge of the screen. As the row scrolls, captions move with their cards; none fades, hides or is redrawn on a press.
- **Rules:** Left and Right stop at the ends. A row remembers its last focused card. On the TV the rows scroll a whole row at a time so the focused row sits under the plate, and a row scrolls sideways only to keep focus wholly inside the safe area.
- **Large text on the TV:** one large card per view; the heading gives the focused card's place (`home.cardPosition`); the next card's picture peeks in the margin, without words.
- **Used on:** Home, and More like this on a title's page.

### Grid
- **Parts:** posters in columns (seven on the TV, under the plate, two on phones, four on tablets, as many `sys.size.poster-width` columns as fit on the web), with the letter index at the trailing edge.
- **States:** first view, deep in the grid, loading, empty, error, crowded (thousands of titles, long titles, other scripts, type cards).
- **Rules:** scrolls a whole row at a time; the row that peeks in below shows no captions.
- **Used on:** Films and Shows.

### List row
One component with several layouts:
- **Setting row:** name, value, and a chevron or a switch.
- **Track row:** a track's name and a rose check on the one in use.
- **Filter row:** a filter's name and a tick box.
- **Editor row:** the row's number in the display weight, its name and kind ("Built in. Fresh each morning"), Move, and a switch.
- **Choice row (TV):** a name and the value in use, with a down chevron; Select opens its menu (Sheet and scrim, menu at its control). Its value can take more lines at a fixed height, so choosing never moves what follows ("2 episodes", "1 h 16 min", "Ends at 12:36 AM").
- **Episode row:** the episode's number as a numeral, a 16:9 still (TV; the web drops it in a narrow window), the title, one meta line, on the TV its description, and a More button. It is as tall as its still or its words, whichever is taller.

**States:** rest, focused (the rose ring, or on the TV the focus fill where its supplement says), current (the viewer's place), selected (check or tick), disabled (a filter that can't show: focusable, says why), lifted (being moved: Up and Down move it, Select puts it down, Back puts it back), loading, long text.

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
  - menu at its control (TV): beside its control, over the picture or a list and never over the words of its own column, with the scrim over the rest of the page.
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
- **Used on:** sort, filters, the [title menu](title-menu.md), More, the player's menus, the plain-address warning, Still watching?, a title page's choice rows (TV), the Collections list (TV)

### Reading block
- **TV, large text:** words with nothing to press after them, focused as one block with the rose ring; Up and Down scroll it by whole lines or items, with a chevron where more follow.
- **In a menu,** a note that doesn't fit below the actions shows the whole lines that do; while it is read the actions scroll away, and Up from its start brings them back.
- **Used on:** a film's note and facts, the sign-in steps, a note in a card's menu.

### Toast
- **Parts:** one sentence and, on touch and the web, Undo where the server can restore what changed, on the highest raised tone with a rose bar at its leading edge.
- **States:** shown for `duration.linger`, Undo focused (keyboard), gone.
- **Rules:** a toast never takes focus. On the TV it carries no Undo, because nothing could reach it without stealing focus; the same menu, opened again, offers the opposite action. Screen readers announce it once.
- **Used on:** Mark as watched, Remove from Continue watching, Clear your place (no Undo).

## Progress and time

### Place line
- **Parts:** a track (`comp.progress.track`) and a rose fill (`comp.progress.fill`), `sys.size.progress` thick, with small corners and a gap of ground between the fill and the rest of the track. The time left is in words beside or under it, followed by when it ends where the screen says ("38 min left, ends at 23:14").
- **States:** none, part-way, nearly done, focused (inside a focused block it takes the text-on-focus colour).
- **Rules:** the track reaches 3:1 against the ground. To assistive technology it is a progress bar with its value ("1 h 12 min left").

### Timeline
- **Parts:** a hollow track, the buffered part, a rose fill to the place, a thumb, and the times either side.
- **States:** playing, paused, seeking (the old place stays marked), focused (a ring), buffering.
- **Rules:** Left and Right skip by the skip step (10 s unless the viewer chose 5 or 30 in Settings); holding moves faster. Preview frames appear once jellyscale gives them.
- **Used on:** the player.

### Countdown
- **Parts:** "Next episode in 8" with the number in the display weight, in rose while it runs; Play now and Watch the credits.
- **States:** running, stopped.
- **Rules:** one press stops it (Back, or Watch the credits). With reduced motion it still counts, in words and numerals. Screen readers announce it when it starts and when it ends, never every second.
- **Used on:** the player.

## The player

### Band
- **Parts:** the title and episode, "Stops after E5" when the viewer set it (on the TV, "Stops after episode 5") ([screen 03](screens/03-seasons-and-episodes.md)), the timeline and times with when it ends ("Ends at 23:14"), the transport (Back by the skip step, Pause, Forward by the skip step, each skip icon showing its number), then Subtitles and audio, Next episode (episodes only), Quality, and How it plays.
- **States:** hidden, shown on the timeline (Up), shown on Subtitles and audio (Down), paused, a menu open.
- **Rules:** the ground colour, solid (`sys.color.player.band`), never a gradient. Its words sit only on it. It hides after 5 s without a press, never while paused or while a menu is open.

## Words and messages

### Message
- **Parts:** a heading or sentence, the reason's words, and one action.
- **Kinds:** a whole screen (sign-in refusals, a film that can't be found), or in place of a list or row (an error loading episodes).
- **States:** with an action focused; with a countdown ("Octave tries again in 34 seconds").
- **Rules:** never a code or status number; an unknown reason gets the general words.

### Field
- **Parts:** a visible label, the box and help text or the error beneath.
- **States:** rest, focused (rose ring), filled, error (the danger rule and the words, tied to the field), disabled.
- **Used on:** typing a server's address, typing a TV's code, the web's search field.

### Facts list
- **Parts:** a description list of label and value. On a film's page on phones it is "Before you press play" ([screen 04](screens/04-title-details.md)): Ends at, Audio, Subtitles, Original title, and, once served, Picture, Genre and Age rating. On the TV it is About's facts: Genre and Age rating once served, Original title, and the audio and the subtitles in the file, then the sources line. A fact the server doesn't report is left out, never shown as "Unknown", which is the info sheet's. In How it plays: Picture, Audio, Subtitles, Frame rate, Connection.
- **Rules:** each fact appears once on a page. A value the player did not report says "Unknown"; HDR appears only when the display reports it.

### Code
- **Parts:** the sign-in code in the display weight with Geist's slashed zero (`ss09`, [foundations.md](foundations.md) §3), a QR code beside it, and the address to type it at.
- **Rules:** the code never wraps; a new one replaces it when it runs out. The QR code opens the server's approval page in the phone's browser with the code filled in, and never approves by itself.

### Credit
- **What it is:** The Movie Database's logo, its own file and never redrawn, with its notice: "This product uses the TMDB API but is not endorsed or certified by TMDB." (`credits.tmdbNotice`).
- **Rules:** shown in Settings > About Octave > Credits whenever the server says The Movie Database's data is in use, as TMDB's terms require.

### Tooltip
- **The web, with a pointer or keyboard.** Names an icon-only control and its key ("Subtitles and audio. C turns subtitles on or off"). Never the only place a fact appears.

### Wordmark
- **Drawn outlines** ([wordmark.svg](../../shared/brand/wordmark.svg)), never a font. At the top left inside the safe area on signing in and Who's watching?, and on the TV's launcher banner. The TV's top bar doesn't carry it.

## Home's editor

Used once jellyscale keeps a viewer's rows (screen 05).

### Map
- **What it is:** "Home, as it will look": Home's rows as plain strips in order, beside the editor list, changing as rows are switched and moved.
- **Rules:** never focusable; text in `meta` at the least.
